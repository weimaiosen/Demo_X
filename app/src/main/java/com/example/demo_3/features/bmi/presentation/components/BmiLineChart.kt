package com.example.demo_3.features.bmi.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.demo_3.domain.model.BmiRecord

@Composable
fun BmiLineChart(
    records: List<BmiRecord>,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    
    if (records.size < 2) return

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val spacing = width / (records.size - 1)
        
        val maxBmi = records.maxOf { it.bmi }.coerceAtLeast(30f) + 2f
        val minBmi = records.minOf { it.bmi }.coerceAtMost(18f) - 2f
        val range = maxBmi - minBmi

        val points = records.mapIndexed { index, record ->
            Offset(
                x = index * spacing,
                y = height - ((record.bmi - minBmi) / range) * height
            )
        }

        // 绘制渐变填充
        val fillPath = Path().apply {
            moveTo(points.first().x, height)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(points.last().x, height)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(primaryColor.copy(alpha = 0.3f), Color.Transparent)
            )
        )

        // 绘制折线
        val strokePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.forEach { lineTo(it.x, it.y) }
        }
        drawPath(
            path = strokePath,
            color = primaryColor,
            style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round)
        )

        // 绘制圆点
        points.forEach { point ->
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx(),
                center = point
            )
            drawCircle(
                color = primaryColor,
                radius = 4.dp.toPx(),
                center = point,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}
