package dev.bsb.moakeyvim.quickphrase

import android.content.ContextWrapper
import android.content.SharedPreferences

internal class FakeContext : ContextWrapper(null) {
    val prefs = FakePreferences()
    override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = prefs
}

internal class FakePreferences : SharedPreferences {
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
