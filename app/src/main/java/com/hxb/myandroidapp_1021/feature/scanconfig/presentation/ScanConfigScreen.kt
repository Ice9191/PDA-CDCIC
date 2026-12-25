package com.hxb.myandroidapp_1021.feature.scanconfig.presentation

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import com.hxb.myandroidapp_1021.core.ui.components.button.BottomButton
import com.hxb.myandroidapp_1021.core.ui.components.dialog.ConfirmDialog
import com.hxb.myandroidapp_1021.core.ui.components.input.CompactInputField
import com.hxb.myandroidapp_1021.core.ui.components.input.DropdownSelection
import com.hxb.myandroidapp_1021.core.ui.components.input.RequiredDropdown
import com.hxb.myandroidapp_1021.core.ui.components.input.RfidPowerSelector
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.row.LabeledInputPair
import com.hxb.myandroidapp_1021.core.ui.components.row.SelectionRow
import com.hxb.myandroidapp_1021.core.ui.components.row.SwitchRow
import com.hxb.myandroidapp_1021.core.ui.components.section.SettingsSection
import com.hxb.myandroidapp_1021.core.ui.components.tab.ScanTabs
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import com.hxb.myandroidapp_1021.feedback.business.scanconfig.ScanConfigFeedback
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigEpcMatch
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigEpcPolicy
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigReadMode
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigSession
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigTarget
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.enums.EScanConfigTriggerMode
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.MScanConfig
import java.math.BigDecimal

@Composable
fun ScanConfigScreen(
    viewModel: ScanConfigViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onSaveSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showRestoreDialog by remember { mutableStateOf(false) }
    ScanConfigContent(
        uiState = uiState,
        onTabSelected = viewModel::selectTab,
        onFormChange = viewModel::changeForm,
        onSaveClick = { viewModel.onSaveClick(onSaveSuccess) },
        onRestoreDefaults = { showRestoreDialog = true },
        onNotificationDismiss = viewModel::dismissNotification,
        onBackClick = onBackClick
    )

    if (showRestoreDialog) {
        ConfirmDialog(
            title = "恢复默认设置",
            onConfirm = {
                showRestoreDialog = false
                viewModel.restoreDefaults()
            },
            onDismiss = {
                showRestoreDialog = false
            },
            confirmText = "确认恢复",
            confirmEnabled = uiState.canSave
        ) {
            Text(ScanConfigFeedback.RESTORE_DEFAULTS_CONFIRM)
        }
    }
}

