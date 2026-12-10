package com.purehub.app.feature.lunar

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChinaCalendarReferenceTest {
    @Test
    fun matchesHko2027MonthStartsAndSolarTerms() {
        // https://www.hko.gov.hk/en/gts/time/calendar/pdf/files/2027e.pdf
        val starts = listOf(8, 6, 8, 7, 6, 5, 4, 2, 1, 29, 28)
        starts.forEachIndexed { index, day ->
            val date = LocalDate.of(2027, index + 1, day)
            val expectedMonth = if (index >= 9) index + 1 else (index + 11) % 12 + 1
            val expectedYear = if (index == 0) 2026 else 2027
            assertEquals(date.toString(), LunarDate(1, expectedMonth, expectedYear, false), lunar(date))
        }
        assertEquals(LunarDate(1, 9, 2027, false), lunar(LocalDate.of(2027, 9, 30)))
        assertEquals(LunarDate(1, 12, 2027, false), lunar(LocalDate.of(2027, 12, 28)))
        val expectedTerms = listOf(5 to 20, 4 to 19, 6 to 21, 5 to 20, 6 to 21, 6 to 21, 7 to 23, 8 to 23, 8 to 23, 8 to 23, 7 to 22, 7 to 22)
        expectedTerms.forEachIndexed { index, (first, second) ->
            val month = java.time.YearMonth.of(2027, index + 1)
            val actual = (1..month.lengthOfMonth()).filter {
                LunarCalendarConverter.details(month.atDay(it), LunarRegion.China).solarTerm != null
            }
            assertEquals(month.toString(), listOf(first, second), actual)
        }
    }

    @Test
    fun matchesHkoLeapMonthAndDetectsEveInShortAndLongMonths() {
        // https://www.hko.gov.hk/en/gts/time/calendar/pdf/files/2025e.pdf
        assertEquals(LunarDate(1, 6, 2025, true), lunar(LocalDate.of(2025, 7, 25)))
        assertEquals(LunarDate(1, 7, 2025, false), lunar(LocalDate.of(2025, 8, 23)))
        for (date in listOf(LocalDate.of(2027, 2, 5), LocalDate.of(2024, 2, 9))) {
            assertEquals("除夕", LunarCalendarConverter.describeDate(date, LunarRegion.China).holidayLabel)
        }
    }

    @Test
    fun stateCouncilSchedulePreservesBreaksAndCrossMonthMakeupDays() {
        val makeup = listOf("2027-01-31", "2027-02-14", "2027-05-08", "2027-09-26", "2027-10-09").map(LocalDate::parse)
        val dates = (1..365).map { LocalDate.ofYearDay(2027, it) }
        assertEquals(makeup, dates.filter { ChinaHolidaySchedule.periodOn(it)?.makeupDays?.contains(it) == true })
        assertEquals(29, dates.count { ChinaHolidaySchedule.periodOn(it)?.let { period -> it in period.start..period.end } == true })
        assertNull(ChinaHolidaySchedule.periodOn(LocalDate.of(2028, 1, 1)))
    }

    private fun lunar(date: LocalDate) = LunarCalendarConverter.convertSolarToLunar(date, LunarRegion.China)
}
