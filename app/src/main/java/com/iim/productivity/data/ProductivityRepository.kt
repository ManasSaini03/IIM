package com.iim.productivity.data

import com.iim.productivity.data.local.ActivityDao
import com.iim.productivity.data.local.ActivityEntity
import com.iim.productivity.data.local.ActivityLogDao
import com.iim.productivity.data.local.ActivityLogEntity
import com.iim.productivity.data.local.DailyRatingDao
import com.iim.productivity.data.local.DailyRatingEntity
import kotlinx.coroutines.flow.Flow

class ProductivityRepository(
    private val activityDao: ActivityDao,
    private val activityLogDao: ActivityLogDao,
    private val dailyRatingDao: DailyRatingDao
) {
    fun observeActiveActivities(): Flow<List<ActivityEntity>> =
        activityDao.observeActiveActivities()

    fun observeAllActivities(): Flow<List<ActivityEntity>> =
        activityDao.observeAllActivities()

    fun observeLogsForDate(date: String): Flow<List<ActivityLogEntity>> =
        activityLogDao.observeLogsForDate(date)

    fun observeLogsForActivityBetween(
        activityId: String,
        startDate: String,
        endDate: String
    ): Flow<List<ActivityLogEntity>> =
        activityLogDao.observeLogsForActivityBetween(activityId, startDate, endDate)

    fun observeRatingForDate(date: String): Flow<DailyRatingEntity?> =
        dailyRatingDao.observeRatingForDate(date)

    suspend fun createActivity(name: String, goalMinutesPerDay: Int, colorHex: Long) {
        val now = System.currentTimeMillis()
        activityDao.insert(
            ActivityEntity(
                name = name.trim(),
                goalMinutesPerDay = goalMinutesPerDay.coerceIn(0, 1440),
                createdAt = now,
                updatedAt = now,
                isActive = true,
                isSynced = false,
                colorHex = colorHex
            )
        )
    }

    suspend fun updateActivity(
        activity: ActivityEntity,
        name: String,
        goalMinutesPerDay: Int,
        colorHex: Long
    ) {
        activityDao.update(
            activity.copy(
                name = name.trim(),
                goalMinutesPerDay = goalMinutesPerDay.coerceIn(0, 1440),
                updatedAt = System.currentTimeMillis(),
                isSynced = false,
                colorHex = colorHex
            )
        )
    }

    suspend fun deactivateActivity(activityId: String) {
        activityDao.deactivate(
            id = activityId,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun reactivateActivity(activityId: String) {
        activityDao.reactivate(
            id = activityId,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun setActivityMinutesForDate(activityId: String, date: String, minutes: Int) {
        val clampedMinutes = minutes.coerceIn(0, 1440)
        val now = System.currentTimeMillis()
        val existing = activityLogDao.getLog(activityId, date)
        if (existing != null) {
            activityLogDao.upsert(
                existing.copy(
                    minutes = clampedMinutes,
                    updatedAt = now,
                    isSynced = false
                )
            )
        } else {
            activityLogDao.upsert(
                ActivityLogEntity(
                    activityId = activityId,
                    date = date,
                    minutes = clampedMinutes,
                    createdAt = now,
                    updatedAt = now,
                    isSynced = false
                )
            )
        }
    }

    suspend fun setDailyRating(date: String, rating: Int) {
        dailyRatingDao.upsert(
            DailyRatingEntity(
                date = date,
                rating = rating.coerceIn(1, 5),
                updatedAt = System.currentTimeMillis(),
                isSynced = false
            )
        )
    }
}
