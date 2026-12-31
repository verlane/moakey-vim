package dev.bsb.moakeyvim.hangul

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MoeumGestureProcessorTest {

    private fun resolve(vararg moeums: String): String? {
        val processor = MoeumGestureProcessor()
        moeums.forEach { processor.appendMoeum(it) }
        return processor.resolveMoeumList()
    }

    // --- 빈 상태 ---

    @Test
    fun `빈 상태에서 resolveMoeumList는 null 반환`() {
        assertNull(MoeumGestureProcessor().resolveMoeumList())
    }

    // --- 단일 모음 ---

    @Test
    fun `단일 ㅏ`() = assertEquals("ㅏ", resolve("ㅏ"))

    @Test
    fun `단일 ㅓ`() = assertEquals("ㅓ", resolve("ㅓ"))

    @Test
    fun `단일 ㅗ`() = assertEquals("ㅗ", resolve("ㅗ"))

    @Test
    fun `단일 ㅜ`() = assertEquals("ㅜ", resolve("ㅜ"))

    @Test
    fun `단일 ㅡL은 ㅡ 반환`() = assertEquals("ㅡ", resolve("ㅡL"))

    @Test
    fun `단일 ㅡR은 ㅡ 반환`() = assertEquals("ㅡ", resolve("ㅡR"))

    @Test
    fun `단일 ㅣL은 ㅣ 반환`() = assertEquals("ㅣ", resolve("ㅣL"))

    @Test
    fun `단일 ㅣR은 ㅣ 반환`() = assertEquals("ㅣ", resolve("ㅣR"))

    // --- 2단계 strict 전이 ---

    @Test
    fun `ㅏ+ㅓ = ㅐ`() = assertEquals("ㅐ", resolve("ㅏ", "ㅓ"))

    @Test
    fun `ㅓ+ㅏ = ㅔ`() = assertEquals("ㅔ", resolve("ㅓ", "ㅏ"))

    @Test
    fun `ㅗ+ㅏ = ㅘ`() = assertEquals("ㅘ", resolve("ㅗ", "ㅏ"))

    @Test
    fun `ㅗ+ㅜ = ㅚ`() = assertEquals("ㅚ", resolve("ㅗ", "ㅜ"))

    @Test
    fun `ㅘ+ㅓ = ㅙ`() = assertEquals("ㅙ", resolve("ㅗ", "ㅏ", "ㅓ"))

    @Test
    fun `ㅜ+ㅓ = ㅝ`() = assertEquals("ㅝ", resolve("ㅜ", "ㅓ"))

    @Test
    fun `ㅜ+ㅗ = ㅟ`() = assertEquals("ㅟ", resolve("ㅜ", "ㅗ"))

    @Test
    fun `ㅝ+ㅏ = ㅞ`() = assertEquals("ㅞ", resolve("ㅜ", "ㅓ", "ㅏ"))

    @Test
    fun `ㅡL+ㅣL = ㅢ`() = assertEquals("ㅢ", resolve("ㅡL", "ㅣL"))

    @Test
    fun `ㅡR+ㅣR = ㅢ`() = assertEquals("ㅢ", resolve("ㅡR", "ㅣR"))

    // --- 3단계 strict 전이 ---

    @Test
    fun `ㅏ+ㅓ+ㅏ = ㅑ`() = assertEquals("ㅑ", resolve("ㅏ", "ㅓ", "ㅏ"))

    @Test
    fun `ㅓ+ㅏ+ㅓ = ㅕ`() = assertEquals("ㅕ", resolve("ㅓ", "ㅏ", "ㅓ"))

    @Test
    fun `ㅑ+ㅓ = ㅒ`() = assertEquals("ㅒ", resolve("ㅏ", "ㅓ", "ㅏ", "ㅓ"))

    @Test
    fun `ㅕ+ㅏ = ㅖ`() = assertEquals("ㅖ", resolve("ㅓ", "ㅏ", "ㅓ", "ㅏ"))

    @Test
    fun `ㅚ+ㅏ = ㅘ`() = assertEquals("ㅘ", resolve("ㅗ", "ㅜ", "ㅏ"))

    @Test
    fun `ㅚ+ㅗ = ㅛ`() = assertEquals("ㅛ", resolve("ㅗ", "ㅜ", "ㅗ"))

    // --- ㅠ 경로 ---

    @Test
    fun `ㅝ+ㅜ = ㅠ (non-strict)`() = assertEquals("ㅠ", resolve("ㅜ", "ㅓ", "ㅜ"))

    @Test
    fun `ㅟ+ㅜ = ㅠ`() = assertEquals("ㅠ", resolve("ㅜ", "ㅗ", "ㅜ"))

    @Test
    fun `ㅟ+ㅡL = ㅠ (non-strict)`() = assertEquals("ㅠ", resolve("ㅜ", "ㅗ", "ㅡL"))

    @Test
    fun `ㅟ+ㅡR = ㅠ (non-strict)`() = assertEquals("ㅠ", resolve("ㅜ", "ㅗ", "ㅡR"))

    // --- non-strict 전이 ---

    @Test
    fun `ㅏ+ㅗ = ㅐ (non-strict)`() = assertEquals("ㅐ", resolve("ㅏ", "ㅗ"))

    @Test
    fun `ㅏ+ㅜ = ㅐ (non-strict)`() = assertEquals("ㅐ", resolve("ㅏ", "ㅜ"))

    @Test
    fun `ㅓ+ㅗ = ㅔ (non-strict)`() = assertEquals("ㅔ", resolve("ㅓ", "ㅗ"))

    @Test
    fun `ㅗ+ㅡL = ㅚ (non-strict)`() = assertEquals("ㅚ", resolve("ㅗ", "ㅡL"))

    @Test
    fun `ㅗ+ㅡR = ㅚ (non-strict)`() = assertEquals("ㅚ", resolve("ㅗ", "ㅡR"))

    @Test
    fun `ㅜ+ㅣL = ㅟ (non-strict)`() = assertEquals("ㅟ", resolve("ㅜ", "ㅣL"))

    @Test
    fun `ㅡL+ㅓ+ㅓ = ㅓ (ㅡ축 left경로)`() = assertEquals("ㅓ", resolve("ㅡL", "ㅓ", "ㅓ"))

    @Test
    fun `ㅡR+ㅏ+ㅏ = ㅏ (ㅡ축 right경로)`() = assertEquals("ㅏ", resolve("ㅡR", "ㅏ", "ㅏ"))

    // --- 밀고 멈춤 ---

    private fun resolveAfterHold(before: List<String>, after: List<String> = emptyList()): String? {
        val processor = MoeumGestureProcessor()
        before.forEach { processor.appendMoeum(it) }
        processor.appendHold()
        after.forEach { processor.appendMoeum(it) }
        return processor.resolveMoeumList()
    }

    @Test
    fun `한 방향으로 밀고 멈추면 ㅑㅕㅛㅠ`() {
        assertEquals("ㅑ", resolveAfterHold(listOf("ㅏ")))
        assertEquals("ㅕ", resolveAfterHold(listOf("ㅓ")))
        assertEquals("ㅛ", resolveAfterHold(listOf("ㅗ")))
        assertEquals("ㅠ", resolveAfterHold(listOf("ㅜ")))
    }

    @Test
    fun `ㅐ와 ㅔ에서 멈추면 ㅒ와 ㅖ`() {
        assertEquals("ㅒ", resolveAfterHold(listOf("ㅏ", "ㅓ")))
        assertEquals("ㅖ", resolveAfterHold(listOf("ㅓ", "ㅏ")))
        assertEquals("ㅒ", resolveAfterHold(listOf("ㅏ", "ㅓ"), listOf("ㅏ")))
        assertEquals("ㅖ", resolveAfterHold(listOf("ㅓ", "ㅏ"), listOf("ㅓ")))
    }

    @Test
    fun `ㅡ로 보이는 모든 상태에서 멈추면 ㅢ`() {
        listOf(
            listOf("ㅡL"), listOf("ㅡL", "ㅓ"), listOf("ㅡL", "ㅜ"),
            listOf("ㅡR"), listOf("ㅡR", "ㅏ"), listOf("ㅡR", "ㅜ"),
        ).forEach { moeums ->
            assertEquals("ㅢ", resolveAfterHold(moeums))
            assertEquals("ㅢ", resolveAfterHold(moeums, listOf("ㅣR")))
        }
    }

    @Test
    fun `같은 방향으로 길게 밀다가 멈춰도 결과가 같음`() =
        assertEquals("ㅕ", resolveAfterHold(listOf("ㅓ", "ㅓ", "ㅓ")))

    @Test
    fun `멈춘 뒤 같은 방향으로 더 밀어도 그대로`() {
        assertEquals("ㅑ", resolveAfterHold(listOf("ㅏ"), listOf("ㅏ")))
        assertEquals("ㅕ", resolveAfterHold(listOf("ㅓ"), listOf("ㅓ")))
        assertEquals("ㅛ", resolveAfterHold(listOf("ㅗ"), listOf("ㅗ")))
        assertEquals("ㅠ", resolveAfterHold(listOf("ㅜ"), listOf("ㅜ")))
    }

    @Test
    fun `ㅕ에서 오른쪽으로 밀면 ㅖ`() {
        assertEquals("ㅖ", resolveAfterHold(listOf("ㅓ"), listOf("ㅏ")))
        assertEquals("ㅖ", resolveAfterHold(listOf("ㅓ"), listOf("ㅣR")))
        assertEquals("ㅖ", resolveAfterHold(listOf("ㅓ"), listOf("ㅡR")))
    }

    @Test
    fun `ㅑ에서 왼쪽으로 밀면 ㅒ`() {
        assertEquals("ㅒ", resolveAfterHold(listOf("ㅏ"), listOf("ㅓ")))
        assertEquals("ㅒ", resolveAfterHold(listOf("ㅏ"), listOf("ㅣL")))
        assertEquals("ㅒ", resolveAfterHold(listOf("ㅏ"), listOf("ㅡL")))
    }

    @Test
    fun `바꿀 수 없는 상태에서는 멈춰도 변화 없음`() {
        listOf(
            emptyList(), listOf("ㅣL"), listOf("ㅣR"), listOf("ㅣL", "ㅓ"),
            listOf("ㅗ", "ㅏ"), listOf("ㅗ", "ㅜ"), listOf("ㅜ", "ㅓ"), listOf("ㅡL", "ㅣL"),
        ).forEach { moeums ->
            val processor = MoeumGestureProcessor()
            moeums.forEach { processor.appendMoeum(it) }
            val before = processor.resolveMoeumList()
            assertFalse(processor.appendHold())
            assertEquals(before, processor.resolveMoeumList())
        }
    }

    @Test
    fun `멈춤은 한 번만 적용됨`() {
        val processor = MoeumGestureProcessor()
        processor.appendMoeum("ㅓ")
        assertTrue(processor.appendHold())
        assertFalse(processor.appendHold())
        assertEquals("ㅕ", processor.resolveMoeumList())
    }

    // --- clear ---

    @Test
    fun `clear 후 resolveMoeumList는 null 반환`() {
        val processor = MoeumGestureProcessor()
        processor.appendMoeum("ㅏ")
        processor.appendMoeum("ㅓ")
        processor.clear()
        assertNull(processor.resolveMoeumList())
    }

}
