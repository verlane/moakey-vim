package dev.bsb.moakeyvim.quickphrase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JaumLongKeyTest {

    private val context = FakeContext()

    @Test
    fun `설정한 적이 없으면 기존처럼 숫자가 나온다`() {
        assertEquals("ㅂㅈㄷㄱㅅㅁㄴㅇㄹㅎ", JaumLongKey.values().joinToString("") { it.jaum })
        assertEquals("1234567890", JaumLongKey.values().joinToString("") { it.getPhrase(context) })
    }

    @Test
    fun `바꾼 자음만 바뀌고 비우면 숫자로 돌아간다`() {
        JaumLongKey.MIEUM.setPhrase(context, "네, 알겠습니다")
        assertEquals("네, 알겠습니다", JaumLongKey.MIEUM.getPhrase(context))
        assertEquals("7", JaumLongKey.NIEUN.getPhrase(context))

        JaumLongKey.MIEUM.setPhrase(context, "")
        assertEquals("6", JaumLongKey.MIEUM.getPhrase(context))
    }

    @Test
    fun `모든 단축키의 저장 키가 서로 겹치지 않는다`() {
        val prefKeys = listOf<Array<out PhraseKey>>(
            JaumLongKey.values(), QuickPhraseKey.values(), QwertyLongKey.values(),
            NumberLongKey.values(), UserCharKey.values(),
        ).flatMap { keys -> keys.map { it.prefKey } }
        assertTrue(prefKeys.size == prefKeys.toSet().size)
    }
}
