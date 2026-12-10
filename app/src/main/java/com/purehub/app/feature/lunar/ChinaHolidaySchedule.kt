package com.purehub.app.feature.lunar

import java.time.LocalDate

internal data class ChinaHolidayPeriod(
    val name: String,
    val start: LocalDate,
    val end: LocalDate,
    val makeupDays: Set<LocalDate>,
)

internal object ChinaHolidaySchedule {
    const val YEAR = 2027

    // State Council notice 国办发明电〔2026〕10号, November 5, 2026.
    // https://chinajob.mohrss.gov.cn/h5/c/2026-11-09/635850.shtml
    private val periods = listOf(
        ChinaHolidayPeriod("元旦", date(1, 1), date(1, 3), emptySet()),
        ChinaHolidayPeriod("春节", date(2, 5), date(2, 13), setOf(date(1, 31), date(2, 14))),
        ChinaHolidayPeriod("清明节", date(4, 3), date(4, 5), emptySet()),
        ChinaHolidayPeriod("劳动节", date(5, 1), date(5, 5), setOf(date(5, 8))),
        ChinaHolidayPeriod("端午节", date(6, 9), date(6, 9), emptySet()),
        ChinaHolidayPeriod("中秋节", date(9, 15), date(9, 15), emptySet()),
        ChinaHolidayPeriod("国庆节", date(10, 1), date(10, 7), setOf(date(9, 26), date(10, 9))),
    )

    fun periodOn(date: LocalDate): ChinaHolidayPeriod? =
        periods.firstOrNull { date in it.start..it.end || date in it.makeupDays }

    private fun date(month: Int, day: Int): LocalDate = LocalDate.of(YEAR, month, day)
}
