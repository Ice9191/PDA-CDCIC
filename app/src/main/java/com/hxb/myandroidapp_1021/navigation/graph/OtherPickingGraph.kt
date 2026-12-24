package com.hxb.myandroidapp_1021.navigation.graph

import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hxb.myandroidapp_1021.feature.otherpicking.presentation.list.OtherPickingListScreen
import com.hxb.myandroidapp_1021.feature.otherpicking.presentation.list.OtherPickingListViewModel
import com.hxb.myandroidapp_1021.feature.otherpicking.presentation.scan.OtherPickingScanScreen
import com.hxb.myandroidapp_1021.feature.otherpicking.presentation.scan.OtherPickingScanViewModel
import com.hxb.myandroidapp_1021.navigation.OnSubmitted
import com.hxb.myandroidapp_1021.navigation.OtherPickingList
import com.hxb.myandroidapp_1021.navigation.OtherPickingScan
import com.hxb.myandroidapp_1021.navigation.SUBMITTED
import com.hxb.myandroidapp_1021.navigation.backToDashboard
import com.hxb.myandroidapp_1021.navigation.navigateFrom
import com.hxb.myandroidapp_1021.navigation.onCompletionFrom
import com.hxb.myandroidapp_1021.navigation.openScanConfig
import com.hxb.myandroidapp_1021.navigation.safeBack

fun NavGraphBuilder.otherPickingGraph(navController: NavHostController) {
    composable<OtherPickingList> { entry ->
        val viewModel = hiltViewModel<OtherPickingListViewModel>(entry)
        entry.OnSubmitted(SUBMITTED, viewModel::reload)
        OtherPickingListScreen(
            viewModel = viewModel,
            onBackClick = navController.safeBack(entry),
            onSelectOrder = { orderNo ->
                navController.navigateFrom(entry, OtherPickingScan(orderNo))
            }
        )
    }

    composable<OtherPickingScan> { entry ->
        val listEntry = remember(entry) { navController.getBackStackEntry<OtherPickingList>() }
        OtherPickingScanScreen(
            viewModel = hiltViewModel<OtherPickingScanViewModel>(entry),
            onSubmittedClick = navController.onCompletionFrom(entry) {
                listEntry.savedStateHandle[SUBMITTED] = true
                navController.popBackStack()
            },
            onBackClick = navController.safeBack(entry),
            onHomeClick = navController.backToDashboard(entry),
            onScanConfigClick = navController.openScanConfig(entry)
        )
    }
}
