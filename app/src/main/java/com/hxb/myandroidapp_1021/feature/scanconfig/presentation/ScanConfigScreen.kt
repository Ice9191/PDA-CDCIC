package com.hxb.myandroidapp_1021.feature.scanconfig.presentation

import androidx.compose.ui.tooling.preview.Preview
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hxb.myandroidapp_1021.core.ui.components.button.BottomButton
import com.hxb.myandroidapp_1021.core.ui.components.dialog.ConfirmDialog
import com.hxb.myandroidapp_1021.core.ui.components.input.DropdownSelection
import com.hxb.myandroidapp_1021.core.ui.components.input.OutlinedInputField
import com.hxb.myandroidapp_1021.core.ui.components.tab.ScanTabs
import com.hxb.myandroidapp_1021.core.ui.components.notification.ToastNotification
import com.hxb.myandroidapp_1021.core.ui.components.bar.TopAppBar
import kotlin.math.roundToInt

private val powerLevels = (1..33).toList()

@Composable
fun ScanConfigScreen(
    viewModel: ScanConfigViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onSaveSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ScanConfigContent(
        uiState = uiState,
        onTabSelected = viewModel::selectTab,
        onFormChange = viewModel::changeForm,
        onSaveClick = { viewModel.onSaveClick(onSaveSuccess) },
        onRestoreDefaults = viewModel::restoreDefaults,
        onNotificationDismiss = viewModel::dismissNotification,
        onBackClick = onBackClick
    )
}

@Composable
private fun ScanConfigContent(
    uiState: ScanConfigUiState,
    onTabSelected: (Int) -> Unit,
    onFormChange: (ScanConfigForm) -> Unit,
    onSaveClick: () -> Unit,
    onNotificationDismiss: () -> Unit,
    onBackClick: () -> Unit,
    onRestoreDefaults: () -> Unit
) {
    val settingsScroll = rememberScrollState()
    val filtersScroll = rememberScrollState()
    var showRestoreDialog by remember { mutableStateOf(false) }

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
                modifier = Modifier.fillMaxWidth()
            ) {
                BottomButton(
                    text = "恢复默认设置",
                    onClick = { showRestoreDialog = true },
                    enabled = uiState.canSave,
                    modifier = Modifier.weight(1f)
                )
                BottomButton(
                    text = "保存配置",
                    onClick = onSaveClick,
                    enabled = uiState.canSave,
                    modifier = Modifier.weight(1f)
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
                    ScanSettingsContent(uiState.form, onFormChange)
                }
            } else {
                Column(Modifier.verticalScroll(filtersScroll)) {
                    ScanFilterContent(uiState.form, filtersScroll, onFormChange)
                }
            }
            ToastNotification(
                message = uiState.notificationMessage,
                notificationId = uiState.notificationId,
                onDismiss = onNotificationDismiss
            )
        }
    }

    if (showRestoreDialog) {
        ConfirmDialog(
            title = "恢复默认设置",
            onConfirm = {
                showRestoreDialog = false
                onRestoreDefaults()
            },
            onDismiss = {
                showRestoreDialog = false
            },
            confirmText = "确认恢复",
            confirmEnabled = uiState.canSave
        ) {
            Text("确定要将所有读取参数和标签过滤设置恢复为默认值吗？")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScanSettingsContent(form: ScanConfigForm, onChange: (ScanConfigForm) -> Unit) {
    ConfigSection("RFID 读取", Icons.Default.Sensors) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("发射功率", Modifier.weight(1f))
            DropdownSelection(
                options = powerLevels,
                selected = form.power,
                onSelect = { power -> if (power != null) onChange(form.copy(power = power)) },
                modifier = Modifier.weight(1f),
                label = { "$it dBm" },
                allLabel = null
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("低", fontSize = 12.sp)
            Slider(
                value = form.power.toFloat(),
                onValueChange = { onChange(form.copy(power = it.roundToInt())) },
                valueRange = powerLevels.first().toFloat()..powerLevels.last().toFloat(),
                steps = powerLevels.size - 2,
                thumb = {},
                track = { state ->
                    val colors = SliderDefaults.colors()
                    // 按当前功率占最大功率的比例填充，让最低档 1 dBm 也显示一段蓝色。
                    val fraction = state.value / state.valueRange.endInclusive
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(colors.inactiveTrackColor)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(fraction)
                                .height(16.dp)
                                .background(colors.activeTrackColor)
                        )
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            )
            Text("高", fontSize = 12.sp)
        }
        HorizontalDivider()
        SelectionRow("会话机制", form.session, listOf("S0", "S1", "S2", "S3")) {
            onChange(form.copy(session = it))
        }
        HorizontalDivider()
        SelectionRow("翻转状态", form.target, listOf("A", "B")) {
            onChange(form.copy(target = it))
        }
        HorizontalDivider()
        SelectionRow("读取模式", form.readMode, listOf("连续读取", "单次读取")) {
            onChange(form.copy(readMode = it))
        }
        if (form.continuous) {
            HorizontalDivider()
            SelectionRow("触发方式", form.trigger, listOf("按键切换", "按住读取")) {
                onChange(form.copy(trigger = it))
            }
            HorizontalDivider()
            SelectionRow(
                "读取时长",
                form.duration,
                listOf("不限时", "5 秒", "10 秒", "15 秒", "30 秒", "60 秒")
            ) {
                onChange(form.copy(duration = it))
            }
            HorizontalDivider()
            SwitchRow(
                "全部读取完成后自动停止",
                form.autoStop
            ) { onChange(form.copy(autoStop = it)) }
        } else {
            HorizontalDivider()
            SelectionRow(
                "读取超时",
                form.singleReadTimeout,
                listOf("1 秒", "3 秒", "5 秒", "10 秒")
            ) {
                onChange(form.copy(singleReadTimeout = it))
            }
        }
    }
    ConfigSection("声音", Icons.AutoMirrored.Filled.VolumeUp) {
        SwitchRow("读取成功提示音", form.sound) { onChange(form.copy(sound = it)) }
    }
    ConfigSection("二维码与条形码", Icons.Default.QrCodeScanner) {
        SelectionRow(
            "扫码超时时间",
            form.barcodeTimeout,
            listOf("3 秒", "5 秒", "10 秒", "15 秒", "30 秒")
        ) {
            onChange(form.copy(barcodeTimeout = it))
        }
    }
}

@Composable
private fun ScanFilterContent(
    form: ScanConfigForm,
    filtersScroll: ScrollState,
    onChange: (ScanConfigForm) -> Unit
) {
    ConfigSection("读取次数", Icons.Default.Tag) {
        SwitchRow("读取次数过滤", form.continuous && form.countEnabled, enabled = form.continuous) {
            onChange(form.copy(countEnabled = it))
        }
        if (form.continuous && form.countEnabled) {
            HorizontalDivider()
            FilterPair("最低读取次数", "统计时间窗口", {
                FilterInput(form.minCount, "", KeyboardType.Number) {
                    onChange(
                        form.copy(
                            minCount = it
                        )
                    )
                }
            }) {
                ConfigDropdown(form.countWindow, listOf("0.5 秒", "1 秒", "2 秒", "3 秒", "5 秒")) {
                    onChange(form.copy(countWindow = it))
                }
            }
        }
    }
    ConfigSection("EPC 编码", Icons.Default.FilterList) {
        SwitchRow("EPC 编码过滤", form.epcEnabled) { onChange(form.copy(epcEnabled = it)) }
        if (form.epcEnabled) {
            HorizontalDivider()
            FilterPair("过滤规则", "匹配方式", {
                ConfigDropdown(form.epcPolicy, listOf("白名单", "黑名单")) {
                    onChange(
                        form.copy(
                            epcPolicy = it
                        )
                    )
                }
            }) {
                ConfigDropdown(
                    form.epcMatch,
                    listOf("前缀匹配", "后缀匹配", "包含匹配", "完全匹配")
                ) {
                    onChange(form.copy(epcMatch = it))
                }
            }
            val epcRow = remember { BringIntoViewRequester() }
            var epcFocused by remember { mutableStateOf(false) }
            // 键盘改变可视高度后，将整行输入框和底部留白一起滚入可视区域。
            if (epcFocused) {
                LaunchedEffect(filtersScroll.viewportSize) {
                    epcRow.bringIntoView()
                }
            }
            FilterPair(
                leftTitle = "匹配内容",
                rightTitle = "EPC 长度（字符）",
                modifier = Modifier
                    .bringIntoViewRequester(epcRow)
                    .onFocusChanged { epcFocused = it.hasFocus }
                    .focusGroup(),
                left = {
                    FilterInput(
                        form.epcPattern,
                        "十六进制",
                        KeyboardType.Ascii,
                        keepKeyboardOnFocusChange = true
                    ) { onChange(form.copy(epcPattern = it)) }
                },
                right = {
                    FilterInput(
                        form.epcLength,
                        "不限",
                        KeyboardType.Number,
                        keepKeyboardOnFocusChange = true
                    ) { onChange(form.copy(epcLength = it)) }
                }
            )
        }
    }
}

@Composable
private fun ConfigSection(title: String, icon: ImageVector, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = colors.primary
        )
        Text(title, color = colors.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .padding(horizontal = 16.dp)
    ) {
        content()
    }
}

