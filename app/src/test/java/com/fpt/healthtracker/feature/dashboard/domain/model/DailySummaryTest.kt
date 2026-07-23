package com.fpt.healthtracker.feature.dashboard.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailySummaryTest {

    @Test
    fun remainingCalories_subtractsConsumedAndAddsBurned() {
        val summary = DailySummary(
            date = LocalDate.of(2026, 7, 22),
            targetCalories = 2000.0,
            consumedCalories = 1800.0,
            burnedCalories = 300.0
        )

        assertEquals(1500.0, summary.netCalories, 0.0)
        assertEquals(500.0, summary.remainingCalories, 0.0)
        assertEquals(0.75f, summary.progress, 0.0f)
        assertFalse(summary.isOverTarget)
    }

    @Test
    fun remainingCalories_isNegativeWhenTargetIsExceeded() {
        val summary = DailySummary(
            date = LocalDate.of(2026, 7, 22),
            targetCalories = 2000.0,
            consumedCalories = 2400.0,
            burnedCalories = 100.0
        )

        assertEquals(-300.0, summary.remainingCalories, 0.0)
        assertEquals(1.15f, summary.progress, 0.0f)
        assertTrue(summary.isOverTarget)
    }
}
