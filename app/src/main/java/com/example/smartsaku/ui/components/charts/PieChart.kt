package com.example.smartsaku.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartsaku.domain.model.PieChartData
import com.example.smartsaku.ui.theme.getCategoryColor
import kotlin.math.*

@Composable
fun PieChart(
    data: List<PieChartData>,
    modifier: Modifier = Modifier,
    centerTitle: String = "Total",
    centerValue: String = "",
    showLegend: Boolean = true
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

    val total = data.sumOf { it.value }

    // Apply theme-adaptive colors to data
    val themedData = data.map { item ->
        item.copy(color = getCategoryColor(item.label))
    }

    val dataWithAngles = remember(themedData) {
        var startAngle = -90f
        themedData.map { item ->
            val sweepAngle = (item.value / total * 360f).toFloat()
            val result = item to (startAngle to sweepAngle)
            startAngle += sweepAngle
            result
        }
    }

    // Get theme-aware colors outside Canvas scope
    val centerCircleColor = MaterialTheme.colorScheme.surface

    Column(modifier = modifier) {
        // Pie Chart
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val radius = size.minDimension / 2f * 0.8f
                val center = Offset(size.width / 2f, size.height / 2f)

                dataWithAngles.forEach { (data, angles) ->
                    val (startAngle, sweepAngle) = angles
                    drawArc(
                        color = data.color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        topLeft = Offset(
                            center.x - radius,
                            center.y - radius
                        ),
                        size = Size(radius * 2, radius * 2)
                    )
                }

                // Draw center circle for donut effect - use theme-aware background
                drawCircle(
                    color = centerCircleColor,
                    radius = radius * 0.5f,
                    center = center
                )
            }

            // Center text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = centerTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (centerValue.isNotEmpty()) {
                    Text(
                        text = centerValue,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Legend
        if (showLegend) {
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(themedData) { item ->
                    LegendItem(
                        color = item.color,
                        label = item.label,
                        value = item.value,
                        percentage = (item.value / total * 100).toInt()
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    value: Double,
    percentage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .then(
                        Modifier.fillMaxSize()
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = color)
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "Rp ${String.format("%,.0f", value)}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}