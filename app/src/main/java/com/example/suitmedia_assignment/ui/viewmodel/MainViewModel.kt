package com.example.suitmedia_assignment.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MainUiState(
    val nameInput: String = "",
    val palindromeInput: String = "",
    val submittedName: String = "",
    val selectedUserName: String? = null
)

class MainViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun onNameInputChanged(value: String) {
        _uiState.update { it.copy(nameInput = value) }
    }

    fun onPalindromeInputChanged(value: String) {
        _uiState.update { it.copy(palindromeInput = value) }
    }

    fun submitName() {
        _uiState.update { it.copy(submittedName = it.nameInput.trim()) }
    }

    fun selectUser(fullName: String) {
        _uiState.update { it.copy(selectedUserName = fullName) }
    }
}
