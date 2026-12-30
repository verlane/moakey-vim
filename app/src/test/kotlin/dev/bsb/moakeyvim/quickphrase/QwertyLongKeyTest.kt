package dev.bsb.moakeyvim.quickphrase

import org.junit.Assert.assertEquals
import org.junit.Test

class QwertyLongKeyTest {

    private val context = FakeContext()

    @Test
    fun `영문 자판의 모든 글자를 자판 순서대로 바꿀 수 있다`() {
        assertEquals(
            "qwertyuiopasdfghjklzxcvbnm",
            QwertyLongKey.values().joinToString("") { it.letter }
        )
    }

    @Test
    fun `설정한 적이 없으면 기존 롱키가 그대로 나온다`() {
        val phrases = QwertyLongKey.values().joinToString("") {
            QwertyLongKeyRepository.getPhrase(context, it)
        }
        assertEquals("#&%+=_\\|<>" + "-@*^:;()~" + "/'\".,?!", phrases)
    }

    @Test
    fun `이전 버전에서 저장한 z행 설정을 그대로 읽는다`() {
        val saved = "zxcvbnm".associate { "qwerty_long_key_$it" to "저장$it" }
        context.prefs.values.putAll(saved)

        "zxcvbnm".forEach { letter ->
            val key = QwertyLongKey.values().single { it.letter == letter.toString() }
            assertEquals("저장$letter", QwertyLongKeyRepository.getPhrase(context, key))
        }
        assertEquals("#", QwertyLongKeyRepository.getPhrase(context, QwertyLongKey.Q))
    }

    @Test
    fun `글자마다 따로 저장된다`() {
        QwertyLongKey.values().forEach { it.setPhrase(context, "${it.letter} 문구") }

        QwertyLongKey.values().forEach {
            assertEquals("${it.letter} 문구", QwertyLongKeyRepository.getPhrase(context, it))
        }
    }

    @Test
    fun `빈 값은 기본 롱키로 돌아간다`() {
        QwertyLongKey.A.setPhrase(context, "=>")
        assertEquals("=>", QwertyLongKeyRepository.getPhrase(context, QwertyLongKey.A))

        QwertyLongKey.A.setPhrase(context, "")
        assertEquals("-", QwertyLongKeyRepository.getPhrase(context, QwertyLongKey.A))
    }
}
