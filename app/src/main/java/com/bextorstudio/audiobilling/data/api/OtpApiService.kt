package com.bextorstudio.audiobilling.data.api

import com.bextorstudio.audiobilling.data.model.SendOtpRequest
import com.bextorstudio.audiobilling.data.model.SendOtpResponse
import com.google.gson.annotations.SerializedName
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface OtpApiService {

    @POST("generateOTP.php")
    @FormUrlEncoded
    suspend fun sendOtp(
        @Field("countryCode")
        phoneNumber: String,
        @Field("txtMobileNo")
        countryCode: String, // e.g., "+92" or "+1"
    ): Response<ResponseBody>
}
