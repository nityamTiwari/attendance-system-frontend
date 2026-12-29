package com.nityam.attendancesystem.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nityam.attendancesystem.data.local.entity.AttendanceSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: AttendanceSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions : List<AttendanceSessionEntity>)

    @Query("""
        SELECT * FROM attendance_sessions
        WHERE attendanceDate = :date
        ORDER BY clockIn ASC
    """)
    fun observerSessionByDate(
        date : String
    ): Flow<List<AttendanceSessionEntity>>

    @Query("""
        SELECT * FROM attendance_sessions
        WHERE attendanceDate = :date
        ORDER BY clockIn ASC
    """)
    suspend fun getSessionsByDate(
        date: String
    ): List<AttendanceSessionEntity>

    @Query("""
        DELETE FROM attendance_sessions
        WHERE attendanceDate = :date
    """)
    suspend fun deleteSessionsByDate(date: String)

}