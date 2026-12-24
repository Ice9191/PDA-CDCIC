package com.hxb.myandroidapp_1021.navigation.graph

import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hxb.myandroidapp_1021.feature.tempreturn.presentation.confirm.TempReturnConfirmScreen
import com.hxb.myandroidapp_1021.feature.tempreturn.presentation.list.TempReturnListScreen
import com.hxb.myandroidapp_1021.feature.tempreturn.presentation.list.TempReturnListViewModel
import com.hxb.myandroidapp_1021.navigation.OnSubmitted
import com.hxb.myandroidapp_1021.navigation.SUBMITTED
import com.hxb.myandroidapp_1021.navigation.TempReturn
import com.hxb.myandroidapp_1021.navigation.TempReturnConfirm
import com.hxb.myandroidapp_1021.navigation.backToDashboard
import com.hxb.myandroidapp_1021.navigation.navigateFrom
import com.hxb.myandroidapp_1021.navigation.safeBack

fun NavGraphBuilder.tempReturnGraph(navController: NavHostController) {
    composable<TempReturn> { entry ->
        val viewModel = hiltViewModel<TempReturnListViewModel>(entry)
        entry.OnSubmitted(SUBMITTED, viewModel::reload)
        TempReturnListScreen(
            viewModel = viewModel,
            onBackClick = navController.safeBack(entry),
            onSelectOrder = { orderNo ->
                navController.navigateFrom(entry, TempReturnConfirm(orderNo))
            }
        )
    }

    composable<TempReturnConfirm> { entry ->
        val listEntry = remember(entry) { navController.getBackStackEntry<TempReturn>() }
        TempReturnConfirmScreen(
            onSubmitted = { listEntry.savedStateHandle[SUBMITTED] = true },
            onBackClick = navController.safeBack(entry),
            onHomeClick = navController.backToDashboard(entry)
        )
    }
}
