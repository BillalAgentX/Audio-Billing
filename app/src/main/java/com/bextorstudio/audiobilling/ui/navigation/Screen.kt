package com.bextorstudio.audiobilling.ui.navigation

sealed class Screen(val route: String) {
    data object SendOtp : Screen("send_otp")
    data object VerifyOtp : Screen("verify_otp/{phoneNumber}") {
        fun createRoute(phoneNumber: String): String = "verify_otp/$phoneNumber"
    }
}
