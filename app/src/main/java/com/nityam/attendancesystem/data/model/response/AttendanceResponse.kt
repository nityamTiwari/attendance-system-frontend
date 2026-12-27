package com.nityam.attendancesystem.data.model.response

data class AttendanceResponse(
    val attendanceDate: String,
    val clockIn: String?,
    val clockOut: String?,
    val workingMinutes: Int?,
    val status: String,
    val sessions: List<AttendanceSessionDto> = emptyList()
)
