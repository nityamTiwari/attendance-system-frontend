package com.nityam.attendancesystem.presentation.leave

import com.nityam.attendancesystem.data.model.response.LeaveBalanceResponse
import com.nityam.attendancesystem.data.model.response.LeaveResponse

data class LeaveUiState(
    val isLoading: Boolean = false,
    val isApplying: Boolean = false,
    val leaves: List<LeaveResponse> = emptyList(),
    val balance: LeaveBalanceResponse = LeaveBalanceResponse(),
    val error: String? = null,
    val successMessage: String? = null
)
