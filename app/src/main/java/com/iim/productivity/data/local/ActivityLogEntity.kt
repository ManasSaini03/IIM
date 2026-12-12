package com.iim.productivity.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "activity_logs",
    foreignKeys = [
        ForeignKey(
            entity = ActivityEntity::class,
            parentColumns = ["id"],
            childColumns = ["activityId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["activityId"]),
        Index(value = ["date"]),
        Index(value = ["activityId", "date"], unique = true)
    ]
)
data class ActivityLogEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val activityId: String,
    val date: String,
    val minutes: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val isSynced: Boolean = false
)
