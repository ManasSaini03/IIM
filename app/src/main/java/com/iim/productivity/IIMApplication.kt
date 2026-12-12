package com.iim.productivity

import android.app.Application
import com.iim.productivity.data.AuthRepository
import com.iim.productivity.data.ProductivityRepository
import com.iim.productivity.data.SyncRepository
import com.iim.productivity.data.ThemePreference
import com.iim.productivity.data.local.AppDatabase
import com.iim.productivity.data.remote.SupabaseProvider

class IIMApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    val repository: ProductivityRepository by lazy {
        ProductivityRepository(
            activityDao = database.activityDao(),
            activityLogDao = database.activityLogDao(),
            dailyRatingDao = database.dailyRatingDao()
        )
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(
            context = this,
            supabase = SupabaseProvider.client
        )
    }

    val syncRepository: SyncRepository by lazy {
        SyncRepository(
            context = this,
            database = database,
            supabase = SupabaseProvider.client
        )
    }

    val themePreference: ThemePreference by lazy { ThemePreference(this) }
}
