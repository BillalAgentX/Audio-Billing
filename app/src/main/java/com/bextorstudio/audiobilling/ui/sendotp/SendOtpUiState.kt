package com.bextorstudio.audiobilling.ui.sendotp

data class SendOtpUiState(
    val phoneNumber: String = "",
    var phoneCode: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)
