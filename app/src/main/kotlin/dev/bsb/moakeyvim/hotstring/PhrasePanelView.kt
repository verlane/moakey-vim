package dev.bsb.moakeyvim.hotstring

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.RippleDrawable
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.text.TextUtils
import android.util.AttributeSet
import android.view.Gravity
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dev.bsb.moakeyvim.R
import dev.bsb.moakeyvim.settings.SettingsPreferences
import dev.bsb.moakeyvim.util.clipPreviewText

/** 자동 치환에 등록한 문구를 골라 넣는 패널. 누르면 입력하고, 길게 누르면 수정한다. */
class PhrasePanelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {

    var onPick: ((HotstringRule) -> Unit)? = null
    var onEdit: ((HotstringRule) -> Unit)? = null
    var onAdd: (() -> Unit)? = null
    var onClose: (() -> Unit)? = null

    private var rules: List<HotstringRule> = emptyList()
    private var fgColor = Color.BLACK
    private val phraseAdapter = PhraseAdapter()
    private val titleText = headerText(context.getString(R.string.phrase_panel_title)).apply {
        setTypeface(typeface, Typeface.BOLD)
    }
    private val addButton = headerText(context.getString(R.string.settings_hotstring_add)) { onAdd?.invoke() }
    private val closeButton = headerText("✕") { onClose?.invoke() }
    private val listView = RecyclerView(context).apply {
        layoutManager = LinearLayoutManager(context)
        adapter = phraseAdapter
        overScrollMode = OVER_SCROLL_NEVER
    }
    private val emptyText = TextView(context).apply {
        text = context.getString(R.string.phrase_panel_empty)
        gravity = Gravity.CENTER
        textSize = 14f
        visibility = GONE
    }

    init {
        orientation = VERTICAL
        // 빈 곳을 눌러도 아래에 있는 키보드로 터치가 넘어가지 않게 한다
        isClickable = true
        addView(LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(titleText, LayoutParams(0, WRAP_CONTENT, 1f))
            addView(addButton, LayoutParams(WRAP_CONTENT, WRAP_CONTENT))
            addView(closeButton, LayoutParams(WRAP_CONTENT, WRAP_CONTENT))
        }, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        addView(listView, LayoutParams(MATCH_PARENT, 0, 1f))
        addView(emptyText, LayoutParams(MATCH_PARENT, 0, 1f))
    }

    fun refresh() {
        rules = HotstringRepository.getAll(context)
            .sortedByOrder(SettingsPreferences.getHotstringSortOrder(context))
        phraseAdapter.notifyDataSetChanged()
        listView.scrollToPosition(0)
        listView.visibility = if (rules.isEmpty()) GONE else VISIBLE
        emptyText.visibility = if (rules.isEmpty()) VISIBLE else GONE
    }

    fun applyColors(fg: Int, bg: Int) {
        fgColor = fg
        setBackgroundColor(bg)
        listOf(titleText, addButton, closeButton).forEach { it.setTextColor(fg) }
        emptyText.setTextColor(muted(fg))
        phraseAdapter.notifyDataSetChanged()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun muted(color: Int): Int =
        Color.argb(150, Color.red(color), Color.green(color), Color.blue(color))

    private fun headerText(label: String, onClick: (() -> Unit)? = null) = TextView(context).apply {
        text = label
        textSize = 14f
        setPadding(dp(12), dp(8), dp(12), dp(8))
        onClick?.let { action -> setOnClickListener { action() } }
    }

    private inner class PhraseHolder(
        row: LinearLayout,
        val expansion: TextView,
        val trigger: TextView,
    ) : RecyclerView.ViewHolder(row)

    private inner class PhraseAdapter : RecyclerView.Adapter<PhraseHolder>() {
        override fun getItemCount(): Int = rules.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhraseHolder {
            val expansion = TextView(context).apply {
                textSize = 15f
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }
            val trigger = TextView(context).apply {
                textSize = 12f
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
                maxWidth = dp(96)
            }
            val row = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), 0, dp(12), 0)
                layoutParams = RecyclerView.LayoutParams(MATCH_PARENT, dp(40))
                background = RippleDrawable(
                    ColorStateList.valueOf(Color.argb(40, 128, 128, 128)), null, ColorDrawable(Color.WHITE)
                )
                addView(expansion, LayoutParams(0, WRAP_CONTENT, 1f))
                addView(trigger, LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply { marginStart = dp(8) })
            }
            return PhraseHolder(row, expansion, trigger)
        }

        override fun onBindViewHolder(holder: PhraseHolder, position: Int) {
            val rule = rules[position]
            holder.expansion.text = clipPreviewText(rule.expansion)
            holder.expansion.setTextColor(fgColor)
            holder.trigger.text = rule.trigger
            holder.trigger.setTextColor(muted(fgColor))
            holder.itemView.setOnClickListener { onPick?.invoke(rule) }
            holder.itemView.setOnLongClickListener {
                onEdit?.invoke(rule)
                true
            }
        }
    }
}
