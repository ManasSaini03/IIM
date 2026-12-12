package com.iim.productivity.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteActivity(
    val id: String,
    @SerialName("user_id") val userId: String,
    val name: String,
    @SerialName("goal_minutes_per_day") val goalMinutesPerDay: Int,
    @SerialName("created_at") val createdAt: Long,
    @SerialName("updated_at") val updatedAt: Long,
    @SerialName("is_active") val isActive: Boolean,
    @SerialName("color_hex") val colorHex: Long? = null
)

@Serializable
data class RemoteActivityLog(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("activity_id") val activityId: String,
    val date: String,
    val minutes: Int,
    @SerialName("created_at") val createdAt: Long,
    @SerialName("updated_at") val updatedAt: Long
)

@Serializable
data class RemoteDailyRating(
    @SerialName("user_id") val userId: String,
    val date: String,
    val rating: Int,
    @SerialName("updated_at") val updatedAt: Long
)
