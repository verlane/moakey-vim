package dev.bsb.moakeyvim.quickphrase

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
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

    private class FakeContext : ContextWrapper(null) {
        val prefs = FakePreferences()
        override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = prefs
    }

    private class FakePreferences : SharedPreferences {
        val values = mutableMapOf<String, String?>()

        override fun getString(key: String, defValue: String?): String? = values[key] ?: defValue
        override fun edit(): SharedPreferences.Editor = FakeEditor()
        override fun getAll(): MutableMap<String, *> = values
        override fun contains(key: String): Boolean = key in values
        override fun getStringSet(key: String, defValues: MutableSet<String>?) = defValues
        override fun getInt(key: String, defValue: Int) = defValue
        override fun getLong(key: String, defValue: Long) = defValue
        override fun getFloat(key: String, defValue: Float) = defValue
        override fun getBoolean(key: String, defValue: Boolean) = defValue
        override fun registerOnSharedPreferenceChangeListener(
            listener: SharedPreferences.OnSharedPreferenceChangeListener?
        ) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(
            listener: SharedPreferences.OnSharedPreferenceChangeListener?
        ) = Unit

        private inner class FakeEditor : SharedPreferences.Editor {
            private val pending = mutableMapOf<String, String?>()

            override fun putString(key: String, value: String?) = apply { pending[key] = value }
            override fun apply() { values.putAll(pending) }
            override fun commit(): Boolean { apply(); return true }
            override fun remove(key: String) = this
            override fun clear() = this
            override fun putStringSet(key: String, values: MutableSet<String>?) = this
            override fun putInt(key: String, value: Int) = this
            override fun putLong(key: String, value: Long) = this
            override fun putFloat(key: String, value: Float) = this
            override fun putBoolean(key: String, value: Boolean) = this
        }
    }
}
