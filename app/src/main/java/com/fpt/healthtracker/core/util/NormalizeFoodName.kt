package com.fpt.healthtracker.core.util

import java.text.Normalizer
import java.util.Locale

fun normalizeFoodName(value: String): String {
    return Normalizer
        .normalize(value, Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
        .replace("đ", "d")
        .replace("Đ", "D")
        .lowercase(Locale.getDefault())
        .trim()
}