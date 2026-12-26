package com.nityam.attendancesystem.data.local.entity


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance")
data class AttendanceEntity(

    @PrimaryKey
    val attendanceDate: String,

    val clockIn: String?,
    val clockOut: String?,
    val workingMinutes: Int?,
    val status: String
)
