package dev.bsb.moakeyvim.hotstring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test
import java.time.LocalDateTime

class HotstringExpanderTest {

    private val now = LocalDateTime.of(2026, 12, 30, 8, 5)

    private fun expand(template: String, clipboard: String? = "복사한 글") =
        HotstringExpander.expand(template, now) { clipboard }

    @Test
    fun `토큰이 없는 기존 치환은 그대로이고 클립보드를 읽지 않는다`() {
        val template = "안녕하세요 {date} {} {날자} $1 \\"
        val result = HotstringExpander.expand(template, now) {
            fail("클립보드를 읽으면 안 됨")
            null
        }
        assertEquals(template, result)
    }

    @Test
    fun `날짜를 기본 형식과 지정한 형식으로 바꾼다`() {
        assertEquals("2026-12-30 보고", expand("{날짜} 보고"))
        assertEquals("2026/12/30 08:05", expand("{날짜:yyyy/MM/dd HH:mm}"))
        assertEquals("12월 30일 수요일", expand("{날짜:M월 d일 EEEE}"))
    }

    @Test
    fun `잘못된 날짜 형식은 적힌 그대로 둔다`() {
        assertEquals("{날짜:bbb}", expand("{날짜:bbb}"))
        assertEquals("{날짜:VV}", expand("{날짜:VV}"))
    }

    @Test
    fun `클립보드 내용은 다시 해석하지 않고 넣는다`() {
        assertEquals("[{날짜} $1 \\]", expand("[{클립보드}]", clipboard = "{날짜} $1 \\"))
    }

    @Test
    fun `클립보드가 비어 있으면 치환하지 않는다`() {
        assertNull(expand("링크: {클립보드}", clipboard = null))
        assertEquals("2026-12-30", expand("{날짜}", clipboard = null))
    }
}
