package com.example.demo_3.domain.usecase

/**
 * BMI 相关物理常数与计算标准
 */
object BmiConstants {
    // 重量换算: 1lb = 0.45359237kg
    const val LB_TO_KG = 0.45359237f
    
    // 长度换算: 1ft = 30.48cm, 1in = 2.54cm
    const val FT_TO_CM = 30.48f
    const val IN_TO_CM = 2.54f
    
    // BMI 分级标准 (成人)
    const val BMI_UNDERWEIGHT = 18.5f
    const val BMI_NORMAL_MAX = 24.9f
    const val BMI_OVERWEIGHT_MAX = 29.9f
    const val BMI_OBESE_CLASS_1_MAX = 34.9f
    const val BMI_OBESE_CLASS_2_MAX = 39.9f
    
    // 理想 BMI 范围用于计算正常体重范围
    const val HEALTHY_BMI_MIN = 18.5f
    const val HEALTHY_BMI_MAX = 24.9f
}
