package com.example.demo_3.features.charts.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.demo_3.data.local.entity.BmiRecordEntity

@Composable
fun BmiChart(
    records: List<BmiRecordEntity>,
    modifier: Modifier = Modifier
) {
    if (records.isEmpty()) return

    Canvas(modifier = modifier.fillMaxWidth().height(200.dp)) {
        val width = size.width
        val height = size.height
        val maxBmi = records.maxOf { it.bmi }.coerceAtLeast(30f)
        val minBmi = records.minOf { it.bmi }.coerceAtMost(15f)
        val range = (maxBmi - minBmi).coerceAtLeast(1f)

        val points = records.takeLast(7).reversed().mapIndexed { index, record ->
            val x = width - (index * (width / 6f))
            val y = height - ((record.bmi - minBmi) / range * height * 0.75f) - (height * 0.125f)
            Offset(x, y)
        }

        val path = Path().apply {
            points.forEachIndexed { index, offset ->
                if (index == 0) moveTo(offset.x, offset.y)
                else lineTo(offset.x, offset.y)
            }
        }

        drawPath(
            path = path,
            color = Color(0xFF4CAF50),
            style = Stroke(width = 3.dp.toPx())
        )

        points.forEach { offset ->
            drawCircle(
                color = Color(0xFF4CAF50),
                radius = 5.dp.toPx(),
                center = offset
            )
            drawCircle(
                color = Color.White,
                radius = 3.dp.toPx(),
                center = offset
            )
        }
    }
}
