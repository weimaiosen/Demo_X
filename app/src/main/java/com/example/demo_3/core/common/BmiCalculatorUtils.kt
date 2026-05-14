package com.example.demo_3.core.common

import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt

object BmiCalculatorUtils {

    const val LB_TO_KG = 0.45359237f
    const val FT_TO_CM = 30.48f
    const val IN_TO_CM = 2.54f

    /**
     * 1. kg + cm: weight / (height * 0.01).pow(2)
     */
    fun calculateBmiMetric(weightKg: Float, heightCm: Float): Float {
        if (heightCm == 0f) return 0f
        val bmi = weightKg / (heightCm * 0.01f).pow(2)
        return formatToTwoDecimals(bmi)
    }

    /**
     * 2. lb + ft-in: weight_lb / (12 * ft + inch).pow(2) * 703
     */
    fun calculateBmiImperial(weightLb: Float, feet: Int, inches: Float): Float {
        val totalInches = (feet * 12f) + inches
        if (totalInches == 0f) return 0f
        val bmi = (weightLb / totalInches.pow(2)) * 703
        return formatToTwoDecimals(bmi)
    }

    /**
     * 3. kg + ft-in: Convert to Metric then calculate
     */
    fun calculateBmiKgFtIn(weightKg: Float, feet: Int, inches: Float): Float {
        val heightCm = ftInToCm(feet, inches)
        return calculateBmiMetric(weightKg, heightCm)
    }

    /**
     * 4. lb + cm: Convert to Metric then calculate
     */
    fun calculateBmiLbCm(weightLb: Float, heightCm: Float): Float {
        val weightKg = lbToKg(weightLb)
        return calculateBmiMetric(weightKg, heightCm)
    }

    private fun formatToTwoDecimals(value: Float): Float {
        return String.format(Locale.US, "%.2f", value).toFloat()
    }

    // Conversion helpers
    fun lbToKg(lb: Float): Float = lb * LB_TO_KG
    fun kgToLb(kg: Float): Float = kg / LB_TO_KG
    
    fun ftInToCm(ft: Int, inch: Float): Float = (ft * FT_TO_CM) + (inch * IN_TO_CM)
    fun cmToFtIn(cm: Float): Pair<Int, Float> {
        val totalInches = cm / IN_TO_CM
        val feet = (totalInches / 12f).toInt()
        val inches = totalInches % 12f
        return Pair(feet, inches)
    }

    fun formatWeight(weight: Float): String = String.format(Locale.US, "%.2f", weight)
    fun formatHeightCm(cm: Float): String = String.format(Locale.US, "%.1f", cm)
    fun formatInches(inches: Float): String = String.format(Locale.US, "%.0f", inches)
}
