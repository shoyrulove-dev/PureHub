package com.purehub.app.ui.screens

import com.purehub.app.ui.AppLanguage
import com.purehub.app.ui.appText

internal fun dayOfficerName(index: Int, language: AppLanguage): String = when (language) {
    AppLanguage.Vietnamese -> listOf("Kiến", "Trừ", "Mãn", "Bình", "Định", "Chấp", "Phá", "Nguy", "Thành", "Thu", "Khai", "Bế")[index]
    AppLanguage.Chinese -> listOf("建", "除", "满", "平", "定", "执", "破", "危", "成", "收", "开", "闭")[index]
    AppLanguage.English -> listOf("Establish", "Remove", "Full", "Balance", "Settle", "Hold", "Break", "Danger", "Complete", "Collect", "Open", "Close")[index]
    AppLanguage.Spanish -> listOf("Establecer", "Eliminar", "Plenitud", "Equilibrar", "Fijar", "Mantener", "Romper", "Peligro", "Completar", "Recoger", "Abrir", "Cerrar")[index]
}

internal fun vietnamFestivalNote(marker: String?, language: AppLanguage): String? = when (marker) {
    "Tết Nguyên Đán" -> appText(language,
        "Families often visit relatives, honor ancestors, and exchange wishes for the lunar new year.",
        "Nhiều gia đình sum họp, tưởng nhớ tổ tiên và chúc nhau năm mới.",
        "许多家庭会团聚、祭祖，并互致新春祝福。",
        "Muchas familias se reúnen, honran a sus antepasados e intercambian buenos deseos para el año nuevo lunar.")
    "Giỗ Tổ Hùng Vương" -> appText(language,
        "A day to honor the Hùng Kings. The Hùng Temple in Phú Thọ is a major site of remembrance.",
        "Dịp tưởng nhớ các Vua Hùng. Đền Hùng ở Phú Thọ là nơi tổ chức lễ tưởng niệm lớn.",
        "纪念雄王的日子，富寿省雄王庙是重要的纪念场所。",
        "Se honra a los reyes Hùng. Su templo en Phú Thọ es un lugar importante de conmemoración.")
    "Tết Trung Thu" -> appText(language,
        "Children often carry lanterns, and families share mooncakes around the harvest moon.",
        "Trẻ em thường rước đèn, còn các gia đình cùng thưởng bánh trung thu và ngắm trăng.",
        "孩子们常提灯笼，家人会一起赏月、分享月饼。",
        "Los niños suelen llevar faroles y las familias comparten pasteles de luna mientras contemplan la luna llena.")
    "Tết Đoan Ngọ" -> appText(language,
        "Some families mark the fifth day of the fifth lunar month with seasonal fruit and fermented sticky rice.",
        "Một số gia đình đón mùng 5 tháng 5 âm lịch với trái cây theo mùa và cơm rượu nếp.",
        "一些家庭会在农历五月初五吃时令水果和糯米酒酿。",
        "Algunas familias celebran el quinto día del quinto mes lunar con fruta de temporada y arroz glutinoso fermentado.")
    else -> null
}
