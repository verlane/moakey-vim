package dev.bsb.moakeyvim.view.suggestion

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import dev.bsb.moakeyvim.R
import dev.bsb.moakeyvim.config.HangulInputMode
import dev.bsb.moakeyvim.config.KeyboardSkin
import dev.bsb.moakeyvim.settings.SettingsPreferences
import dev.bsb.moakeyvim.util.TextWidthClassifier
import dev.bsb.moakeyvim.util.clipPreviewText
import dev.bsb.moakeyvim.util.ellipsize
import dev.bsb.moakeyvim.view.skin.SkinApplier

class SuggestionBarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {

    /** 추천 바에 표시할 복사 항목. [isSensitive]면 내용을 가린다. */
    data class Clip(val text: String, val isSensitive: Boolean)

    private data class ShownClips(val clips: List<Clip>, val labels: List<String>, val showClipboardIcon: Boolean)

    var onPick: ((String, Boolean) -> Unit)? = null
    var onWordLongClick: ((String) -> Unit)? = null
    var onUndoRedo: ((isUndo: Boolean) -> Unit)? = null
    var onSettings: (() -> Unit)? = null
    var onOpenClipboardPanel: (() -> Unit)? = null
    var onEmoji: (() -> Unit)? = null
    var onOpenPhrasePanel: (() -> Unit)? = null

    private val density = context.resources.displayMetrics.density
    private var currentTextColor: Int
    private var currentBgColor: Int
    private var currentKeyBgColor: Int
    private var currentAccentColor: Int
    private var accentCacheSkin: KeyboardSkin? = null
    private var accentCacheBg: Int = 0

    init {
        val skin = SettingsPreferences.getKeyboardSkin(context)
        currentTextColor = SkinApplier.fgColor(context, skin)
        currentBgColor = SkinApplier.keyboardBgColor(context, skin)
        currentKeyBgColor = SkinApplier.keyBgColor(context, skin)
        currentAccentColor = resolveAccentColor(skin, currentBgColor)
        setBackgroundColor(currentBgColor)
    }
    private var isUndoMode = true

    private var shownClips: ShownClips? = null

    // 반드시 init 블록보다 앞에 선언해야 buildIconButton 호출 시 올바른 값이 사용됨
    private val hPad = (PADDING_H_DP * density).toInt()
    private val vPad = (PADDING_V_DP * density).toInt()
    private val iconPadH = (ICON_PADDING_H_DP * density).toInt()
    private val iconPadV = (ICON_PADDING_V_DP * density).toInt()
    private val iconBtnW = (ICON_SIZE_DP * density).toInt() + 2 * iconPadH

