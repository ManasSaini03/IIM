package com.iim.productivity.data

import android.content.Context
import com.iim.productivity.data.local.ActivityEntity
import com.iim.productivity.data.local.ActivityLogEntity
import com.iim.productivity.data.local.AppDatabase
import com.iim.productivity.data.local.DailyRatingEntity
import com.iim.productivity.data.remote.RemoteActivity
import com.iim.productivity.data.remote.RemoteActivityLog
import com.iim.productivity.data.remote.RemoteDailyRating
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

enum class SyncState {
    IDLE,
    SYNCING,
    SUCCESS,
    ERROR
}

data class SyncStatus(
    val state: SyncState = SyncState.IDLE,
    val lastSyncedAtMillis: Long? = null,
    val message: String = "Ready"
)

class SyncRepository(
    context: Context,
    private val database: AppDatabase,
    private val supabase: SupabaseClient
) {
    private val prefs = context.getSharedPreferences("iim_sync_prefs", Context.MODE_PRIVATE)
    private val syncMutex = Mutex()

    private val _syncStatus = MutableStateFlow(
        SyncStatus(
            lastSyncedAtMillis = prefs.getLong(KEY_LAST_SYNCED, -1L).takeIf { it > 0L },
            message = if (prefs.getLong(KEY_LAST_SYNCED, -1L) > 0L) "Synced" else "Ready"
        )
    )
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    suspend fun syncNow(userId: String): Result<Unit> = syncMutex.withLock {
        _syncStatus.value = _syncStatus.value.copy(
            state = SyncState.SYNCING,
            message = "Syncing..."
        )

        return withContext(Dispatchers.IO) {
            try {
                supabase.auth.awaitInitialization()
                val currentUserId = supabase.auth.currentUserOrNull()?.id ?: userId
                if (currentUserId.isBlank()) {
                    _syncStatus.value = _syncStatus.value.copy(
                        state = SyncState.ERROR,
                        message = "Not signed in"
                    )
                    return@withContext Result.failure(IllegalStateException("Not signed in"))
                }

                val activityDao = database.activityDao()
                val logDao = database.activityLogDao()
                val ratingDao = database.dailyRatingDao()

                // 1. Push local unsynced changes (activities first due to FK)
                val unsyncedActivities = activityDao.getUnsynced()
                if (unsyncedActivities.isNotEmpty()) {
                    val payload = unsyncedActivities.map {
                        RemoteActivity(
                            id = it.id,
                            userId = currentUserId,
                            name = it.name,
                            goalMinutesPerDay = it.goalMinutesPerDay,
                            createdAt = it.createdAt,
                            updatedAt = it.updatedAt,
                            isActive = it.isActive,
                            colorHex = it.colorHex.takeIf { hex -> hex != 0L }
                        )
                    }
                    supabase.from("activities").upsert(payload)
                    activityDao.markSynced(unsyncedActivities.map { it.id })
                }

                val unsyncedLogs = logDao.getUnsynced()
                if (unsyncedLogs.isNotEmpty()) {
                    val payload = unsyncedLogs.map {
                        RemoteActivityLog(
                            id = it.id,
                            userId = currentUserId,
                            activityId = it.activityId,
                            date = it.date,
                            minutes = it.minutes,
                            createdAt = it.createdAt,
                            updatedAt = it.updatedAt
                        )
                    }
                    supabase.from("activity_logs").upsert(payload) {
                        onConflict = "user_id,activity_id,date"
                    }
                    logDao.markSynced(unsyncedLogs.map { it.id })
                }

                val unsyncedRatings = ratingDao.getUnsynced()
                if (unsyncedRatings.isNotEmpty()) {
                    val payload = unsyncedRatings.map {
                        RemoteDailyRating(
                            userId = currentUserId,
                            date = it.date,
                            rating = it.rating,
                            updatedAt = it.updatedAt
                        )
                    }
                    supabase.from("daily_ratings").upsert(payload) {
                        onConflict = "user_id,date"
                    }
                    ratingDao.markSynced(unsyncedRatings.map { it.date })
                }

                // 2. Pull remote data into Room (last-write-wins by updatedAt)
                val remoteActivities = supabase.from("activities")
                    .select { filter { eq("user_id", currentUserId) } }
                    .decodeList<RemoteActivity>()
                val localActivities = activityDao.getAllOnce().associateBy { it.id }
                val activitiesToSave = remoteActivities.mapNotNull { remote ->
                    val local = localActivities[remote.id]
                    if (local == null || remote.updatedAt >= local.updatedAt) {
                        ActivityEntity(
                            id = remote.id,
                            name = remote.name,
                            goalMinutesPerDay = remote.goalMinutesPerDay,
                            createdAt = remote.createdAt,
                            updatedAt = remote.updatedAt,
                            isActive = remote.isActive,
                            isSynced = true,
                            colorHex = remote.colorHex ?: local?.colorHex ?: 0L
                        )
                    } else null
                }
                if (activitiesToSave.isNotEmpty()) {
                    activityDao.upsertAll(activitiesToSave)
                }

                val remoteLogs = supabase.from("activity_logs")
                    .select { filter { eq("user_id", currentUserId) } }
                    .decodeList<RemoteActivityLog>()
                val allLocalLogs = logDao.getAllOnce()
                val localLogsById = allLocalLogs.associateBy { it.id }
                val localLogsByKey = allLocalLogs.associateBy { it.activityId to it.date }
                val logsToSave = mutableListOf<ActivityLogEntity>()
                for (remote in remoteLogs) {
                    val local = localLogsById[remote.id]
                        ?: localLogsByKey[remote.activityId to remote.date]
                    if (local == null || remote.updatedAt >= local.updatedAt) {
                        if (local != null && local.id != remote.id) {
                            logDao.deleteById(local.id)
                        }
                        logsToSave.add(
                            ActivityLogEntity(
                                id = remote.id,
                                activityId = remote.activityId,
                                date = remote.date,
                                minutes = remote.minutes,
                                createdAt = remote.createdAt,
                                updatedAt = remote.updatedAt,
                                isSynced = true
                            )
                        )
                    }
                }
                if (logsToSave.isNotEmpty()) {
                    logDao.upsertAll(logsToSave)
                }

                val remoteRatings = supabase.from("daily_ratings")
                    .select { filter { eq("user_id", currentUserId) } }
                    .decodeList<RemoteDailyRating>()
                val localRatings = ratingDao.getAllOnce().associateBy { it.date }
                val ratingsToSave = remoteRatings.mapNotNull { remote ->
                    val local = localRatings[remote.date]
                    if (local == null || remote.updatedAt >= local.updatedAt) {
                        DailyRatingEntity(
                            date = remote.date,
                            rating = remote.rating,
                            updatedAt = remote.updatedAt,
                            isSynced = true
                        )
                    } else null
                }
                if (ratingsToSave.isNotEmpty()) {
                    ratingDao.upsertAll(ratingsToSave)
                }

                val now = System.currentTimeMillis()
                prefs.edit().putLong(KEY_LAST_SYNCED, now).apply()
                _syncStatus.value = SyncStatus(
                    state = SyncState.SUCCESS,
                    lastSyncedAtMillis = now,
                    message = "Synced"
                )
                Result.success(Unit)
            } catch (e: Exception) {
                val reason = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: e::class.simpleName
                    ?: "Sync failed"
                _syncStatus.value = _syncStatus.value.copy(
                    state = SyncState.ERROR,
                    message = "Sync failed: $reason"
                )
                Result.failure(e)
            }
        }
    }

    fun clearSyncMetadata() {
        prefs.edit().clear().apply()
        _syncStatus.value = SyncStatus()
    }

    private companion object {
        const val KEY_LAST_SYNCED = "last_synced_at"
    }
}
