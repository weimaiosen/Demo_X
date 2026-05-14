package com.example.demo_3.core.domain.model

import androidx.compose.ui.graphics.Color

/**
 * 性别枚举
 */
enum class Gender { MALE, FEMALE }

/**
 * 单位系统
 */
enum class UnitSystem { METRIC, IMPERIAL }

/**
 * BMI 分类接口，统一成人和儿童分类
 */
interface BmiCategory {
    val label: String
    val color: Color
    val description: String
}

/**
 * 成人 BMI 分类 (21岁及以上)
 * 严格遵循 PRD 的 8 段逻辑
 */
enum class AdultBmiCategory(
    override val label: String,
    val rangeLabel: String,
    override val color: Color,
    val minBmi: Float,
    val maxBmi: Float,
    override val description: String
) : BmiCategory {
    VERY_SEVERELY_UNDERWEIGHT(
        "Very Severely Underweight", "< 16.0", Color(0xFF42A5F5), 0f, 16.0f,
        "A BMI of less than 16.0 indicates very severe underweight, which may lead to serious health issues. Please consult a professional."
    ),
    SEVERELY_UNDERWEIGHT(
        "Severely Underweight", "16.0 - 16.9", Color(0xFF29B6F6), 16.0f, 17.0f,
        "A BMI of 16.0-16.9 is considered severely underweight. It is recommended to seek nutritional guidance."
    ),
    UNDERWEIGHT(
        "Underweight", "17.0 - 18.4", Color(0xFF26C6DA), 17.0f, 18.5f,
        "A BMI of 17.0-18.4 indicates you are underweight. You might need to increase your calorie intake with healthy foods."
    ),
    NORMAL(
        "Normal", "18.5 - 24.9", Color(0xFF66BB6A), 18.5f, 25.0f,
        "Congratulations! You're in a great place now. Keep up your healthy habits to maintain your healthy weight"
    ),
    OVERWEIGHT(
        "Overweight", "25.0 - 29.9", Color(0xFFFFEE58), 25.0f, 30.0f,
        "A BMI of 25.0-29.9 is considered overweight. Physical activity and a balanced diet can help reach a healthy range."
    ),
    OBESE_CLASS_I(
        "Obese Class I", "30.0 - 34.9", Color(0xFFFFCA28), 30.0f, 35.0f,
        "A BMI of 30.0-34.9 is categorized as Obese Class I. It's important to monitor your health and consult a doctor."
    ),
    OBESE_CLASS_II(
        "Obese Class II", "35.0 - 39.9", Color(0xFFFFA726), 35.0f, 40.0f,
        "A BMI of 35.0-40.0 is Obese Class II. Significant lifestyle changes are often recommended to reduce health risks."
    ),
    OBESE_CLASS_III(
        "Obese Class III", "≥ 40.0", Color(0xFFEF5350), 40.0f, 100f,
        "A BMI over 40.0 is Obese Class III. This condition carries high health risks. Professional medical advice is essential."
    );

    companion object {
        fun fromBmi(bmi: Float): AdultBmiCategory {
            return entries.find { bmi >= it.minBmi && bmi < it.maxBmi } 
                ?: if (bmi >= 40f) OBESE_CLASS_III else VERY_SEVERELY_UNDERWEIGHT
        }
    }
}

/**
 * 儿童 BMI 分类 (2-20岁)
 * 严格 4 段色轮
 */
enum class ChildBmiCategory(
    override val label: String,
    override val color: Color,
    override val description: String
) : BmiCategory {
    UNDERWEIGHT("Underweight", Color(0xFF42A5F5), "Less than the 5th percentile for age and sex."),
    NORMAL("Normal", Color(0xFF66BB6A), "5th percentile to less than the 85th percentile."),
    OVERWEIGHT("Overweight", Color(0xFFFFEE58), "85th percentile to less than the 95th percentile."),
    OBESE("Obese", Color(0xFFEF5350), "95th percentile or greater.");
}

/**
 * 儿童 BMI 对照数据项
 */
data class ChildThresholds(
    val underweightMax: Float,
    val normalMax: Float,
    val overweightMax: Float,
    val gaugeMin: Float,
    val gaugeMax: Float
)
