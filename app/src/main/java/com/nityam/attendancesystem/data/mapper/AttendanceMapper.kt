package com.nityam.attendancesystem.data.mapper

import com.nityam.attendancesystem.data.local.entity.AttendanceEntity
import com.nityam.attendancesystem.data.local.entity.AttendanceSessionEntity
import com.nityam.attendancesystem.data.local.relation.AttendanceWithSessions
import com.nityam.attendancesystem.data.model.response.AttendanceResponse
import com.nityam.attendancesystem.data.model.response.AttendanceSessionDto
import com.nityam.attendancesystem.data.model.response.TodayAttendanceResponse
import com.nityam.attendancesystem.domain.model.Attendance
import com.nityam.attendancesystem.domain.model.AttendanceSession

fun AttendanceResponse.toEntity(): AttendanceEntity {
    return AttendanceEntity(
        attendanceDate = attendanceDate,
        clockIn = clockIn,
        clockOut = clockOut,
        workingMinutes = workingMinutes,
        status = status
    )
}

fun List<AttendanceResponse>.toEntityList(): List<AttendanceEntity> {
    return map { it.toEntity() }
}

fun AttendanceEntity.toResponse(): AttendanceResponse {
    return AttendanceResponse(
        attendanceDate = attendanceDate,
        clockIn = clockIn,
        clockOut = clockOut,
        workingMinutes = workingMinutes,
        status = status,
        sessions = emptyList()
    )
}

fun List<AttendanceEntity>.toResponseList(): List<AttendanceResponse> {
    return map { it.toResponse() }
}

fun AttendanceResponse.toDomain(): Attendance {
    return Attendance(
        attendanceDate = attendanceDate,
        clockIn = clockIn,
        clockOut = clockOut,
        workingMinutes = workingMinutes,
        status = status,
        sessions = sessions.map { AttendanceSession(it.id, it.clockIn, it.clockOut, it.sessionMinutes) }
    )
}

fun AttendanceEntity.toDomain(): Attendance {
    return Attendance(
        attendanceDate = attendanceDate,
        clockIn = clockIn,
        clockOut = clockOut,
        workingMinutes = workingMinutes,
        status = status,
        sessions = emptyList()
    )
}

fun TodayAttendanceResponse.toEntity(): AttendanceEntity {
    return AttendanceEntity(
        attendanceDate = attendanceDate,
        clockIn = clockIn,
        clockOut = clockOut,
        workingMinutes = workingMinutes,
        status = status
    )
}

fun AttendanceSessionDto.toEntity(attendanceDate: String): AttendanceSessionEntity {
    return AttendanceSessionEntity(
        remoteId = id,
        attendanceDate = attendanceDate,
        clockIn = clockIn,
        clockOut = clockOut,
        sessionMinutes = sessionMinutes
    )
}

fun List<AttendanceSessionDto>.toSessionEntityList(attendanceDate: String): List<AttendanceSessionEntity> {
    return map { it.toEntity(attendanceDate) }
}

fun AttendanceSessionEntity.toDomain(): AttendanceSession {
    return AttendanceSession(
        id = remoteId,
        clockIn = clockIn,
        clockOut = clockOut,
        sessionMinutes = sessionMinutes
    )
}

fun AttendanceWithSessions.toDomain(): Attendance {
    return Attendance(
        attendanceDate = attendance.attendanceDate,
        clockIn = attendance.clockIn,
        clockOut = attendance.clockOut,
        workingMinutes = attendance.workingMinutes,
        status = attendance.status,
        sessions = sessions.map { it.toDomain() }
    )
}
