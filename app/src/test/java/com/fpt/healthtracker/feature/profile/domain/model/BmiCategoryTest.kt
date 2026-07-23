package com.fpt.healthtracker.feature.profile.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BmiCategoryTest {

    @Test
    fun from_mapsBoundaryValuesToExpectedCategories() {
        assertEquals(
            BmiCategory.UNDERWEIGHT,
            BmiCategory.from(18.49)
        )
        assertEquals(
            BmiCategory.NORMAL,
            BmiCategory.from(18.5)
        )
        assertEquals(
            BmiCategory.OVERWEIGHT,
            BmiCategory.from(25.0)
        )
        assertEquals(
            BmiCategory.OBESE,
            BmiCategory.from(30.0)
        )
    }
}
