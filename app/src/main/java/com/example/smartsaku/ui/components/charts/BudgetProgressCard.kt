package com.example.smartsaku.ui.components.charts

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartsaku.domain.model.BudgetAllocation
import com.example.smartsaku.domain.model.BudgetStatus
import com.example.smartsaku.domain.model.BudgetType
import kotlin.math.min

@Composable
fun BudgetProgressCard(
    budgetAllocation: BudgetAllocation,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = min(budgetAllocation.percentage.toFloat(), 1f),
        animationSpec = tween(durationMillis = 1000, easing = EaseOutCubic),
        label = "budget_progress"
    )

    val statusColor = when (budgetAllocation.status) {
        BudgetStatus.GOOD -> Color(0xFF4CAF50)
        BudgetStatus.WARNING -> Color(0xFFFFC107)
        BudgetStatus.NEAR_LIMIT -> Color(0xFFFF9800)
        BudgetStatus.OVER_BUDGET -> Color(0xFFE53E3E)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = budgetAllocation.budgetType.displayName,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Circular Progress
            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircularProgress(
                        progress = animatedProgress,
                        color = statusColor,
                        backgroundColor = Color.Gray.copy(alpha = 0.2f)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${(budgetAllocation.percentage * 100).toInt()}%",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = statusColor
                    )
                    Text(
                        text = "digunakan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Budget Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BudgetDetailItem(
                    label = "Anggaran",
                    value = "Rp ${String.format("%,.0f", budgetAllocation.allocated)}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                BudgetDetailItem(
                    label = "Terpakai",
                    value = "Rp ${String.format("%,.0f", budgetAllocation.spent)}",
                    color = statusColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Remaining amount
            val remainingText = if (budgetAllocation.isOverBudget) {
                "Rp ${String.format("%,.0f", -budgetAllocation.remaining)} melebihi"
            } else {
                "Rp ${String.format("%,.0f", budgetAllocation.remaining)} tersisa"
            }

            Text(
                text = remainingText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = if (budgetAllocation.isOverBudget) Color(0xFFE53E3E) else Color(0xFF4CAF50)
            )

            // Status indicator
            Spacer(modifier = Modifier.height(8.dp))

            val statusText = when (budgetAllocation.status) {
                BudgetStatus.GOOD -> "Terkendali"
                BudgetStatus.WARNING -> "Perhatian"
                BudgetStatus.NEAR_LIMIT -> "Mendekati Batas"
                BudgetStatus.OVER_BUDGET -> "Melebihi Anggaran"
            }

            Surface(
                color = statusColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun BudgetDetailItem(
    label: String,
    value: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium
            ),
            color = color
        )
    }
}

private fun DrawScope.drawCircularProgress(
    progress: Float,
    color: Color,
    backgroundColor: Color,
    strokeWidth: Float = 12.dp.toPx()
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension / 2f - strokeWidth / 2f

    // Background circle
    drawCircle(
        color = backgroundColor,
        radius = radius,
        center = center,
        style = Stroke(width = strokeWidth)
    )

    // Progress arc
    drawArc(
        color = color,
        startAngle = -90f,
        sweepAngle = 360f * progress,
        useCenter = false,
        topLeft = Offset(
            center.x - radius,
            center.y - radius
        ),
        size = Size(radius * 2, radius * 2),
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round
        )
    )
}