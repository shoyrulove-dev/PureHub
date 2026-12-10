package com.purehub.app.ui

import com.purehub.app.ui.screens.holidayHomeMessage
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HolidayHomeMessageTest {
    @Test
    fun countdownAndGreetingsFollowLocalCalendarAcrossYears() {
        fun message(date: String) = holidayHomeMessage(LocalDate.parse(date), AppLanguage.English)

        assertNull(message("2026-12-19"))
        assertEquals("Christmas in 5 days", message("2026-12-20"))
        assertEquals("Christmas in 1 day", message("2026-12-24"))
        assertEquals("Merry Christmas!", message("2026-12-25"))
        assertEquals("New Year in 6 days", message("2026-12-26"))
        assertEquals("New Year in 1 day", message("2026-12-31"))
        assertEquals("Happy New Year!", message("2027-01-01"))
        assertEquals("Happy New Year!", message("2027-01-07"))
        assertNull(message("2027-01-08"))
    }
}
