package com.nityam.attendancesystem.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(tableName = "attendance_sessions",
    foreignKeys = [
        ForeignKey(
            entity = AttendanceEntity::class,
            parentColumns = ["attendanceDate"],
            childColumns = ["attendanceDate"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["attendanceDate"])]
)
data class AttendanceSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Long = 0,
    val remoteId: Long? = null,
    val attendanceDate: String,
    val clockIn: String?,
    val clockOut: String?,
    val sessionMinutes: Int?
)