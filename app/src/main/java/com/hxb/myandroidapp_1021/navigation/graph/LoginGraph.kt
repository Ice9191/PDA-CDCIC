package com.hxb.myandroidapp_1021.navigation.graph

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hxb.myandroidapp_1021.feature.login.presentation.LoginScreen
import com.hxb.myandroidapp_1021.feature.login.presentation.LoginViewModel
import com.hxb.myandroidapp_1021.navigation.Login
import com.hxb.myandroidapp_1021.navigation.ServerConfig
import com.hxb.myandroidapp_1021.navigation.navigateFrom

fun NavGraphBuilder.loginGraph(
    navController: NavHostController,
    showServerConfig: Boolean,
    pendingLoginMessage: () -> String?,
    onMessageShown: () -> Unit
) {
    composable<Login>(
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) { entry ->
        val viewModel: LoginViewModel = hiltViewModel()
        val message = pendingLoginMessage()
        LaunchedEffect(message) {
            if (message != null) {
                viewModel.showNotification(message)
                onMessageShown()
            }
        }
        LoginScreen(
            viewModel = viewModel,
            onSettingsClick = if (showServerConfig) {
                {
                    navController.navigateFrom(entry, ServerConfig)
                }
            } else {
                null
            }
        )
    }
}