    private val container = LinearLayout(context).apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
    }
    private val scrollView = HorizontalScrollView(context).apply {
        isHorizontalScrollBarEnabled = false
        isFillViewport = true
    }
    private val btnEmoji: ImageButton
    private val btnClipboard: ImageButton
    private val btnPhrases: ImageButton
    private val btnUndoRedo: ImageButton
    private val btnSettings: ImageButton
    private val rightActions: LinearLayout

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL

        btnEmoji = buildIconButton(R.drawable.ic_emoji) { onEmoji?.invoke() }
        btnPhrases = buildIconButton(R.drawable.ic_phrase) { onOpenPhrasePanel?.invoke() }
        btnClipboard = buildIconButton(R.drawable.ic_content_paste) { onOpenClipboardPanel?.invoke() }
        btnUndoRedo = buildIconButton(R.drawable.ic_undo) {
            onUndoRedo?.invoke(isUndoMode)
            isUndoMode = !isUndoMode
            btnUndoRedo.setImageResource(if (isUndoMode) R.drawable.ic_undo else R.drawable.ic_redo)
        }
        btnSettings = buildIconButton(R.drawable.ic_settings) { onSettings?.invoke() }

        rightActions = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(btnUndoRedo, LinearLayout.LayoutParams(iconBtnW, LinearLayout.LayoutParams.MATCH_PARENT))
            addView(btnSettings, LinearLayout.LayoutParams(iconBtnW, LinearLayout.LayoutParams.MATCH_PARENT))
        }

        scrollView.addView(container, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT))
        listOf(btnEmoji, btnPhrases, btnClipboard).forEach {
            addView(it, LayoutParams(iconBtnW, LayoutParams.MATCH_PARENT))
        }
        addView(scrollView, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f))
        addView(rightActions, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT))
    }

    fun resetUndoRedo() {
        if (!isUndoMode) {
            isUndoMode = true
            btnUndoRedo.setImageResource(R.drawable.ic_undo)
        }
    }

    fun setSuggestions(words: List<String>, hotstringExpansions: Set<String> = emptySet()) {
        resetContent(Gravity.CENTER_VERTICAL or Gravity.START)
        val showFunctionKeys = words.isEmpty()
        // 이모지 키가 없는 모아키+에서는 단어 추천 중에도 이모지를 열 수 있어야 한다
        val keepEmoji = showFunctionKeys ||
            SettingsPreferences.getHangulInputMode(context) == HangulInputMode.MOAKEY_PLUS
        btnEmoji.visibility = if (keepEmoji) VISIBLE else GONE
        btnPhrases.visibility = if (showFunctionKeys) VISIBLE else GONE
        btnClipboard.visibility = if (showFunctionKeys) VISIBLE else GONE
        rightActions.visibility = if (showFunctionKeys) VISIBLE else GONE
        if (words.isNotEmpty()) {
            val skin = SettingsPreferences.getKeyboardSkin(context)
            val wordColor = dimTextColor(SkinApplier.fgColor(context, skin))
            val accentColor = resolveAccentColor(skin, SkinApplier.keyboardBgColor(context, skin))
            words.forEach { word ->
                container.addView(
                    buildWordView(word, word in hotstringExpansions, wordColor, accentColor)
                )
            }
        }
    }

    /** 복사 항목을 가로로 스크롤되는 칩으로 표시한다. 같은 목록이면 스크롤 위치를 유지한다. */
    fun showClips(clips: List<Clip>, showClipboardIcon: Boolean, onPaste: (String) -> Unit) {
        val isOneHand = SettingsPreferences.getOneHandMode(context).isReduced
        val labels = clips.map { clipLabel(it, isOneHand) }
        val content = ShownClips(clips, labels, showClipboardIcon)
        if (content == shownClips) return
        resetContent(Gravity.CENTER_VERTICAL or Gravity.START)
        showActions(showClipboardIcon)
        clips.forEachIndexed { i, clip -> container.addView(buildClipboardChip(labels[i], clip.text, onPaste)) }
        shownClips = content
    }

    private fun clipLabel(clip: Clip, isOneHand: Boolean): String {
        val displayText = if (clip.isSensitive) SENSITIVE_MASK else clipPreviewText(clip.text)
        // displayText 기준으로 판정 — 표시 길이는 URL 프리픽스 제거 후 텍스트 기준이어야 함
        val isWide = TextWidthClassifier.isWideGlyphText(displayText)
        val maxLen = when {
            isWide && isOneHand -> MAX_CLIPBOARD_LEN_WIDE_ONE_HAND
            isWide -> MAX_CLIPBOARD_LEN_WIDE
            isOneHand -> MAX_CLIPBOARD_LEN_NARROW_ONE_HAND
            else -> MAX_CLIPBOARD_LEN_NARROW
        }
        return ellipsize(displayText, maxLen)
    }

    fun showEmpty(showClipboardIcon: Boolean = true) {
        resetContent(Gravity.CENTER)
        showActions(showClipboardIcon)
    }

    private fun resetContent(gravity: Int) {
        shownClips = null
        container.removeAllViews()
        container.gravity = gravity
        scrollView.scrollTo(0, 0)
    }

    private fun showActions(showClipboardIcon: Boolean) {
        btnEmoji.visibility = VISIBLE
        btnPhrases.visibility = VISIBLE
        btnClipboard.visibility = if (showClipboardIcon) VISIBLE else GONE
        rightActions.visibility = VISIBLE
    }

    fun showSelectionActions(showClipboardIcon: Boolean, onCut: () -> Unit, onCopy: () -> Unit) {
        resetContent(Gravity.CENTER)
        showActions(showClipboardIcon)
        val skin = SettingsPreferences.getKeyboardSkin(context)
        val actionColor = dimTextColor(SkinApplier.fgColor(context, skin))
        container.addView(buildActionView(context.getString(R.string.key_cut), onCut, actionColor))
        container.addView(buildActionView(context.getString(R.string.key_copy), onCopy, actionColor))
    }

    fun applyColors(textColor: Int, bgColor: Int, keyBgColor: Int = Color.WHITE) {
        currentTextColor = dimTextColor(textColor)
        currentBgColor = bgColor
        currentKeyBgColor = keyBgColor
        resolveAccentColor(SettingsPreferences.getKeyboardSkin(context), bgColor)
        setBackgroundColor(bgColor)
        val tintList = ColorStateList.valueOf(textColor)
        listOf(btnEmoji, btnPhrases, btnClipboard).forEach { it.imageTintList = tintList }
        btnUndoRedo.imageTintList = tintList
        btnSettings.imageTintList = tintList
        for (i in 0 until container.childCount) {
            val child = container.getChildAt(i)
            when {
                child is LinearLayout && child.tag == TAG_CLIPBOARD_CHIP -> {
                    (child.getChildAt(0) as? ImageView)?.imageTintList = tintList
                    (child.getChildAt(1) as? TextView)?.setTextColor(textColor)
                    child.background = buildChipBackground()
                }
                child is TextView && child.tag == TAG_HOTSTRING_WORD ->
                    child.setTextColor(currentAccentColor)
                child is TextView -> child.setTextColor(currentTextColor)
            }
        }
    }

    private fun buildWordView(
        word: String,
        isHotstring: Boolean,
        wordColor: Int,
        accentColor: Int,
    ): TextView {
        return TextView(context).apply {
            text = word.trim()
            textSize = TEXT_SIZE_SP
            setTextColor(if (isHotstring) accentColor else wordColor)
            if (isHotstring) tag = TAG_HOTSTRING_WORD
            setPadding(hPad, vPad, hPad, vPad)
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            background = buildRipple()
            setOnClickListener { onPick?.invoke(word, isHotstring) }
            setOnLongClickListener {
                onWordLongClick?.invoke(word)
                true
            }
        }
    }

    // compound drawable 대신 ImageView + TextView 수평 레이아웃으로 정확한 수직 정렬 보장
    // 항상 최신 스킨 색상을 직접 읽어서 생성 타이밍과 무관하게 올바른 색상 적용
    private fun buildClipboardChip(displayText: String, fullText: String, onPaste: (String) -> Unit): LinearLayout {
        val skin = SettingsPreferences.getKeyboardSkin(context)
        val textColor = SkinApplier.fgColor(context, skin)
        val chipBgColor = SkinApplier.keyBgColor(context, skin)
        val iconSize = (16 * density).toInt()
        val margin = (4 * density).toInt()
        val chipH = (CHIP_PADDING_H_DP * density).toInt()
        return LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            val chipHeight = (CHIP_HEIGHT_DP * density).toInt()
            setPadding(chipH, 0, chipH, 0)
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, chipHeight)
                .apply {
                    setMargins(margin, 0, margin, 0)
                    gravity = Gravity.CENTER_VERTICAL
                }
            tag = TAG_CLIPBOARD_CHIP
            background = buildChipBackground(chipBgColor, textColor)
            isClickable = true
            isFocusable = true
            setOnClickListener { onPaste(fullText) }

            addView(ImageView(context).apply {
                setImageResource(R.drawable.ic_content_paste)
                imageTintList = ColorStateList.valueOf(textColor)
                scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = LinearLayout.LayoutParams(iconSize, iconSize).apply {
                    gravity = Gravity.CENTER_VERTICAL
                    marginEnd = margin
                }
            })
            addView(TextView(context).apply {
                text = displayText
                isSingleLine = true
                textSize = TEXT_SIZE_SP * 0.8f
                setTextColor(textColor)
                includeFontPadding = false
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.CENTER_VERTICAL
                }
            })
        }
    }

    private fun buildActionView(label: String, action: () -> Unit, actionColor: Int): TextView {
        return TextView(context).apply {
            text = label
            textSize = TEXT_SIZE_SP
            setTextColor(actionColor)
            setPadding(hPad, vPad, hPad, vPad)
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            background = buildRipple()
            setOnClickListener { action() }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val skin = SettingsPreferences.getKeyboardSkin(context)
        applyColors(
            SkinApplier.fgColor(context, skin),
            SkinApplier.keyboardBgColor(context, skin),
            SkinApplier.keyBgColor(context, skin),
        )
    }

    private fun buildIconButton(iconRes: Int, onClick: () -> Unit): ImageButton {
        return ImageButton(context).apply {
            setImageResource(iconRes)
            imageTintList = ColorStateList.valueOf(currentTextColor)
            setPadding(iconPadH, iconPadV, iconPadH, iconPadV)
            background = buildRipple()
            scaleType = ImageView.ScaleType.FIT_CENTER
            setOnClickListener { onClick() }
        }
    }

    // setSuggestions() 가 키 입력마다 호출되므로 대비 탐색 결과를 캐싱한다.
    // 결과는 스킨과 배경색에만 의존하고, 둘 다 스킨 변경 때만 바뀐다
    private fun resolveAccentColor(skin: KeyboardSkin, bgColor: Int): Int {
        if (skin != accentCacheSkin || bgColor != accentCacheBg) {
            accentCacheSkin = skin
            accentCacheBg = bgColor
            currentAccentColor = SuggestionAccentColor.resolve(SkinApplier.fgAccentColor(context, skin), bgColor)
        }
        return currentAccentColor
    }

    private fun dimTextColor(color: Int): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[2] *= 0.88f
        return Color.HSVToColor(hsv)
    }

    private fun buildRipple(): RippleDrawable {
        return RippleDrawable(ColorStateList.valueOf(0x22000000), null, ColorDrawable(Color.WHITE))
    }

    private fun buildChipBackground(
        bgColor: Int = currentKeyBgColor,
        textColor: Int = currentTextColor,
    ): android.graphics.drawable.Drawable {
        val fill = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = CHIP_CORNER_DP * density
            setColor(bgColor)
        }
        val ripple = ColorStateList.valueOf(
            Color.argb(64, Color.red(textColor), Color.green(textColor), Color.blue(textColor))
        )
        return RippleDrawable(ripple, fill, fill)
    }

    companion object {
        private const val SENSITIVE_MASK = "••••••"
        private const val TAG_CLIPBOARD_CHIP = "clipboard_chip"
        private const val TAG_HOTSTRING_WORD = "hotstring_word"
        private const val TEXT_SIZE_SP = 15.3f
        private const val PADDING_H_DP = 5
        private const val PADDING_V_DP = 4
        private const val CHIP_HEIGHT_DP = 24
        private const val CHIP_PADDING_H_DP = 6
        private const val CHIP_CORNER_DP = 12f
        private const val ICON_SIZE_DP = 20
        private const val ICON_PADDING_H_DP = 8
        private const val ICON_PADDING_V_DP = 4
        private const val MAX_CLIPBOARD_LEN_WIDE = 7
        private const val MAX_CLIPBOARD_LEN_NARROW = 12
        private const val MAX_CLIPBOARD_LEN_WIDE_ONE_HAND = 3
        private const val MAX_CLIPBOARD_LEN_NARROW_ONE_HAND = 6
    }
}
