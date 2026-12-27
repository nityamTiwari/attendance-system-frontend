package com.nityam.attendancesystem.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nityam.attendancesystem.data.local.entity.AttendanceEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface AttendanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAttendance(attendance: List<AttendanceEntity>)

    @Query("SELECT * FROM attendance ORDER BY attendanceDate Desc")
    fun getAllAttendace(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE attendanceDate = :date")
    suspend fun getAttendanceByDate(date: String): AttendanceEntity?

    @Query("SELECT * FROM attendance WHERE attendanceDate = :date LIMIT 1")
    fun observeAttendanceByDate(date: String): Flow<AttendanceEntity?>

    @Query("DELETE FROM attendance")
    suspend fun clearAttendance()

}