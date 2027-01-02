package dev.bsb.moakeyvim.settings

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SeekBar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import dev.bsb.moakeyvim.R
import dev.bsb.moakeyvim.config.GestureAnglePreset
import dev.bsb.moakeyvim.config.GestureAngles
import dev.bsb.moakeyvim.config.MoeumHoldTime
import dev.bsb.moakeyvim.databinding.ActivityGestureAngleBinding
import dev.bsb.moakeyvim.util.padContentForSystemBars

class GestureAngleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGestureAngleBinding
    private val currentAngles = IntArray(8)
    private var suppressSpinnerCallback = false
    private var currentThreshold = 50

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGestureAngleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        padContentForSystemBars()
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        SettingsPreferences.getGestureAngles(this).values.copyInto(currentAngles)
        currentThreshold = SettingsPreferences.getGestureThreshold(this)

        setupSpinner()
        setupSeekBar()
        setupHoldTimeSeekBar()

        binding.gestureAngleView.setAngles(currentAngles)
        binding.gestureAngleView.onAnglesChanged = { newAngles ->
            newAngles.copyInto(currentAngles)
            if (binding.presetSpinner.selectedItemPosition != GestureAnglePreset.CUSTOM.ordinal) {
                suppressSpinnerCallback = true
                binding.presetSpinner.setSelection(GestureAnglePreset.CUSTOM.ordinal)
                binding.presetSpinner.post { suppressSpinnerCallback = false }
            }
            saveSettings()
        }

        binding.resetButton.setOnClickListener { showResetConfirmDialog() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun showResetConfirmDialog() {
        AlertDialog.Builder(this)
            .setMessage(R.string.gesture_angle_reset_confirm)
            .setPositiveButton(R.string.dialog_confirm) { _, _ -> resetToDefault() }
            .setNegativeButton(R.string.gesture_angle_cancel, null)
            .show()
    }

    private fun resetToDefault() {
        currentThreshold = 30
        GestureAngles.RIGHT_HAND.copyInto(currentAngles)
        binding.gestureAngleView.setAngles(currentAngles)
        updateLengthLabel(currentThreshold)
        binding.gestureLengthSeekBar.progress = currentThreshold - 10
        showHoldTime(MoeumHoldTime.DEFAULT)
        SettingsPreferences.setMoeumHoldTime(this, MoeumHoldTime.DEFAULT)
        suppressSpinnerCallback = true
        binding.presetSpinner.setSelection(GestureAnglePreset.RIGHT_HAND.ordinal)
        binding.presetSpinner.post { suppressSpinnerCallback = false }
        saveSettings()
    }

    private fun setupSeekBar() {
        updateLengthLabel(currentThreshold)
        binding.gestureLengthSeekBar.progress = currentThreshold - 10
        binding.gestureLengthSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                currentThreshold = progress + 10
                updateLengthLabel(currentThreshold)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) { saveSettings() }
        })
    }

    private fun setupHoldTimeSeekBar() {
        val holdTimes = MoeumHoldTime.values()
        binding.moeumHoldTimeSeekBar.max = holdTimes.lastIndex
        showHoldTime(SettingsPreferences.getMoeumHoldTime(this))
        binding.moeumHoldTimeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                showHoldTime(holdTimes[progress])
                SettingsPreferences.setMoeumHoldTime(this@GestureAngleActivity, holdTimes[progress])
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun showHoldTime(value: MoeumHoldTime) {
        val label = getString(value.labelResId)
        binding.moeumHoldTimeLabel.text = label
        binding.moeumHoldTimeSeekBar.progress = value.ordinal
        binding.moeumHoldTimeSeekBar.stateDescription = label
    }

    private fun saveSettings() {
        val preset = GestureAnglePreset.values()[binding.presetSpinner.selectedItemPosition]
        SettingsPreferences.setGestureAngles(this, GestureAngles(currentAngles.copyOf()))
        SettingsPreferences.setGestureAnglePreset(this, preset)
        SettingsPreferences.setGestureThreshold(this, currentThreshold)
    }

    private fun updateLengthLabel(value: Int) {
        binding.gestureLengthLabel.text = getString(R.string.gesture_length_label, value)
    }

    private fun setupSpinner() {
        val presets = GestureAnglePreset.values()
        val labels = presets.map { getString(it.labelResId) }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        suppressSpinnerCallback = true
        binding.presetSpinner.adapter = adapter

        val savedPreset = SettingsPreferences.getGestureAnglePreset(this)
        binding.presetSpinner.setSelection(savedPreset.ordinal)

        binding.presetSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (suppressSpinnerCallback) return
                val presetAngles = presets[position].angles ?: return
                presetAngles.copyInto(currentAngles)
                binding.gestureAngleView.setAngles(currentAngles)
                saveSettings()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.presetSpinner.post { suppressSpinnerCallback = false }
    }
}
