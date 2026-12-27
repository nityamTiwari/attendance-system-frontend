package com.nityam.attendancesystem.data.repository

import com.nityam.attendancesystem.data.model.request.ApplyLeaveRequest
import com.nityam.attendancesystem.data.model.response.LeaveBalanceResponse
import com.nityam.attendancesystem.data.model.response.LeaveResponse
import com.nityam.attendancesystem.network.LeaveApi
import com.nityam.attendancesystem.network.NetworkErrorMapper
import com.nityam.attendancesystem.network.NetworkResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LeaveRepository @Inject constructor(
    private val leaveApi: LeaveApi
) {
    suspend fun applyLeave(request: ApplyLeaveRequest): NetworkResult<LeaveResponse> {
        return try {
            val response = leaveApi.applyLeave(request)
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!)
            } else {
                NetworkErrorMapper.fromResponse(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.fromException(e)
        }
    }

    suspend fun getMyLeaves(): NetworkResult<List<LeaveResponse>> {
        return try {
            val response = leaveApi.getMyLeaves()
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!)
            } else {
                NetworkErrorMapper.fromResponse(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.fromException(e)
        }
    }

    suspend fun getLeaveBalance(): NetworkResult<LeaveBalanceResponse> {
        return try {
            val response = leaveApi.getLeaveBalance()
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
