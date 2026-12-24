package com.hxb.myandroidapp_1021.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hxb.myandroidapp_1021.feature.serverconfig.presentation.ServerConfigScreen
import com.hxb.myandroidapp_1021.navigation.ServerConfig
import com.hxb.myandroidapp_1021.navigation.onCompletionFrom
import com.hxb.myandroidapp_1021.navigation.safeBack

fun NavGraphBuilder.serverConfigGraph(navController: NavHostController) {
    composable<ServerConfig> { entry ->
        ServerConfigScreen(
            onBackClick = navController.safeBack(entry),
            onSaveClick = navController.onCompletionFrom(entry) {
                if (navController.previousBackStackEntry != null) navController.popBackStack()
            }
        )
    }
}
