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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hxb.myandroidapp_1021.core.network.BASE_URL
import com.hxb.myandroidapp_1021.core.network.model.LoginState
import com.hxb.myandroidapp_1021.core.ui.common.LocalNavigationInputLocked
import com.hxb.myandroidapp_1021.feature.dashboard.presentation.DashboardScreen
import com.hxb.myandroidapp_1021.feature.login.presentation.LoginScreen
import com.hxb.myandroidapp_1021.feature.login.presentation.LoginViewModel
import com.hxb.myandroidapp_1021.feature.otherpicking.presentation.OtherPickingListScreen
import com.hxb.myandroidapp_1021.feature.otherpicking.presentation.OtherPickingListViewModel
import com.hxb.myandroidapp_1021.feature.otherpicking.presentation.OtherPickingScanScreen
import com.hxb.myandroidapp_1021.feature.otherpicking.presentation.OtherPickingScanViewModel
import com.hxb.myandroidapp_1021.feature.otherputaway.presentation.OtherPutawayListScreen
import com.hxb.myandroidapp_1021.feature.otherputaway.presentation.OtherPutawayListViewModel
import com.hxb.myandroidapp_1021.feature.otherputaway.presentation.OtherPutawayScanScreen
import com.hxb.myandroidapp_1021.feature.otherputaway.presentation.OtherPutawayScanViewModel
import com.hxb.myandroidapp_1021.feature.overduealert.presentation.OverdueAlertListScreen
import com.hxb.myandroidapp_1021.feature.picking.presentation.list.PickingListScreen
import com.hxb.myandroidapp_1021.feature.picking.presentation.list.PickingListViewModel
import com.hxb.myandroidapp_1021.feature.picking.presentation.scan.PickingScanScreen
import com.hxb.myandroidapp_1021.feature.picking.presentation.scan.PickingScanViewModel
import com.hxb.myandroidapp_1021.feature.putaway.presentation.confirm.PutawayConfirmScreen
import com.hxb.myandroidapp_1021.feature.putaway.presentation.list.PutawayListScreen
import com.hxb.myandroidapp_1021.feature.putaway.presentation.list.PutawayListViewModel
import com.hxb.myandroidapp_1021.feature.returns.presentation.ReturnListScreen
import com.hxb.myandroidapp_1021.feature.returns.presentation.ReturnListViewModel
import com.hxb.myandroidapp_1021.feature.returns.presentation.ReturnScanScreen
import com.hxb.myandroidapp_1021.feature.returns.presentation.ReturnScanViewModel
import com.hxb.myandroidapp_1021.feature.scanconfig.presentation.ScanConfigScreen
import com.hxb.myandroidapp_1021.feature.serverconfig.presentation.ServerConfigScreen
import com.hxb.myandroidapp_1021.feature.stockdetail.presentation.StockDetailListScreen
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.TempBorrowConfirmScreen
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.TempBorrowListScreen
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.TempBorrowListViewModel
import com.hxb.myandroidapp_1021.feature.tempborrow.presentation.TempBorrowSearchToolsScreen
import com.hxb.myandroidapp_1021.feature.tempreturn.presentation.TempReturnConfirmScreen
import com.hxb.myandroidapp_1021.feature.tempreturn.presentation.TempReturnListScreen
import com.hxb.myandroidapp_1021.feature.tempreturn.presentation.TempReturnListViewModel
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
                val dashboardEntry =
                    remember(entry) { navController.getBackStackEntry<Dashboard>() }
                val borrowViewModel = hiltViewModel<TempBorrowListViewModel>(dashboardEntry)
                val returnViewModel = hiltViewModel<TempReturnListViewModel>(dashboardEntry)
                DashboardScreen(onScanConfigClick = openScanConfig(entry)) { route ->
                    // 仅从首页进入时清除加载标记，使列表页的下拉刷新重新触发；
                    // 从确认页/工器具页返回列表页时不走这里，保留已加载状态。
                    when (route) {
                        TempBorrow -> borrowViewModel.markNotLoaded()
                        TempReturn -> returnViewModel.markNotLoaded()
                    }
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
        // 归还
        composable<ReturnList> { entry ->
            ReturnListScreen(
                flowViewModel = hiltViewModel<ReturnListViewModel>(entry),
                scanViewModel = hiltViewModel<ReturnScanViewModel>(entry),
                onBackClick = safeBack(entry),
                onStartReturnClick = {
                    navController.runFrom(entry) {
                        navController.navigate(ReturnScan) { launchSingleTop = true }
                    }
                }
            )
        }
        composable<ReturnScan> { entry ->
            val listEntry = remember(entry) { navController.getBackStackEntry<ReturnList>() }
            ReturnScanScreen(
                viewModel = hiltViewModel<ReturnScanViewModel>(listEntry),
                flowViewModel = hiltViewModel<ReturnListViewModel>(listEntry),
                onBackClick = safeBack(entry),
                onHomeClick = backToDashboard(entry),
                onScanConfigClick = openScanConfig(entry)
            )
        }
        // 临时借还与其他作业共享首页作用域的任务列表，返回首页保留进度，退出登录后随首页销毁。
        composable<TempBorrow> { entry ->
            val dashboardEntry = remember(entry) { navController.getBackStackEntry<Dashboard>() }
            val borrowViewModel = hiltViewModel<TempBorrowListViewModel>(dashboardEntry)
            TempBorrowListScreen(
                viewModel = borrowViewModel,
                onBackClick = safeBack(entry),
                onSearchToolsClick = {
                    navController.runFrom(entry) {
                        borrowViewModel.onToolQueryChange("")
                        navController.navigate(TempBorrowSearchTools) { launchSingleTop = true }
                    }
                },
                onSelectOrder = { orderNo ->
                    navController.runFrom(entry) {
                        borrowViewModel.selectOrder(orderNo)
                        navController.navigate(TempBorrowConfirm) { launchSingleTop = true }
                    }
                }
            )
        }
        composable<TempBorrowSearchTools> { entry ->
            val dashboardEntry = remember(entry) { navController.getBackStackEntry<Dashboard>() }
            val borrowViewModel = hiltViewModel<TempBorrowListViewModel>(dashboardEntry)
            TempBorrowSearchToolsScreen(
                viewModel = borrowViewModel,
                onBackClick = safeBack(entry),
                onHomeClick = {
                    navController.runFrom(entry) {
                        borrowViewModel.showList()
                        navController.popBackStack<Dashboard>(false)
                    }
                }
            )
        }
        composable<TempBorrowConfirm> { entry ->
            val dashboardEntry = remember(entry) { navController.getBackStackEntry<Dashboard>() }
            val borrowViewModel = hiltViewModel<TempBorrowListViewModel>(dashboardEntry)
            TempBorrowConfirmScreen(
                flowViewModel = borrowViewModel,
                onBackClick = safeBack(entry),
                onHomeClick = {
                    navController.runFrom(entry) {
                        borrowViewModel.showList()
                        navController.popBackStack<Dashboard>(false)
                    }
                }
            )
        }
        composable<TempReturn> { entry ->
            val dashboardEntry = remember(entry) { navController.getBackStackEntry<Dashboard>() }
            val returnViewModel = hiltViewModel<TempReturnListViewModel>(dashboardEntry)
            TempReturnListScreen(
                viewModel = returnViewModel,
                onBackClick = safeBack(entry),
                onSelectOrder = { orderNo ->
                    navController.runFrom(entry) {
                        returnViewModel.selectOrder(orderNo)
                        navController.navigate(TempReturnConfirm) { launchSingleTop = true }
                    }
                }
            )
        }
        composable<TempReturnConfirm> { entry ->
            val dashboardEntry = remember(entry) { navController.getBackStackEntry<Dashboard>() }
            val returnViewModel = hiltViewModel<TempReturnListViewModel>(dashboardEntry)
            TempReturnConfirmScreen(
                flowViewModel = returnViewModel,
                onBackClick = safeBack(entry),
                onHomeClick = {
                    navController.runFrom(entry) {
                        returnViewModel.showList()
                        navController.popBackStack<Dashboard>(false)
                    }
                }
            )
        }
        // 其他作业的核对记录保存在列表作用域；临时借出/归还生成的临时任务进入列表时由首页作用域的借还页面写入。
        composable<OtherPickingList> { entry ->
            val dashboardEntry = remember(entry) { navController.getBackStackEntry<Dashboard>() }
            val listViewModel = hiltViewModel<OtherPickingListViewModel>(entry)
            val borrowViewModel = hiltViewModel<TempBorrowListViewModel>(dashboardEntry)
            val taskState by listViewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) {
                borrowViewModel.pickingTasks().forEach(listViewModel::upsertTemporaryOrder)
            }
            LaunchedEffect(taskState.orders) { borrowViewModel.syncPicking(taskState.orders) }
            OtherPickingListScreen(
                viewModel = listViewModel,
                scanViewModel = hiltViewModel<OtherPickingScanViewModel>(entry),
                onBackClick = safeBack(entry),
                onStartClick = {
                    navController.runFrom(entry) {
                        navController.navigate(OtherPickingScan) { launchSingleTop = true }
                    }
                }
            )
        }
        composable<OtherPickingScan> { entry ->
            val listEntry = remember(entry) { navController.getBackStackEntry<OtherPickingList>() }
            OtherPickingScanScreen(
                viewModel = hiltViewModel<OtherPickingScanViewModel>(listEntry),
                listViewModel = hiltViewModel<OtherPickingListViewModel>(listEntry),
                onBackClick = safeBack(entry),
                onSubmittedClick = navController.onCompletionFrom(entry) {
                    navController.popBackStack<OtherPickingList>(false)
                },
                onHomeClick = backToDashboard(entry),
                onScanConfigClick = openScanConfig(entry)
            )
        }
        composable<OtherPutawayList> { entry ->
            val dashboardEntry = remember(entry) { navController.getBackStackEntry<Dashboard>() }
            val listViewModel = hiltViewModel<OtherPutawayListViewModel>(entry)
            val returnViewModel = hiltViewModel<TempReturnListViewModel>(dashboardEntry)
            val taskState by listViewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) {
                returnViewModel.putawayTasks().forEach(listViewModel::upsertTemporaryOrder)
            }
            LaunchedEffect(taskState.orders) { returnViewModel.syncPutaway(taskState.orders) }
            OtherPutawayListScreen(
                viewModel = listViewModel,
                scanViewModel = hiltViewModel<OtherPutawayScanViewModel>(entry),
                onBackClick = safeBack(entry),
                onStartClick = {
                    navController.runFrom(entry) {
                        navController.navigate(OtherPutawayScan) { launchSingleTop = true }
                    }
                }
            )
        }
        composable<OtherPutawayScan> { entry ->
            val listEntry = remember(entry) { navController.getBackStackEntry<OtherPutawayList>() }
            OtherPutawayScanScreen(
                viewModel = hiltViewModel<OtherPutawayScanViewModel>(listEntry),
                listViewModel = hiltViewModel<OtherPutawayListViewModel>(listEntry),
                onBackClick = safeBack(entry),
                onHomeClick = backToDashboard(entry),
                onScanConfigClick = openScanConfig(entry)
            )
        }
    }
    LockNavigationInput(navController, onInputLockChanged)
}
