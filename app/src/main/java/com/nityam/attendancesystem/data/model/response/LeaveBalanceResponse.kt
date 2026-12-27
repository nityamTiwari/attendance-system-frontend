package com.nityam.attendancesystem.data.model.response

data class LeaveBalanceResponse(
    val casualLeaveTotal: Int = 12,
    val casualLeaveUsed: Int = 0,
    val sickLeaveTotal: Int = 10,
    val sickLeaveUsed: Int = 0,
    val paidLeaveTotal: Int = 15,
    val paidLeaveUsed: Int = 0
)
