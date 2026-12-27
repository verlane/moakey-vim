package dev.bsb.moakeyvim.hotstring

import org.junit.Assert.assertEquals
import org.junit.Test

class HotstringSortOrderTest {

    // 저장 순서 = 등록 순서
    private val sample = listOf(
        HotstringRule("1", "ㄹㅈ", "라즈베리파이"),
        HotstringRule("2", "ㄱㅅ", "감사합니다"),
        HotstringRule("3", "ㅇㄴ", "안녕하세요"),
    )

    @Test
    fun `INSERTION_ORDER keeps registration order`() {
        assertEquals(listOf("1", "2", "3"), sample.sortedByOrder(HotstringSortOrder.INSERTION_ORDER).map { it.id })
    }

    @Test
    fun `INSERTION_DESC puts latest registration first`() {
        assertEquals(listOf("3", "2", "1"), sample.sortedByOrder(HotstringSortOrder.INSERTION_DESC).map { it.id })
    }

    @Test
    fun `fromString keeps legacy INSERTION_ORDER and parses INSERTION_DESC`() {
        assertEquals(HotstringSortOrder.INSERTION_ORDER, HotstringSortOrder.fromString("INSERTION_ORDER"))
        assertEquals(HotstringSortOrder.INSERTION_DESC, HotstringSortOrder.fromString("INSERTION_DESC"))
    }
}
