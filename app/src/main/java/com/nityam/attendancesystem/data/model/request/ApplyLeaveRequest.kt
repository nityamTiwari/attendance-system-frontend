package com.nityam.attendancesystem.data.model.request

data class ApplyLeaveRequest(
    val leaveType: String,
    val startDate: String,
    val endDate: String,
    val reason: String
)
