package dev.bsb.moakeyvim.quickphrase

enum class QwertyLongKey(
    val letter: String,
    override val defaultPhrase: String,
    override val prefKey: String,
) : PhraseKey {
    Q("q", "#", "qwerty_long_key_q"),
    W("w", "&", "qwerty_long_key_w"),
    E("e", "%", "qwerty_long_key_e"),
    R("r", "+", "qwerty_long_key_r"),
    T("t", "=", "qwerty_long_key_t"),
    Y("y", "_", "qwerty_long_key_y"),
    U("u", "\\", "qwerty_long_key_u"),
    I("i", "|", "qwerty_long_key_i"),
    O("o", "<", "qwerty_long_key_o"),
    P("p", ">", "qwerty_long_key_p"),
    A("a", "-", "qwerty_long_key_a"),
    S("s", "@", "qwerty_long_key_s"),
    D("d", "*", "qwerty_long_key_d"),
    F("f", "^", "qwerty_long_key_f"),
    G("g", ":", "qwerty_long_key_g"),
    H("h", ";", "qwerty_long_key_h"),
    J("j", "(", "qwerty_long_key_j"),
    K("k", ")", "qwerty_long_key_k"),
    L("l", "~", "qwerty_long_key_l"),
    Z("z", "/", "qwerty_long_key_z"),
    X("x", "'", "qwerty_long_key_x"),
    C("c", "\"", "qwerty_long_key_c"),
    V("v", ".", "qwerty_long_key_v"),
    B("b", ",", "qwerty_long_key_b"),
    N("n", "?", "qwerty_long_key_n"),
    M("m", "!", "qwerty_long_key_m");

    override val displayName get() = letter
}
