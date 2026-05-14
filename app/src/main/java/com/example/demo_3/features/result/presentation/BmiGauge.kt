package com.example.demo_3.features.result.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.demo_3.core.domain.model.*
import com.example.demo_3.core.domain.util.BmiClassifier

/**
 * BMI 仪表盘 - 严格 8 段(成人)或 4 段(儿童)
 */
@Composable
fun BmiGauge(
    bmi: Float,
    age: Int,
    gender: Gender,
    modifier: Modifier = Modifier
) {
    val angleAnim = remember { Animatable(0f) }
    val isAdult = age >= 21
    
    // 计算指针角度 (0° ~ 180°)
    val targetAngle = if (isAdult) {
        // 成人 8 段，范围 15 ~ 41 (PRD: 15.6-40.3)
        // 映射逻辑：15 -> 0°, 41 -> 180°
        ((bmi - 15f) / (41f - 15f) * 180f).coerceIn(0f, 180f)
    } else {
        // 儿童 4 段，基于对应年龄段的 gaugeMin 和 gaugeMax
        val thresholds = BmiClassifier.getChildThresholds(age, gender)
        ((bmi - thresholds.gaugeMin) / (thresholds.gaugeMax - thresholds.gaugeMin) * 180f).coerceIn(0f, 180f)
    }

    LaunchedEffect(targetAngle) {
        angleAnim.animateTo(
            targetValue = targetAngle,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    Canvas(modifier = modifier.aspectRatio(2f)) {
        val width = size.width
        val height = size.height
        val strokeWidth = 24.dp.toPx()
        val radius = width / 2 - strokeWidth

        if (isAdult) {
            val sweep = 180f / 8f
            AdultBmiCategory.entries.forEachIndexed { index, category ->
                drawArc(
                    color = category.color,
                    startAngle = 180f + index * sweep,
                    sweepAngle = sweep - 1f,
                    useCenter = false,
                    topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
            }
        } else {
            val sweep = 180f / 4f
            ChildBmiCategory.entries.forEachIndexed { index, category ->
                drawArc(
                    color = category.color,
                    startAngle = 180f + index * sweep,
                    sweepAngle = sweep - 1f,
                    useCenter = false,
                    topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
            }
        }

        // 绘制指针 (从底部中心向外绘制)
        rotate(degrees = angleAnim.value, pivot = Offset(width / 2, height)) {
            drawLine(
                color = Color(0xFF333333),
                start = Offset(width / 2, height),
                end = Offset(strokeWidth * 1.5f, height),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
