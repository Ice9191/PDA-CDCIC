package com.hxb.myandroidapp_1021.feature.tempborrow.presentation.searchtools

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class TempBorrowSearchToolsViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(MTempBorrowSearchToolsUiState())
    val uiState = _uiState.asStateFlow()

    fun onToolQueryChange(value: String) {
        _uiState.update { it.copy(toolQuery = value) }
    }
}
