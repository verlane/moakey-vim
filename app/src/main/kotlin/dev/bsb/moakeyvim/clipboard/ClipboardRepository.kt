package dev.bsb.moakeyvim.clipboard

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import dev.bsb.moakeyvim.settings.SettingsPreferences

object ClipboardRepository {

    private const val KEY_ENTRIES = "clipboard_entries"
    private const val KEY_LAST_CLIP_TIMESTAMP = "last_clip_timestamp"
    private const val PREFS_NAME = "openmoa_clipboard"

    // 추천 바가 키 입력마다 최근 항목을 읽으므로 매번 JSON을 파싱하지 않도록 보관한다
    private var cachedEntries: List<ClipboardEntry>? = null

    @Synchronized
    fun getAll(context: Context): List<ClipboardEntry> =
        cachedEntries ?: load(context).also { cachedEntries = it }

    /** 만료되지 않은 항목을 최근 순으로 최대 [limit]개 반환한다. */
    fun getRecent(context: Context, limit: Int): List<ClipboardEntry> =
        dropExpired(
            getAll(context),
            System.currentTimeMillis(),
            SettingsPreferences.getClipboardExpiryMinutes(context),
        ).take(limit)

    private fun load(context: Context): List<ClipboardEntry> {
        return try {
            val json = prefs(context).getString(KEY_ENTRIES, null) ?: return emptyList()
            val array = JSONArray(json)
            List(array.length()) { i ->
                val obj = array.getJSONObject(i)
                ClipboardEntry(
                    id = obj.getString("id"),
                    text = obj.getString("text"),
                    pinned = obj.optBoolean("pinned", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun add(context: Context, text: String) {
        if (text.isBlank()) return
        val maxItems = SettingsPreferences.getClipboardMaxItems(context)
        persist(context, reorderOnAdd(getAll(context), text, System.currentTimeMillis(), maxItems))
    }

    /**
     * 시스템 클립보드의 내용을 기록한다. [timestamp]가 마지막으로 처리한 복사와 같으면 무시하므로,
     * 같은 복사를 여러 번 확인해도 사용자가 지운 항목이 되살아나지 않는다.
     * [text]가 null이면 기록하지 않고 처리한 것으로만 표시한다.
     */
    @Synchronized
    fun addFromClipboard(context: Context, text: String?, timestamp: Long) {
        val prefs = prefs(context)
        if (timestamp != 0L) {
            if (timestamp == prefs.getLong(KEY_LAST_CLIP_TIMESTAMP, 0L)) return
            prefs.edit().putLong(KEY_LAST_CLIP_TIMESTAMP, timestamp).apply()
        }
        text?.let { add(context, it) }
    }

    @Synchronized
    fun use(context: Context, id: String) {
        persist(context, reorderOnUse(getAll(context), id, System.currentTimeMillis()))
    }

    @Synchronized
    fun pin(context: Context, id: String) {
        persist(context, togglePin(getAll(context), id, pinned = true))
    }

    @Synchronized
    fun unpin(context: Context, id: String) {
        persist(context, togglePin(getAll(context), id, pinned = false))
    }

    @Synchronized
    fun update(context: Context, id: String, newText: String) {
        if (newText.isBlank()) return
        persist(context, getAll(context).map { if (it.id == id) it.copy(text = newText) else it })
    }

    @Synchronized
    fun delete(context: Context, id: String) {
        persist(context, getAll(context).filter { it.id != id })
    }

    @Synchronized
    fun clearUnpinned(context: Context) {
        persist(context, getAll(context).filter { it.pinned })
    }

    @Synchronized
    fun replaceAll(context: Context, entries: List<ClipboardEntry>) {
        persist(context, entries)
    }

    @Synchronized
    fun clearAll(context: Context) {
        persist(context, emptyList())
    }

    @Synchronized
    fun purgeExpired(context: Context) {
        val expiryMinutes = SettingsPreferences.getClipboardExpiryMinutes(context)
        if (expiryMinutes <= 0) return
        persist(context, dropExpired(getAll(context), System.currentTimeMillis(), expiryMinutes))
    }

    @Synchronized
    private fun persist(context: Context, entries: List<ClipboardEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(JSONObject().apply {
                put("id", entry.id)
                put("text", entry.text)
                put("pinned", entry.pinned)
                put("createdAt", entry.createdAt)
            })
        }
        prefs(context).edit().putString(KEY_ENTRIES, array.toString()).apply()
        cachedEntries = entries
    }

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
