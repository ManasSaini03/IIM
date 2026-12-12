package com.iim.productivity.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.iim.productivity.data.SyncState
import com.iim.productivity.data.SyncStatus
import com.iim.productivity.data.local.ActivityEntity
import com.iim.productivity.ui.components.IIMTopBar
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private val ActivityColorOptions = listOf(
    0xFF1E88E5L, // Blue
    0xFF3949ABL, // Indigo
    0xFF5E35B1L, // Deep Purple
    0xFF8E24AAL, // Purple
    0xFFD81B60L, // Rose
    0xFFE53935L, // Red
    0xFFF4511EL, // Deep Orange
    0xFFFB8C00L, // Orange
    0xFFD97706L, // Amber
    0xFFC0CA33L, // Lime
    0xFF7CB342L, // Light Green
    0xFF43A047L, // Green
    0xFF00897BL, // Teal
    0xFF00ACC1L, // Cyan
    0xFF039BE5L, // Light Blue
    0xFF546E7AL, // Blue Grey
    0xFF6D4C41L, // Warm Brown
    0xFFEC407AL, // Pink
    0xFF26A69AL, // Mint Teal
    0xFF7E57C2L  // Soft Violet
)

private fun activityColor(activity: ActivityEntity, fallbackIndex: Int): Color {
    val hex = if (activity.colorHex != 0L) {
        activity.colorHex
    } else {
        ActivityColorOptions[fallbackIndex % ActivityColorOptions.size]
    }
    return Color(hex)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    syncStatus: SyncStatus,
    onSyncNow: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showManageDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var editingActivity by remember { mutableStateOf<ActivityEntity?>(null) }
    var loggingItem by remember { mutableStateOf<ActivityWithTodayLog?>(null) }

    Scaffold(
        topBar = {
            IIMTopBar(
                syncStatus = syncStatus,
                onSyncNow = onSyncNow,
                extraActions = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Select date"
                        )
                    }
                    FilledTonalButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.padding(end = 8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add activity",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.isToday) "Today • ${state.dateLabel}" else state.dateLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (state.isToday) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.secondary
                        },
                        fontWeight = FontWeight.Medium
                    )
                    if (!state.isToday) {
                        TextButton(onClick = viewModel::selectToday) {
                            Text("Jump to Today")
                        }
                    }
                }
            }

            if (syncStatus.state == SyncState.ERROR) {
                item {
                    Text(
                        text = syncStatus.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            item {
                PieChart24hCard(state = state)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Activities",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (state.activities.isNotEmpty()) {
                        TextButton(onClick = { showManageDialog = true }) {
                            Text("Manage")
                        }
                    }
                }
            }

            if (state.activities.isEmpty()) {
                item {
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
                                text = "No active activities",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap + Add above to create an activity.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = state.activities,
                    key = { _, item -> item.activity.id }
                ) { index, item ->
                    ActivityRowCard(
                        item = item,
                        color = activityColor(item.activity, index),
                        onLogClick = { loggingItem = item }
                    )
                }
            }

            if (state.inactiveActivities.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Disabled Activities",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                items(
                    items = state.inactiveActivities,
                    key = { "inactive_${it.id}" }
                ) { activity ->
                    DisabledActivityCard(
                        activity = activity,
                        onEnable = { viewModel.reactivateActivity(activity.id) }
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val todayMillis = remember {
            LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val initialMillis = remember(state.selectedDate) {
            state.selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayMillis
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            viewModel.selectDate(picked)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showManageDialog) {
        ManageActivitiesDialog(
            activities = state.activities.map { it.activity },
            onDismiss = { showManageDialog = false },
            onEdit = { activity ->
                showManageDialog = false
                editingActivity = activity
            },
            onDisable = { activity ->
                viewModel.deactivateActivity(activity.id)
            }
        )
    }

    if (showAddDialog) {
        val defaultColor = ActivityColorOptions[state.activities.size % ActivityColorOptions.size]
        ActivityFormDialog(
            title = "New Activity",
            initialName = "",
            initialGoalMinutes = 60,
            initialColorHex = defaultColor,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, goalMinutes, colorHex ->
                viewModel.createActivity(name, goalMinutes, colorHex)
                showAddDialog = false
            }
        )
    }

    editingActivity?.let { activity ->
        val currentHex = if (activity.colorHex != 0L) {
            activity.colorHex
        } else {
            ActivityColorOptions.first()
        }
        ActivityFormDialog(
            title = "Edit Activity",
            initialName = activity.name,
            initialGoalMinutes = activity.goalMinutesPerDay,
            initialColorHex = currentHex,
            onDismiss = { editingActivity = null },
            onConfirm = { name, goalMinutes, colorHex ->
                viewModel.updateActivity(activity, name, goalMinutes, colorHex)
                editingActivity = null
            }
        )
    }

    loggingItem?.let { item ->
        LogMinutesDialog(
            activityName = item.activity.name,
            currentMinutes = item.loggedMinutes,
            onDismiss = { loggingItem = null },
            onSave = { minutes ->
                viewModel.setLoggedMinutes(item.activity.id, minutes)
                loggingItem = null
            }
        )
    }
}

private data class PieSlice(
    val label: String,
    val minutes: Int,
    val color: Color
)

@Composable
private fun PieChart24hCard(state: TodayUiState) {
    val unloggedColor = MaterialTheme.colorScheme.surfaceVariant
    val slices = buildList {
        state.activities.forEachIndexed { index, item ->
            if (item.loggedMinutes > 0) {
                add(
                    PieSlice(
                        label = item.activity.name,
                        minutes = item.loggedMinutes,
                        color = activityColor(item.activity, index)
                    )
                )
            }
        }
        if (state.unloggedMinutes > 0) {
            add(
                PieSlice(
                    label = "Unlogged",
                    minutes = state.unloggedMinutes,
                    color = unloggedColor
                )
            )
        }
    }

    val totalForChart = maxOf(TodayUiState.MINUTES_IN_DAY, state.totalLoggedMinutes).toFloat()

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "24-Hour Overview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Logged: ${formatMinutes(state.totalLoggedMinutes)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(180.dp)) {
                    val strokeWidth = 28.dp.toPx()
                    val halfStroke = strokeWidth / 2f
                    val arcSize = Size(
                        width = size.width - strokeWidth,
                        height = size.height - strokeWidth
                    )
                    var startAngle = -90f
                    slices.forEach { slice ->
                        val sweep = (slice.minutes / totalForChart) * 360f
                        if (sweep > 0f) {
                            drawArc(
                                color = slice.color,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = Offset(halfStroke, halfStroke),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                            startAngle += sweep
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatMinutes(state.totalLoggedMinutes),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "of 24h",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                slices.forEach { slice ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(slice.color)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${slice.label}: ${formatMinutes(slice.minutes)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityRowCard(
    item: ActivityWithTodayLog,
    color: Color,
    onLogClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onLogClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(color)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.activity.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Logged: ${formatMinutes(item.loggedMinutes)} • Goal: ${formatMinutes(item.activity.goalMinutesPerDay)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DisabledActivityCard(
    activity: ActivityEntity,
    onEnable: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Goal: ${formatMinutes(activity.goalMinutesPerDay)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onEnable) {
                Text("Enable")
            }
        }
    }
}

@Composable
private fun ManageActivitiesDialog(
    activities: List<ActivityEntity>,
    onDismiss: () -> Unit,
    onEdit: (ActivityEntity) -> Unit,
    onDisable: (ActivityEntity) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage Activities") },
        text = {
            if (activities.isEmpty()) {
                Text("No active activities.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activities.forEach { activity ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activity.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Goal: ${formatMinutes(activity.goalMinutesPerDay)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onEdit(activity) }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit ${activity.name}"
                                )
                            }
                            IconButton(onClick = { onDisable(activity) }) {
                                Icon(
                                    imageVector = Icons.Default.VisibilityOff,
                                    contentDescription = "Disable ${activity.name}"
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun HoursMinutesFields(
    hoursText: String,
    onHoursChange: (String) -> Unit,
    minutesText: String,
    onMinutesChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = hoursText,
            onValueChange = { input ->
                if (input.all { it.isDigit() }) {
                    onHoursChange(input)
                }
            },
            label = { Text("Hours") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )

        OutlinedTextField(
            value = minutesText,
            onValueChange = { input ->
                if (input.all { it.isDigit() }) {
                    onMinutesChange(input)
                }
            },
            label = { Text("Minutes") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun combineHoursAndMinutes(hoursText: String, minutesText: String): Int {
    val h = hoursText.toIntOrNull() ?: 0
    val m = minutesText.toIntOrNull() ?: 0
    return ((h * 60) + m).coerceIn(0, 1440)
}

@Composable
private fun ActivityFormDialog(
    title: String,
    initialName: String,
    initialGoalMinutes: Int,
    initialColorHex: Long,
    onDismiss: () -> Unit,
    onConfirm: (name: String, goalMinutes: Int, colorHex: Long) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    val clampedInitial = initialGoalMinutes.coerceIn(0, 1440)
    var hoursText by remember { mutableStateOf((clampedInitial / 60).toString()) }
    var minutesText by remember { mutableStateOf((clampedInitial % 60).toString()) }
    var selectedColorHex by remember { mutableLongStateOf(initialColorHex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Activity name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Daily Goal",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HoursMinutesFields(
                    hoursText = hoursText,
                    onHoursChange = { hoursText = it },
                    minutesText = minutesText,
                    onMinutesChange = { minutesText = it }
                )
                Text(
                    text = "Color",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActivityColorOptions.forEach { hex ->
                        val isSelected = selectedColorHex == hex
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .clickable { selectedColorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected color",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val totalGoal = combineHoursAndMinutes(hoursText, minutesText)
                    onConfirm(name.trim(), totalGoal, selectedColorHex)
                },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun LogMinutesDialog(
    activityName: String,
    currentMinutes: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    val clampedInitial = currentMinutes.coerceIn(0, 1440)
    var hoursText by remember { mutableStateOf((clampedInitial / 60).toString()) }
    var minutesText by remember { mutableStateOf((clampedInitial % 60).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log $activityName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HoursMinutesFields(
                    hoursText = hoursText,
                    onHoursChange = { hoursText = it },
                    minutesText = minutesText,
                    onMinutesChange = { minutesText = it }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15 to "+15m", 30 to "+30m", 60 to "+1h").forEach { (addMins, label) ->
                        OutlinedButton(
                            onClick = {
                                val updated = (combineHoursAndMinutes(hoursText, minutesText) + addMins)
                                    .coerceAtMost(1440)
                                hoursText = (updated / 60).toString()
                                minutesText = (updated % 60).toString()
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(label)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(combineHoursAndMinutes(hoursText, minutesText))
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

internal fun formatMinutes(totalMinutes: Int): String {
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return when {
        (h > 0) && (m > 0) -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
}
