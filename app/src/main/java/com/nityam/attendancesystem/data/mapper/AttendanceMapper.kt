package com.nityam.attendancesystem.data.mapper

import com.nityam.attendancesystem.data.local.entity.AttendanceEntity
import com.nityam.attendancesystem.data.model.response.AttendanceResponse
import com.nityam.attendancesystem.data.model.response.TodayAttendanceResponse
import com.nityam.attendancesystem.domain.model.Attendance


fun AttendanceResponse.toEntity(): AttendanceEntity{
    return AttendanceEntity(
        attendanceDate = attendanceDate,
        clockIn = clockIn,
        clockOut= clockOut,
        workingMinutes = workingMinutes,
        status = status
    )
}

fun List<AttendanceResponse>.toEntityList() : List<AttendanceEntity>{
    return map {
        it.toEntity()
    }
}


fun AttendanceEntity.toResponse() : AttendanceResponse{
    return AttendanceResponse(
        attendanceDate = attendanceDate,
        clockIn =clockIn,
        clockOut = clockOut,
        workingMinutes = workingMinutes,
        status = status
    )
}


fun List<AttendanceEntity>.toResponseList() : List<AttendanceResponse>{
    return map{
        it.toResponse()
    }
}

fun AttendanceResponse.toDomain(): Attendance {
    return Attendance(
        attendanceDate = attendanceDate,
        clockIn = clockIn,
        clockOut = clockOut,
        workingMinutes = workingMinutes,
        status = status
    )
}

fun AttendanceEntity.toDomain(): Attendance {
    return Attendance(
        attendanceDate = attendanceDate,
        clockIn = clockIn,
        clockOut = clockOut,
        workingMinutes = workingMinutes,
        status = status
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