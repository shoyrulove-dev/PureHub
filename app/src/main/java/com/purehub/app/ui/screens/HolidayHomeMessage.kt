package com.purehub.app.ui.screens

import com.purehub.app.ui.AppLanguage
import java.time.LocalDate
import java.time.temporal.ChronoUnit

internal fun holidayHomeMessage(today: LocalDate, language: AppLanguage): String? {
    val christmas = LocalDate.of(today.year, 12, 25)
    val newYear = LocalDate.of(today.year + 1, 1, 1)
    return when {
        today.monthValue == 12 && today.dayOfMonth in 20..24 -> {
            val days = ChronoUnit.DAYS.between(today, christmas)
            when (language) {
                AppLanguage.English -> "Christmas in $days ${if (days == 1L) "day" else "days"}"
                AppLanguage.Vietnamese -> "Còn $days ngày đến Noel"
                AppLanguage.Chinese -> "距离圣诞节还有 ${days} 天"
                AppLanguage.Spanish -> "Navidad en $days ${if (days == 1L) "día" else "días"}"
            }
        }
        today == christmas -> when (language) {
            AppLanguage.English -> "Merry Christmas!"
            AppLanguage.Vietnamese -> "Giáng sinh vui vẻ!"
            AppLanguage.Chinese -> "圣诞快乐！"
            AppLanguage.Spanish -> "¡Feliz Navidad!"
        }
        today.monthValue == 12 && today.dayOfMonth > 25 -> {
            val days = ChronoUnit.DAYS.between(today, newYear)
            when (language) {
                AppLanguage.English -> "New Year in $days ${if (days == 1L) "day" else "days"}"
                AppLanguage.Vietnamese -> "Còn $days ngày đến năm mới"
                AppLanguage.Chinese -> "距离元旦还有 ${days} 天"
                AppLanguage.Spanish -> "Año Nuevo en $days ${if (days == 1L) "día" else "días"}"
            }
        }
        today.monthValue == 1 && today.dayOfMonth <= 7 -> when (language) {
            AppLanguage.English -> "Happy New Year!"
            AppLanguage.Vietnamese -> "Chúc mừng năm mới!"
            AppLanguage.Chinese -> "元旦快乐！"
            AppLanguage.Spanish -> "¡Feliz Año Nuevo!"
        }
        else -> null
    }
}
