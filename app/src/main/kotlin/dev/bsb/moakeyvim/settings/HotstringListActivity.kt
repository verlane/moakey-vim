package dev.bsb.moakeyvim.settings

import android.os.Bundle
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import dev.bsb.moakeyvim.R
import dev.bsb.moakeyvim.databinding.ActivityHotstringListBinding
import dev.bsb.moakeyvim.hotstring.HotstringExpander
import dev.bsb.moakeyvim.hotstring.HotstringRepository
import dev.bsb.moakeyvim.hotstring.HotstringRule
import dev.bsb.moakeyvim.hotstring.HotstringSortOrder
import dev.bsb.moakeyvim.hotstring.sortedByOrder
import dev.bsb.moakeyvim.util.padContentForSystemBars

class HotstringListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHotstringListBinding
    private var currentSort: HotstringSortOrder = HotstringSortOrder.DEFAULT
    private var optionsMenu: Menu? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHotstringListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        padContentForSystemBars()
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        currentSort = SettingsPreferences.getHotstringSortOrder(this)
        HotstringRepository.ensureDefaults(this)
        binding.enabledSwitch.isChecked = SettingsPreferences.getHotstringEnabled(this)
        binding.enabledItem.setOnClickListener {
            val newValue = !SettingsPreferences.getHotstringEnabled(this)
            SettingsPreferences.setHotstringEnabled(this, newValue)
            binding.enabledSwitch.isChecked = newValue
        }
        binding.addButton.setOnClickListener { showEditDialog(null) }
        refreshList()
        intent.getStringExtra(EXTRA_EXPANSION)?.let { expansion ->
            showEditDialog(null, prefillExpansion = expansion)
        }
    }

    companion object {
        const val EXTRA_EXPANSION = "extra_expansion"
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_hotstring_list, menu)
        optionsMenu = menu
        applySortCheck(menu, currentSort)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val order = when (item.itemId) {
            R.id.menu_sort_insertion -> HotstringSortOrder.INSERTION_ORDER
            R.id.menu_sort_insertion_desc -> HotstringSortOrder.INSERTION_DESC
            R.id.menu_sort_trigger_asc -> HotstringSortOrder.TRIGGER_ASC
            R.id.menu_sort_trigger_desc -> HotstringSortOrder.TRIGGER_DESC
            R.id.menu_sort_expansion_asc -> HotstringSortOrder.EXPANSION_ASC
            R.id.menu_sort_expansion_desc -> HotstringSortOrder.EXPANSION_DESC
            else -> return super.onOptionsItemSelected(item)
        }
        currentSort = order
        SettingsPreferences.setHotstringSortOrder(this, order)
        optionsMenu?.let { applySortCheck(it, order) }
        refreshList()
        return true
    }

    private fun applySortCheck(menu: Menu, order: HotstringSortOrder) {
        val itemId = when (order) {
            HotstringSortOrder.INSERTION_ORDER -> R.id.menu_sort_insertion
            HotstringSortOrder.INSERTION_DESC -> R.id.menu_sort_insertion_desc
            HotstringSortOrder.TRIGGER_ASC -> R.id.menu_sort_trigger_asc
            HotstringSortOrder.TRIGGER_DESC -> R.id.menu_sort_trigger_desc
            HotstringSortOrder.EXPANSION_ASC -> R.id.menu_sort_expansion_asc
            HotstringSortOrder.EXPANSION_DESC -> R.id.menu_sort_expansion_desc
        }
        menu.findItem(itemId)?.isChecked = true
    }

    private fun refreshList() {
        val container = binding.ruleListContainer
        val rules = HotstringRepository.getAll(this).sortedByOrder(currentSort)

        // emptyText를 제외한 rule view 제거
        val viewsToRemove = mutableListOf<View>()
        for (i in 0 until container.childCount) {
            val child = container.getChildAt(i)
            if (child.id != R.id.emptyText) viewsToRemove.add(child)
        }
        viewsToRemove.forEach { container.removeView(it) }

        binding.emptyText.visibility = if (rules.isEmpty()) View.VISIBLE else View.GONE

        rules.forEach { rule ->
            container.addView(createRuleView(rule))
        }
    }

    private fun createRuleView(rule: HotstringRule): View {
        val dp12 = (12 * resources.displayMetrics.density).toInt()
        val dp8 = (8 * resources.displayMetrics.density).toInt()

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp12, 0, dp12)
            background = obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackground))
                .let { it.getDrawable(0).also { _ -> it.recycle() } }
            isClickable = true
            isFocusable = true
            setOnClickListener { showEditDialog(rule) }
        }

        val textLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val mainText = TextView(this).apply {
            text = "${rule.trigger}  →  ${rule.expansion}"
            textSize = 15f
        }
        textLayout.addView(mainText)
        row.addView(textLayout)

        val switch = SwitchCompat(this).apply {
            isChecked = rule.enabled
            setPadding(dp8, 0, dp8, 0)
            setOnCheckedChangeListener { _, checked ->
                HotstringRepository.upsert(this@HotstringListActivity, rule.copy(enabled = checked))
            }
        }
        row.addView(switch)

        val deleteBtn = TextView(this).apply {
            text = getString(R.string.settings_hotstring_delete)
            textSize = 14f
            setPadding(dp8, 0, 0, 0)
            setOnClickListener { showDeleteConfirm(rule) }
        }
        row.addView(deleteBtn)

        return row
    }

    private fun showEditDialog(existing: HotstringRule?, prefillExpansion: String? = null) {
        val dp16 = (16 * resources.displayMetrics.density).toInt()

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp16, dp16, dp16, 0)
        }

        val triggerEdit = EditText(this).apply {
            hint = getString(R.string.settings_hotstring_trigger_hint)
            setText(existing?.trigger ?: "")
            setSingleLine(true)
        }
        val expansionEdit = EditText(this).apply {
            hint = getString(R.string.settings_hotstring_expansion_hint)
            setText(prefillExpansion ?: existing?.expansion ?: "")
            setSingleLine(true)
        }

        val dp8 = dp16 / 2
        val tokenRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            listOf(
                R.string.settings_hotstring_insert_date to HotstringExpander.DATE_TOKEN,
                R.string.settings_hotstring_insert_clipboard to HotstringExpander.CLIPBOARD_TOKEN,
            ).forEach { (labelResId, token) ->
                addView(TextView(this@HotstringListActivity).apply {
                    text = getString(labelResId)
                    textSize = 14f
                    setPadding(dp8, dp8, dp8, dp8)
                    setOnClickListener {
                        val start = expansionEdit.selectionStart.coerceAtLeast(0)
                        val end = expansionEdit.selectionEnd.coerceAtLeast(start)
                        expansionEdit.text.replace(start, end, token)
                    }
                })
            }
        }
        val tokenHelp = TextView(this).apply {
            text = getString(R.string.settings_hotstring_token_help)
            textSize = 12f
            setPadding(dp8, 0, dp8, 0)
        }

        container.addView(triggerEdit)
        container.addView(expansionEdit)
        container.addView(tokenRow)
        container.addView(tokenHelp)

        AlertDialog.Builder(this)
            .setTitle(existing?.trigger ?: getString(R.string.settings_hotstring_add))
            .setView(container)
            .setPositiveButton(R.string.settings_qwerty_long_key_save) { _, _ ->
                val trigger = triggerEdit.text.toString().trim()
                val expansion = expansionEdit.text.toString()
                when {
                    trigger.isEmpty() -> showToast(R.string.settings_hotstring_trigger_empty)
                    expansion.isEmpty() -> showToast(R.string.settings_hotstring_expansion_empty)
                    HotstringRepository.hasTrigger(this, trigger, existing?.id) ->
                        showDuplicateConfirm(trigger, expansion, existing?.id)
                    else -> saveRule(trigger, expansion, existing?.id)
                }
            }
            .setNegativeButton(R.string.settings_qwerty_long_key_cancel, null)
            .show()
    }

    private fun showDuplicateConfirm(trigger: String, expansion: String, existingId: String?) {
        AlertDialog.Builder(this)
            .setMessage(R.string.settings_hotstring_duplicate_confirm)
            .setPositiveButton(R.string.dialog_confirm) { _, _ ->
                val duplicateId = HotstringRepository.getAll(this)
                    .firstOrNull { it.trigger == trigger && it.id != existingId }?.id
                if (duplicateId != null) HotstringRepository.delete(this, duplicateId)
                saveRule(trigger, expansion, existingId)
            }
            .setNegativeButton(R.string.settings_qwerty_long_key_cancel, null)
            .show()
    }

    private fun showDeleteConfirm(rule: HotstringRule) {
        AlertDialog.Builder(this)
            .setMessage(R.string.settings_hotstring_delete_confirm)
            .setPositiveButton(R.string.dialog_confirm) { _, _ ->
                HotstringRepository.delete(this, rule.id)
                refreshList()
            }
            .setNegativeButton(R.string.settings_qwerty_long_key_cancel, null)
            .show()
    }

    private fun saveRule(trigger: String, expansion: String, existingId: String?) {
        val rule = HotstringRule(
            id = existingId ?: HotstringRepository.newId(),
            trigger = trigger,
            expansion = expansion
        )
        HotstringRepository.upsert(this, rule)
        refreshList()
    }

    private fun showToast(messageResId: Int) {
        android.widget.Toast.makeText(this, messageResId, android.widget.Toast.LENGTH_SHORT).show()
    }
}
