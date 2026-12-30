package dev.bsb.moakeyvim.view.keytouchlistener

/** 스페이스를 민 거리를 커서 이동 칸 수로 바꾼다. 남은 거리는 다음 호출로 이어진다. */
internal class SpaceCursorDrag(startX: Float, private val stepPx: Float) {

    private var anchorX = startX

    /** 직전 호출 이후 움직일 칸 수. 음수는 왼쪽, 양수는 오른쪽. */
    fun consumeSteps(currentX: Float): Int {
        val steps = ((currentX - anchorX) / stepPx).toInt()
        anchorX += steps * stepPx
        return steps
    }
}
