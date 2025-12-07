package com.example.myapplication.Messages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.RemarkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class RemarkViewModel @Inject constructor(
    private val remarkRepository: RemarkRepository,
    private val userId: String,
    private val originalNickname: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(RemarkUiState())
    val uiState: StateFlow<RemarkUiState> = _uiState.asStateFlow()

    init {
        loadRemark()
    }

    private fun loadRemark() {
        viewModelScope.launch {
            remarkRepository.getRemark(userId).collect { remark ->
                _uiState.value = _uiState.value.copy(
                    currentRemark = remark ?: "",
                    displayName = remark ?: originalNickname
                )
            }
        }
    }

    fun updateRemark(newRemark: String) {
        _uiState.value = _uiState.value.copy(
            currentRemark = newRemark,
            displayName = if (newRemark.isNotEmpty()) newRemark else originalNickname
        )
    }

    fun saveRemark() {
        viewModelScope.launch {
            val remark = _uiState.value.currentRemark
            if (remark.isNotEmpty()) {
                remarkRepository.saveRemark(userId, remark)
            } else {
                remarkRepository.deleteRemark(userId)
            }
        }
    }
}

data class RemarkUiState(
    val currentRemark: String = "",
    val displayName: String = ""
)