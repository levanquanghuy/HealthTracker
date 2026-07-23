package com.fpt.healthtracker.core.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private const val COMPACT_DAY_MONTH_PATTERN = "dd/MM"

fun LocalDate.formatLocalizedDate(
    locale: Locale,
    style: FormatStyle = FormatStyle.FULL,
    capitalizeFirstLetter: Boolean = false
): String {
    val formattedDate = format(
        DateTimeFormatter
            .ofLocalizedDate(style)
            .withLocale(locale)
    )

    if (!capitalizeFirstLetter) return formattedDate

    return formattedDate.replaceFirstChar { character ->
        if (character.isLowerCase()) {
            character.titlecase(locale)
        } else {
            character.toString()
        }
    }
}

fun LocalDate.formatCompactDayMonth(locale: Locale): String =
    format(
        DateTimeFormatter.ofPattern(
            COMPACT_DAY_MONTH_PATTERN,
            locale
        )
    )
