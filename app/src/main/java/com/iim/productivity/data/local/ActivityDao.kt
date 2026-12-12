package com.iim.productivity.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities WHERE isActive = 1 ORDER BY createdAt ASC")
    fun observeActiveActivities(): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activities ORDER BY isActive DESC, createdAt ASC")
    fun observeAllActivities(): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activities")
    suspend fun getAllOnce(): List<ActivityEntity>

    @Upsert
    suspend fun insert(activity: ActivityEntity)

    @Upsert
    suspend fun upsertAll(activities: List<ActivityEntity>)

    @Update
    suspend fun update(activity: ActivityEntity)

    @Query("UPDATE activities SET isActive = 0, updatedAt = :updatedAt, isSynced = 0 WHERE id = :id")
    suspend fun deactivate(id: String, updatedAt: Long)

    @Query("UPDATE activities SET isActive = 1, updatedAt = :updatedAt, isSynced = 0 WHERE id = :id")
    suspend fun reactivate(id: String, updatedAt: Long)

    @Query("SELECT * FROM activities WHERE isSynced = 0")
    suspend fun getUnsynced(): List<ActivityEntity>

    @Query("UPDATE activities SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)
}
