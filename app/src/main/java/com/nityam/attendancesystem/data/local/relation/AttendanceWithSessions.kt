package com.nityam.attendancesystem.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.nityam.attendancesystem.data.local.entity.AttendanceEntity
import com.nityam.attendancesystem.data.local.entity.AttendanceSessionEntity

data class AttendanceWithSessions(

    @Embedded
    val attendance: AttendanceEntity,

    @Relation(
        parentColumn = "attendanceDate",
        entityColumn = "attendanceDate"
    )

    val sessions: List<AttendanceSessionEntity>
)