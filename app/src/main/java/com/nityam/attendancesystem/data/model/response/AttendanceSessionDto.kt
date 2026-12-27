package com.nityam.attendancesystem.data.model.response

data class AttendanceSessionDto(
    val id: Long?,
    val clockIn: String?,
    val clockOut: String?,
    val sessionMinutes: Int?
)
