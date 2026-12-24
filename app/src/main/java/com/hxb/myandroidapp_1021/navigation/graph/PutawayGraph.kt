package com.hxb.myandroidapp_1021.navigation.graph

import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hxb.myandroidapp_1021.feature.putaway.presentation.confirm.PutawayConfirmScreen
import com.hxb.myandroidapp_1021.feature.putaway.presentation.list.PutawayListScreen
import com.hxb.myandroidapp_1021.feature.putaway.presentation.list.PutawayListViewModel
import com.hxb.myandroidapp_1021.navigation.OnSubmitted
import com.hxb.myandroidapp_1021.navigation.PUTAWAY_SUBMITTED
import com.hxb.myandroidapp_1021.navigation.PutawayConfirm
import com.hxb.myandroidapp_1021.navigation.PutawayList
import com.hxb.myandroidapp_1021.navigation.backToDashboard
import com.hxb.myandroidapp_1021.navigation.navigateFrom
import com.hxb.myandroidapp_1021.navigation.openScanConfig
import com.hxb.myandroidapp_1021.navigation.safeBack

fun NavGraphBuilder.putawayGraph(navController: NavHostController) {
    composable<PutawayList> { entry ->
        val viewModel = hiltViewModel<PutawayListViewModel>(entry)
        entry.OnSubmitted(PUTAWAY_SUBMITTED, viewModel::onPutawaySubmitted)
        PutawayListScreen(
            viewModel = viewModel,
            onBackClick = navController.safeBack(entry),
            onStartPutawayClick = { orderNo ->
                navController.navigateFrom(entry, PutawayConfirm(orderNo))
            }
        )
    }

    composable<PutawayConfirm> { entry ->
        val listEntry = remember(entry) { navController.getBackStackEntry<PutawayList>() }
        PutawayConfirmScreen(
            onSubmitted = {
                listEntry.savedStateHandle[PUTAWAY_SUBMITTED] = true
            },
            onBackClick = navController.safeBack(entry),
            onHomeClick = navController.backToDashboard(entry),
            onScanConfigClick = navController.openScanConfig(entry)
        )
    }
}
