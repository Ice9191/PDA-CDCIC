package com.hxb.myandroidapp_1021.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.hxb.myandroidapp_1021.core.network.BASE_URL
import com.hxb.myandroidapp_1021.core.network.model.LoginState
import com.hxb.myandroidapp_1021.core.ui.components.window.LocalNavigationInputLocked
import com.hxb.myandroidapp_1021.navigation.graph.dashboardGraph
import com.hxb.myandroidapp_1021.navigation.graph.loginGraph
import com.hxb.myandroidapp_1021.navigation.graph.otherPickingGraph
import com.hxb.myandroidapp_1021.navigation.graph.otherPutawayGraph
import com.hxb.myandroidapp_1021.navigation.graph.overdueAlertGraph
import com.hxb.myandroidapp_1021.navigation.graph.pickingGraph
import com.hxb.myandroidapp_1021.navigation.graph.putawayGraph
import com.hxb.myandroidapp_1021.navigation.graph.returnsGraph
import com.hxb.myandroidapp_1021.navigation.graph.scanConfigGraph
import com.hxb.myandroidapp_1021.navigation.graph.serverConfigGraph
import com.hxb.myandroidapp_1021.navigation.graph.stockDetailGraph
import com.hxb.myandroidapp_1021.navigation.graph.tempBorrowGraph
import com.hxb.myandroidapp_1021.navigation.graph.tempReturnGraph
import kotlinx.coroutines.flow.Flow

@Composable
fun AppNavHost(loginState: Flow<LoginState>, onInputLockChanged: (Boolean) -> Unit) {
    val state by loginState.collectAsStateWithLifecycle(initialValue = LoginState())
    if (state.isRestoring) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val isSignedIn = state.isSignedIn
    val navController = rememberNavController()
    val showServerConfig = BASE_URL == null
    var pendingLoginMessage by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(navController, isSignedIn, state.message) {
        if (isSignedIn) {
            // 登录成功回到首页并清空登录页，返回键不会回到登录。
            if (navController.currentDestination?.hasRoute<Login>() == true) {
                navController.navigate(Dashboard) {
                    popUpTo<Login> { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            pendingLoginMessage = state.message
            if (
                navController.currentDestination?.hasRoute<Login>() != true &&
                navController.previousBackStackEntry?.destination?.hasRoute<Login>() != true
            ) {
                navController.navigate(Login) {
                    popUpTo<Dashboard> { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    val pageSemantics = if (LocalNavigationInputLocked.current) {
        Modifier.clearAndSetSemantics {}
    } else {
        Modifier
    }

    NavHost(
        navController = navController,
        startDestination = Dashboard,
        modifier = Modifier
            .fillMaxSize()
            .blockNavigationGestures(navController)
            .then(pageSemantics)
            .background(MaterialTheme.colorScheme.background),
        enterTransition = { slideInFromRight },
        exitTransition = { slideOutToLeft },
        popEnterTransition = { slideInFromLeft },
        popExitTransition = { slideOutToRight }
    ) {
        dashboardGraph(navController, isSignedIn)
        loginGraph(
            navController = navController,
            showServerConfig = showServerConfig,
            pendingLoginMessage = { pendingLoginMessage },
            onMessageShown = { pendingLoginMessage = null }
        )
        overdueAlertGraph(navController)
        stockDetailGraph(navController)
        scanConfigGraph(navController)
        if (showServerConfig) serverConfigGraph(navController)
        putawayGraph(navController)
        pickingGraph(navController)
        otherPickingGraph(navController)
        otherPutawayGraph(navController)
        returnsGraph(navController)
        tempBorrowGraph(navController)
        tempReturnGraph(navController)
    }
    LockNavigationInput(navController, onInputLockChanged)
}

private val transitionSpec = tween<IntOffset>(durationMillis = 800, easing = FastOutSlowInEasing)
private val slideInFromRight = slideInHorizontally(transitionSpec) { it }
private val slideOutToLeft = slideOutHorizontally(transitionSpec) { -it / 4 }
private val slideInFromLeft = slideInHorizontally(transitionSpec) { -it / 4 }
private val slideOutToRight = slideOutHorizontally(transitionSpec) { it }
