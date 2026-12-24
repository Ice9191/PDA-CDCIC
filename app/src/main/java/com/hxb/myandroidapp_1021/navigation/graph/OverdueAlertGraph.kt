package com.hxb.myandroidapp_1021.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hxb.myandroidapp_1021.feature.overduealert.presentation.OverdueAlertListScreen
import com.hxb.myandroidapp_1021.navigation.OverdueAlertList
import com.hxb.myandroidapp_1021.navigation.safeBack

fun NavGraphBuilder.overdueAlertGraph(navController: NavHostController) {
    composable<OverdueAlertList> { entry ->
        OverdueAlertListScreen(onBackClick = navController.safeBack(entry))
    }
}
