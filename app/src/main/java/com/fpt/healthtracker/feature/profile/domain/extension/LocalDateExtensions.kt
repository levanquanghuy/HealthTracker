package com.fpt.healthtracker.feature.profile.domain.extension

import java.time.LocalDate
import java.time.Period

fun LocalDate.ageAt(
    currentDate: LocalDate = LocalDate.now()
): Int {
    require(!this.isAfter(currentDate)) {
        "Ngày sinh không được nằm trong tương lai"
    }

    return Period.between(this, currentDate).years
}