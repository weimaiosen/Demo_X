package com.example.demo_3.domain.usecase

import com.example.demo_3.domain.model.BmiCategory
import javax.inject.Inject

/**
 * BMI 分类器
 */
class ClassifyBMIUseCase @Inject constructor() {

    operator fun invoke(bmi: Float): BmiCategory {
        return when {
            bmi < BmiConstants.BMI_UNDERWEIGHT -> BmiCategory.UNDERWEIGHT
            bmi < BmiConstants.BMI_NORMAL_MAX + 0.1f -> BmiCategory.NORMAL
            bmi < BmiConstants.BMI_OVERWEIGHT_MAX + 0.1f -> BmiCategory.OVERWEIGHT
            bmi < BmiConstants.BMI_OBESE_CLASS_1_MAX + 0.1f -> BmiCategory.OBESE_CLASS_1
            bmi < BmiConstants.BMI_OBESE_CLASS_2_MAX + 0.1f -> BmiCategory.OBESE_CLASS_2
            else -> BmiCategory.OBESE_CLASS_3
        }
    }
}
