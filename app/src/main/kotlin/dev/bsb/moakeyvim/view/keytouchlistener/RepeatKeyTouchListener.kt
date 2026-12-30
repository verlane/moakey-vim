package dev.bsb.moakeyvim.view.keytouchlistener

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import dev.bsb.moakeyvim.view.message.BaseKeyMessage

/**
 * 누르고 있으면 키를 반복 입력하는 리스너.
 * [accelerate]가 true면 오래 누를수록 반복 간격이 짧아진다 (백스페이스용).
 */
class RepeatKeyTouchListener(
    context: Context,
    private val accelerate: Boolean = false,
    private val keyProvider: () -> BaseKeyMessage?,
) : BaseKeyTouchListener(context) {

    constructor(context: Context, key: BaseKeyMessage, accelerate: Boolean = false) :
        this(context, accelerate, { key })

    private val handler = Handler(Looper.getMainLooper())
    private var elapsed = 0L
    private var repeatRunnable: Runnable? = null

    private fun startRepeat() {
        endRepeat()
        elapsed = 0L
        keyProvider()?.let { sendKeyMessage(it) }
        repeatRunnable = object : Runnable {
            private var delay = config.longPressRepeatTime

            override fun run() {
                elapsed += delay
                val repeatingFor = elapsed - config.longPressThresholdTime
                if (repeatingFor >= 0) {
                    keyProvider()?.let { sendKeyMessage(it) }
                    if (accelerate) {
                        delay = acceleratedRepeatDelay(config.longPressRepeatTime, repeatingFor)
                    }
                }
                handler.postDelayed(this, delay)
            }
        }.also { handler.postDelayed(it, config.longPressRepeatTime) }
    }

    fun endRepeat() {
        repeatRunnable?.let { handler.removeCallbacks(it) }
        repeatRunnable = null
        elapsed = 0L
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(view: View, motionEvent: MotionEvent): Boolean {
        when (motionEvent.action) {
            MotionEvent.ACTION_DOWN -> startRepeat()
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> endRepeat()
        }
        return super.onTouch(view, motionEvent)
    }

    companion object {
        /** 가속이 끝났을 때의 반복 간격. 더 짧으면 앱이 못 따라와 손을 뗀 뒤에도 지워질 수 있음 */
        internal const val MIN_REPEAT_DELAY_MS = 20L

        /** 반복이 시작된 뒤 최고 속도에 도달하기까지 걸리는 시간 */
        internal const val ACCELERATION_DURATION_MS = 2000L

        /** 반복이 시작된 뒤 [repeatingForMs]가 지났을 때의 다음 반복 간격. [baseDelayMs]에서 선형으로 줄어든다. */
        internal fun acceleratedRepeatDelay(baseDelayMs: Long, repeatingForMs: Long): Long {
            val progressMs = repeatingForMs.coerceIn(0L, ACCELERATION_DURATION_MS)
            val reducible = (baseDelayMs - MIN_REPEAT_DELAY_MS).coerceAtLeast(0L)
            return baseDelayMs - reducible * progressMs / ACCELERATION_DURATION_MS
        }
    }

}
