package com.purehub.app.feature.lunar

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class LunarDayOfficerTest {
    @Test
    fun advancesWithinSolarMonth() {
        val date = LocalDate.of(2026, 1, 18)
        // 辰 day in the 丑 solar month gives 平, followed by 定.
        assertEquals(3, LunarCalendarConverter.dayOfficerIndex(date, LunarRegion.China))
        assertEquals(4, LunarCalendarConverter.dayOfficerIndex(date.plusDays(1), LunarRegion.China))
    }

    @Test
    fun repeatsOnLocalDayWhenSolarMonthChanges() {
        val start = LocalDate.of(2026, 2, 1)
        for (region in LunarRegion.entries) {
            val crossing = (0L..6L).map(start::plusDays).single {
                LunarCalendarConverter.details(it, region).solarTerm == "Lập xuân"
            }
            assertEquals(
                LunarCalendarConverter.dayOfficerIndex(crossing.minusDays(1), region),
                LunarCalendarConverter.dayOfficerIndex(crossing, region),
            )
        }
    }
}
