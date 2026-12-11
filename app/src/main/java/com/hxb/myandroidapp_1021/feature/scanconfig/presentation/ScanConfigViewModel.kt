package com.hxb.myandroidapp_1021.feature.scanconfig.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class ScanConfigViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(ScanConfigUiState())
    val uiState: StateFlow<ScanConfigUiState> = _uiState.asStateFlow()

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index, notificationMessage = null) }
    }

    fun changeForm(form: ScanConfigForm) {
        _uiState.update { it.copy(form = form, notificationMessage = null) }
    }

    fun onSaveClick() {
        _uiState.update { state ->
            val error = validateFilters(state.form)
            state.copy(
                selectedTab = if (error == null) state.selectedTab else 1,
                notificationMessage = error ?: "校验通过，当前仅预览，未保存配置",
                notificationId = state.notificationId + 1
            )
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
}
