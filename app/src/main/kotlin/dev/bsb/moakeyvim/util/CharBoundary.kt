package dev.bsb.moakeyvim.util

import java.text.BreakIterator

/** [index] 바로 앞 글자의 시작 위치. 이모지처럼 여러 코드 단위로 된 글자도 한 글자로 센다. */
fun previousCharBoundary(text: String, index: Int): Int {
    if (index <= 0) return 0
    val iterator = BreakIterator.getCharacterInstance().apply { setText(text) }
    return iterator.preceding(minOf(index, text.length)).coerceAtLeast(0)
}

/** [index] 바로 뒤 글자의 끝 위치. */
fun nextCharBoundary(text: String, index: Int): Int {
    if (index >= text.length) return text.length
    val iterator = BreakIterator.getCharacterInstance().apply { setText(text) }
    return iterator.following(maxOf(index, 0)).let { if (it == BreakIterator.DONE) text.length else it }
}
