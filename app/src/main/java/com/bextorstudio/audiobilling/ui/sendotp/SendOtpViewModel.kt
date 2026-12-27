package com.bextorstudio.audiobilling.ui.sendotp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bextorstudio.audiobilling.data.repository.OtpRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SendOtpViewModel(
    private val repository: OtpRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SendOtpUiState())
    val uiState: StateFlow<SendOtpUiState> = _uiState.asStateFlow()

    fun onPhoneNumberChange(phoneNumber: String) {
        _uiState.update { it.copy(phoneNumber = phoneNumber, errorMessage = null) }
    }

    fun sendOtp() {
        val phoneNumber = _uiState.value.phoneNumber.trim()
        if (phoneNumber.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please enter a phone number") }
            return
        }

        val phoneCode =_uiState.value.phoneCode.replaceFirst("+","");

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isSuccess = false) }
            repository.sendOtp(phoneNumber,phoneCode)
                .onSuccess {
                    _uiState.update {
                        it.copy(isLoading = false, isSuccess = true)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Something went wrong"
                        )
                    }
                }
        }
    }

    fun resetSuccessState() {
        _uiState.update { it.copy(isSuccess = false) }
    }
}
