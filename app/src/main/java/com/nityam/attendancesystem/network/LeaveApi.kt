package com.nityam.attendancesystem.network

import com.nityam.attendancesystem.data.model.request.ApplyLeaveRequest
import com.nityam.attendancesystem.data.model.response.LeaveBalanceResponse
import com.nityam.attendancesystem.data.model.response.LeaveResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface LeaveApi {

    @POST("api/v1/leaves/apply")
    suspend fun applyLeave(@Body request: ApplyLeaveRequest): Response<LeaveResponse>

    @GET("api/v1/leaves/my-leaves")
    suspend fun getMyLeaves(): Response<List<LeaveResponse>>

    @GET("api/v1/leaves/balance")
    suspend fun getLeaveBalance(): Response<LeaveBalanceResponse>
}
