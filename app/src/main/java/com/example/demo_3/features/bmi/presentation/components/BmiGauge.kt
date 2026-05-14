package com.example.demo_3.features.bmi.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.demo_3.domain.model.BmiCategory
import java.util.Locale

/**
 * 仪表盘区间配置
 */
data class GaugeSegment(
    val category: BmiCategory,
    val minBmi: Float,
    val maxBmi: Float,
    val color: Color,
    val label: String
)

/**
 * 仪表盘核心计算逻辑
 */
object GaugeCalculator {
    const val START_ANGLE = 180f
    const val SWEEP_ANGLE = 180f
    
    const val MIN_DISPLAY_BMI = 15f
    const val MAX_DISPLAY_BMI = 40f

    /**
     * 将 BMI 数值映射到仪表盘角度 (180 -> 360)
     */
    fun getAngleForBmi(bmi: Float): Float {
        val clampedBmi = bmi.coerceIn(MIN_DISPLAY_BMI, MAX_DISPLAY_BMI)
        val progress = (clampedBmi - MIN_DISPLAY_BMI) / (MAX_DISPLAY_BMI - MIN_DISPLAY_BMI)
        return START_ANGLE + (progress * SWEEP_ANGLE)
    }

    /**
     * 获取成人标准区间配置
     */
    fun getAdultSegments(): List<GaugeSegment> = listOf(
        GaugeSegment(BmiCategory.UNDERWEIGHT, 0f, 18.5f, Color(0xFF5BC0DE), "Under"),
        GaugeSegment(BmiCategory.NORMAL, 18.5f, 25f, Color(0xFF5CB85C), "Normal"),
        GaugeSegment(BmiCategory.OVERWEIGHT, 25f, 30f, Color(0xFFF0AD4E), "Over"),
        GaugeSegment(BmiCategory.OBESE_CLASS_1, 30f, 35f, Color(0xFFEE5F5B), "Obese I"),
        GaugeSegment(BmiCategory.OBESE_CLASS_2, 35f, 40f, Color(0xFFBD362F), "Obese II"),
        GaugeSegment(BmiCategory.OBESE_CLASS_3, 40f, 100f, Color(0xFF8B0000), "Obese III")
    )
}

/**
 * 仪表盘主组件
 */
@Composable
fun BmiGauge(
    bmi: Float,
    modifier: Modifier = Modifier,
    thickness: Dp = 20.dp,
    forcedAngle: Float? = null
) {
    val segments = remember { GaugeCalculator.getAdultSegments() }
    val targetAngle = GaugeCalculator.getAngleForBmi(bmi)
    
    val animatedAngle by animateFloatAsState(
        targetValue = forcedAngle ?: targetAngle,
        animationSpec = if (forcedAngle != null) {
            // If forced, we assume the caller handles the animation timing or we use a simple tween
            tween(0) 
        } else {
            spring(
                dampingRatio = 0.5f,
                stiffness = Spring.StiffnessLow
            )
        },
        label = "PointerAnimation"
    )

    Box(modifier = modifier.aspectRatio(2f)) {
        val textMeasurer = rememberTextMeasurer()

        Canvas(modifier = Modifier.fillMaxSize()) {
            val drawThickness = thickness.toPx()
            
            // 1. 绘制分段圆弧
            drawGaugeArcs(segments, drawThickness)
            
            // 2. 绘制中心 BMI 文字
            drawCenterText(bmi, textMeasurer)

            // 3. 绘制指针
            drawPointer(animatedAngle, drawThickness)
        }
    }
}

private fun DrawScope.drawGaugeArcs(segments: List<GaugeSegment>, thickness: Float) {
    val arcSize = Size(size.width - thickness, (size.height * 2) - thickness)
    val topLeft = Offset(thickness / 2f, thickness / 2f)

    segments.forEach { segment ->
        val startAngle = GaugeCalculator.getAngleForBmi(segment.minBmi)
        val endAngle = GaugeCalculator.getAngleForBmi(segment.maxBmi)
        val sweep = endAngle - startAngle

        if (sweep > 0) {
            drawArc(
                color = segment.color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = thickness, cap = StrokeCap.Butt)
            )
        }
    }
}

private fun DrawScope.drawPointer(angle: Float, thickness: Float) {
    val center = Offset(size.width / 2f, size.height)
    val pointerLength = size.height - thickness - 10.dp.toPx()
    
    rotate(degrees = angle + 90f, pivot = center) {
        val path = Path().apply {
            moveTo(center.x, center.y)
            lineTo(center.x - 6.dp.toPx(), center.y)
            lineTo(center.x, center.y - pointerLength)
            lineTo(center.x + 6.dp.toPx(), center.y)
            close()
        }
        drawPath(path, color = Color.DarkGray)
        
        drawCircle(
            color = Color.White,
            radius = 4.dp.toPx(),
            center = center
        )
        drawCircle(
            color = Color.DarkGray,
            radius = 4.dp.toPx(),
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

private fun DrawScope.drawCenterText(bmi: Float, textMeasurer: TextMeasurer) {
    val bmiText = String.format(Locale.US, "%.1f", bmi)
    val textLayoutResult = textMeasurer.measure(
        text = AnnotatedString(bmiText),
        style = TextStyle(
            fontSize = 36.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF333333)
        )
    )
    
    val textOffset = Offset(
        (size.width - textLayoutResult.size.width) / 2f,
        size.height - textLayoutResult.size.height - 5.dp.toPx()
    )
    
    drawText(textLayoutResult, topLeft = textOffset)
}
