package com.bextorstudio.audiobilling.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.bextorstudio.audiobilling.ui.sendotp.SendOtpScreen
import com.bextorstudio.audiobilling.ui.verifyotp.VerifyOtpScreen
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun OtpNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.SendOtp.route,
        modifier = modifier
    ) {
        composable(Screen.SendOtp.route) {
            SendOtpScreen(
                onOtpSent = { phoneNumber ->
                    val encodedPhone = URLEncoder.encode(phoneNumber, StandardCharsets.UTF_8.toString())
                    navController.navigate(Screen.VerifyOtp.createRoute(encodedPhone)) {
                        popUpTo(Screen.SendOtp.route) { inclusive = false }
                    }
                }
            )
        }

        composable(
            route = Screen.VerifyOtp.route,
            arguments = listOf(
                navArgument("phoneNumber") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val phoneNumber = backStackEntry.arguments?.getString("phoneNumber").orEmpty()
            VerifyOtpScreen(
                phoneNumber = phoneNumber,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
