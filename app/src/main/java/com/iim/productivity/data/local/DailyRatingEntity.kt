package com.iim.productivity.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_ratings")
data class DailyRatingEntity(
    @PrimaryKey
    val date: String,
    val rating: Int,
    val updatedAt: Long,
    val isSynced: Boolean = false
)