@Composable
private fun ScanConfigContent(
    uiState: MScanConfigUiState,
    onTabSelected: (Int) -> Unit,
    onFormChange: (MScanConfigForm) -> Unit,
    onSaveClick: () -> Unit,
    onNotificationDismiss: () -> Unit,
    onBackClick: () -> Unit,
    onRestoreDefaults: () -> Unit
) {
    fun secondsLabel(ms: Long): String =
        BigDecimal.valueOf(ms, 3).stripTrailingZeros().toPlainString() + " 秒"

    val form = uiState.form
    val config = form.config
    fun updateConfig(value: MScanConfig) = onFormChange(form.copy(config = value))

    val settingsScroll = rememberScrollState()
    val filtersScroll = rememberScrollState()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(title = "读取参数配置", onBackClick = onBackClick)
                ScanTabs(
                    labels = listOf("读取设置", "标签过滤"),
                    selectedIndex = uiState.selectedTab,
                    onTabSelected = onTabSelected
                )
            }
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                BottomButton(
                    text = "恢复默认设置",
                    onClick = onRestoreDefaults,
                    enabled = uiState.canSave,
                    modifier = Modifier.weight(1f),
                    horizontalPadding = 0.dp
                )
                BottomButton(
                    text = "保存配置",
                    onClick = onSaveClick,
                    enabled = uiState.canSave,
                    modifier = Modifier.weight(1f),
                    horizontalPadding = 0.dp
                )
            }
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
        ) {
            if (uiState.selectedTab == 0) {
                Column(Modifier.verticalScroll(settingsScroll)) {
                    SettingsSection("RFID 读取", Icons.Default.Sensors) {
                        RfidPowerSelector(config.power) {
                            updateConfig(config.copy(power = it))
                        }
                        HorizontalDivider()
                        SelectionRow("会话机制", config.session, EScanConfigSession.entries) {
                            updateConfig(config.copy(session = it))
                        }
                        HorizontalDivider()
                        SelectionRow("翻转状态", config.target, EScanConfigTarget.entries) {
                            updateConfig(config.copy(target = it))
                        }
                        HorizontalDivider()
                        SelectionRow(
                            "读取模式",
                            config.readMode,
                            listOf(EScanConfigReadMode.CONTINUOUS, EScanConfigReadMode.SINGLE),
                            label = { it.label }
                        ) {
                            updateConfig(config.copy(readMode = it))
                        }
                        if (form.continuous) {
                            HorizontalDivider()
                            SelectionRow(
                                "触发方式",
                                config.trigger,
                                EScanConfigTriggerMode.entries,
                                { it.label }) {
                                updateConfig(config.copy(trigger = it))
                            }
                            HorizontalDivider()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("读取时长", Modifier.weight(1f))
                                DropdownSelection(
                                    options = listOf(5000L, 10000L, 15000L, 30000L, 60000L),
                                    selected = config.durationMs,
                                    onSelect = { updateConfig(config.copy(durationMs = it)) },
                                    modifier = Modifier.weight(1f),
                                    label = ::secondsLabel,
                                    placeholder = "不限时",
                                    allLabel = "不限时"
                                )
                            }
                            HorizontalDivider()
                            SwitchRow(
                                "全部读取完成后自动停止",
                                config.autoStop
                            ) { updateConfig(config.copy(autoStop = it)) }
                        } else {
                            HorizontalDivider()
                            SelectionRow(
                                "读取超时",
                                config.singleReadTimeoutMs,
                                listOf(1000L, 3000L, 5000L, 10000L),
                                ::secondsLabel
                            ) {
                                updateConfig(config.copy(singleReadTimeoutMs = it))
                            }
                        }
                    }
                    SettingsSection("声音", Icons.AutoMirrored.Filled.VolumeUp) {
                        SwitchRow(
                            "读取成功提示音",
                            config.sound
                        ) { updateConfig(config.copy(sound = it)) }
                    }
                    SettingsSection("二维码与条形码", Icons.Default.QrCodeScanner) {
                        SelectionRow(
                            "扫码超时时间",
                            config.barcodeTimeoutMs,
                            listOf(3000L, 5000L, 10000L, 15000L, 30000L),
                            ::secondsLabel
                        ) {
                            updateConfig(config.copy(barcodeTimeoutMs = it))
                        }
                    }
                }
            } else {
                Column(Modifier.verticalScroll(filtersScroll)) {
                    SettingsSection("读取次数", Icons.Default.Tag) {
                        SwitchRow(
                            "读取次数过滤",
                            form.continuous && config.countEnabled,
                            enabled = form.continuous
                        ) {
                            updateConfig(config.copy(countEnabled = it))
                        }
                        if (form.continuous && config.countEnabled) {
                            HorizontalDivider()
                            LabeledInputPair("最低读取次数", "统计时间窗口", {
                                CompactInputField(form.minCount, "", KeyboardType.Number) {
                                    onFormChange(form.copy(minCount = it))
                                }
                            }) {
                                RequiredDropdown(
                                    config.countWindowMs,
                                    listOf(500L, 1000L, 2000L, 3000L, 5000L),
                                    ::secondsLabel
                                ) {
                                    updateConfig(config.copy(countWindowMs = it))
                                }
                            }
                        }
                    }
                    SettingsSection("EPC 编码", Icons.Default.FilterList) {
                        SwitchRow("EPC 编码过滤", config.epcEnabled) {
                            updateConfig(
                                config.copy(
                                    epcEnabled = it
                                )
                            )
                        }
                        if (config.epcEnabled) {
                            HorizontalDivider()
                            LabeledInputPair("过滤规则", "匹配方式", {
                                RequiredDropdown(
                                    config.epcPolicy,
                                    EScanConfigEpcPolicy.entries,
                                    { it.label }) {
                                    updateConfig(config.copy(epcPolicy = it))
                                }
                            }) {
                                RequiredDropdown(
                                    config.epcMatch, EScanConfigEpcMatch.entries, { it.label }
                                ) {
                                    updateConfig(config.copy(epcMatch = it))
                                }
                            }
                            val epcRow = remember { BringIntoViewRequester() }
                            var epcFocused by remember { mutableStateOf(false) }
                            if (epcFocused) {
                                LaunchedEffect(filtersScroll.viewportSize) {
                                    epcRow.bringIntoView()
                                }
                            }
                            LabeledInputPair(
                                leftTitle = "匹配内容",
                                rightTitle = "EPC 长度（字符）",
                                modifier = Modifier
                                    .bringIntoViewRequester(epcRow)
                                    .onFocusChanged { epcFocused = it.hasFocus }
                                    .focusGroup(),
                                left = {
                                    CompactInputField(
                                        config.epcPattern,
                                        "十六进制",
                                        KeyboardType.Ascii,
                                        keepKeyboardOnFocusChange = true
                                    ) { updateConfig(config.copy(epcPattern = it)) }
                                },
                                right = {
                                    CompactInputField(
                                        form.epcLength,
                                        "不限",
                                        KeyboardType.Number,
                                        keepKeyboardOnFocusChange = true
                                    ) { onFormChange(form.copy(epcLength = it)) }
                                }
                            )
                        }
                    }
                }
            }
            ToastNotification(
                message = uiState.notificationMessage,
                notificationId = uiState.notificationId,
                onDismiss = onNotificationDismiss
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScanConfigContentPreview() {
    ToolSystemPdaProjectTheme {
        ScanConfigContent(
            uiState = MScanConfigUiState(isLoaded = true),
            onTabSelected = {},
            onFormChange = {},
            onSaveClick = {},
            onNotificationDismiss = {},
            onBackClick = {},
            onRestoreDefaults = {}
        )
    }
}
