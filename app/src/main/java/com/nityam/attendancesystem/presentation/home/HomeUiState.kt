package com.nityam.attendancesystem.presentation.home

import com.nityam.attendancesystem.domain.model.Attendance
import com.nityam.attendancesystem.domain.model.AttendanceSession

data class HomeUiState(
    val status: String = "NOT_STARTED",
    val clockIn: String = "--",
    val clockOut: String = "--",
    val workingTime: String = "0 min",
    val buttonText: String = "Clock In",
    val buttonEnabled: Boolean = true,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val recentAttendance: List<Attendance> = emptyList(),
    val sessions: List<AttendanceSession> = emptyList(),
    val profileInitials: String = "?",
    val error: String? = null
)
