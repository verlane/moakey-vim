package dev.bsb.moakeyvim.config

import dev.bsb.moakeyvim.R

/** 자음 키를 민 채 이 시간만큼 멈추면 ㅏㅓㅗㅜㅐㅔ가 ㅑㅕㅛㅠㅒㅖ로, ㅡ가 ㅢ로 바뀐다. */
enum class MoeumHoldTime(val labelResId: Int, val millis: Long) {
    OFF(R.string.settings_moeum_hold_time_off, 0L),
    MS_200(R.string.settings_moeum_hold_time_200, 200L),
    MS_300(R.string.settings_moeum_hold_time_300, 300L),
    MS_400(R.string.settings_moeum_hold_time_400, 400L),
    MS_500(R.string.settings_moeum_hold_time_500, 500L),
    MS_700(R.string.settings_moeum_hold_time_700, 700L),
    MS_1000(R.string.settings_moeum_hold_time_1000, 1000L);

    companion object {
        val DEFAULT = MS_300

        fun fromString(value: String?): MoeumHoldTime =
            values().find { it.name == value } ?: DEFAULT
    }
}
