package dev.bsb.moakeyvim.quickphrase

/**
 * 모아키 자판 ㅂ행·ㅁ행의 롱키. 기본값은 숫자.
 * 두벌식 자판은 같은 자리의 영문 키와 [QwertyLongKey]를 함께 쓰므로 여기에 해당하지 않는다.
 */
enum class JaumLongKey(
    val jaum: String,
    override val defaultPhrase: String,
    override val prefKey: String,
) : PhraseKey {
    BIEUP("ㅂ", "1", "jaum_long_key_bieup"),
    JIEUT("ㅈ", "2", "jaum_long_key_jieut"),
    DIGEUT("ㄷ", "3", "jaum_long_key_digeut"),
    GIYEOK("ㄱ", "4", "jaum_long_key_giyeok"),
    SIOT("ㅅ", "5", "jaum_long_key_siot"),
    MIEUM("ㅁ", "6", "jaum_long_key_mieum"),
    NIEUN("ㄴ", "7", "jaum_long_key_nieun"),
    IEUNG("ㅇ", "8", "jaum_long_key_ieung"),
    RIEUL("ㄹ", "9", "jaum_long_key_rieul"),
    HIEUT("ㅎ", "0", "jaum_long_key_hieut");

    override val displayName get() = jaum
}
