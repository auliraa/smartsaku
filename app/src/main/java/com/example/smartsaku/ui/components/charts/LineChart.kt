package com.example.smartsaku.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartsaku.domain.model.LineChartData
import kotlin.math.max
import kotlin.math.min

@Composable
fun LineChart(
    data: List<LineChartData>,
    modifier: Modifier = Modifier,
    title: String = "",
    lineColor: Color = Color(0xFF2196F3),
    fillColor: Color = Color(0x332196F3),
    showPoints: Boolean = true,
    showGrid: Boolean = true
) {
    if (data.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Tidak ada data untuk ditampilkan",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val sortedData = remember(data) { data.sortedBy { it.date } }
    val maxValue = remember(sortedData) { sortedData.maxOfOrNull { it.value } ?: 0.0 }
    val minValue = remember(sortedData) { sortedData.minOfOrNull { it.value } ?: 0.0 }

    Column(modifier = modifier) {
        if (title.isNotEmpty()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val padding = 40.dp.toPx()
                val chartWidth = size.width - padding * 2
                val chartHeight = size.height - padding * 2

                if (showGrid) {
                    drawGrid(
                        chartWidth = chartWidth,
                        chartHeight = chartHeight,
                        padding = padding,
                        gridColor = Color.Gray.copy(alpha = 0.3f)
                    )
                }

                if (sortedData.size > 1) {
                    val path = Path()
                    val fillPath = Path()
                    val points = mutableListOf<Offset>()

                    // Calculate points
                    sortedData.forEachIndexed { index, dataPoint ->
                        val x = padding + (index.toFloat() / (sortedData.size - 1)) * chartWidth
                        val y = padding + chartHeight - ((dataPoint.value - minValue) / (maxValue - minValue)).toFloat() * chartHeight

                        points.add(Offset(x, y))

                        if (index == 0) {
                            path.moveTo(x, y)
                            fillPath.moveTo(x, y)
                        } else {
                            path.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                    }

                    // Complete fill path
                    if (points.isNotEmpty()) {
                        fillPath.lineTo(points.last().x, padding + chartHeight)
                        fillPath.lineTo(points.first().x, padding + chartHeight)
                        fillPath.close()
                    }

                    // Draw filled area
                    drawPath(
                        path = fillPath,
                        color = fillColor
                    )

                    // Draw line
                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Draw points
                    if (showPoints) {
                        points.forEach { point ->
                            drawCircle(
                                color = lineColor,
                                radius = 4.dp.toPx(),
                                center = point
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 2.dp.toPx(),
                                center = point
                            )
                        }
                    }
                }
            }
        }

        // X-axis labels (simplified - show first, middle, last)
        if (sortedData.size > 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDate(sortedData.first().date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (sortedData.size > 2) {
                    Text(
                        text = formatDate(sortedData[sortedData.size / 2].date),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatDate(sortedData.last().date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun DrawScope.drawGrid(
    chartWidth: Float,
    chartHeight: Float,
    padding: Float,
    gridColor: Color,
    horizontalLines: Int = 5,
    verticalLines: Int = 5
) {
    // Horizontal grid lines
    for (i in 0..horizontalLines) {
        val y = padding + (i.toFloat() / horizontalLines) * chartHeight
        drawLine(
            color = gridColor,
            start = Offset(padding, y),
            end = Offset(padding + chartWidth, y),
            strokeWidth = 1.dp.toPx()
        )
    }

    // Vertical grid lines
    for (i in 0..verticalLines) {
        val x = padding + (i.toFloat() / verticalLines) * chartWidth
        drawLine(
            color = gridColor,
            start = Offset(x, padding),
            end = Offset(x, padding + chartHeight),
            strokeWidth = 1.dp.toPx()
        )
    }
}

private fun formatDate(dateString: String): String {
    return try {
        // Assuming ISO date format, extract day and month
        val parts = dateString.split("-")
        if (parts.size >= 3) {
            "${parts[2]}/${parts[1]}"
        } else {
            dateString
        }
    } catch (e: Exception) {
        dateString
    }
}