package dev.bsb.moakeyvim.util

import android.app.Activity
import android.graphics.Insets
import android.view.View
import android.view.WindowInsets

// targetSdk 36부터 모든 창이 화면 끝까지 그려지므로 시스템 바를 피하는 여백을 직접 준다.
// 시스템이 여백을 대신 주는 이전 버전에서는 전달되는 값이 0이라 여백이 겹치지 않는다.

/** 키보드 아래쪽을 내비게이션 바만큼, 좌우를 카메라 구멍만큼 띄운다. 띄운 곳은 이 뷰의 배경색으로 채워진다. */
fun View.padKeyboardForSystemBars() {
    // systemBars에는 시스템이 키보드 위에 그리는 키보드 전환·내리기 버튼 영역도 들어 있다
    addInsetsToPadding { insets ->
        val safe = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
        Insets.of(safe.left, 0, safe.right, safe.bottom)
    }
}

/** 화면 내용이 상태 표시줄, 내비게이션 바, 카메라 구멍, 키보드에 가리지 않게 한다. setContentView 뒤에 부른다. */
fun Activity.padContentForSystemBars() {
    findViewById<View>(android.R.id.content).addInsetsToPadding { insets ->
        insets.getInsets(
            WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout() or WindowInsets.Type.ime()
        )
    }
}

private fun View.addInsetsToPadding(select: (WindowInsets) -> Insets) {
    val base = Insets.of(paddingLeft, paddingTop, paddingRight, paddingBottom)
    setOnApplyWindowInsetsListener { view, insets ->
        val padding = Insets.add(base, select(insets))
        view.setPadding(padding.left, padding.top, padding.right, padding.bottom)
        insets
    }
    // 이미 떠 있는 창에 나중에 붙는 뷰에는 값이 저절로 전달되지 않으므로 붙을 때 요청한다
    addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(v: View) = v.requestApplyInsets()
        override fun onViewDetachedFromWindow(v: View) = Unit
    })
}