@Composable
private fun SelectionRow(
    title: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, Modifier.weight(1f))
        Box(Modifier.weight(1f)) { ConfigDropdown(value, options, onSelect) }
    }
}

@Composable
private fun ConfigDropdown(value: String, options: List<String>, onSelect: (String) -> Unit) {
    DropdownSelection(
        options = options,
        selected = value,
        onSelect = { it?.let(onSelect) },
        allLabel = null
    )
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onChange
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
private fun FilterPair(
    leftTitle: String,
    rightTitle: String,
    left: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    right: @Composable () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(leftTitle, Modifier.weight(1f), fontSize = 14.sp)
        Text(rightTitle, Modifier.weight(1f), fontSize = 14.sp)
    }
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.weight(1f)) { left() }
        Box(Modifier.weight(1f)) { right() }
    }
}

@Composable
private fun FilterInput(
    value: String,
    placeholder: String,
    type: KeyboardType,
    keepKeyboardOnFocusChange: Boolean = false,
    onChange: (String) -> Unit
) {
    OutlinedInputField(
        value = value,
        onValueChange = onChange,
        placeholder = placeholder,
        showSearchIcon = false,
        horizontalPadding = 0.dp,
        keyboardOptions = KeyboardOptions(keyboardType = type),
        keepKeyboardOnFocusChange = keepKeyboardOnFocusChange
    )
}

@Preview(showBackground = true)
@Composable
private fun ScanConfigContentPreview() {
    ToolSystemPdaProjectTheme {
        ScanConfigContent(
            uiState = ScanConfigUiState(),
            onTabSelected = {},
            onFormChange = {},
            onSaveClick = {},
            onNotificationDismiss = {},
            onBackClick = {},
            onRestoreDefaults = {}
        )
    }
}
