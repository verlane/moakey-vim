package dev.bsb.moakeyvim.view.keytouchlistener

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import dev.bsb.moakeyvim.hangul.HangulPreviewComposer
import dev.bsb.moakeyvim.hangul.MoeumGestureProcessor
import dev.bsb.moakeyvim.quickphrase.PhraseKey
import dev.bsb.moakeyvim.view.message.StringKeyMessage
import dev.bsb.moakeyvim.view.preview.KeyPreviewController
import dev.bsb.moakeyvim.view.preview.QuickPhraseMenuPopup
import kotlin.math.*

class JaumKeyTouchListener(
    private val context: Context,
    private val key: String,
    private val previewController: KeyPreviewController? = null,
    private val longKey: PhraseKey,
    private val quickPhraseMenuPopup: QuickPhraseMenuPopup? = null,
    private val jaumPreviewResolver: ((String) -> String)? = null,
) : BaseKeyTouchListener(context) {

    var onEditPhraseRequest: ((PhraseKey) -> Unit)? = null

    private var startX = 0f
    private var startY = 0f
    private var longPressStartX = 0f
    private var hasMoved = false
    private var isLongPressed = false
    private var cachedGestureThreshold = 0f
    private val moeumGestureProcessor = MoeumGestureProcessor()
    private val handler = Handler(Looper.getMainLooper())
    private var anchorView: View? = null

    private val longPressRunnable = Runnable {
        val view = anchorView ?: return@Runnable
        isLongPressed = true
        previewController?.hide()
        quickPhraseMenuPopup?.show(view, longKey.getPhrase(context))
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(view: View, motionEvent: MotionEvent): Boolean {
        when (motionEvent.action) {
            MotionEvent.ACTION_DOWN -> {
                anchorView = view
                startX = motionEvent.x
                startY = motionEvent.y
                longPressStartX = motionEvent.x
                hasMoved = false
                isLongPressed = false
                cachedGestureThreshold = config.gestureThreshold
                moeumGestureProcessor.clear()
                handler.postDelayed(longPressRunnable, config.longPressThresholdTime)
                previewController?.show(view, jaumPreviewResolver?.invoke(key) ?: key)
            }
            MotionEvent.ACTION_MOVE -> {
                if (isLongPressed) {
                    quickPhraseMenuPopup?.updateSelectionByDelta(motionEvent.x - longPressStartX, view.width)
                    return true
                }
                val currentX = motionEvent.x
                val currentY = motionEvent.y
                val distance = sqrt((currentX - startX).pow(2) + (currentY - startY).pow(2))
                if (distance > cachedGestureThreshold) {
                    if (!hasMoved) {
                        hasMoved = true
                        handler.removeCallbacks(longPressRunnable)
                    }
                    val atan2Deg = (atan2(currentY - startY, currentX - startX) * 180.0 / PI).toFloat()
                    startX = currentX
                    startY = currentY
                    // 좌표계: 0°=왼쪽(ㅓ), 90°=위(ㅗ), 180°=오른쪽(ㅏ), 270°=아래(ㅜ)
                    // atan2Deg(Android): 오른쪽=0°, 아래=90° → +180+360 보정으로 일치
                    val uiAngle = ((atan2Deg + 540f) % 360f)
                    val a = config.gestureAngles.values
                    val moeum = when {
                        uiAngle >= a[7] || uiAngle < a[0] -> "ㅓ"
                        uiAngle < a[1] -> "ㅣL"
                        uiAngle < a[2] -> "ㅗ"
                        uiAngle < a[3] -> "ㅣR"
                        uiAngle < a[4] -> "ㅏ"
                        uiAngle < a[5] -> "ㅡR"
                        uiAngle < a[6] -> "ㅜ"
                        else -> "ㅡL"
                    }
                    moeumGestureProcessor.appendMoeum(moeum)
                    val resolved = moeumGestureProcessor.resolveMoeumList()
                    previewController?.update(view, HangulPreviewComposer.compose(key, resolved))
                }
            }
            MotionEvent.ACTION_UP -> {
                handler.removeCallbacks(longPressRunnable)
                previewController?.hide()
                if (isLongPressed) {
                    isLongPressed = false
                    when (quickPhraseMenuPopup?.confirmAndDismiss()) {
                        QuickPhraseMenuPopup.MenuItem.PHRASE_PREVIEW ->
                            sendKeyMessage(StringKeyMessage(longKey.getPhrase(context)))
                        QuickPhraseMenuPopup.MenuItem.EDIT -> onEditPhraseRequest?.invoke(longKey)
                        else -> Unit
                    }
                } else {
                    // 탭 또는 제스처 종료: 자음 + 합성 모음 전송 (모든 자음 키 공통)
                    sendKeyMessage(StringKeyMessage(key))
                    moeumGestureProcessor.resolveMoeumList()?.let {
                        sendKeyMessage(StringKeyMessage(it))
                    }
                }
            }
            MotionEvent.ACTION_CANCEL -> {
                handler.removeCallbacks(longPressRunnable)
                previewController?.hide()
                quickPhraseMenuPopup?.dismiss()
                isLongPressed = false
            }
        }
        return super.onTouch(view, motionEvent)
    }
}
