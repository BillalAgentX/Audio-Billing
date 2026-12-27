package com.bextorstudio.audiobilling.ui.sendotp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.bextorstudio.audiobilling.data.repository.OtpRepository

class SendOtpViewModelFactory(
    private val repository: OtpRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SendOtpViewModel::class.java)) {
            return SendOtpViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
