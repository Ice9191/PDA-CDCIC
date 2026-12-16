package com.hxb.myandroidapp_1021.feature.dashboard.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.components.PullToRefresh
import com.hxb.myandroidapp_1021.core.ui.components.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.feature.dashboard.domain.model.DashboardData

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
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onScanConfigClick: () -> Unit,
    onMenuClick: (Any) -> Unit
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
fun DashboardContent(
    uiState: DashboardUiState,
    onLogoutClick: () -> Unit,
    onScanConfigClick: () -> Unit,
    onErrorDismiss: () -> Unit,
    onRetryLoad: () -> Unit,
    onMenuClick: (Any) -> Unit
) {
    val user = uiState.user
    val themeBlue = MaterialTheme.colorScheme.primary
}

@Composable
fun DashboardContent(
    uiState: DashboardUiState,
    onLogoutClick: () -> Unit = {},
    onScanConfigClick: () -> Unit = {},
    onErrorDismiss: () -> Unit = {},
    onRetryLoad: () -> Unit = {},
    onMenuClick: (Any) -> Unit = {}
) {
    val user = uiState.user
    val themeBlue = MaterialTheme.colorScheme.primary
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
            // 首次进入由 ViewModel 自动加载，这里仅提供手动下拉刷新。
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

                    UserHeaderBar(
                        user = user,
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
                        visible = uiState.menuSections.isNotEmpty(),
                        enter = fadeIn(animationSpec = tween(durationMillis = 220))
                    ) {
                        Column {
                            uiState.menuSections.forEach { section ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(bottom = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .height(14.dp)
                                                .background(themeBlue, RoundedCornerShape(2.dp))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = section.title,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        section.items.chunked(2).forEach { items ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                items.forEach { item ->
                                                    DashboardMenuTile(
                                                        item = item,
                                                        onClick = { onMenuClick(item.route) },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                                if (items.size == 1) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(thickness = 1.dp, color = dividerColor)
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

/**
 * 顶部人员信息与服务器在线状态栏：使用本地姓名首字/图标徽章替代外网图片，保障离线可读性。
 */
@Composable
private fun UserHeaderBar(
    user: DashboardData?,
    serverConnected: Boolean,
    serverText: String
) {
    val themeBlue = MaterialTheme.colorScheme.primary
    val onThemeBlue = MaterialTheme.colorScheme.onPrimary
    val avatarShape = RectangleShape
    val initialText = user?.userName?.trim()?.firstOrNull()?.uppercase()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(themeBlue, avatarShape),
            contentAlignment = Alignment.Center
        ) {
            if (initialText != null) {
                Text(
                    text = initialText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = onThemeBlue
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "User avatar",
                    tint = onThemeBlue,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "欢迎回来",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = user?.let { "${it.userName} · ${it.userRole}" }.orEmpty(),
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        ServerStatusBadge(
            connected = serverConnected,
            text = serverText
        )
    }
}

/**
 * 服务器连接状态胶囊：在线时状态圆点轻柔呼吸并平滑切换绿/灰配色。
 */
@Composable
private fun ServerStatusBadge(
    connected: Boolean,
    text: String
) {
    val bgColor by animateColorAsState(
        targetValue = if (connected) AppColors.ReadBackground else AppColors.UnreadBackground,
        animationSpec = tween(durationMillis = 250),
        label = "serverBadgeBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (connected) AppColors.ReadText else AppColors.UnreadText,
        animationSpec = tween(durationMillis = 250),
        label = "serverBadgeContent"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "serverStatusPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "serverStatusAlpha"
    )
    val dotAlpha = if (connected) pulseAlpha else 1f

    Row(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(contentColor.copy(alpha = dotAlpha), CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = contentColor
        )
    }
}

/**
 * 首页功能入口磁贴：外围直角轮廓与独立图标底框。
 */
@Composable
private fun DashboardMenuTile(
    item: MenuItemData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconShape = RoundedCornerShape(4.dp)
    val accentColor = MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier
            .clip(RectangleShape)
            .clickable(onClick = onClick),
        shape = RectangleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.14f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(MaterialTheme.colorScheme.surface, iconShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(item.iconRes),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = item.title,
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 首次加载首页权限菜单时的脉冲骨架占位块，避免接口返回后页面布局突然跳变。
 */
@Composable
private fun DashboardSkeleton() {
    val infiniteTransition = rememberInfiniteTransition(label = "dashboardSkeleton")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dashboardSkeletonAlpha"
    )
    val blockColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = pulseAlpha)
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    val itemShape = RoundedCornerShape(4.dp)

    // 初始骨架按当前 6 个一级菜单分组渲染，每组一行，避免加载前后高度落差过大。
    Column {
        repeat(6) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(88.dp)
                        .height(16.dp)
                        .background(blockColor, itemShape)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(2) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .background(blockColor)
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = dividerColor)
        }
    }
}
