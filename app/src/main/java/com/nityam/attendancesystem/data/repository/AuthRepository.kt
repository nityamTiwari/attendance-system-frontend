package com.nityam.attendancesystem.data.repository

import com.nityam.attendancesystem.data.model.request.LoginRequest
import com.nityam.attendancesystem.data.model.request.RegisterRequest
import com.nityam.attendancesystem.data.model.response.LoginResponse
import com.nityam.attendancesystem.data.model.response.ProfileResponse
import com.nityam.attendancesystem.data.model.response.RegisterResponse
import com.nityam.attendancesystem.network.AuthApi
import com.nityam.attendancesystem.network.NetworkErrorMapper
import com.nityam.attendancesystem.network.NetworkResult
import com.nityam.attendancesystem.network.ProfileApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val profileApi: ProfileApi
) {

    suspend fun login(
        request: LoginRequest
    ): NetworkResult<LoginResponse> {
        return try {
            val response = authApi.login(request)
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!)
            } else {
                NetworkErrorMapper.fromResponse(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.fromException(e)
        }
    }

    suspend fun register(
        request: RegisterRequest
    ): NetworkResult<RegisterResponse> {
        return try {
            val response = authApi.register(request)
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!)
            } else {
                NetworkErrorMapper.fromResponse(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.fromException(e)
        }
    }

    suspend fun getProfile(): NetworkResult<ProfileResponse> {
        return try {
            val response = profileApi.getProfile()
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!)
            } else {
                NetworkErrorMapper.fromResponse(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.fromException(e)
        }
    }
}
