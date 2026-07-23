package com.fpt.healthtracker.core.util

import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

fun formatQuantity(value: Double): String =
    formatDecimal(value = value)

fun formatDecimal(
    value: Double,
    minimumFractionDigits: Int = 0,
    maximumFractionDigits: Int = 1,
    locale: Locale = Locale.getDefault()
): String = NumberFormat.getNumberInstance(locale)
    .apply {
        isGroupingUsed = false
        roundingMode = RoundingMode.HALF_UP
        this.minimumFractionDigits = minimumFractionDigits
        this.maximumFractionDigits = maximumFractionDigits
    }
    .format(value)
