package com.nityam.attendancesystem.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nityam.attendancesystem.data.local.dao.AttendanceDao
import com.nityam.attendancesystem.data.local.entity.AttendanceEntity

@Database(
    entities = [AttendanceEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AttendanceDatabase : RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDao
}
