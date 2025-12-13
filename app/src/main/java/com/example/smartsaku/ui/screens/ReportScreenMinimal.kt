package com.example.smartsaku.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.smartsaku.domain.model.*
import com.example.smartsaku.ui.components.charts.PieChart
import com.example.smartsaku.ui.components.charts.LineChart
import com.example.smartsaku.ui.components.charts.BudgetProgressCard

@Composable
fun ReportScreenMinimal(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Test PieChart component
    val testPieChart = remember {
        try {
            val pieData = listOf(
                PieChartData("Test 1", 100.0, Color.Red),
                PieChartData("Test 2", 200.0, Color.Blue)
            )
            "PieChart data created: SUCCESS"
        } catch (e: Exception) {
            "PieChart data ERROR: ${e.message}"
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Testing All Charts Combined",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = testPieChart,
                style = MaterialTheme.typography.bodyMedium
            )

            // Test charts in regular Column instead of LazyColumn
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "PieChart Test",
                    style = MaterialTheme.typography.titleMedium
                )
                PieChart(
                    data = listOf(
                        PieChartData("Makanan", 1000.0, Color(0xFF4CAF50)),
                        PieChartData("Transport", 500.0, Color(0xFF2196F3))
                    ),
                    centerTitle = "Total",
                    centerValue = "Rp 1,500",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "LineChart Test",
                    style = MaterialTheme.typography.titleMedium
                )
                LineChart(
                    data = listOf(
                        LineChartData("2023-12-01", 50000.0),
                        LineChartData("2023-12-02", 75000.0),
                        LineChartData("2023-12-03", 120000.0)
                    ),
                    title = "Daily Spending",
                    lineColor = Color(0xFF2196F3),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(onClick = onBack) {
                Text("Go Back")
            }
        }
    }
}