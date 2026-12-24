package com.hxb.myandroidapp_1021.navigation.graph

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hxb.myandroidapp_1021.feature.stockdetail.presentation.StockDetailListScreen
import com.hxb.myandroidapp_1021.navigation.StockDetailList
import com.hxb.myandroidapp_1021.navigation.safeBack

fun NavGraphBuilder.stockDetailGraph(navController: NavHostController) {
    composable<StockDetailList> { entry ->
        StockDetailListScreen(onBackClick = navController.safeBack(entry))
    }
}
