package com.example.smartsaku.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartsaku.R
import com.example.smartsaku.domain.model.PieChartData
import java.text.NumberFormat
import java.util.Locale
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

    // Purple monotone color scheme - different shades of purple
    val purpleColors = listOf(
        colorResource(R.color.primary_700),     // Darkest purple
        colorResource(R.color.primary_600),     // Dark purple
        colorResource(R.color.primary_500),     // Medium purple
        colorResource(R.color.primary_400),     // Light purple
        colorResource(R.color.primary_300),     // Very light purple
        colorResource(R.color.primary_200),     // Lightest purple
        colorResource(R.color.primary_800),     // Extra dark purple
        colorResource(R.color.primary_100),     // Ultra light purple
        colorResource(R.color.primary_900),     // Deepest purple
    )

    // Apply purple monotone colors to data
    val themedData = data.mapIndexed { index, item ->
        item.copy(color = purpleColors[index % purpleColors.size])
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

    val centerCircleColor = MaterialTheme.colorScheme.surface

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(300.dp)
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

                // Draw dividers between segments
                dataWithAngles.forEach { (_, angles) ->
                    val (startAngle, _) = angles
                    val angleRad = Math.toRadians(startAngle.toDouble())
                    val innerRadius = radius * 0.5f // Inner circle radius
                    val outerRadius = radius

                    val innerX = center.x + (innerRadius * cos(angleRad)).toFloat()
                    val innerY = center.y + (innerRadius * sin(angleRad)).toFloat()
                    val outerX = center.x + (outerRadius * cos(angleRad)).toFloat()
                    val outerY = center.y + (outerRadius * sin(angleRad)).toFloat()

                    drawLine(
                        color = centerCircleColor,
                        start = Offset(innerX, innerY),
                        end = Offset(outerX, outerY),
                        strokeWidth = 3.dp.toPx()
                    )
                }

                // Draw center circle for donut effect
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
    }
}

@Composable
private fun EmptyChart(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.card_background)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Tidak ada data untuk ditampilkan",
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.text_secondary)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdown(
    categories: List<String>,
    selectedIndex: Int,
    colors: List<Color>,
    onSelectionChanged: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.width(150.dp)
    ) {
        OutlinedTextField(
            value = categories.getOrNull(selectedIndex) ?: "",
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown"
                )
            },
            leadingIcon = {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            color = colors.getOrNull(selectedIndex) ?: Color.Gray,
                            shape = CircleShape
                        )
                )
            },
            textStyle = MaterialTheme.typography.bodySmall,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colorResource(R.color.primary_600),
                unfocusedBorderColor = colorResource(R.color.card_stroke)
            ),
            modifier = Modifier
                .menuAnchor(type = MenuAnchorType.PrimaryNotEditable)
                .height(36.dp)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            categories.forEachIndexed { index, category ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(
                                        color = colors[index],
                                        shape = CircleShape
                                    )
                            )
                            Text(
                                text = category,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    },
                    onClick = {
                        onSelectionChanged(index)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun InteractivePieChart(
    dataWithAngles: List<Triple<Int, PieChartData, Pair<Float, Float>>>,
    selectedIndex: Int,
    total: Double,
    centerTitle: String,
    onSegmentClick: (Int) -> Unit
) {
    val selectedData = dataWithAngles.find { it.first == selectedIndex }?.second
    val centerCircleColor = colorResource(R.color.card_background)

    Box(
        modifier = Modifier
            .size(300.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val radius = size.minDimension / 2f * 0.8f
            val center = Offset(size.width / 2f, size.height / 2f)
            val innerRadius = radius * 0.6f // Create donut hole

            dataWithAngles.forEach { (index, data, angles) ->
                val (startAngle, sweepAngle) = angles
                val isSelected = index == selectedIndex
                val segmentRadius = if (isSelected) radius + 8.dp.toPx() else radius

                // Draw filled pie segment (not just stroke)
                drawArc(
                    color = data.color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                    topLeft = Offset(
                        center.x - segmentRadius,
                        center.y - segmentRadius
                    ),
                    size = Size(segmentRadius * 2, segmentRadius * 2)
                )

                // Draw outer highlight ring for selected segment
                if (isSelected) {
                    drawArc(
                        color = data.color.copy(alpha = 0.4f),
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        topLeft = Offset(
                            center.x - (segmentRadius + 15.dp.toPx()),
                            center.y - (segmentRadius + 15.dp.toPx())
                        ),
                        size = Size((segmentRadius + 15.dp.toPx()) * 2, (segmentRadius + 15.dp.toPx()) * 2)
                    )
                }

                // Add segment dividers (white lines)
                val angleRad = Math.toRadians(startAngle.toDouble())
                val innerX = center.x + (innerRadius * cos(angleRad)).toFloat()
                val innerY = center.y + (innerRadius * sin(angleRad)).toFloat()
                val outerX = center.x + ((if (isSelected) segmentRadius else radius) * cos(angleRad)).toFloat()
                val outerY = center.y + ((if (isSelected) segmentRadius else radius) * sin(angleRad)).toFloat()

                drawLine(
                    color = centerCircleColor,
                    start = Offset(innerX, innerY),
                    end = Offset(outerX, outerY),
                    strokeWidth = 3.dp.toPx()
                )
            }

            // Draw center circle for donut effect
            drawCircle(
                color = centerCircleColor,
                radius = innerRadius,
                center = center
            )
        }

        // Center content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = selectedData?.let {
                    NumberFormat.getNumberInstance(Locale.getDefault()).format(it.value.toInt())
                } ?: NumberFormat.getNumberInstance(Locale.getDefault()).format(total.toInt()),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.text_primary)
            )
            Text(
                text = selectedData?.label ?: centerTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.text_secondary)
            )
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