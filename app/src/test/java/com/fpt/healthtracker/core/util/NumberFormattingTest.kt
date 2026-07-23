package com.fpt.healthtracker.core.util

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class NumberFormattingTest {

    @Test
    fun formatDecimal_respectsFractionDigitConfiguration() {
        assertEquals(
            "25.0",
            formatDecimal(
                value = 25.0,
                minimumFractionDigits = 1,
                locale = Locale.US
            )
        )
        assertEquals(
            "2.3",
            formatDecimal(
                value = 2.25,
                locale = Locale.US
            )
        )
    }
}
