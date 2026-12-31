package dev.bsb.moakeyvim.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.bsb.moakeyvim.settings.SettingsPreferences

class MoeumHoldTimeTest {

    @Test
    fun `저장된 값이 없거나 알 수 없으면 기본값 0_3초`() {
        assertEquals(MoeumHoldTime.MS_300, MoeumHoldTime.DEFAULT)
        assertEquals(MoeumHoldTime.DEFAULT, MoeumHoldTime.fromString(null))
        assertEquals(MoeumHoldTime.DEFAULT, MoeumHoldTime.fromString("MS_9999"))
    }

    @Test
    fun `저장된 이름으로 되찾음`() {
        MoeumHoldTime.values().forEach {
            assertEquals(it, MoeumHoldTime.fromString(it.name))
        }
    }

    @Test
    fun `설정 내보내기와 가져오기 대상에 포함됨`() {
        assertTrue(SettingsPreferences.KEY_MOEUM_HOLD_TIME in SettingsPreferences.ALL_KEYS)
    }
}
