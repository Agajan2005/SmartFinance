package com.example.smartfinance

import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun balanceCalculation_isCorrect() {
        val incomes = listOf(1500.0, 250.0)
        val expenses = listOf(300.0, 100.0, 45.5)

        val balance = incomes.sum() - expenses.sum()

        assertEquals(1304.5, balance, 0.001)
    }

    @Test
    fun categoryShareAndAngle_isCorrect() {
        val foodExpense = 300.0
        val transportExpense = 100.0
        val totalExpense = foodExpense + transportExpense

        val foodPercent = (foodExpense / totalExpense) * 100.0
        val foodAngle = 360f * (foodExpense / totalExpense).toFloat()

        assertEquals(75.0, foodPercent, 0.01)
        assertEquals(270.0f, foodAngle, 0.1f)
    }

    @Test
    fun subscriptionYearlyForecast_isCorrect() {
        val monthlySubs = listOf(11.99, 15.00, 8.50)
        val monthlyTotal = monthlySubs.sum()
        val yearlyForecast = monthlyTotal * 12

        assertEquals(35.49, monthlyTotal, 0.001)
        assertEquals(425.88, yearlyForecast, 0.001)
    }

    @Test
    fun topExpenseCategory_isDetectedCorrectly() {
        val expensesByCategory = mapOf(
            "Еда" to 420.0,
            "Транспорт" to 95.0,
            "Развлечения" to 180.0
        )

        val topCategory = expensesByCategory.maxByOrNull { it.value }?.key

        assertEquals("Еда", topCategory)
    }
}