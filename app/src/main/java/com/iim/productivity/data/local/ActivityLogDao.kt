package com.iim.productivity.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs WHERE date = :date")
    fun observeLogsForDate(date: String): Flow<List<ActivityLogEntity>>

    @Query(
        "SELECT * FROM activity_logs " +
            "WHERE activityId = :activityId AND date BETWEEN :startDate AND :endDate " +
            "ORDER BY date ASC"
    )
    fun observeLogsForActivityBetween(
        activityId: String,
        startDate: String,
        endDate: String
    ): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs WHERE activityId = :activityId AND date = :date LIMIT 1")
    suspend fun getLog(activityId: String, date: String): ActivityLogEntity?

    @Query("SELECT * FROM activity_logs")
    suspend fun getAllOnce(): List<ActivityLogEntity>

    @Upsert
    suspend fun upsert(log: ActivityLogEntity)

    @Upsert
    suspend fun upsertAll(logs: List<ActivityLogEntity>)

    @Query("DELETE FROM activity_logs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM activity_logs WHERE isSynced = 0")
    suspend fun getUnsynced(): List<ActivityLogEntity>

    @Query("UPDATE activity_logs SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)
}
