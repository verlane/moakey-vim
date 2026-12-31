package dev.bsb.moakeyvim.hangul

class MoeumGestureProcessor {

    private val moeumList = arrayListOf<String>()

    fun appendMoeum(moeum: String) {
        moeumList.add(moeum)
    }

    /** 민 채 멈췄을 때 ㅏㅓㅗㅜㅐㅔ를 ㅑㅕㅛㅠㅒㅖ로, ㅡ를 ㅢ로 바꾼다. 바꿀 수 없는 상태면 아무것도 하지 않고 false. */
    fun appendHold(): Boolean {
        if (!isHoldable(resolveMoeumList())) return false
        moeumList.add(HOLD)
        return true
    }

    fun clear() {
        moeumList.clear()
    }

    fun resolveMoeumList(): String? {
        var moeum: String? = null
        for (nextMoeum in moeumList) {
            moeum = when (moeum) {
                "ㅏ" -> when (nextMoeum) {
                    HOLD -> "ㅑ"
                    "ㅓ" -> "ㅐ"
                    // non-strict
                    "ㅗ", "ㅜ", "ㅡL", "ㅣL" -> "ㅐ"
                    else -> moeum
                }
                "ㅐ" -> when (nextMoeum) {
                    HOLD -> "ㅒ"
                    "ㅏ" -> "ㅑ"
                    // non-strict
                    "ㅡR", "ㅣR" -> "ㅑ"
                    else -> moeum
                }
                "ㅑ" -> when (nextMoeum) {
                    "ㅓ" -> "ㅒ"
                    // non-strict
                    "ㅡL", "ㅣL" -> "ㅒ"
                    else -> moeum
                }
                "ㅓ" -> when (nextMoeum) {
                    HOLD -> "ㅕ"
                    "ㅏ" -> "ㅔ"
                    // non-strict
                    "ㅗ", "ㅜ", "ㅡR", "ㅣR" -> "ㅔ"
                    else -> moeum
                }
                "ㅔ" -> when (nextMoeum) {
                    HOLD -> "ㅖ"
                    "ㅓ" -> "ㅕ"
                    // non-strict
                    "ㅡL", "ㅣL" -> "ㅕ"
                    else -> moeum
                }
                "ㅕ" -> when (nextMoeum) {
                    "ㅏ" -> "ㅖ"
                    // non-strict
                    "ㅡR", "ㅣR" -> "ㅖ"
                    else -> moeum
                }
                "ㅗ" -> when (nextMoeum) {
                    HOLD -> "ㅛ"
                    "ㅏ" -> "ㅘ"
                    "ㅜ" -> "ㅚ"
                    // non-strict
                    "ㅡL", "ㅡR" -> "ㅚ"
                    else -> moeum
                }
                "ㅘ" -> when (nextMoeum) {
                    "ㅓ" -> "ㅙ"
                    // non-strict
                    "ㅗ" -> "ㅛ"
                    "ㅜ", "ㅡL", "ㅡR" -> "ㅙ"
                    else -> moeum
                }
                "ㅚ" -> when (nextMoeum) {
                    "ㅏ" -> "ㅘ"
                    "ㅗ" -> "ㅛ"
                    // non-strict
                    "ㅓ" -> "ㅕ"
                    "ㅣL", "ㅣR" -> "ㅛ"
                    else -> moeum
                }
                "ㅜ" -> when (nextMoeum) {
                    HOLD -> "ㅠ"
                    "ㅓ" -> "ㅝ"
                    "ㅗ" -> "ㅟ"
                    // non-strict
                    "ㅣL", "ㅣR" -> "ㅟ"
                    else -> moeum
                }
                "ㅝ" -> when (nextMoeum) {
                    "ㅏ" -> "ㅞ"
                    // non-strict
                    "ㅜ" -> "ㅠ"
                    "ㅗ", "ㅡR", "ㅣR" -> "ㅞ"
                    else -> moeum
                }
                "ㅟ" -> when (nextMoeum) {
                    "ㅓ" -> "ㅝ"
                    "ㅜ" -> "ㅠ"
                    // non-strict
                    "ㅏ" -> "ㅑ"
                    "ㅡL", "ㅡR" -> "ㅠ"
                    else -> moeum
                }
                "ㅡL" -> when (nextMoeum) {
                    HOLD -> "ㅢ"
                    "ㅏ", "ㅜ" -> "ㅡLㅜ"
                    "ㅓ", "ㅗ" -> "ㅡLㅓ"
                    "ㅣL", "ㅣR" -> "ㅢ"
                    else -> moeum
                }
                "ㅡLㅓ" -> when (nextMoeum) {
                    HOLD -> "ㅢ"
                    "ㅓ", "ㅗ" -> "ㅓ"
                    "ㅣL", "ㅣR" -> "ㅢ"
                    else -> moeum
                }
                "ㅡLㅜ" -> when (nextMoeum) {
                    HOLD -> "ㅢ"
                    "ㅏ", "ㅜ" -> "ㅜ"
                    "ㅣL", "ㅣR" -> "ㅢ"
                    else -> moeum
                }
                "ㅡR" -> when (nextMoeum) {
                    HOLD -> "ㅢ"
                    "ㅏ", "ㅗ" -> "ㅡRㅏ"
                    "ㅓ", "ㅜ" -> "ㅡRㅜ"
                    "ㅣL", "ㅣR" -> "ㅢ"
                    else -> moeum
                }
                "ㅡRㅏ" -> when (nextMoeum) {
                    HOLD -> "ㅢ"
                    "ㅏ", "ㅗ" -> "ㅏ"
                    "ㅣL", "ㅣR" -> "ㅢ"
                    else -> moeum
                }
                "ㅡRㅜ" -> when (nextMoeum) {
                    HOLD -> "ㅢ"
                    "ㅓ", "ㅜ" -> "ㅜ"
                    "ㅣL", "ㅣR" -> "ㅢ"
                    else -> moeum
                }
                "ㅣL" -> when (nextMoeum) {
                    "ㅏ", "ㅗ" -> "ㅣLㅗ"
                    "ㅓ", "ㅜ" -> "ㅣLㅓ"
                    else -> moeum
                }
                "ㅣLㅓ" -> when (nextMoeum) {
                    "ㅓ", "ㅜ" -> "ㅓ"
                    else -> moeum
                }
                "ㅣLㅗ" -> when (nextMoeum) {
                    "ㅏ", "ㅗ" -> "ㅗ"
                    else -> moeum
                }
                "ㅣR" -> when (nextMoeum) {
                    "ㅏ", "ㅜ" -> "ㅣRㅏ"
                    "ㅓ", "ㅗ" -> "ㅣRㅗ"
                    else -> moeum
                }
                "ㅣRㅏ" -> when (nextMoeum) {
                    "ㅏ", "ㅜ" -> "ㅏ"
                    else -> moeum
                }
                "ㅣRㅗ" -> when (nextMoeum) {
                    "ㅓ", "ㅗ" -> "ㅗ"
                    else -> moeum
                }
                null -> nextMoeum
                else -> moeum
            }
        }
        return moeum?.substring(0, 1)
    }

    companion object {
        private const val HOLD = "HOLD"
        private val HOLDABLE_MOEUMS = setOf("ㅏ", "ㅓ", "ㅗ", "ㅜ", "ㅐ", "ㅔ", "ㅡ")

        fun isHoldable(moeum: String?): Boolean = moeum in HOLDABLE_MOEUMS
    }

}
