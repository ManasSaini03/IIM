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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ActivityWithTodayLog(
    val activity: ActivityEntity,
    val loggedMinutes: Int
)

data class TodayUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val isToday: Boolean = true,
    val dateString: String = "",
    val dateLabel: String = "",
    val activities: List<ActivityWithTodayLog> = emptyList(),
    val inactiveActivities: List<ActivityEntity> = emptyList(),
    val totalLoggedMinutes: Int = 0,
    val unloggedMinutes: Int = MINUTES_IN_DAY
) {
    companion object {
        const val MINUTES_IN_DAY = 1440
    }
}

class TodayViewModel(
    private val repository: ProductivityRepository,
    private val onDataChanged: () -> Unit = {}
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault())

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<TodayUiState> = _selectedDate.flatMapLatest { date ->
        val isoDate = date.toString()
        val label = date.format(dateFormatter)
        val isToday = date == LocalDate.now()

        combine(
            repository.observeAllActivities(),
            repository.observeLogsForDate(isoDate)
        ) { allActivities, logs ->
            val active = allActivities.filter { it.isActive }
            val inactive = allActivities.filter { !it.isActive }
            val logsByActivity = logs.associateBy { it.activityId }
            val items = active.map { activity ->
                ActivityWithTodayLog(
                    activity = activity,
                    loggedMinutes = logsByActivity[activity.id]?.minutes ?: 0
                )
            }
            val totalLogged = items.sumOf { it.loggedMinutes }
            val unlogged = (TodayUiState.MINUTES_IN_DAY - totalLogged).coerceAtLeast(0)

            TodayUiState(
                selectedDate = date,
                isToday = isToday,
                dateString = isoDate,
                dateLabel = label,
                activities = items,
                inactiveActivities = inactive,
                totalLoggedMinutes = totalLogged,
                unloggedMinutes = unlogged
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState(
            selectedDate = _selectedDate.value,
            dateString = _selectedDate.value.toString(),
            dateLabel = _selectedDate.value.format(dateFormatter)
        )
    )

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun selectToday() {
        _selectedDate.value = LocalDate.now()
    }

    fun createActivity(name: String, goalMinutesPerDay: Int, colorHex: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createActivity(name, goalMinutesPerDay, colorHex)
            onDataChanged()
        }
    }

    fun updateActivity(
        activity: ActivityEntity,
        name: String,
        goalMinutesPerDay: Int,
        colorHex: Long
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.updateActivity(activity, name, goalMinutesPerDay, colorHex)
            onDataChanged()
        }
    }

    fun deactivateActivity(activityId: String) {
        viewModelScope.launch {
            repository.deactivateActivity(activityId)
            onDataChanged()
        }
    }

    fun reactivateActivity(activityId: String) {
        viewModelScope.launch {
            repository.reactivateActivity(activityId)
            onDataChanged()
        }
    }

    fun setLoggedMinutes(activityId: String, minutes: Int) {
        val dateIso = _selectedDate.value.toString()
        viewModelScope.launch {
            repository.setActivityMinutesForDate(activityId, dateIso, minutes)
            onDataChanged()
        }
    }

    class Factory(
        private val repository: ProductivityRepository,
        private val onDataChanged: () -> Unit = {}
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodayViewModel(repository, onDataChanged) as T
        }
    }
}
