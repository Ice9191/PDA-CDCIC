package com.hxb.myandroidapp_1021.navigation.graph

import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hxb.myandroidapp_1021.feature.returns.presentation.list.ReturnListScreen
import com.hxb.myandroidapp_1021.feature.returns.presentation.list.ReturnListViewModel
import com.hxb.myandroidapp_1021.feature.returns.presentation.scan.ReturnScanScreen
import com.hxb.myandroidapp_1021.feature.returns.presentation.scan.ReturnScanViewModel
import com.hxb.myandroidapp_1021.navigation.OnSubmitted
import com.hxb.myandroidapp_1021.navigation.ReturnList
import com.hxb.myandroidapp_1021.navigation.ReturnScan
import com.hxb.myandroidapp_1021.navigation.SUBMITTED
import com.hxb.myandroidapp_1021.navigation.backToDashboard
import com.hxb.myandroidapp_1021.navigation.navigateFrom
import com.hxb.myandroidapp_1021.navigation.openScanConfig
import com.hxb.myandroidapp_1021.navigation.safeBack

fun NavGraphBuilder.returnsGraph(navController: NavHostController) {
    composable<ReturnList> { entry ->
        val viewModel = hiltViewModel<ReturnListViewModel>(entry)
        entry.OnSubmitted(SUBMITTED, viewModel::reload)
        ReturnListScreen(
            viewModel = viewModel,
            onBackClick = navController.safeBack(entry),
            onSelectOrder = { orderNo ->
                navController.navigateFrom(entry, ReturnScan(orderNo))
            }
        )
    }

    composable<ReturnScan> { entry ->
        val listEntry = remember(entry) { navController.getBackStackEntry<ReturnList>() }
        ReturnScanScreen(
            viewModel = hiltViewModel<ReturnScanViewModel>(entry),
            onSubmitted = { listEntry.savedStateHandle[SUBMITTED] = true },
            onBackClick = navController.safeBack(entry),
            onHomeClick = navController.backToDashboard(entry),
            onScanConfigClick = navController.openScanConfig(entry)
        )
    }
}
