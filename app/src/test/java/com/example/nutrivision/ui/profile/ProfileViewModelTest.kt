package com.example.nutrivision.ui.profile

import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileViewModelTest {

    @Test
    fun `bmi calculation is correct`() {
        val state = ProfileUiState(
            weight = "70",
            height = "175"
        )
        // BMI = 70 / (1.75 * 1.75) = 70 / 3.0625 = 22.857...
        assertEquals(22.857f, state.bmi, 0.001f)
        assertEquals("Normal weight", state.bmiCategory)
    }

    @Test
    fun `bmi category is underweight`() {
        val state = ProfileUiState(
            weight = "50",
            height = "180"
        )
        // BMI = 50 / (1.8 * 1.8) = 50 / 3.24 = 15.43...
        assertEquals("Underweight", state.bmiCategory)
    }

    @Test
    fun `bmi category is overweight`() {
        val state = ProfileUiState(
            weight = "90",
            height = "175"
        )
        // BMI = 90 / (1.75 * 1.75) = 90 / 3.0625 = 29.38...
        assertEquals("Overweight", state.bmiCategory)
    }

    @Test
    fun `bmi category is obesity`() {
        val state = ProfileUiState(
            weight = "100",
            height = "170"
        )
        // BMI = 100 / (1.7 * 1.7) = 100 / 2.89 = 34.6...
        assertEquals("Obesity", state.bmiCategory)
    }
}
