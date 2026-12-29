package com.nityam.attendancesystem.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nityam.attendancesystem.data.local.dao.AttendanceDao
import com.nityam.attendancesystem.data.local.dao.AttendanceSessionDao
import com.nityam.attendancesystem.data.local.entity.AttendanceEntity
import com.nityam.attendancesystem.data.local.entity.AttendanceSessionEntity

@Database(
    entities = [AttendanceEntity::class,
        AttendanceSessionEntity::class],
    version = 2,
    exportSchema = true
)
abstract class AttendanceDatabase : RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDao
    abstract fun attendanceSessionDao(): AttendanceSessionDao
}
