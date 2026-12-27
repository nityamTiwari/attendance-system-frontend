package com.nityam.attendancesystem.data.model.response

data class TodayAttendanceResponse(
    val attendanceDate: String,
    val clockIn: String?,
    val clockOut: String?,
    val workingMinutes: Int,
    val status: String,
    val sessions: List<AttendanceSessionDto> = emptyList()
) {
    companion object {
        const val STATUS_NOT_STARTED = "NOT_STARTED"
        const val STATUS_ACTIVE = "ACTIVE"
        const val STATUS_COMPLETED = "COMPLETED"
    }
}
