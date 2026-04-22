package com.example.nutrivision.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.nutrivision.data.auth.AuthManager
import com.example.nutrivision.ui.dashboard.DashboardScreen
import com.example.nutrivision.ui.dashboard.DashboardViewModel
import com.example.nutrivision.ui.dashboard.ManualEntrySheet
import com.example.nutrivision.ui.dashboard.NutritionScoreScreen
import com.example.nutrivision.ui.profile.ProfileScreen
import com.example.nutrivision.ui.scanner.ScannerScreen
import com.example.nutrivision.ui.coach.CoachScreen
import com.example.nutrivision.ui.history.HistoryScreen
import com.example.nutrivision.ui.onboarding.OnboardingScreen
import com.example.nutrivision.ui.profile.ProfileViewModel
import com.example.nutrivision.ui.search.SearchScreen
import com.example.nutrivision.ui.chat.ChatScreen
import com.example.nutrivision.ui.auth.AuthScreen
import com.example.nutrivision.ui.theme.tokens.PremiumGradients
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutriNavHost() {
    val backStack = rememberNavBackStack(NavRoute.Splash)
    val currentRoute = backStack.lastOrNull()
    val showBottomNav = currentRoute in listOf(
        NavRoute.Dashboard,
        NavRoute.Scanner,
        NavRoute.Search,
        NavRoute.Chat,
        NavRoute.Profile
    )

    var showManualEntry by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val dashboardViewModel: DashboardViewModel = viewModel()

    Box(modifier = Modifier.fillMaxSize().background(PremiumGradients.Dashboard)) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                AnimatedVisibility(
                    visible = showBottomNav,
                    enter = slideInVertically { it },
                    exit = slideOutVertically { it }
                ) {
                    NutriBottomNav(
                        currentRoute = currentRoute as? NavRoute ?: NavRoute.Dashboard,
                        onNavigate = { route ->
                            if (backStack.lastOrNull() != route) {
                                val existingIndex = backStack.indexOf(route)
                                if (existingIndex != -1) {
                                    val item = backStack.removeAt(existingIndex)
                                    backStack.add(item)
                                } else {
                                    backStack.add(route)
                                }
                            }
                        }
                    )
                }
            },
            floatingActionButton = {
                if (currentRoute == NavRoute.Dashboard) {
                    FloatingActionButton(
                        onClick = { showManualEntry = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add", modifier = Modifier.size(32.dp))
                    }
                }
            },
            floatingActionButtonPosition = FabPosition.End
        ) { innerPadding ->
            if (showManualEntry) {
                ModalBottomSheet(
                    onDismissRequest = { showManualEntry = false },
                    sheetState = sheetState
                ) {
                    ManualEntrySheet(
                        onDismiss = { showManualEntry = false },
                        onSave = { name, cals, p, c, f ->
                            dashboardViewModel.saveManualMeal(name, cals, p, c, f)
                            showManualEntry = false
                        }
                    )
                }
            }

            NavDisplay(
                backStack = backStack,
                onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) },
                modifier = Modifier.padding(bottom = if (showBottomNav) 64.dp else 0.dp),
                entryProvider = { key ->
                    when (key) {
                        is NavRoute.Splash -> NavEntry(key) {
                            SplashScreen(
                                onNavigateToDashboard = {
                                    backStack.clear()
                                    backStack.add(NavRoute.Dashboard)
                                },
                                onNavigateToOnboarding = {
                                    backStack.clear()
                                    backStack.add(NavRoute.Onboarding)
                                },
                                onNavigateToAuth = {
                                    backStack.clear()
                                    backStack.add(NavRoute.Auth)
                                }
                            )
                        }
                        is NavRoute.Auth -> NavEntry(key) {
                            AuthScreen(onAuthSuccess = {
                                backStack.clear()
                                backStack.add(NavRoute.Dashboard)
                            })
                        }
                        is NavRoute.Onboarding -> NavEntry(key) {
                            OnboardingScreen(onComplete = {
                                backStack.clear()
                                backStack.add(NavRoute.Profile)
                            })
                        }
                        is NavRoute.Dashboard -> NavEntry(key) {
                            DashboardScreen(
                                onNavigateToProfile = { backStack.add(NavRoute.Profile) },
                                onNavigateToScanner = { backStack.add(NavRoute.Scanner) },
                                onNavigateToHistory = { backStack.add(NavRoute.History) },
                                onNavigateToScore = { backStack.add(NavRoute.Score) },
                                viewModel = dashboardViewModel
                            )
                        }
                        is NavRoute.Score -> NavEntry(key) {
                            NutritionScoreScreen(
                                onBack = { backStack.removeAt(backStack.size - 1) },
                                onLogMeal = { backStack.add(NavRoute.Scanner) }
                            )
                        }
                        is NavRoute.Scanner -> NavEntry(key) {
                            ScannerScreen(onBack = { 
                                if (backStack.size > 1) backStack.removeAt(backStack.size - 1)
                                else {
                                    backStack.clear()
                                    backStack.add(NavRoute.Dashboard)
                                }
                            })
                        }
                        is NavRoute.Search -> NavEntry(key) {
                            SearchScreen()
                        }
                        is NavRoute.Chat -> NavEntry(key) {
                            ChatScreen()
                        }
                        is NavRoute.Profile -> NavEntry(key) {
                            ProfileScreen(
                                onSaveSuccess = { 
                                    if (backStack.contains(NavRoute.Dashboard)) {
                                        val idx = backStack.indexOf(NavRoute.Profile)
                                        if (idx != -1) backStack.removeAt(idx)
                                    } else {
                                        backStack.clear()
                                        backStack.add(NavRoute.Dashboard)
                                    }
                                }
                            )
                        }
                        is NavRoute.History -> NavEntry(key) {
                            HistoryScreen(onBack = { backStack.removeAt(backStack.size - 1) })
                        }
                        else -> error("Unknown key: $key")
                    }
                }
            )
        }
    }
}

@Composable
fun NutriBottomNav(
    currentRoute: NavRoute,
    onNavigate: (NavRoute) -> Unit
) {
    NavigationBar(
        containerColor = Color.White.copy(alpha = 0.95f),
        tonalElevation = 8.dp,
        modifier = Modifier.height(64.dp)
    ) {
        val items = listOf(
            BottomNavItem("Home", Icons.Rounded.Home, NavRoute.Dashboard),
            BottomNavItem("Scanner", Icons.Rounded.CenterFocusStrong, NavRoute.Scanner),
            BottomNavItem("Search", Icons.Rounded.Search, NavRoute.Search),
            BottomNavItem("Chat", Icons.Rounded.ChatBubbleOutline, NavRoute.Chat),
            BottomNavItem("Profile", Icons.Rounded.PersonOutline, NavRoute.Profile)
        )

        items.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.route) },
                icon = { 
                    Icon(
                        imageVector = item.icon, 
                        contentDescription = item.label,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
                    ) 
                },
                label = { 
                    Text(
                        item.label, 
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
                    ) 
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            )
        }
    }
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: NavRoute
)

@Composable
fun SplashScreen(
    onNavigateToDashboard: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToAuth: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val profile by viewModel.userProfile.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val authManager = AuthManager(context)

    LaunchedEffect(profile) {
        val token = authManager.token.first()
        if (token == null) {
            onNavigateToAuth()
        } else if (profile != null) {
            if (profile!!.name.isEmpty()) {
                onNavigateToOnboarding()
            } else {
                onNavigateToDashboard()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
