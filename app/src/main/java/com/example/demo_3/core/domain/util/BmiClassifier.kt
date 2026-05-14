package com.example.demo_3.core.domain.util

import com.example.demo_3.core.domain.model.*

/**
 * 根据 PRD 对照表进行精确分类
 */
object BmiClassifier {

    /**
     * 儿童分类表数据 (2-20岁)
     * 格式: 年龄 -> ChildThresholds
     */
    private val FEMALE_CHILD_DATA = mapOf(
        2 to ChildThresholds(14.4f, 18.0f, 19.1f, 13f, 21f),
        3 to ChildThresholds(14.0f, 17.2f, 18.3f, 13f, 20f),
        4 to ChildThresholds(13.7f, 16.8f, 18.0f, 12f, 20f),
        5 to ChildThresholds(13.5f, 16.8f, 18.2f, 12f, 20f),
        6 to ChildThresholds(13.4f, 17.1f, 18.8f, 12f, 21f),
        7 to ChildThresholds(13.4f, 17.6f, 19.6f, 12f, 22f),
        8 to ChildThresholds(13.5f, 18.3f, 20.7f, 12f, 23f),
        9 to ChildThresholds(13.7f, 19.1f, 21.8f, 12f, 24f),
        10 to ChildThresholds(14.0f, 20.0f, 23.0f, 13f, 26f),
        11 to ChildThresholds(14.4f, 20.8f, 24.1f, 13f, 27f),
        12 to ChildThresholds(14.8f, 21.7f, 25.2f, 13f, 28f),
        13 to ChildThresholds(15.3f, 22.5f, 26.3f, 14f, 30f),
        14 to ChildThresholds(15.8f, 23.3f, 27.3f, 14f, 31f),
        15 to ChildThresholds(16.3f, 24.0f, 28.1f, 15f, 32f),
        16 to ChildThresholds(16.8f, 24.6f, 28.9f, 15f, 33f),
        17 to ChildThresholds(17.2f, 25.2f, 29.6f, 16f, 33f),
        18 to ChildThresholds(17.5f, 25.7f, 30.3f, 16f, 34f),
        19 to ChildThresholds(17.8f, 26.1f, 31.0f, 16f, 35f),
        20 to ChildThresholds(17.9f, 26.5f, 31.7f, 17f, 36f)
    )

    private val MALE_CHILD_DATA = mapOf(
        2 to ChildThresholds(14.7f, 18.1f, 19.3f, 13f, 21f),
        3 to ChildThresholds(14.3f, 17.4f, 18.6f, 13f, 20f),
        4 to ChildThresholds(14.0f, 16.9f, 18.2f, 13f, 20f),
        5 to ChildThresholds(13.8f, 16.8f, 18.3f, 12f, 20f),
        6 to ChildThresholds(13.7f, 17.0f, 18.7f, 12f, 21f),
        7 to ChildThresholds(13.7f, 17.4f, 19.2f, 12f, 22f),
        8 to ChildThresholds(13.8f, 17.9f, 20.0f, 12f, 23f),
        9 to ChildThresholds(14.0f, 18.6f, 21.0f, 13f, 24f),
        10 to ChildThresholds(14.2f, 19.3f, 22.1f, 13f, 25f),
        11 to ChildThresholds(14.5f, 20.2f, 23.2f, 13f, 27f),
        12 to ChildThresholds(14.9f, 21.0f, 24.2f, 14f, 28f),
        13 to ChildThresholds(15.4f, 21.8f, 25.2f, 14f, 29f),
        14 to ChildThresholds(16.0f, 22.6f, 26.0f, 15f, 30f),
        15 to ChildThresholds(16.6f, 23.4f, 26.8f, 15f, 31f),
        16 to ChildThresholds(17.1f, 24.2f, 27.6f, 16f, 32f),
        17 to ChildThresholds(17.7f, 24.9f, 28.2f, 16f, 33f),
        18 to ChildThresholds(18.2f, 25.6f, 28.9f, 17f, 34f),
        19 to ChildThresholds(18.7f, 26.4f, 29.6f, 17f, 35f),
        20 to ChildThresholds(19.1f, 27.1f, 30.6f, 18f, 36f)
    )

    fun classify(bmi: Float, age: Int, gender: Gender): BmiCategory {
        return if (age >= 21) {
            AdultBmiCategory.fromBmi(bmi)
        } else {
            val thresholds = getChildThresholds(age, gender)
            when {
                bmi < thresholds.underweightMax -> ChildBmiCategory.UNDERWEIGHT
                bmi < thresholds.normalMax -> ChildBmiCategory.NORMAL
                bmi < thresholds.overweightMax -> ChildBmiCategory.OVERWEIGHT
                else -> ChildBmiCategory.OBESE
            }
        }
    }

    fun getChildThresholds(age: Int, gender: Gender): ChildThresholds {
        val data = if (gender == Gender.FEMALE) FEMALE_CHILD_DATA else MALE_CHILD_DATA
        return data[age] ?: data.values.first()
    }
}
