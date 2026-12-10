package com.purehub.app.ui.screens

import com.purehub.app.feature.lunar.ChinaHolidaySchedule
import com.purehub.app.ui.AppLanguage
import com.purehub.app.ui.appText

internal fun chinaHolidayName(key: String, language: AppLanguage): String? = when (key) {
    "元旦" -> appText(language, "New Year's Day", "Tết Dương lịch", key, "Año Nuevo")
    "春节" -> appText(language, "Spring Festival", "Tết Nguyên Đán", key, "Fiesta de la Primavera")
    "除夕" -> appText(language, "Lunar New Year's Eve", "Giao thừa âm lịch", key, "Víspera del Año Nuevo lunar")
    "元宵节" -> appText(language, "Lantern Festival", "Tết Nguyên tiêu", key, "Festival de los Faroles")
    "清明节" -> appText(language, "Qingming Festival", "Tết Thanh Minh", key, "Fiesta de Qingming")
    "劳动节" -> appText(language, "Labour Day", "Quốc tế Lao động", key, "Día del Trabajo")
    "端午节" -> appText(language, "Dragon Boat Festival", "Tết Đoan Ngọ", key, "Festival del Bote del Dragón")
    "七夕" -> appText(language, "Qixi Festival", "Lễ Thất Tịch", key, "Festival de Qixi")
    "中秋节" -> appText(language, "Mid-Autumn Festival", "Tết Trung Thu", key, "Festival del Medio Otoño")
    "重阳节" -> appText(language, "Double Ninth Festival", "Tết Trùng Dương", key, "Fiesta del Doble Nueve")
    "腊八节" -> appText(language, "Laba Festival", "Lễ Lạp Bát", key, "Festival de Laba")
    "国庆节" -> appText(language, "China National Day", "Quốc khánh Trung Quốc", key, "Día Nacional de China")
    else -> null
}

internal fun chinaFestivalNote(marker: String?, language: AppLanguage): String? = when (marker) {
    "春节", "除夕" -> appText(language, "Families often gather for a reunion dinner on New Year's Eve.", "Nhiều gia đình quây quần ăn bữa cơm đoàn viên vào đêm giao thừa.", "许多家庭会在除夕团聚吃年夜饭。", "Muchas familias se reúnen para cenar en la víspera del Año Nuevo lunar.")
    "元宵节" -> appText(language, "Lantern displays and sweet rice balls are common customs.", "Ngắm đèn lồng và ăn bánh trôi ngọt là những phong tục phổ biến.", "赏花灯、吃汤圆是常见习俗。", "Es habitual admirar faroles y comer bolitas dulces de arroz.")
    "清明节" -> appText(language, "Many families visit ancestral graves and clear the area around them.", "Nhiều gia đình đi tảo mộ và tưởng nhớ tổ tiên.", "许多家庭会扫墓祭祖。", "Muchas familias visitan y limpian las tumbas de sus antepasados.")
    "端午节" -> appText(language, "Dragon boat races and zongzi are common traditions.", "Đua thuyền rồng và ăn bánh ú là hai tập tục phổ biến.", "赛龙舟、吃粽子是常见习俗。", "Las carreras de botes dragón y los zongzi son tradiciones comunes.")
    "七夕" -> appText(language, "Qixi is associated with the tale of the Cowherd and the Weaver Girl.", "Thất Tịch gắn với chuyện Ngưu Lang và Chức Nữ.", "七夕与牛郎织女的传说有关。", "Qixi se asocia con la leyenda del pastor y la tejedora.")
    "中秋节" -> appText(language, "Families often share mooncakes and admire the full moon.", "Nhiều gia đình cùng ăn bánh trung thu và ngắm trăng.", "许多家庭会一起赏月、分享月饼。", "Muchas familias comparten pasteles de luna y admiran la luna llena.")
    "重阳节" -> appText(language, "Climbing hills and honoring elders are traditional observances.", "Lên cao và bày tỏ lòng kính trọng với người cao tuổi là những tập tục của dịp này.", "登高、敬老是重阳习俗。", "Subir a lugares altos y honrar a los mayores son costumbres de la fiesta.")
    "腊八节" -> appText(language, "Many people eat Laba porridge made with grains and beans.", "Nhiều người ăn cháo Lạp Bát nấu từ ngũ cốc và đậu.", "许多人会吃用谷物和豆类熬成的腊八粥。", "Muchas personas comen gachas de Laba hechas con cereales y legumbres.")
    else -> null
}

internal fun chinaScheduleLabel(makeup: Boolean, language: AppLanguage): String =
    if (makeup) appText(language, "Make-up workday", "Ngày làm bù", "调休上班", "Día laborable compensatorio")
    else appText(language, "Holiday break", "Ngày nghỉ lễ", "放假", "Día de descanso")

internal fun chinaScheduleUnavailable(year: Int, language: AppLanguage): String? =
    if (year == ChinaHolidaySchedule.YEAR) null else appText(language,
        "Official holiday schedule for $year is unavailable in PureHub.",
        "PureHub chưa có lịch nghỉ chính thức năm $year.",
        "PureHub 暂无 ${year} 年官方放假安排。",
        "PureHub aún no tiene el calendario oficial de festivos de $year.")
