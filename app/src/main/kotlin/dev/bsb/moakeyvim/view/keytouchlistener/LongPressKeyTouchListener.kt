package dev.bsb.moakeyvim.view.keytouchlistener

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import dev.bsb.moakeyvim.view.message.BaseKeyMessage

/**
 * 짧게 누르면 [tapKey], 길게 누르면 [longPressKey]를 보내는 리스너.
 * 길게 누름이 발동되면 손을 뗄 때 [tapKey]는 보내지 않는다.
 */
class LongPressKeyTouchListener(
    context: Context,
    private val tapKey: BaseKeyMessage,
    private val longPressKey: BaseKeyMessage,
) : BaseKeyTouchListener(context) {

    private var longPressTriggered = false
    private val handler = Handler(Looper.getMainLooper())
    private var longPressRunnable: Runnable? = null

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(view: View, motionEvent: MotionEvent): Boolean {
        when (motionEvent.action) {
            MotionEvent.ACTION_DOWN -> {
                longPressTriggered = false
                longPressRunnable = Runnable {
                    longPressTriggered = true
                    longPressRunnable = null
                    sendKeyMessage(longPressKey)
                }.also { handler.postDelayed(it, config.longPressThresholdTime) }
            }
            MotionEvent.ACTION_UP -> {
                cancelLongPress()
                if (!longPressTriggered) sendKeyMessage(tapKey)
                longPressTriggered = false
            }
            MotionEvent.ACTION_CANCEL -> {
                cancelLongPress()
                longPressTriggered = false
            }
        }
        return super.onTouch(view, motionEvent)
    }

    fun cancel() {
        cancelLongPress()
        longPressTriggered = false
    }

    private fun cancelLongPress() {
        longPressRunnable?.let { handler.removeCallbacks(it) }
        longPressRunnable = null
    }
}
