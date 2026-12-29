package com.nityam.attendancesystem.data.repository

import com.nityam.attendancesystem.data.local.dao.AttendanceDao
import com.nityam.attendancesystem.data.local.dao.AttendanceSessionDao
import com.nityam.attendancesystem.data.local.entity.AttendanceEntity
import com.nityam.attendancesystem.data.local.entity.AttendanceSessionEntity
import com.nityam.attendancesystem.data.mapper.toDomain
import com.nityam.attendancesystem.data.mapper.toEntity
import com.nityam.attendancesystem.data.mapper.toSessionEntityList
import com.nityam.attendancesystem.data.model.response.ClockInResponse
import com.nityam.attendancesystem.data.model.response.ClockOutResponse
import com.nityam.attendancesystem.data.model.response.TodayAttendanceResponse
import com.nityam.attendancesystem.domain.model.Attendance
import com.nityam.attendancesystem.network.AttendanceApi
import com.nityam.attendancesystem.network.NetworkErrorMapper
import com.nityam.attendancesystem.network.NetworkResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class AttendanceRepository @Inject constructor(
    private val attendanceApi: AttendanceApi,
    private val attendanceDao: AttendanceDao,
    private val attendanceSessionDao: AttendanceSessionDao
) {

    suspend fun getTodayAttendance(): NetworkResult<TodayAttendanceResponse> {
        return try {
            val response = attendanceApi.getTodayAttendance()

            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!)
            } else {
                NetworkErrorMapper.fromResponse(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.fromException(e)
        }
    }

    suspend fun refreshHistory(): NetworkResult<Unit> {
        return try {
            val response = attendanceApi.attendanceHistory()

            if (response.isSuccessful && response.body() != null) {
                val historyResponse = response.body()!!
                historyResponse.forEach { dto ->
                    val entity = dto.toEntity()
                    val sessionEntities = dto.sessions.toSessionEntityList(dto.attendanceDate)
                    saveAttendanceWithSessions(entity, sessionEntities)
                }

                NetworkResult.Success(Unit)
            } else {
                NetworkErrorMapper.fromResponse(response)
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            NetworkErrorMapper.fromException(e)
        }
    }

    suspend fun refreshTodayAttendance(): NetworkResult<TodayAttendanceResponse> {
        return try {
            val response = attendanceApi.getTodayAttendance()

            if (response.isSuccessful && response.body() != null) {
                val attendance = response.body()!!
                val entity = attendance.toEntity()
                val sessionEntities = attendance.sessions.toSessionEntityList(attendance.attendanceDate)
                saveAttendanceWithSessions(entity, sessionEntities)

                NetworkResult.Success(attendance)
            } else {
                NetworkErrorMapper.fromResponse(response)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            NetworkErrorMapper.fromException(e)
        }
    }

    suspend fun clockIn(): NetworkResult<ClockInResponse> {
        return try {
            val response = attendanceApi.clockIn()

            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!)
            } else {
                NetworkErrorMapper.fromResponse(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.fromException(e)
        }
    }

    suspend fun clockOut(): NetworkResult<ClockOutResponse> {
        return try {
            val response = attendanceApi.clockOut()

            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!)
            } else {
                NetworkErrorMapper.fromResponse(response)
            }
        } catch (e: Exception) {
            NetworkErrorMapper.fromException(e)
        }
    }

    fun observeHistory(): Flow<List<Attendance>> {
        return attendanceDao.observeAttendanceWithSessions().map { list ->
            list.map { it.toDomain() }
        }
    }

    fun observeTodayAttendance(date: String): Flow<Attendance?> {
        return attendanceDao.observeAttendanceWithSessionsByDate(date)
            .map { item ->
                item?.toDomain()
            }
    }

    private suspend fun saveAttendanceWithSessions(
        attendance: AttendanceEntity,
        sessions: List<AttendanceSessionEntity>
    ) {
        attendanceDao.insertAttendance(attendance)
        attendanceSessionDao.deleteSessionsByDate(attendance.attendanceDate)
        if (sessions.isNotEmpty()) {
            attendanceSessionDao.insertSessions(sessions)
        }
    }
}
