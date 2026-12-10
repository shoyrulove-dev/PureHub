package com.purehub.app.ui

import com.purehub.app.feature.lunar.LunarRegion
import com.purehub.app.ui.screens.yearHolidays
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class LunarYearPanelTest {
    @Test
    fun vietnameseYearIncludesSolarAndLunarHolidaysInOrder() {
        val holidays = yearHolidays(2025, LunarRegion.Vietnam, AppLanguage.Vietnamese)
        assertEquals(holidays.sortedBy { it.first }, holidays)
        assertEquals(listOf(LocalDate.of(2025, 1, 29)), holidays.filter { it.second == "Tết Nguyên Đán" }.map { it.first })
        assertEquals("Quốc khánh Việt Nam", holidays.toMap()[LocalDate.of(2025, 9, 2)])
    }

    @Test
    fun chinaYearUsesRegionalHolidayNames() {
        val holidays = yearHolidays(2025, LunarRegion.China, AppLanguage.English)
        assertEquals("Spring Festival", holidays.toMap()[LocalDate.of(2025, 1, 29)])
        assertEquals("China National Day", holidays.toMap()[LocalDate.of(2025, 10, 1)])
        assertFalse(holidays.any { it.second == "Hùng Kings Festival" })
    }
}
