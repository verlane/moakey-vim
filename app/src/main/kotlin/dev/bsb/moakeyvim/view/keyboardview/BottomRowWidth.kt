package dev.bsb.moakeyvim.view.keyboardview

import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout

private const val DEFAULT_SPACE_WEIGHT = 2.5f
private const val MOAKEY_PLUS_SPACE_WEIGHT = 2f

/**
 * 영문·기호 키보드 아랫줄의 스페이스 바에 쓴다. 나머지 네 키의 비율은 모두 1이므로, 스페이스 바를 2로 줄이면
 * 합이 모아키+ 아랫줄과 같은 6이 되어 네 키가 모두 모아키+의 한/영 키와 같은 폭이 된다.
 */
internal fun View.setBottomRowSpaceWeight(matchMoakeyPlus: Boolean) {
    val params = layoutParams as? ConstraintLayout.LayoutParams ?: return
    val weight = if (matchMoakeyPlus) MOAKEY_PLUS_SPACE_WEIGHT else DEFAULT_SPACE_WEIGHT
    if (params.horizontalWeight == weight) return
    params.horizontalWeight = weight
    layoutParams = params
}
