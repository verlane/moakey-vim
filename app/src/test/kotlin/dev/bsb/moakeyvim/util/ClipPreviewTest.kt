package dev.bsb.moakeyvim.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ClipPreviewTest {

    @Test
    fun `앞쪽 공백과 빈 줄은 건너뛴다`() {
        assertEquals("안녕", clipPreviewText("\n\r\n  \t\u00A0\u3000안녕"))
        assertEquals("안녕", clipPreviewText("\uFEFF\u200B\n안녕"))
    }

    @Test
    fun `중간 줄바꿈과 연속 공백은 한 칸으로 합친다`() {
        assertEquals("첫 줄 둘째 줄", clipPreviewText("첫 줄 \n\n  둘째 줄\n"))
    }

    @Test
    fun `앞쪽 공백이 아주 길어도 실제 글자를 찾는다`() {
        assertEquals("끝", clipPreviewText(" \n".repeat(1000) + "끝"))
    }

    @Test
    fun `공백 뒤의 URL도 프리픽스를 제거한다`() {
        assertEquals("example.com/a", clipPreviewText("\n https://www.example.com/a"))
    }

    @Test
    fun `이모지를 잇는 문자는 유지한다`() {
        val family = "\uD83D\uDC68\u200D\uD83D\uDC69"
        assertEquals(family, clipPreviewText(family))
    }

    @Test
    fun `보이는 글자가 없으면 빈 문자열`() {
        assertEquals("", clipPreviewText(" \n\u200B"))
    }

    @Test
    fun `길면 말줄임표를 붙이고 이모지를 반으로 자르지 않는다`() {
        assertEquals("abc", ellipsize("abc", 3))
        assertEquals("abc…", ellipsize("abcd", 3))
        assertEquals("ab…", ellipsize("ab\uD83C\uDF89c", 3))
    }
}
