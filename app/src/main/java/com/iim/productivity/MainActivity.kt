package com.iim.productivity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.iim.productivity.data.AuthState
import com.iim.productivity.data.ProductivityRepository
import com.iim.productivity.data.SyncStatus
import com.iim.productivity.data.ThemeMode
import com.iim.productivity.ui.screens.HistoryScreen
import com.iim.productivity.ui.screens.HistoryViewModel
import com.iim.productivity.ui.screens.LoginScreen
import com.iim.productivity.ui.screens.ProfileScreen
import com.iim.productivity.ui.screens.TodayScreen
import com.iim.productivity.ui.screens.TodayViewModel
import com.iim.productivity.ui.theme.IIMTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private enum class AppTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Today("today", "Today", Icons.Default.Today),
    History("history", "History", Icons.Default.DateRange),
    Profile("profile", "Profile", Icons.Default.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as IIMApplication
        setContent {
            val themeMode by app.themePreference.themeMode.collectAsState()
            val authState by app.authRepository.authState.collectAsState()
            val syncStatus by app.syncRepository.syncStatus.collectAsState()
            val scope = rememberCoroutineScope()

            val isDark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            SideEffect {
                val transparent = Color.Transparent.toArgb()
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(transparent)
                    } else {
                        SystemBarStyle.light(transparent, transparent)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(transparent)
                    } else {
                        SystemBarStyle.light(transparent, transparent)
                    }
                )
            }

            IIMTheme(themeMode = themeMode) {
                when (val auth = authState) {
                    AuthState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.app_logo),
                                    contentDescription = "Idiot in Motion logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                CircularProgressIndicator()
                            }
                        }
                    }

                    AuthState.LoggedOut -> {
                        LoginScreen(authRepository = app.authRepository)
                    }

                    is AuthState.LoggedIn -> {
                        LaunchedEffect(auth.userId) {
                            app.syncRepository.syncNow(auth.userId)
                        }

                        IIMApp(
                            user = auth,
                            repository = app.repository,
                            syncStatus = syncStatus,
                            onSyncNow = {
                                scope.launch { app.syncRepository.syncNow(auth.userId) }
                            },
                            themeMode = themeMode,
                            onThemeModeChange = app.themePreference::setThemeMode,
                            onLogout = {
                                scope.launch(Dispatchers.IO) {
                                    app.database.clearAllTables()
                                    app.syncRepository.clearSyncMetadata()
                                    app.authRepository.logout()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IIMApp(
    user: AuthState.LoggedIn,
    repository: ProductivityRepository,
    syncStatus: SyncStatus,
    onSyncNow: () -> Unit,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppTab.Today.route,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(AppTab.Today.route) {
                val todayViewModel: TodayViewModel = viewModel(
                    factory = TodayViewModel.Factory(
                        repository = repository,
                        onDataChanged = onSyncNow
                    )
                )
                TodayScreen(
                    viewModel = todayViewModel,
                    syncStatus = syncStatus,
                    onSyncNow = onSyncNow
                )
            }
            composable(AppTab.History.route) {
                val historyViewModel: HistoryViewModel = viewModel(
                    factory = HistoryViewModel.Factory(repository)
                )
                HistoryScreen(
                    viewModel = historyViewModel,
                    syncStatus = syncStatus,
                    onSyncNow = onSyncNow
                )
            }
            composable(AppTab.Profile.route) {
                ProfileScreen(
                    user = user,
                    syncStatus = syncStatus,
                    onSyncNow = onSyncNow,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    onLogout = onLogout
                )
            }
        }
    }
}
