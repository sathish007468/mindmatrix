package com.sante.priceindex.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sante.priceindex.ui.auth.AuthScreen
import com.sante.priceindex.ui.calculator.CalculatorScreen
import com.sante.priceindex.ui.dashboard.DashboardScreen
import com.sante.priceindex.ui.digitalboard.DigitalBoardScreen
import com.sante.priceindex.ui.settings.ProfileScreen
import com.sante.priceindex.ui.splash.SplashScreen
import com.sante.priceindex.ui.trend.TrendScreen
import com.sante.priceindex.viewmodel.AuthViewModel
import com.sante.priceindex.viewmodel.CalculatorViewModel
import com.sante.priceindex.viewmodel.DashboardViewModel
import com.sante.priceindex.viewmodel.SanteViewModelFactory
import com.sante.priceindex.viewmodel.TrendViewModel

private object Routes {
    const val Splash = "splash"
    const val Auth = "auth"
    const val Watch = "watch"
    const val Calculator = "calculator"
    const val Board = "board"
    const val Trends = "trends"
    const val Profile = "profile"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.Watch, "Watch", Icons.Default.Visibility),
    Tab(Routes.Calculator, "Calc", Icons.Default.Calculate),
    Tab(Routes.Board, "Board", Icons.Default.Storefront),
    Tab(Routes.Trends, "Trends", Icons.AutoMirrored.Filled.ShowChart),
    Tab(Routes.Profile, "Profile", Icons.Default.AccountCircle)
)

@Composable
fun SanteNavHost(factory: SanteViewModelFactory) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val authState by authViewModel.uiState.collectAsState()
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route

    LaunchedEffect(authState.isAuthenticated, currentRoute) {
        if (currentRoute == Routes.Splash) return@LaunchedEffect
        if (authState.isAuthenticated && currentRoute == Routes.Auth) {
            navController.navigate(Routes.Watch) {
                popUpTo(Routes.Auth) { inclusive = true }
                launchSingleTop = true
            }
        } else if (!authState.isAuthenticated && currentRoute !in listOf(Routes.Auth, null)) {
            navController.navigate(Routes.Auth) {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (tabs.any { it.route == currentRoute }) {
                SanteBottomBar(navController, currentRoute)
            }
        }
    ) { padding ->
        NavHost(navController = navController, startDestination = Routes.Splash) {
            composable(Routes.Splash) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(if (authState.isAuthenticated) Routes.Watch else Routes.Auth) {
                            popUpTo(Routes.Splash) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Routes.Auth) {
                AuthScreen(
                    viewModel = authViewModel,
                    onAuthenticated = {
                        navController.navigate(Routes.Watch) {
                            popUpTo(Routes.Auth) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Routes.Watch) {
                val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    padding = padding,
                    onProfileClick = { navController.navigate(Routes.Profile) }
                )
            }
            composable(Routes.Calculator) {
                val calculatorViewModel: CalculatorViewModel = viewModel(factory = factory)
                val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)
                CalculatorScreen(calculatorViewModel, dashboardViewModel, padding)
            }
            composable(Routes.Board) {
                val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)
                DigitalBoardScreen(dashboardViewModel, padding)
            }
            composable(Routes.Trends) {
                val trendViewModel: TrendViewModel = viewModel(factory = factory)
                TrendScreen(trendViewModel, padding)
            }
            composable(Routes.Profile) {
                ProfileScreen(
                    viewModel = authViewModel,
                    onBack = { navController.popBackStack() },
                    onLoggedOut = {
                        navController.navigate(Routes.Auth) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SanteBottomBar(navController: NavHostController, currentRoute: String?) {
    Box(
        modifier = Modifier
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF003F2D))
    ) {
        NavigationBar(containerColor = Color.Transparent, tonalElevation = 0.dp) {
            tabs.forEach { tab ->
                NavigationBarItem(
                    selected = currentRoute == tab.route,
                    onClick = {
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                    label = { Text(tab.label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFFFD600),
                        selectedTextColor = Color(0xFFFFD600),
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = Color.White.copy(alpha = 0.62f),
                        unselectedTextColor = Color.White.copy(alpha = 0.62f)
                    )
                )
            }
        }
    }
}