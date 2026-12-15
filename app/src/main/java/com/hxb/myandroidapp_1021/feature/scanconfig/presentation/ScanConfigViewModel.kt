package com.hxb.myandroidapp_1021.feature.scanconfig.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.EpcMatch
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.EpcPolicy
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ReadMode
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ScanConfigModel
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ScanSession
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.ScanTarget
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.model.TriggerMode
import com.hxb.myandroidapp_1021.feature.scanconfig.domain.repository.ScanConfigRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class ScanConfigViewModel @Inject constructor(
    private val scanConfigRepository: ScanConfigRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ScanConfigUiState())
    val uiState: StateFlow<ScanConfigUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val form = scanConfigRepository.loadConfig().toForm()
                _uiState.update { it.copy(form = form, isLoaded = true) }
            } catch (_: IOException) {
                notify("读取配置失败，请重新进入页面")
            }
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index, notificationMessage = null) }
    }

    fun changeForm(form: ScanConfigForm) {
        if (!_uiState.value.canSave) return
        _uiState.update { it.copy(form = form, notificationMessage = null) }
    }

    // 将表单恢复为默认值
    fun restoreDefaults() {
        changeForm(ScanConfigModel().toForm())
    }

    fun onSaveClick(onSaveSuccess: () -> Unit) {
        val state = _uiState.value
        if (!state.canSave) return

        val form = state.form
        val error = validateFilters(form)
        if (error != null) {
            _uiState.update { it.copy(selectedTab = 1) }
            notify(error)
            return
        }

        _uiState.update { it.copy(isSaving = true, notificationMessage = null) }
        viewModelScope.launch {
            try {
                scanConfigRepository.saveConfig(form.toConfig())
                onSaveSuccess()
            } catch (_: IOException) {
                notify("保存配置失败，请重试")
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun dismissNotification() {
        _uiState.update { it.copy(notificationMessage = null) }
    }

    // 只校验当前生效的过滤项，单次读取时保留连续读取的次数设置。
    private fun validateFilters(form: ScanConfigForm): String? {
        if (form.continuous && form.countEnabled && (form.minCount.toIntOrNull() ?: 0) < 2) {
            return "最低读取次数请填写大于等于 2 的整数"
        }
        if (!form.epcEnabled) return null
        if (!form.epcPattern.matches(Regex("[0-9A-Fa-f]+"))) {
            return "匹配内容请填写十六进制字符 0–9、A–F"
        }
        if (form.epcLength.isEmpty()) return null
        val length = form.epcLength.toIntOrNull()
        if (length == null || length < 1) return "EPC 长度请填写正整数，留空表示不限"
        if (length < form.epcPattern.length ||
            (form.epcMatch == "完全匹配" && length != form.epcPattern.length)
        ) {
            return "EPC 长度与匹配内容不相符"
        }
        return null
    }

    private fun notify(message: String) {
        _uiState.update {
            it.copy(notificationMessage = message, notificationId = it.notificationId + 1)
        }
    }

    // 将页面显示的秒数转换为毫秒
    private fun String.toMillis(): Long =
        removeSuffix(" 秒").toBigDecimal().movePointRight(3).longValueExact()

    // 将毫秒转换为页面显示的秒数
    private fun Long.toSecondsLabel(): String =
        BigDecimal.valueOf(this, 3).stripTrailingZeros().toPlainString() + " 秒"

    // 将本地保存的扫描配置转换为页面表单
    private fun ScanConfigModel.toForm() = ScanConfigForm(
        power = power,
        session = session.name,
        target = target.name,
        readMode = when (readMode) {
            ReadMode.SINGLE -> "单次读取"
            ReadMode.CONTINUOUS -> "连续读取"
        },
        singleReadTimeout = singleReadTimeoutMs.toSecondsLabel(),
        trigger = when (trigger) {
            TriggerMode.HOLD -> "按住读取"
            TriggerMode.TOGGLE -> "按键切换"
        },
        duration = durationMs?.toSecondsLabel() ?: "不限时",
        autoStop = autoStop,
        sound = sound,
        barcodeTimeout = barcodeTimeoutMs.toSecondsLabel(),
        countEnabled = countEnabled,
        minCount = minCount.toString(),
        countWindow = countWindowMs.toSecondsLabel(),
        epcEnabled = epcEnabled,
        epcPolicy = when (epcPolicy) {
            EpcPolicy.WHITE_LIST -> "白名单"
            EpcPolicy.BLACK_LIST -> "黑名单"
        },
        epcMatch = when (epcMatch) {
            EpcMatch.PREFIX -> "前缀匹配"
            EpcMatch.SUFFIX -> "后缀匹配"
            EpcMatch.CONTAINS -> "包含匹配"
            EpcMatch.EXACT -> "完全匹配"
        },
        epcPattern = epcPattern,
        epcLength = epcLength?.toString().orEmpty()
    )

    private fun ScanConfigForm.toConfig(): ScanConfigModel {
        val defaults = ScanConfigModel()

        return ScanConfigModel(
            power = power,
            session = ScanSession.entries.firstOrNull {
                it.name == session
            } ?: defaults.session,
            target = ScanTarget.entries.firstOrNull {
                it.name == target
            } ?: defaults.target,
            readMode = if (continuous) ReadMode.CONTINUOUS else ReadMode.SINGLE,
            singleReadTimeoutMs = singleReadTimeout.toMillis(),
            trigger = if (trigger == "按住读取") TriggerMode.HOLD else TriggerMode.TOGGLE,
            durationMs = if (duration == "不限时") null else duration.toMillis(),
            autoStop = autoStop,
            sound = sound,
            barcodeTimeoutMs = barcodeTimeout.toMillis(),
            countEnabled = countEnabled,
            minCount = minCount.toIntOrNull()?.takeIf { it >= 2 } ?: defaults.minCount,
            countWindowMs = countWindow.toMillis(),
            epcEnabled = epcEnabled,
            epcPolicy = if (epcPolicy == "黑名单") {
                EpcPolicy.BLACK_LIST
            } else {
                EpcPolicy.WHITE_LIST
            },
            epcMatch = when (epcMatch) {
                "后缀匹配" -> EpcMatch.SUFFIX
                "包含匹配" -> EpcMatch.CONTAINS
                "完全匹配" -> EpcMatch.EXACT
                else -> EpcMatch.PREFIX
            },
            epcPattern = epcPattern,
            epcLength = epcLength.toIntOrNull()?.takeIf { it > 0 }
        )
    }
}
