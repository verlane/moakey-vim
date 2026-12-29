package dev.bsb.moakeyvim.clipboard

import android.content.ClipDescription

// ClipDescription.EXTRA_IS_SENSITIVE는 API 33부터 있으나, 그 이전 버전에서도 앱들이 같은 키를 문자열로 넣는다
private const val EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"

/** 비밀번호 관리 앱 등이 민감한 내용이라고 표시한 복사인지 여부. */
internal fun ClipDescription?.isSensitive(): Boolean =
    this?.extras?.getBoolean(EXTRA_IS_SENSITIVE, false) == true
