package com.example.nutrivision.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutrivision.ui.history.DailyTotal

@Composable
fun HistoryTrendChart(
    stats: List<DailyTotal>,
    goal: Float = 2000f,
    modifier: Modifier = Modifier
) {
    if (stats.isEmpty()) return
    
    val animatedProgress = remember { Animatable(0f) }
    LaunchedEffect(stats) {
        animatedProgress.animateTo(1f, tween(1000))
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val goalColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
    
    Column(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxWidth().height(200.dp)) {
            val width = size.width
            val height = size.height
            val maxCals = stats.maxOfOrNull { it.calories }?.coerceAtLeast(goal + 500f) ?: (goal + 500f)
            
            val points = stats.mapIndexed { index, total ->
                val x = (width / (stats.size - 1)) * index
                val y = height - (total.calories / maxCals) * height * animatedProgress.value
                Offset(x, y)
            }

            // Draw Area Fill
            val areaPath = Path().apply {
                moveTo(0f, height)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(width, height)
                close()
            }
            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.3f), Color.Transparent)
                )
            )

            // Draw Line
            val linePath = Path().apply {
                points.forEachIndexed { index, offset ->
                    if (index == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
                }
            }
            drawPath(
                path = linePath,
                color = primaryColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Draw Data Points
            points.forEach { point ->
                drawCircle(color = Color.White, radius = 4.dp.toPx(), center = point)
                drawCircle(color = primaryColor, radius = 4.dp.toPx(), center = point, style = Stroke(width = 2.dp.toPx()))
            }

            // Draw Goal Line
            val goalY = height - (goal / maxCals) * height
            drawLine(
                color = goalColor,
                start = Offset(0f, goalY),
                end = Offset(width, goalY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            stats.forEach { 
                Text(it.day, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}
