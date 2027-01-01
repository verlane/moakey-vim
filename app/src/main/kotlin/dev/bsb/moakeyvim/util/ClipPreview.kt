package dev.bsb.moakeyvim.util

// 전체 복사한 긴 글도 미리보기에는 앞부분만 필요하므로 먼저 잘라서 처리
private const val PREVIEW_SOURCE_LEN = 200

// 공백·줄바꿈·제어 문자와 폭이 없는 문자. 이모지를 잇는 ZWJ(U+200D)는 지우면 안 되므로 제외
private const val ZERO_WIDTH_CHARS = "\u200B\u2060\uFEFF"

private fun Char.isInvisible(): Boolean = isWhitespace() || isISOControl() || this in ZERO_WIDTH_CHARS

/**
 * 복사한 텍스트를 한 줄 미리보기로 바꾼다. 앞쪽의 공백과 빈 줄은 건너뛰어 실제 글자부터 보이게 하고,
 * 중간의 줄바꿈과 연속 공백은 한 칸으로 합친다.
 */
fun clipPreviewText(text: String): String {
    val start = text.indexOfFirst { !it.isInvisible() }
    if (start < 0) return ""
    val source = text.substring(start, minOf(text.length, start + PREVIEW_SOURCE_LEN))
    val collapsed = buildString {
        source.forEach { c ->
            if (!c.isInvisible()) append(c) else if (!endsWith(' ')) append(' ')
        }
    }
    return stripUrlPrefix(collapsed.trim())
}

/** [maxLen]을 넘으면 잘라서 말줄임표를 붙인다. 이모지가 반으로 잘리지 않게 한다. */
fun ellipsize(text: String, maxLen: Int): String {
    if (text.length <= maxLen) return text
    val cut = text.take(maxLen)
    return (if (cut.last().isHighSurrogate()) cut.dropLast(1) else cut).trimEnd() + "…"
}
