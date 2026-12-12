package com.iim.productivity.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyRatingDao {
    @Query("SELECT * FROM daily_ratings WHERE date = :date LIMIT 1")
    fun observeRatingForDate(date: String): Flow<DailyRatingEntity?>

    @Query("SELECT * FROM daily_ratings")
    suspend fun getAllOnce(): List<DailyRatingEntity>

    @Upsert
    suspend fun upsert(rating: DailyRatingEntity)

    @Upsert
    suspend fun upsertAll(ratings: List<DailyRatingEntity>)

    @Query("SELECT * FROM daily_ratings WHERE isSynced = 0")
    suspend fun getUnsynced(): List<DailyRatingEntity>

    @Query("UPDATE daily_ratings SET isSynced = 1 WHERE date IN (:dates)")
    suspend fun markSynced(dates: List<String>)
}
