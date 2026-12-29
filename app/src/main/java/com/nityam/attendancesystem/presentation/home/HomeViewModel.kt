package com.nityam.attendancesystem.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nityam.attendancesystem.data.datastore.TokenManager
import com.nityam.attendancesystem.data.repository.AttendanceRepository
import com.nityam.attendancesystem.domain.model.Attendance
import com.nityam.attendancesystem.domain.model.AttendanceSession
import com.nityam.attendancesystem.network.NetworkResult
import com.nityam.attendancesystem.presentation.components.avatarInitials
import com.nityam.attendancesystem.presentation.components.formatClockTime
import com.nityam.attendancesystem.presentation.components.formatWorkingMinutes
import com.nityam.attendancesystem.data.model.response.TodayAttendanceResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: AttendanceRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uistate = MutableStateFlow(HomeUiState())
    val uistate = _uistate.asStateFlow()

    private val _attendanceHistory =
        MutableStateFlow<List<Attendance>>(emptyList())

    val attendanceHistory: StateFlow<List<Attendance>> =
        _attendanceHistory.asStateFlow()

    init {
        observeAttendanceHistory()
        observeTodayAttendance()
        observeProfile()
        loadDashboard(isRefresh = false)
    }

    private fun observeAttendanceHistory() {
        viewModelScope.launch {
            repository.observeHistory().collect { history ->
                _attendanceHistory.value = history
                _uistate.update {
                    it.copy(
                        recentAttendance = history.take(3)
                    )
                }
            }
        }
    }

    private fun observeTodayAttendance() {
        val today = LocalDate.now().toString()

        viewModelScope.launch {
            repository.observeTodayAttendance(today).collect { attendance ->
                if (attendance != null) {
                    applyToday(
                        status = attendance.status,
                        clockIn = attendance.clockIn,
                        clockOut = attendance.clockOut,
                        workingMinutes = attendance.workingMinutes,
                        sessions = attendance.sessions
                    )
                }
            }
        }
    }

    private fun observeProfile() {
        viewModelScope.launch {
            tokenManager.profile.collect { profile ->
                _uistate.update {
                    it.copy(
                        profileInitials = avatarInitials(
                            profile.firstName,
                            profile.lastName
                        )
                    )
                }
            }
        }
    }

    fun refresh() {
        loadDashboard(isRefresh = true)
    }

    fun getTodayAttendance() {
        loadDashboard(isRefresh = false)
    }

    private fun loadDashboard(isRefresh: Boolean) {
        viewModelScope.launch {
            _uistate.update {
                if (isRefresh) {
                    it.copy(isRefreshing = true, error = null)
                } else {
                    it.copy(isLoading = true, error = null)
                }
            }

            when (val result = repository.refreshTodayAttendance()) {
                is NetworkResult.Success -> {
                    val todayData = result.data
                    val domainSessions = todayData.sessions.map {
                        AttendanceSession(it.id, it.clockIn, it.clockOut, it.sessionMinutes)
                    }
                    applyToday(
                        status = todayData.status,
                        clockIn = todayData.clockIn,
                        clockOut = todayData.clockOut,
                        workingMinutes = todayData.workingMinutes,
                        sessions = domainSessions
                    )
                    loadRecentAttendance()
                }
                is NetworkResult.Error -> {
                    _uistate.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }

    private fun applyToday(
        status: String,
        clockIn: String?,
        clockOut: String?,
        workingMinutes: Int?,
        sessions: List<AttendanceSession>
    ) {
        val upperStatus = status.uppercase()

        val isActive = upperStatus == TodayAttendanceResponse.STATUS_ACTIVE ||
                upperStatus == "CLOCKED_IN" ||
                upperStatus == "IN"

        val buttonText = if (isActive) "Clock Out" else "Clock In"
        val displayClockOut = if (isActive) null else clockOut

        _uistate.update {
            it.copy(
                status = status,
                clockIn = formatClockTime(clockIn),
                clockOut = formatClockTime(displayClockOut),
                workingTime = formatWorkingMinutes(workingMinutes),
                buttonText = buttonText,
                buttonEnabled = true,
                sessions = sessions,
                isLoading = false,
                error = null
            )
        }
    }

    private suspend fun loadRecentAttendance() {
        when (repository.refreshHistory()) {
            is NetworkResult.Success -> {
                _uistate.update {
                    it.copy(isLoading = false, isRefreshing = false)
                }
            }
            is NetworkResult.Error -> {
                _uistate.update {
                    it.copy(isLoading = false, isRefreshing = false)
                }
            }
        }
    }

    fun clockIn() {
        viewModelScope.launch {
            _uistate.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.clockIn()) {
                is NetworkResult.Success -> loadDashboard(isRefresh = false)
                is NetworkResult.Error -> _uistate.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun clockOut() {
        viewModelScope.launch {
            _uistate.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.clockOut()) {
                is NetworkResult.Success -> loadDashboard(isRefresh = false)
                is NetworkResult.Error -> _uistate.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun attendanceAction() {
        when (_uistate.value.status.uppercase()) {
            TodayAttendanceResponse.STATUS_ACTIVE, "CLOCKED_IN", "IN" -> clockOut()
            else -> clockIn()
        }
    }
}
