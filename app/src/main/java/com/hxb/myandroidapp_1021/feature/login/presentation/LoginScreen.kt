package com.hxb.myandroidapp_1021.feature.login.presentation

import androidx.compose.ui.tooling.preview.Preview
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import android.text.InputType
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.R
import com.hxb.myandroidapp_1021.core.ui.common.InputFocusDismissal
import com.hxb.myandroidapp_1021.core.ui.common.rememberThrottledClick
import com.hxb.myandroidapp_1021.core.ui.components.input.KeyboardPreservingTextField
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import kotlin.time.Duration.Companion.seconds

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onSettingsClick: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LoginContent(
        uiState = uiState,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisible = viewModel::togglePasswordVisible,
        onNotificationDismiss = viewModel::dismissNotification,
        onLoginClick = viewModel::login,
        onSettingsClick = onSettingsClick?.let { openSettings ->
            {
                viewModel.dismissNotification()
                openSettings()
            }
        }
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onNotificationDismiss: () -> Unit,
    onLoginClick: () -> Unit,
    onSettingsClick: (() -> Unit)?
) {
    // 状态管理
    val backgroundColor = MaterialTheme.colorScheme.background
    val themeBlue = MaterialTheme.colorScheme.primary
    val errorColor = MaterialTheme.colorScheme.error
    val cardColor = MaterialTheme.colorScheme.surface
    val fieldColors = OutlinedTextFieldDefaults.colors(
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        focusedBorderColor = themeBlue,
        cursorColor = themeBlue,
        focusedPlaceholderColor = MaterialTheme.colorScheme.outline,
        unfocusedPlaceholderColor = MaterialTheme.colorScheme.outline,
        errorTextColor = errorColor,
        errorPlaceholderColor = errorColor
    )
    val image =
        if (uiState.passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
    val focusManager = LocalFocusManager.current
    val throttledLoginClick = rememberThrottledClick { onLoginClick() }
    // 仅密码框聚焦时上移，切换焦点时通过权重动画平滑过渡高度避免瞬移
    var passwordFocused by remember { mutableStateOf(false) }
    val imeWeight by animateFloatAsState(
        targetValue = if (passwordFocused) 0.5f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "loginImeWeight"
    )
    val imeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding() * imeWeight

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // 固定背景置于 Scaffold 下方，键盘弹出上移表单时不跟随拉伸或位移
        LoginBackground(modifier = Modifier.fillMaxSize())

        Scaffold(
            modifier = Modifier.padding(bottom = imeBottom),
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = "",
                    onConfigClick = onSettingsClick?.let { openSettings ->
                        {
                            focusManager.clearFocus()
                            openSettings()
                        }
                    }
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
            ) {
                InputFocusDismissal(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = paddingValues.calculateBottomPadding() + 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.weight(1f))

                        // === 1. 顶部 PDA 图标和标题 ===
                        Image(
                            painter = painterResource(R.drawable.ic_pda_logo),
                            contentDescription = "PDA logo",
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "工器具库系统：PDA端",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // === 2. 中间表单卡片 ===
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            colors = CardDefaults.cardColors(containerColor = cardColor)
                        ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 24.dp)
                        ) {
                            KeyboardPreservingTextField(
                                value = uiState.username,
                                onValueChange = onUsernameChange,
                                modifier = Modifier.fillMaxWidth(),
                                inputType = InputType.TYPE_CLASS_TEXT,
                                placeholder = { Text("请输入账号") },
                                isError = uiState.usernameError,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Account",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                trailingIcon = if (uiState.username.isNotEmpty()) {
                                    {
                                        IconButton(
                                            shape = RoundedCornerShape(4.dp),
                                            onClick = { onUsernameChange("") }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Clear,
                                                contentDescription = "Clear account",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                } else {
                                    null
                                },
                                colors = fieldColors
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            KeyboardPreservingTextField(
                                value = uiState.password,
                                onValueChange = onPasswordChange,
                                modifier = Modifier.fillMaxWidth(),
                                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD,
                                obscureText = !uiState.passwordVisible,
                                onFocusChanged = { passwordFocused = it },
                                placeholder = { Text("请输入密码") },
                                isError = uiState.passwordError,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Password",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        shape = RoundedCornerShape(4.dp),
                                        onClick = onTogglePasswordVisible
                                    ) {
                                        Icon(
                                            imageVector = image,
                                            contentDescription = "Toggle password visibility",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                colors = fieldColors
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // === 3. 卡片下方登录按钮 ===
                    Button(
                        onClick = throttledLoginClick,
                        enabled = !uiState.isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .height(48.dp),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = themeBlue)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(text = "登录", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "版本号：v1.0",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

                ToastNotification(
                    message = uiState.notificationMessage,
                    notificationId = uiState.notificationId,
                    onDismiss = onNotificationDismiss,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = paddingValues.calculateTopPadding()),
                    duration = 3.seconds
                )
            }
        }
    }
}

/**
 * 极简工业图纸风登录页背景：浅灰工程方格底纹与下方实色斜切分区。
 */
@Composable
private fun LoginBackground(modifier: Modifier = Modifier) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val planeColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
    val accentLineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val gridStep = 32.dp.toPx()
        val strokeThin = 0.6.dp.toPx()

        var x = gridStep
        while (x < w) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = strokeThin)
            x += gridStep
        }
        var y = gridStep
        while (y < h) {
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = strokeThin)
            y += gridStep
        }

        val leftY = h * 0.66f
        val rightY = h * 0.56f
        val planePath = Path().apply {
            moveTo(0f, leftY)
            lineTo(w, rightY)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = planePath, color = planeColor)
        drawLine(
            color = accentLineColor,
            start = Offset(0f, leftY),
            end = Offset(w, rightY),
            strokeWidth = 1.dp.toPx()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginContentPreview() {
    ToolSystemPdaProjectTheme {
        LoginContent(
            uiState = LoginUiState(),
            onUsernameChange = {},
            onPasswordChange = {},
            onTogglePasswordVisible = {},
            onNotificationDismiss = {},
            onLoginClick = {},
            onSettingsClick = {}
        )
    }
}
