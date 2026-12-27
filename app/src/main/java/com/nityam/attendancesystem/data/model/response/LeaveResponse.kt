package com.nityam.attendancesystem.data.model.response

data class LeaveResponse(
    val id: Long,
    val leaveType: String,
    val startDate: String,
    val endDate: String,
    val reason: String,
    val status: String,
    val totalDays: Int
)
