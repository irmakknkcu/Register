package com.example.registercourse.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.registercourse.data.Participant
import com.example.registercourse.data.ParticipantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class VerificationUiState(
    val searchUserId: String = "",
    val participant: Participant? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val notFound: Boolean = false
)

class VerificationViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ParticipantRepository(application)
    
    private val _uiState = MutableStateFlow(VerificationUiState())
    val uiState: StateFlow<VerificationUiState> = _uiState
    
    fun updateSearchUserId(userId: String) {
        _uiState.value = _uiState.value.copy(searchUserId = userId, errorMessage = null, notFound = false)
    }
    
    fun verifyParticipant() {
        val userIdStr = _uiState.value.searchUserId.trim()
        
        if (userIdStr.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please enter a User ID!",
                notFound = false
            )
            return
        }
        
        val userId = userIdStr.toIntOrNull()
        if (userId == null) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please enter a valid User ID!",
                notFound = false
            )
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            try {
                val participant = repository.getParticipantById(userId)
                
                if (participant == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        participant = null,
                        errorMessage = "User not found!",
                        notFound = true
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        participant = participant,
                        errorMessage = null,
                        notFound = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    participant = null,
                    errorMessage = "Database error: ${e.message}",
                    notFound = true
                )
            }
        }
    }
    
    fun clearSearch() {
        _uiState.value = VerificationUiState()
    }
}
