package com.hxb.myandroidapp_1021.feature.dashboard.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.components.bar.DashboardUserHeader
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.button.DashboardMenuTile
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.refresh.PullToRefresh
import com.hxb.myandroidapp_1021.core.ui.components.section.DashboardSection
import com.hxb.myandroidapp_1021.core.ui.components.section.DashboardSkeleton
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onScanConfigClick: () -> Unit = {},
    onMenuClick: (Any) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DashboardContent(
        uiState = uiState,
        onLogoutClick = viewModel::onLogout,
        onScanConfigClick = onScanConfigClick,
        onErrorDismiss = viewModel::dismissError,
        onRetryLoad = viewModel::loadDashboard,
        onMenuClick = onMenuClick
    )
}

@Composable
private fun DashboardContent(
    uiState: MDashboardUiState,
    onLogoutClick: () -> Unit = {},
    onScanConfigClick: () -> Unit = {},
    onErrorDismiss: () -> Unit = {},
    onRetryLoad: () -> Unit = {},
    onMenuClick: (Any) -> Unit = {}
) {
    val user = uiState.user
    val sections = remember(user) { uiState.menuSections }
    val bgColor = MaterialTheme.colorScheme.background
    val dividerColor = MaterialTheme.colorScheme.outlineVariant

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = "工作台",
                onLogoutClick = onLogoutClick,
                onScanConfigClick = onScanConfigClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 首次进入由 ViewModel 自动加载，这里仅提供手动下拉刷新
            PullToRefresh(
                isRefreshing = uiState.isLoading,
                hasLoaded = !uiState.isLoading,
                onRefresh = onRetryLoad,
                autoRefresh = false,
                modifier = Modifier.fillMaxSize()
            ) { refreshHeader ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    refreshHeader()

                    DashboardUserHeader(
                        userName = user?.userName,
                        userRole = user?.userRole,
                        serverConnected = uiState.serverConnected,
                        serverText = uiState.serverText
                    )

                    HorizontalDivider(thickness = 1.dp, color = dividerColor)

                    if (uiState.isLoading && user == null) {
                        DashboardSkeleton()
                    } else if (user == null) {
                        Button(
                            onClick = onRetryLoad,
                            enabled = !uiState.isLoggingOut,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(16.dp)
                        ) {
                            Text("重试")
                        }
                    }

                    AnimatedVisibility(
                        visible = sections.isNotEmpty(),
                        enter = fadeIn(animationSpec = tween(durationMillis = 220))
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            sections.forEach { section ->
                                DashboardSection { columns ->
                                    Text(
                                        text = section.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    section.items.chunked(columns).forEach { items ->
                                        Row(Modifier.fillMaxWidth()) {
                                            items.forEach { item ->
                                                DashboardMenuTile(
                                                    title = item.title,
                                                    iconRes = item.iconRes,
                                                    onClick = { item.route?.let(onMenuClick) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            repeat(columns - items.size) {
                                                Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ToastNotification(
                message = uiState.errorMessage,
                notificationId = 0,
                onDismiss = onErrorDismiss,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardContentPreview() {
    ToolSystemPdaProjectTheme {
        DashboardContent(uiState = MDashboardUiState())
    }
}
