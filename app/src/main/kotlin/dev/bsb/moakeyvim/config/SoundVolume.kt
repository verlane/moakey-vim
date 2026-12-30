package dev.bsb.moakeyvim.config

import dev.bsb.moakeyvim.R

/** [volume]은 진폭 배율이라 절반으로 줄여도 약 6dB만 작아진다. 작은 단계일수록 간격을 크게 둔다. */
enum class SoundVolume(val labelResId: Int, val volume: Float) {
    OFF(R.string.settings_sound_volume_off, 0f),
    VERY_LOW(R.string.settings_sound_volume_very_low, 0.05f),
    LOW(R.string.settings_sound_volume_low, 0.15f),
    MEDIUM(R.string.settings_sound_volume_medium, 0.6f),
    HIGH(R.string.settings_sound_volume_high, 1.0f);

    companion object {
        fun fromString(value: String?): SoundVolume =
            values().find { it.name == value } ?: OFF
    }
}
