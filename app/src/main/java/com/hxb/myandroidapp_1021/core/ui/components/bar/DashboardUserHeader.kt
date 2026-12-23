package com.hxb.myandroidapp_1021.core.ui.components.bar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.theme.AppColors
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

/**
 * 顶部人员信息与服务器在线状态栏：使用本地姓名首字/图标徽章替代外网图片，保障离线可读性
 */
@Composable
fun DashboardUserHeader(
    userName: String?,
    userRole: String?,
    serverConnected: Boolean,
    serverText: String
) {
    val themeBlue = MaterialTheme.colorScheme.primary
    val onThemeBlue = MaterialTheme.colorScheme.onPrimary
    val avatarShape = RectangleShape
    val initialText = userName?.trim()?.firstOrNull()?.uppercase()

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
                text = userName?.let { "$it · ${userRole.orEmpty()}" }.orEmpty(),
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
 * 服务器连接状态胶囊：在线时状态圆点轻柔呼吸并平滑切换绿/灰配色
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

@Preview(showBackground = true)
@Composable
private fun DashboardUserHeaderPreview() {
    ToolSystemPdaProjectTheme {
        DashboardUserHeader("张三", "仓管员", true, "服务器已连接")
    }
}
