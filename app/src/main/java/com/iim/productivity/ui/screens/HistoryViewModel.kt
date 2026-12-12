package com.iim.productivity.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.iim.productivity.data.ProductivityRepository
import com.iim.productivity.data.local.ActivityEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import kotlin.math.roundToInt

enum class HistoryPeriod(val label: String, val days: Int) {
    ONE_WEEK("1W", 7),
    TWO_WEEKS("2W", 14),
    FOUR_WEEKS("4W", 28),
    EIGHT_WEEKS("8W", 56)
}

data class DailyHistoryPoint(
    val date: LocalDate,
    val minutes: Int
)

data class HistoryUiState(
    val activities: List<ActivityEntity> = emptyList(),
    val selectedActivity: ActivityEntity? = null,
    val selectedPeriod: HistoryPeriod = HistoryPeriod.ONE_WEEK,
    val points: List<DailyHistoryPoint> = emptyList(),
    val totalMinutes: Int = 0,
    val averageMinutesPerDay: Int = 0,
    val goalMinutesPerDay: Int = 0
)

class HistoryViewModel(
    private val repository: ProductivityRepository
) : ViewModel() {

    private val selectedActivityId = MutableStateFlow<String?>(null)
    private val selectedPeriod = MutableStateFlow(HistoryPeriod.ONE_WEEK)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HistoryUiState> = combine(
        repository.observeAllActivities(),
        selectedActivityId,
        selectedPeriod
    ) { activities, pickedId, period ->
        val selected = activities.firstOrNull { it.id == pickedId } ?: activities.firstOrNull()
        Triple(activities, selected, period)
    }.flatMapLatest { (activities, selected, period) ->
        if (selected == null) {
            flowOf(
                HistoryUiState(
                    activities = activities,
                    selectedActivity = null,
                    selectedPeriod = period
                )
            )
        } else {
            val endDate = LocalDate.now()
            val startDate = endDate.minusDays((period.days - 1).toLong())
            repository.observeLogsForActivityBetween(
                activityId = selected.id,
                startDate = startDate.toString(),
                endDate = endDate.toString()
            ).combine(flowOf(Unit)) { logs, _ ->
                val minutesByDate = logs.associate { it.date to it.minutes }
                val points = (0 until period.days).map { offset ->
                    val date = startDate.plusDays(offset.toLong())
                    DailyHistoryPoint(
                        date = date,
                        minutes = minutesByDate[date.toString()] ?: 0
                    )
                }
                val total = points.sumOf { it.minutes }
                val avg = (total.toFloat() / period.days).roundToInt()
                HistoryUiState(
                    activities = activities,
                    selectedActivity = selected,
                    selectedPeriod = period,
                    points = points,
                    totalMinutes = total,
                    averageMinutesPerDay = avg,
                    goalMinutesPerDay = selected.goalMinutesPerDay
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun selectActivity(activityId: String) {
        selectedActivityId.value = activityId
    }

    fun selectPeriod(period: HistoryPeriod) {
        selectedPeriod.value = period
    }

    class Factory(
        private val repository: ProductivityRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HistoryViewModel(repository) as T
        }
    }
}
