package com.hxb.myandroidapp_1021.navigation.graph

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hxb.myandroidapp_1021.feature.dashboard.presentation.DashboardScreen
import com.hxb.myandroidapp_1021.navigation.Dashboard
import com.hxb.myandroidapp_1021.navigation.navigateFrom
import com.hxb.myandroidapp_1021.navigation.openScanConfig

fun NavGraphBuilder.dashboardGraph(navController: NavHostController, isSignedIn: Boolean) {
    composable<Dashboard>(
        enterTransition = { EnterTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) { entry ->
        if (isSignedIn) {
            DashboardScreen(onScanConfigClick = navController.openScanConfig(entry)) { route ->
                navController.navigateFrom(entry, route)
            }
        }
    }
}
