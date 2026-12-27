package com.nityam.attendancesystem.domain.model

data class AttendanceSession(
    val id: Long?,
    val clockIn: String?,
    val clockOut: String?,
    val sessionMinutes: Int?
)
