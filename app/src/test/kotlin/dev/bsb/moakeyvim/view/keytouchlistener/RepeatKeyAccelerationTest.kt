package dev.bsb.moakeyvim.view.keytouchlistener

import dev.bsb.moakeyvim.view.keytouchlistener.RepeatKeyTouchListener.Companion.ACCELERATION_DURATION_MS
import dev.bsb.moakeyvim.view.keytouchlistener.RepeatKeyTouchListener.Companion.MIN_REPEAT_DELAY_MS
import dev.bsb.moakeyvim.view.keytouchlistener.RepeatKeyTouchListener.Companion.acceleratedRepeatDelay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RepeatKeyAccelerationTest {

    @Test
    fun `starts at base delay`() {
        assertEquals(50L, acceleratedRepeatDelay(50L, 0L))
    }

    @Test
    fun `delay never increases while held`() {
        val delays = (0L..ACCELERATION_DURATION_MS step 50L).map { acceleratedRepeatDelay(50L, it) }
        assertTrue(delays.zipWithNext().all { (a, b) -> b <= a })
        assertEquals(35L, acceleratedRepeatDelay(50L, ACCELERATION_DURATION_MS / 2))
    }

    @Test
    fun `stays at minimum delay after acceleration ends`() {
        assertEquals(MIN_REPEAT_DELAY_MS, acceleratedRepeatDelay(50L, ACCELERATION_DURATION_MS))
        assertEquals(MIN_REPEAT_DELAY_MS, acceleratedRepeatDelay(50L, 60_000L))
    }

    @Test
    fun `base delay shorter than minimum is kept`() {
        assertEquals(10L, acceleratedRepeatDelay(10L, 60_000L))
    }
}
