package dev.bsb.moakeyvim.settings

import android.os.Bundle
import android.util.TypedValue
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.color.MaterialColors
import dev.bsb.moakeyvim.R
import dev.bsb.moakeyvim.databinding.ActivityShortcutSettingsBinding
import dev.bsb.moakeyvim.quickphrase.JaumLongKey
import dev.bsb.moakeyvim.quickphrase.NumberLongKey
import dev.bsb.moakeyvim.quickphrase.PhraseKey
import dev.bsb.moakeyvim.quickphrase.QuickPhraseKey
import dev.bsb.moakeyvim.quickphrase.QwertyLongKey
import dev.bsb.moakeyvim.util.padContentForSystemBars

class ShortcutSettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShortcutSettingsBinding
    private val longKeyValueViews = mutableMapOf<PhraseKey, TextView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShortcutSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        padContentForSystemBars()
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        setupViews()
        refreshAllDisplays()
    }

    override fun onResume() {
        super.onResume()
        refreshAllDisplays()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun setupViews() {
        QuickPhraseKey.values().forEach { key ->
            quickPhraseItemView(key).setOnClickListener { showEditDialog(key) }
        }
        buildLongKeyItems(binding.jaumLongKeyContainer, JaumLongKey.values())
        buildLongKeyItems(binding.qwertyLongKeyContainer, QwertyLongKey.values())
        buildLongKeyItems(binding.numberLongKeyContainer, NumberLongKey.values())
    }

    private fun refreshAllDisplays() {
        QuickPhraseKey.values().forEach { key ->
            quickPhraseValueView(key).text = key.getPhrase(this)
        }
        longKeyValueViews.forEach { (key, view) -> view.text = key.getPhrase(this) }
    }

    private fun buildLongKeyItems(container: LinearLayout, keys: Array<out PhraseKey>) {
        val density = resources.displayMetrics.density
        val dp2 = (2 * density).toInt()
        val dp12 = (12 * density).toInt()
        val dp16 = (16 * density).toInt()
        val itemBackground = TypedValue().also {
            theme.resolveAttribute(android.R.attr.selectableItemBackground, it, true)
        }.resourceId
        val valueColor = MaterialColors.getColor(
            container, com.google.android.material.R.attr.colorOnSurfaceVariant
        )
        container.removeAllViews()
        keys.forEach { key ->
            val labelView = TextView(this).apply {
                text = getString(R.string.settings_long_key_label_format, key.displayName)
                textSize = 16f
            }
            val valueView = TextView(this).apply {
                textSize = 14f
                setTextColor(valueColor)
                setPadding(0, dp2, 0, 0)
            }
            longKeyValueViews[key] = valueView
            container.addView(LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp16, dp12, dp16, dp12)
                isClickable = true
                isFocusable = true
                setBackgroundResource(itemBackground)
                addView(labelView)
                addView(valueView)
                setOnClickListener { showEditDialog(key) }
            })
        }
    }

    private fun showEditDialog(key: PhraseKey) {
        val hintResId = R.string.settings_quick_phrase_edit_hint
        val dp16 = (16 * resources.displayMetrics.density).toInt()
        val editText = EditText(this).apply {
            setText(key.getPhrase(this@ShortcutSettingsActivity))
            hint = getString(hintResId)
            setSingleLine(true)
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp16, dp16, dp16, 0)
            addView(editText)
        }
        AlertDialog.Builder(this)
            .setTitle("${key.displayName} ${getString(hintResId)}")
            .setView(container)
            .setPositiveButton(R.string.settings_qwerty_long_key_save) { _, _ ->
                val input = editText.text.toString()
                key.setPhrase(this, input.ifEmpty { key.defaultPhrase })
                refreshAllDisplays()
            }
            .setNeutralButton(R.string.settings_qwerty_long_key_reset) { _, _ ->
                key.setPhrase(this, key.defaultPhrase)
                refreshAllDisplays()
            }
            .setNegativeButton(R.string.settings_qwerty_long_key_cancel, null)
            .show()
    }

    private fun quickPhraseItemView(key: QuickPhraseKey) = when (key) {
        QuickPhraseKey.KIEUK -> binding.quickPhraseKieukItem
        QuickPhraseKey.TIEUT -> binding.quickPhraseTieutItem
        QuickPhraseKey.CHIEUT -> binding.quickPhraseChieutItem
        QuickPhraseKey.PIEUP -> binding.quickPhrasePieupItem
        QuickPhraseKey.SSANGBIEUP -> binding.quickPhraseSsangbieupItem
        QuickPhraseKey.SSANGJIEUT -> binding.quickPhraseSsangjieutItem
        QuickPhraseKey.SSANGDIGEUT -> binding.quickPhraseSsangdigeutItem
        QuickPhraseKey.SSANGGIYEOK -> binding.quickPhraseSsanggiyeokItem
        QuickPhraseKey.SSANGSIOT -> binding.quickPhraseSsangsiotItem
    }

    private fun quickPhraseValueView(key: QuickPhraseKey) = when (key) {
        QuickPhraseKey.KIEUK -> binding.quickPhraseKieukValue
        QuickPhraseKey.TIEUT -> binding.quickPhraseTieutValue
        QuickPhraseKey.CHIEUT -> binding.quickPhraseChieutValue
        QuickPhraseKey.PIEUP -> binding.quickPhrasePieupValue
        QuickPhraseKey.SSANGBIEUP -> binding.quickPhraseSsangbieupValue
        QuickPhraseKey.SSANGJIEUT -> binding.quickPhraseSsangjieutValue
        QuickPhraseKey.SSANGDIGEUT -> binding.quickPhraseSsangdigeutValue
        QuickPhraseKey.SSANGGIYEOK -> binding.quickPhraseSsanggiyeokValue
        QuickPhraseKey.SSANGSIOT -> binding.quickPhraseSsangsiotValue
    }
}
