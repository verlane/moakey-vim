package dev.bsb.moakeyvim.view.keytouchlistener

import org.junit.Assert.assertEquals
import org.junit.Test

class SpaceCursorDragTest {

    @Test
    fun `한 칸 거리보다 적게 밀면 움직이지 않는다`() {
        val drag = SpaceCursorDrag(startX = 100f, stepPx = 10f)
        assertEquals(0, drag.consumeSteps(109f))
        assertEquals(0, drag.consumeSteps(91f))
    }

    @Test
    fun `남은 거리는 다음 이동에 이어진다`() {
        val drag = SpaceCursorDrag(startX = 100f, stepPx = 10f)
        assertEquals(1, drag.consumeSteps(115f))
        assertEquals(1, drag.consumeSteps(120f))
        assertEquals(0, drag.consumeSteps(120f))
    }

    @Test
    fun `되돌아오면 민 만큼 왼쪽으로 돌아간다`() {
        val drag = SpaceCursorDrag(startX = 100f, stepPx = 10f)
        assertEquals(5, drag.consumeSteps(150f))
        assertEquals(-5, drag.consumeSteps(100f))
        assertEquals(-3, drag.consumeSteps(70f))
    }
}
