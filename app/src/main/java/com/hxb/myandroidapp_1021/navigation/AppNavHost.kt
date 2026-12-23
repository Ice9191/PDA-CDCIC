package com.hxb.myandroidapp_1021.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.navigation
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hxb.myandroidapp_1021.core.network.BASE_URL
import com.hxb.myandroidapp_1021.core.network.model.LoginState
import com.hxb.myandroidapp_1021.core.ui.common.LocalNavigationInputLocked
import com.hxb.myandroidapp_1021.feature.dashboard.presentation.DashboardScreen
import com.hxb.myandroidapp_1021.feature.login.presentation.LoginScreen
import com.hxb.myandroidapp_1021.feature.login.presentation.LoginViewModel
import com.hxb.myandroidapp_1021.feature.otherpicking.presentation.list.OtherPickingListScreen
import com.hxb.myandroidapp_1021.feature.otherpicking.presentation.list.OtherPickingListViewModel
import com.hxb.myandroidapp_1021.feature.otherpicking.presentation.scan.OtherPickingScanScreen
import com.hxb.myandroidapp_1021.feature.otherpicking.presentation.scan.OtherPickingScanViewModel
import com.hxb.myandroidapp_1021.feature.otherputaway.presentation.list.OtherPutawayListScreen
import com.hxb.myandroidapp_1021.feature.otherputaway.presentation.list.OtherPutawayListViewModel
import com.hxb.myandroidapp_1021.feature.otherputaway.presentation.scan.OtherPutawayScanScreen
import com.hxb.myandroidapp_1021.feature.otherputaway.presentation.scan.OtherPutawayScanViewModel
import com.hxb.myandroidapp_1021.feature.overduealert.presentation.OverdueAlertListScreen
import com.hxb.myandroidapp_1021.feature.picking.presentation.list.PickingListScreen
import com.hxb.myandroidapp_1021.feature.picking.presentation.list.PickingListViewModel
import com.hxb.myandroidapp_1021.feature.picking.presentation.scan.PickingScanScreen
import com.hxb.myandroidapp_1021.feature.picking.presentation.scan.PickingScanViewModel
import com.hxb.myandroidapp_1021.feature.putaway.presentation.confirm.PutawayConfirmScreen
import com.hxb.myandroidapp_1021.feature.putaway.presentation.list.PutawayListScreen
import com.hxb.myandroidapp_1021.feature.putaway.presentation.list.PutawayListViewModel
import com.hxb.myandroidapp_1021.feature.returns.presentation.list.ReturnListScreen
import com.hxb.myandroidapp_1021.feature.returns.presentation.list.ReturnListViewModel
import com.hxb.myandroidapp_1021.feature.returns.presentation.scan.ReturnScanScreen
import com.hxb.myandroidapp_1021.feature.returns.presentation.scan.ReturnScanViewModel
import com.hxb.myandroidapp_1021.feature.scanconfig.presentation.ScanConfigScreen
import com.hxb.myandroidapp_1021.feature.serverconfig.presentation.ServerConfigScreen
import com.hxb.myandroidapp_1021.feature.stockdetail.presentation.StockDetailListScreen
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.confirm.TempBorrowConfirmScreen
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.list.TempBorrowListScreen
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.list.TempBorrowListViewModel
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.searchtools.TempBorrowSearchToolsScreen
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.searchtools.TempBorrowSearchToolsViewModel
import com.hxb.myandroidapp_1021.feature.tempreturn.presentation.confirm.TempReturnConfirmScreen
import com.hxb.myandroidapp_1021.feature.tempreturn.presentation.list.TempReturnListScreen
import com.hxb.myandroidapp_1021.feature.tempreturn.presentation.list.TempReturnListViewModel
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

    fun safeBack(entry: NavBackStackEntry): () -> Unit = {
        navController.runFrom(entry) {
            if (navController.previousBackStackEntry != null) {
                navController.popBackStack()
            }
        }
    }

    fun backToDashboard(entry: NavBackStackEntry): () -> Unit = {
        navController.runFrom(entry) { navController.popBackStack<Dashboard>(false) }
    }

    fun openScanConfig(entry: NavBackStackEntry): () -> Unit = {
        navController.runFrom(entry) {
            navController.navigate(ScanConfig) { launchSingleTop = true }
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
        // 新页面从右向左完全滑入
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth }, // 从屏幕最右侧开始
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        },
        // 旧页面向左缓慢移动
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -fullWidth / 4 }, // 只向左移 1/4 屏幕，保持可见
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        },
        // 旧页面从左向右滑回原位
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -fullWidth / 4 }, // 从左边 1/4 处滑回
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        },
        // 当前页面向右滑出屏幕
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth }, // 完全滑向屏幕右侧
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        }
    ) {
        // 首页
        composable<Dashboard>(
            enterTransition = { EnterTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        ) { entry ->
            if (isSignedIn) {
                DashboardScreen(onScanConfigClick = openScanConfig(entry)) { route ->
                    navController.runFrom(entry) {
                        navController.navigate(route) { launchSingleTop = true }
                    }
                }
            }
        }
        // 登录页
        composable<Login>(
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        ) { entry ->
            val viewModel: LoginViewModel = hiltViewModel()
            LaunchedEffect(pendingLoginMessage) {
                pendingLoginMessage?.let { message ->
                    viewModel.showNotification(message)
                    pendingLoginMessage = null
                }
            }
            LoginScreen(
                viewModel = viewModel,
                onSettingsClick = if (showServerConfig) {
                    {
                        navController.runFrom(entry) {
                            navController.navigate(ServerConfig) { launchSingleTop = true }
                        }
                    }
                } else {
                    null
                }
            )
        }
        // 超期告警仅查询展示，不在 PDA 配置参数或处理告警。
        composable<OverdueAlertList> { entry ->
            OverdueAlertListScreen(onBackClick = safeBack(entry))
        }
        composable<StockDetailList> { entry ->
            StockDetailListScreen(onBackClick = safeBack(entry))
        }
        composable<ScanConfig> { entry ->
            ScanConfigScreen(
                onBackClick = safeBack(entry),
                onSaveSuccess = navController.onCompletionFrom(entry) {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
        if (showServerConfig) {
            composable<ServerConfig> { entry ->
                ServerConfigScreen(
                    onBackClick = safeBack(entry),
                    onSaveClick = navController.onCompletionFrom(entry) {
                        if (navController.previousBackStackEntry != null) navController.popBackStack()
                    }
                )
            }
        }
        // 上架
        composable<PutawayList> { entry ->
            val viewModel = hiltViewModel<PutawayListViewModel>(entry)
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                if (entry.savedStateHandle.remove<Boolean>("putawaySubmitted") == true) {
                    viewModel.onPutawaySubmitted()
                }
            }
            PutawayListScreen(
                viewModel = viewModel,
                onBackClick = safeBack(entry),
                onStartPutawayClick = { orderNo ->
                    navController.runFrom(entry) {
                        navController.navigate(PutawayConfirm(orderNo)) { launchSingleTop = true }
                    }
                }
            )
        }
        composable<PutawayConfirm> { entry ->
            val listEntry = remember(entry) { navController.getBackStackEntry<PutawayList>() }
            PutawayConfirmScreen(
                onSubmitted = {
                    listEntry.savedStateHandle["putawaySubmitted"] = true
                },
                onBackClick = safeBack(entry),
                onHomeClick = backToDashboard(entry),
                onScanConfigClick = openScanConfig(entry)
            )
        }
        // 借出
        composable<PickingList> { entry ->
            val viewModel = hiltViewModel<PickingListViewModel>(entry)
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                if (entry.savedStateHandle.remove<Boolean>("pickingSubmitted") == true) {
                    viewModel.onPickingSubmitted()
                }
            }
            PickingListScreen(
                viewModel = viewModel,
                onBackClick = safeBack(entry),
                onStartPickClick = { orderNo ->
                    navController.runFrom(entry) {
                        navController.navigate(PickingScan(orderNo)) { launchSingleTop = true }
                    }
                }
            )
        }
        composable<PickingScan> { entry ->
            PickingScanScreen(
                viewModel = hiltViewModel<PickingScanViewModel>(entry),
                onBackClick = safeBack(entry),
                onSubmittedClick = navController.onCompletionFrom(entry) {
                    navController.previousBackStackEntry?.savedStateHandle?.set("pickingSubmitted", true)
                    navController.popBackStack()
                },
                onHomeClick = backToDashboard(entry),
                onScanConfigClick = openScanConfig(entry)
            )
        }
        composable<OtherPickingList> { entry ->
            val viewModel = hiltViewModel<OtherPickingListViewModel>(entry)
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                if (entry.savedStateHandle.remove<Boolean>("submitted") == true) viewModel.reload()
            }
            OtherPickingListScreen(
                viewModel = viewModel,
                onBackClick = safeBack(entry),
                onSelectOrder = { orderNo ->
                    navController.runFrom(entry) {
                        navController.navigate(OtherPickingScan(orderNo)) { launchSingleTop = true }
                    }
                }
            )
        }
        composable<OtherPickingScan> { entry ->
            val listEntry = remember(entry) { navController.getBackStackEntry<OtherPickingList>() }
            OtherPickingScanScreen(
                viewModel = hiltViewModel<OtherPickingScanViewModel>(entry),
                onSubmittedClick = navController.onCompletionFrom(entry) {
                    listEntry.savedStateHandle["submitted"] = true
                    navController.popBackStack()
                },
                onBackClick = safeBack(entry),
                onHomeClick = backToDashboard(entry),
                onScanConfigClick = openScanConfig(entry)
            )
        }
        composable<OtherPutawayList> { entry ->
            val viewModel = hiltViewModel<OtherPutawayListViewModel>(entry)
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                if (entry.savedStateHandle.remove<Boolean>("submitted") == true) viewModel.reload()
            }
            OtherPutawayListScreen(
                viewModel = viewModel,
                onBackClick = safeBack(entry),
                onSelectOrder = { orderNo ->
                    navController.runFrom(entry) {
                        navController.navigate(OtherPutawayScan(orderNo)) { launchSingleTop = true }
                    }
                }
            )
        }
        composable<OtherPutawayScan> { entry ->
            val listEntry = remember(entry) { navController.getBackStackEntry<OtherPutawayList>() }
            OtherPutawayScanScreen(
                viewModel = hiltViewModel<OtherPutawayScanViewModel>(entry),
                onSubmitted = { listEntry.savedStateHandle["submitted"] = true },
                onBackClick = safeBack(entry),
                onHomeClick = backToDashboard(entry),
                onScanConfigClick = openScanConfig(entry)
            )
        }
        composable<ReturnList> { entry ->
            val viewModel = hiltViewModel<ReturnListViewModel>(entry)
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                if (entry.savedStateHandle.remove<Boolean>("submitted") == true) viewModel.reload()
            }
            ReturnListScreen(
                viewModel = viewModel,
                onBackClick = safeBack(entry),
                onSelectOrder = { orderNo ->
                    navController.runFrom(entry) {
                        navController.navigate(ReturnScan(orderNo)) { launchSingleTop = true }
                    }
                }
            )
        }
        composable<ReturnScan> { entry ->
            val listEntry = remember(entry) { navController.getBackStackEntry<ReturnList>() }
            ReturnScanScreen(
                viewModel = hiltViewModel<ReturnScanViewModel>(entry),
                onSubmitted = { listEntry.savedStateHandle["submitted"] = true },
                onBackClick = safeBack(entry),
                onHomeClick = backToDashboard(entry),
                onScanConfigClick = openScanConfig(entry)
            )
        }
        navigation<TempBorrow>(startDestination = TempBorrowList) {
            composable<TempBorrowList> { entry ->
                val graph = remember(entry) { navController.getBackStackEntry<TempBorrow>() }
                val viewModel = hiltViewModel<TempBorrowListViewModel>(graph)
                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    if (entry.savedStateHandle.remove<Boolean>("submitted") == true) viewModel.reload()
                }
                TempBorrowListScreen(
                    viewModel = viewModel,
                    onBackClick = safeBack(entry),
                    onSearchToolsClick = {
                        navController.runFrom(entry) {
                            navController.navigate(TempBorrowSearchTools) { launchSingleTop = true }
                        }
                    },
                    onSelectOrder = { orderNo ->
                        navController.runFrom(entry) {
                            navController.navigate(TempBorrowConfirm(orderNo)) { launchSingleTop = true }
                        }
                    }
                )
            }
            composable<TempBorrowSearchTools> { entry ->
                val graph = remember(entry) { navController.getBackStackEntry<TempBorrow>() }
                TempBorrowSearchToolsScreen(
                    draft = hiltViewModel<TempBorrowListViewModel>(graph),
                    viewModel = hiltViewModel<TempBorrowSearchToolsViewModel>(entry),
                    onBackClick = safeBack(entry),
                    onHomeClick = backToDashboard(entry)
                )
            }
            composable<TempBorrowConfirm> { entry ->
                val listEntry = remember(entry) { navController.getBackStackEntry<TempBorrowList>() }
                TempBorrowConfirmScreen(
                    onSubmitted = { listEntry.savedStateHandle["submitted"] = true },
                    onBackClick = safeBack(entry),
                    onHomeClick = backToDashboard(entry)
                )
            }
        }
        composable<TempReturn> { entry ->
            val viewModel = hiltViewModel<TempReturnListViewModel>(entry)
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                if (entry.savedStateHandle.remove<Boolean>("submitted") == true) viewModel.reload()
            }
            TempReturnListScreen(
                viewModel = viewModel,
                onBackClick = safeBack(entry),
                onSelectOrder = { orderNo ->
                    navController.runFrom(entry) {
                        navController.navigate(TempReturnConfirm(orderNo)) { launchSingleTop = true }
                    }
                }
            )
        }
        composable<TempReturnConfirm> { entry ->
            val listEntry = remember(entry) { navController.getBackStackEntry<TempReturn>() }
            TempReturnConfirmScreen(
                onSubmitted = { listEntry.savedStateHandle["submitted"] = true },
                onBackClick = safeBack(entry),
                onHomeClick = backToDashboard(entry)
            )
        }
    }
    LockNavigationInput(navController, onInputLockChanged)
}
