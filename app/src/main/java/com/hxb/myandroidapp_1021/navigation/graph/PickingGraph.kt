package com.hxb.myandroidapp_1021.navigation.graph

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hxb.myandroidapp_1021.feature.picking.presentation.list.PickingListScreen
import com.hxb.myandroidapp_1021.feature.picking.presentation.list.PickingListViewModel
import com.hxb.myandroidapp_1021.feature.picking.presentation.scan.PickingScanScreen
import com.hxb.myandroidapp_1021.feature.picking.presentation.scan.PickingScanViewModel
import com.hxb.myandroidapp_1021.navigation.OnSubmitted
import com.hxb.myandroidapp_1021.navigation.PICKING_SUBMITTED
import com.hxb.myandroidapp_1021.navigation.PickingList
import com.hxb.myandroidapp_1021.navigation.PickingScan
import com.hxb.myandroidapp_1021.navigation.backToDashboard
import com.hxb.myandroidapp_1021.navigation.navigateFrom
import com.hxb.myandroidapp_1021.navigation.onCompletionFrom
import com.hxb.myandroidapp_1021.navigation.openScanConfig
import com.hxb.myandroidapp_1021.navigation.safeBack

fun NavGraphBuilder.pickingGraph(navController: NavHostController) {
    composable<PickingList> { entry ->
        val viewModel = hiltViewModel<PickingListViewModel>(entry)
        entry.OnSubmitted(PICKING_SUBMITTED, viewModel::onPickingSubmitted)
        PickingListScreen(
            viewModel = viewModel,
            onBackClick = navController.safeBack(entry),
            onStartPickClick = { orderNo ->
                navController.navigateFrom(entry, PickingScan(orderNo))
            }
        )
    }

    composable<PickingScan> { entry ->
        PickingScanScreen(
            viewModel = hiltViewModel<PickingScanViewModel>(entry),
            onBackClick = navController.safeBack(entry),
            onSubmittedClick = navController.onCompletionFrom(entry) {
                navController.previousBackStackEntry?.savedStateHandle?.set(
                    PICKING_SUBMITTED,
                    true
                )
                navController.popBackStack()
            },
            onHomeClick = navController.backToDashboard(entry),
            onScanConfigClick = navController.openScanConfig(entry)
        )
    }
}
