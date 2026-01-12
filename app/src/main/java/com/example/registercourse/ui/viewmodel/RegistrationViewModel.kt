package com.example.registercourse.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.registercourse.data.Participant
import com.example.registercourse.data.ParticipantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class RegistrationUiState(
    val userId: String = "",
    val fullName: String = "",
    val selectedTitle: String = "Prof.",
    val registrationType: Int = 1,
    val photoPath: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val duplicateIdWarning: String? = null
)

class RegistrationViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ParticipantRepository(application)
    
    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState
    
    fun updateUserId(userId: String) {
        _uiState.value = _uiState.value.copy(userId = userId, duplicateIdWarning = null)
    }
    
    fun updateFullName(fullName: String) {
        _uiState.value = _uiState.value.copy(fullName = fullName)
    }
    
    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(selectedTitle = title)
    }
    
    fun updateRegistrationType(type: Int) {
        _uiState.value = _uiState.value.copy(registrationType = type)
    }
    
    fun updatePhotoPath(path: String?) {
        _uiState.value = _uiState.value.copy(photoPath = path)
    }
    
    fun checkUserIdDuplicate() {
        val userIdStr = _uiState.value.userId.trim()
        if (userIdStr.isEmpty()) return
        
        viewModelScope.launch {
            try {
                val userId = userIdStr.toIntOrNull()
                if (userId != null) {
                    val exists = repository.checkUserIdExists(userId)
                    if (exists) {
                        _uiState.value = _uiState.value.copy(
                            duplicateIdWarning = "This ID is already in use! Please enter a different ID."
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(duplicateIdWarning = null)
                    }
                }
            } catch (e: Exception) {
                // Ignore errors during check
            }
        }
    }
    
    fun registerParticipant() {
        val state = _uiState.value
        val userIdStr = state.userId.trim()
        val fullName = state.fullName.trim()
        
        if (userIdStr.isEmpty() || fullName.isEmpty()) {
            _uiState.value = state.copy(errorMessage = "Please fill in all fields!")
            return
        }
        
        val userId = userIdStr.toIntOrNull()
        if (userId == null) {
            _uiState.value = state.copy(errorMessage = "Please enter a valid User ID!")
            return
        }
        
        viewModelScope.launch {
            try {
                // Check if ID already exists
                val exists = repository.checkUserIdExists(userId)
                if (exists) {
                    _uiState.value = state.copy(
                        errorMessage = "This ID is already in use! Please enter a different ID.",
                        duplicateIdWarning = "This ID is already in use! Please enter a different ID."
                    )
                    return@launch
                }
                
                _uiState.value = state.copy(isLoading = true, errorMessage = null)
                
                val participant = Participant(
                    userId = userId,
                    fullName = fullName,
                    title = state.selectedTitle,
                    registrationType = state.registrationType,
                    photoPath = state.photoPath
                )
                
                repository.insertParticipant(participant)
                
                _uiState.value = state.copy(
                    isLoading = false,
                    successMessage = "Registration completed successfully!",
                    userId = "",
                    fullName = "",
                    selectedTitle = "Prof.",
                    registrationType = 1,
                    photoPath = null,
                    duplicateIdWarning = null
                )
            } catch (e: Exception) {
                _uiState.value = state.copy(
                    isLoading = false,
                    errorMessage = "Error occurred during registration: ${e.message}"
                )
            }
        }
    }
    
    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null,
            duplicateIdWarning = null
        )
    }
}
