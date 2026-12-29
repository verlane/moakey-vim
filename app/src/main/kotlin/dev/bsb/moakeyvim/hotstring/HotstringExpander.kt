package dev.bsb.moakeyvim.hotstring

import java.time.DateTimeException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 치환 문구 안의 {날짜}, {날짜:형식}, {클립보드}를 실제 값으로 바꾼다.
 * 형식은 [DateTimeFormatter] 패턴이며, 잘못된 형식은 적힌 그대로 남긴다.
 */
object HotstringExpander {

    const val DATE_TOKEN = "{날짜}"
    const val CLIPBOARD_TOKEN = "{클립보드}"

    private val TOKEN = Regex("\\{(?:날짜(?::([^\\}]+))?|클립보드)\\}")

    /** 클립보드가 필요한데 비어 있으면 null. */
    fun expand(template: String, now: LocalDateTime, clipboard: () -> String?): String? {
        var clipboardMissing = false
        val expanded = TOKEN.replace(template) { match ->
            if (match.value == CLIPBOARD_TOKEN) {
                clipboard() ?: "".also { clipboardMissing = true }
            } else {
                formatDate(match.groupValues[1], now) ?: match.value
            }
        }
        return expanded.takeUnless { clipboardMissing }
    }

    private fun formatDate(pattern: String, now: LocalDateTime): String? {
        if (pattern.isEmpty()) return DateTimeFormatter.ISO_LOCAL_DATE.format(now)
        return try {
            DateTimeFormatter.ofPattern(pattern, Locale.KOREAN).format(now)
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: DateTimeException) {
            null
        }
    }
}
