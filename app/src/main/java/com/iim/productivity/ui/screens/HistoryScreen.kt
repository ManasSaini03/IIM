package com.iim.productivity.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.iim.productivity.data.SyncStatus
import com.iim.productivity.ui.components.IIMTopBar
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    syncStatus: SyncStatus,
    onSyncNow: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            IIMTopBar(
                syncStatus = syncStatus,
                onSyncNow = onSyncNow
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.activities.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No activities yet",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Add an activity on the Today tab to see your history here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Text(
                    text = "Activity",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(state.activities, key = { it.id }) { activity ->
                        val label = if (activity.isActive) {
                            activity.name
                        } else {
                            "${activity.name} (Inactive)"
                        }
                        FilterChip(
                            selected = state.selectedActivity?.id == activity.id,
                            onClick = { viewModel.selectActivity(activity.id) },
                            label = { Text(label) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HistoryPeriod.entries.forEach { period ->
                        FilterChip(
                            selected = state.selectedPeriod == period,
                            onClick = { viewModel.selectPeriod(period) },
                            label = { Text(period.label) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                StatsSummaryCard(state = state)

                LineGraphCard(state = state)
            }
        }
    }
}

@Composable
private fun StatsSummaryCard(state: HistoryUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatItem(
                label = "Total (${state.selectedPeriod.label})",
                value = formatMinutes(state.totalMinutes)
            )
            StatItem(
                label = "Avg / day",
                value = formatMinutes(state.averageMinutesPerDay)
            )
            StatItem(
                label = "Daily goal",
                value = formatMinutes(state.goalMinutesPerDay)
            )
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LineGraphCard(state: HistoryUiState) {
    val points = state.points
    if (points.isEmpty()) return

    val maxLogged = points.maxOfOrNull { it.minutes } ?: 0
    val rawMax = maxOf(60, maxLogged, state.goalMinutesPerDay)
    val maxY = ((rawMax + 59) / 60) * 60 // Round up to nearest hour

    val lineColor = MaterialTheme.colorScheme.primary
    val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    val goalColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

    val dateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
    val startLabel = points.first().date.format(dateFormatter)
    val endLabel = points.last().date.format(dateFormatter)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.selectedActivity?.name ?: "",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (state.goalMinutesPerDay > 0) {
                    Text(
                        text = "Goal: ${formatMinutes(state.goalMinutesPerDay)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = goalColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .height(200.dp)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = formatMinutes(maxY),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatMinutes(maxY / 2),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "0m",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(200.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        val topPad = 8.dp.toPx()
                        val bottomPad = 8.dp.toPx()
                        val usableHeight = (height - topPad - bottomPad).coerceAtLeast(1f)

                        fun yForMinutes(mins: Int): Float {
                            val ratio = (mins.toFloat() / maxY.toFloat()).coerceIn(0f, 1f)
                            return topPad + usableHeight * (1f - ratio)
                        }

                        // Horizontal gridlines (top, mid, bottom)
                        listOf(0, maxY / 2, maxY).forEach { gridVal ->
                            val y = yForMinutes(gridVal)
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Daily goal dashed line
                        if (state.goalMinutesPerDay > 0) {
                            val goalY = yForMinutes(state.goalMinutesPerDay)
                            drawLine(
                                color = goalColor,
                                start = Offset(0f, goalY),
                                end = Offset(width, goalY),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                            )
                        }

                        val count = points.size
                        val stepX = if (count > 1) width / (count - 1) else 0f

                        val linePath = Path()
                        val areaPath = Path()
                        val coordinates = points.mapIndexed { index, point ->
                            val x = if (count > 1) index * stepX else width / 2f
                            val y = yForMinutes(point.minutes)
                            Offset(x, y)
                        }

                        coordinates.forEachIndexed { index, pt ->
                            if (index == 0) {
                                linePath.moveTo(pt.x, pt.y)
                                areaPath.moveTo(pt.x, yForMinutes(0))
                                areaPath.lineTo(pt.x, pt.y)
                            } else {
                                linePath.lineTo(pt.x, pt.y)
                                areaPath.lineTo(pt.x, pt.y)
                            }
                        }

                        if (coordinates.isNotEmpty()) {
                            areaPath.lineTo(coordinates.last().x, yForMinutes(0))
                            areaPath.close()
                            drawPath(path = areaPath, color = fillColor)
                            drawPath(
                                path = linePath,
                                color = lineColor,
                                style = Stroke(
                                    width = 2.5.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        if (count <= 14) {
                            coordinates.forEach { pt ->
                                drawCircle(
                                    color = lineColor,
                                    radius = 3.5.dp.toPx(),
                                    center = pt
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 36.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = startLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = endLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
