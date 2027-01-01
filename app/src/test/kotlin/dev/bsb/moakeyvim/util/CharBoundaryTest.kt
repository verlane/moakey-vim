package dev.bsb.moakeyvim.util

import org.junit.Assert.assertEquals
import org.junit.Test

class CharBoundaryTest {

    private val text = "가\uD83D\uDE00나"

    @Test
    fun `이모지는 반으로 나누지 않고 한 글자로 센다`() {
        assertEquals(1, previousCharBoundary(text, 3))
        assertEquals(3, nextCharBoundary(text, 1))
    }

    @Test
    fun `일반 글자는 한 칸씩 움직인다`() {
        assertEquals(3, previousCharBoundary(text, 4))
        assertEquals(1, nextCharBoundary(text, 0))
    }

    @Test
    fun `양 끝을 넘지 않는다`() {
        assertEquals(0, previousCharBoundary(text, 0))
        assertEquals(4, nextCharBoundary(text, 4))
        assertEquals(0, previousCharBoundary("", 0))
        assertEquals(0, nextCharBoundary("", 0))
    }
}
