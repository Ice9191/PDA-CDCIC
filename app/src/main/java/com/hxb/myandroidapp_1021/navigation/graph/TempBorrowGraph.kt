package com.hxb.myandroidapp_1021.navigation.graph

import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.confirm.TempBorrowConfirmScreen
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.list.TempBorrowListScreen
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.list.TempBorrowListViewModel
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.searchtools.TempBorrowSearchToolsScreen
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.searchtools.TempBorrowSearchToolsViewModel
import com.hxb.myandroidapp_1021.navigation.OnSubmitted
import com.hxb.myandroidapp_1021.navigation.SUBMITTED
import com.hxb.myandroidapp_1021.navigation.TempBorrow
import com.hxb.myandroidapp_1021.navigation.TempBorrowConfirm
import com.hxb.myandroidapp_1021.navigation.TempBorrowList
import com.hxb.myandroidapp_1021.navigation.TempBorrowSearchTools
import com.hxb.myandroidapp_1021.navigation.backToDashboard
import com.hxb.myandroidapp_1021.navigation.navigateFrom
import com.hxb.myandroidapp_1021.navigation.safeBack

fun NavGraphBuilder.tempBorrowGraph(navController: NavHostController) {
    navigation<TempBorrow>(startDestination = TempBorrowList) {
        composable<TempBorrowList> { entry ->
            val graph = remember(entry) { navController.getBackStackEntry<TempBorrow>() }
            val viewModel = hiltViewModel<TempBorrowListViewModel>(graph)
            entry.OnSubmitted(SUBMITTED, viewModel::reload)
            TempBorrowListScreen(
                viewModel = viewModel,
                onBackClick = navController.safeBack(entry),
                onSearchToolsClick = {
                    navController.navigateFrom(entry, TempBorrowSearchTools)
                },
                onSelectOrder = { orderNo ->
                    navController.navigateFrom(entry, TempBorrowConfirm(orderNo))
                }
            )
        }

        composable<TempBorrowSearchTools> { entry ->
            val graph = remember(entry) { navController.getBackStackEntry<TempBorrow>() }
            TempBorrowSearchToolsScreen(
                draft = hiltViewModel<TempBorrowListViewModel>(graph),
                viewModel = hiltViewModel<TempBorrowSearchToolsViewModel>(entry),
                onBackClick = navController.safeBack(entry),
                onHomeClick = navController.backToDashboard(entry)
            )
        }

        composable<TempBorrowConfirm> { entry ->
            val listEntry =
                remember(entry) { navController.getBackStackEntry<TempBorrowList>() }
            TempBorrowConfirmScreen(
                onSubmitted = { listEntry.savedStateHandle[SUBMITTED] = true },
                onBackClick = navController.safeBack(entry),
                onHomeClick = navController.backToDashboard(entry)
            )
        }
    }
}
