package dev.bsb.moakeyvim.view.keytouchlistener

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import dev.bsb.moakeyvim.config.SpaceLongPressAction
import dev.bsb.moakeyvim.settings.SettingsPreferences
import dev.bsb.moakeyvim.view.message.SpecialKey
import dev.bsb.moakeyvim.view.message.SpecialKeyMessage
import dev.bsb.moakeyvim.view.message.StringKeyMessage

class SpaceKeyTouchListener(private val context: Context) : BaseKeyTouchListener(context) {

    private var longPressTriggered = false
    private var swipeTriggered = false
    private var defaultBackground: Drawable? = null
    private var longPressRunnable: Runnable? = null
    private val handler = Handler(Looper.getMainLooper())
    private var swipeStartX = 0f
    private var swipeStartY = 0f
    private var cursorDrag: SpaceCursorDrag? = null
    private val density = context.resources.displayMetrics.density

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(view: View, motionEvent: MotionEvent): Boolean {
        when (motionEvent.action) {
            MotionEvent.ACTION_DOWN -> {
                longPressTriggered = false
                swipeTriggered = false
                cursorDrag = null
                swipeStartX = motionEvent.rawX
                swipeStartY = motionEvent.rawY
                defaultBackground = view.background
                val action = SettingsPreferences.getSpaceLongPressAction(context)
                val runnable = Runnable {
                    when (action) {
                        SpaceLongPressAction.IME_PICKER -> {
                            longPressTriggered = true
                            sendKeyMessage(SpecialKeyMessage(SpecialKey.SHOW_IME_PICKER))
                        }
                        SpaceLongPressAction.SWITCH_LANGUAGE -> {
                            longPressTriggered = true
                            sendKeyMessage(SpecialKeyMessage(SpecialKey.LANGUAGE))
                        }
                        SpaceLongPressAction.ARROW -> {
                            longPressTriggered = true
                            sendKeyMessage(SpecialKeyMessage(SpecialKey.ARROW))
                        }
                        SpaceLongPressAction.NONE -> Unit
                    }
                }
                longPressRunnable = runnable
                handler.postDelayed(runnable, config.longPressThresholdTime)
            }
            MotionEvent.ACTION_MOVE -> {
                if (!longPressTriggered && !swipeTriggered) {
                    val dy = swipeStartY - motionEvent.rawY
                    val dx = Math.abs(motionEvent.rawX - swipeStartX)
                    if (dy > config.gestureThreshold && dy > dx) {
                        swipeTriggered = true
                        longPressRunnable?.let { handler.removeCallbacks(it) }
                        sendKeyMessage(SpecialKeyMessage(SpecialKey.CLIPBOARD_OPEN))
                    } else if (dx > cursorDragThreshold() && dx > Math.abs(dy) &&
                        SettingsPreferences.getSpaceSwipeCursor(context)
                    ) {
                        swipeTriggered = true
                        longPressRunnable?.let { handler.removeCallbacks(it) }
                        cursorDrag = SpaceCursorDrag(motionEvent.rawX, CURSOR_STEP_DP * density)
                        sendCursorSteps(if (motionEvent.rawX > swipeStartX) 1 else -1)
                    }
                } else {
                    cursorDrag?.let { sendCursorSteps(it.consumeSteps(motionEvent.rawX)) }
                }
            }
            MotionEvent.ACTION_UP -> {
                longPressRunnable?.let { handler.removeCallbacks(it) }
                if (longPressTriggered || swipeTriggered) {
                    longPressTriggered = false
                    swipeTriggered = false
                    view.background = defaultBackground
                    return true
                }
                sendKeyMessage(StringKeyMessage(" "))
            }
            MotionEvent.ACTION_CANCEL -> {
                longPressRunnable?.let { handler.removeCallbacks(it) }
                longPressTriggered = false
                swipeTriggered = false
            }
        }
        return super.onTouch(view, motionEvent)
    }

    // 긋기 길이를 짧게 설정한 경우에도 빠르게 칠 때 스페이스가 커서 이동으로 새지 않도록 하한을 둠
    private fun cursorDragThreshold(): Float =
        maxOf(config.gestureThreshold, MIN_CURSOR_DRAG_DP * density)

    private fun sendCursorSteps(steps: Int) {
        val key = if (steps > 0) SpecialKey.CURSOR_RIGHT else SpecialKey.CURSOR_LEFT
        repeat(Math.abs(steps)) { sendKeyMessage(SpecialKeyMessage(key)) }
    }

    private companion object {
        const val MIN_CURSOR_DRAG_DP = 24f
        const val CURSOR_STEP_DP = 10f
    }
}
