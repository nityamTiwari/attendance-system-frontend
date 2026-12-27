package com.nityam.attendancesystem.network

import com.nityam.attendancesystem.data.model.response.ProfileResponse
import retrofit2.Response
import retrofit2.http.GET

interface ProfileApi {
    @GET("api/v1/profile")
    suspend fun getProfile(): Response<ProfileResponse>
}
