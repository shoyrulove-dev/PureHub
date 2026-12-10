package com.purehub.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.purehub.app.feature.lunar.LunarCalendarConverter
import com.purehub.app.feature.lunar.LunarRegion
import com.purehub.app.ui.AppLanguage
import com.purehub.app.ui.appText
import com.purehub.app.ui.locale
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
internal fun LunarYearPanel(
    initialYear: Int,
    region: LunarRegion,
    language: AppLanguage,
    openMonth: (YearMonth) -> Unit,
    openDate: (LocalDate) -> Unit,
) {
    var input by rememberSaveable(initialYear) { mutableStateOf(initialYear.toString()) }
    val year = input.toIntOrNull()?.takeIf { it in 1900..2100 }
    OutlinedTextField(
        value = input,
        onValueChange = { input = it.filter { digit -> digit in '0'..'9' }.take(4) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(appText(language, "Year (1900–2100)", "Năm (1900–2100)", "年份（1900–2100）", "Año (1900–2100)")) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        isError = input.length == 4 && year == null,
    )
    if (year == null) return

    val monthFormat = remember(language) { DateTimeFormatter.ofPattern("LLL", language.locale()) }
    val dateFormat = remember(language) { DateTimeFormatter.ofPattern("EEE, d MMM", language.locale()) }
    val holidays = remember(year, region, language) { yearHolidays(year, region, language) }
    Card {
        Column(Modifier.padding(8.dp)) {
            (1..12).chunked(3).forEach { months ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    months.forEach { number ->
                        val month = YearMonth.of(year, number)
                        TextButton(onClick = { openMonth(month) }, modifier = Modifier.weight(1f)) {
                            Text(month.format(monthFormat))
                        }
                    }
                }
            }
        }
    }
    Text(appText(language, "Holidays & observances", "Ngày lễ và ngày kỷ niệm", "节日与纪念日", "Festivos y celebraciones"), style = MaterialTheme.typography.titleMedium)
    Card {
        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            holidays.forEach { (date, label) ->
                TextButton(onClick = { openDate(date) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth()) {
                        Text(label, style = MaterialTheme.typography.titleSmall)
                        Text(date.format(dateFormat), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

internal fun solarHolidays(year: Int, region: LunarRegion, language: AppLanguage): List<Pair<LocalDate, String>> = buildList {
    add(LocalDate.of(year, 1, 1) to appText(language, "New Year's Day", "Tết Dương lịch", "元旦", "Año Nuevo"))
    add(LocalDate.of(year, 5, 1) to appText(language, "International Workers' Day", "Quốc tế Lao động", "国际劳动节", "Día del Trabajo"))
    if (region == LunarRegion.Vietnam) {
        add(LocalDate.of(year, 4, 30) to appText(language, "Reunification Day", "Ngày Giải phóng miền Nam", "越南统一日", "Día de la Reunificación"))
        add(LocalDate.of(year, 9, 2) to appText(language, "Vietnam National Day", "Quốc khánh Việt Nam", "越南国庆节", "Día Nacional de Vietnam"))
    } else {
        add(LocalDate.of(year, 10, 1) to appText(language, "China National Day", "Quốc khánh Trung Quốc", "中国国庆节", "Día Nacional de China"))
    }
}


internal fun yearHolidays(year: Int, region: LunarRegion, language: AppLanguage): List<Pair<LocalDate, String>> {
    val vietnameseObservances = setOf("Tết Hàn Thực", "Giỗ Tổ Hùng Vương", "Phật Đản", "Vu Lan", "Ông Công Ông Táo")
    val lunarHolidays = (1..Year.of(year).length()).mapNotNull { day ->
        val date = LocalDate.ofYearDay(year, day)
        val description = LunarCalendarConverter.describeDate(date, region)
        val label = description.holidayLabel ?: return@mapNotNull null
        if (description.lunarDate.isLeapMonth || (region == LunarRegion.China && label in vietnameseObservances)) return@mapNotNull null
        val title = if (region == LunarRegion.China) {
            when (label) {
                "Tết Nguyên Đán" -> appText(language, "Spring Festival", "Tết Nguyên Đán", "春节", "Fiesta de la Primavera")
                "Tết Đoan Ngọ" -> appText(language, "Dragon Boat Festival", "Tết Đoan Ngọ", "端午节", "Festival del Bote del Dragón")
                else -> localizedMarker(label, language)
            }
        } else {
            localizedMarker(label, language)
        }
        date to title
    }
    return (solarHolidays(year, region, language) + lunarHolidays).sortedBy { it.first }
}
