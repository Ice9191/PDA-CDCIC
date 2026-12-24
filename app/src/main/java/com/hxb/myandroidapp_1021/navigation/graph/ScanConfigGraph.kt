package com.hxb.myandroidapp_1021.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hxb.myandroidapp_1021.feature.scanconfig.presentation.ScanConfigScreen
import com.hxb.myandroidapp_1021.navigation.ScanConfig
import com.hxb.myandroidapp_1021.navigation.onCompletionFrom
import com.hxb.myandroidapp_1021.navigation.safeBack

fun NavGraphBuilder.scanConfigGraph(navController: NavHostController) {
    composable<ScanConfig> { entry ->
        ScanConfigScreen(
            onBackClick = navController.safeBack(entry),
            onSaveSuccess = navController.onCompletionFrom(entry) {
                if (navController.previousBackStackEntry != null) {
                    navController.popBackStack()
                }
            }
        )
    }
}
