package com.hxb.myandroidapp_1021.navigation.graph

import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hxb.myandroidapp_1021.feature.otherputaway.presentation.list.OtherPutawayListScreen
import com.hxb.myandroidapp_1021.feature.otherputaway.presentation.list.OtherPutawayListViewModel
import com.hxb.myandroidapp_1021.feature.otherputaway.presentation.scan.OtherPutawayScanScreen
import com.hxb.myandroidapp_1021.feature.otherputaway.presentation.scan.OtherPutawayScanViewModel
import com.hxb.myandroidapp_1021.navigation.OnSubmitted
import com.hxb.myandroidapp_1021.navigation.OtherPutawayList
import com.hxb.myandroidapp_1021.navigation.OtherPutawayScan
import com.hxb.myandroidapp_1021.navigation.SUBMITTED
import com.hxb.myandroidapp_1021.navigation.backToDashboard
import com.hxb.myandroidapp_1021.navigation.navigateFrom
import com.hxb.myandroidapp_1021.navigation.openScanConfig
import com.hxb.myandroidapp_1021.navigation.safeBack

fun NavGraphBuilder.otherPutawayGraph(navController: NavHostController) {
    composable<OtherPutawayList> { entry ->
        val viewModel = hiltViewModel<OtherPutawayListViewModel>(entry)
        entry.OnSubmitted(SUBMITTED, viewModel::reload)
        OtherPutawayListScreen(
            viewModel = viewModel,
            onBackClick = navController.safeBack(entry),
            onSelectOrder = { orderNo ->
                navController.navigateFrom(entry, OtherPutawayScan(orderNo))
            }
        )
    }

    composable<OtherPutawayScan> { entry ->
        val listEntry = remember(entry) { navController.getBackStackEntry<OtherPutawayList>() }
        OtherPutawayScanScreen(
            viewModel = hiltViewModel<OtherPutawayScanViewModel>(entry),
            onSubmitted = { listEntry.savedStateHandle[SUBMITTED] = true },
            onBackClick = navController.safeBack(entry),
            onHomeClick = navController.backToDashboard(entry),
            onScanConfigClick = navController.openScanConfig(entry)
        )
    }
}
