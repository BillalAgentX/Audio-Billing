package com.bextorstudio.audiobilling.data.repository

import com.bextorstudio.audiobilling.data.api.OtpApiService
import okhttp3.ResponseBody

class OtpRepository(
    private val apiService: OtpApiService
) {

    suspend fun sendOtp(phoneNumber: String, countryCode: String): Result<ResponseBody?> {
        return try {
            val esponse = apiService.sendOtp(phoneNumber,countryCode)
            if (esponse.isSuccessful()) {
                val body = esponse.body();
                body.let { print(body?.string()) }
                Result.success(body);
            } else {
                Result.failure(Exception(esponse.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
