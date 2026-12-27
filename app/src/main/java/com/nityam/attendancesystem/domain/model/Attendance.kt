package com.nityam.attendancesystem.domain.model

data class Attendance(
    val attendanceDate: String,
    val clockIn: String?,
    val clockOut: String?,
    val workingMinutes: Int?,
    val status: String,
    val sessions: List<AttendanceSession> = emptyList()
)
