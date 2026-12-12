package com.iim.productivity.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val goalMinutesPerDay: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val isActive: Boolean = true,
    val isSynced: Boolean = false,
    val colorHex: Long = 0L
)
