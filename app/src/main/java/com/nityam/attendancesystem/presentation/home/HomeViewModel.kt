package com.nityam.attendancesystem.presentation.home

import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nityam.attendancesystem.data.datastore.TokenManager
import com.nityam.attendancesystem.data.local.entity.AttendanceEntity
import com.nityam.attendancesystem.data.model.response.AttendanceResponse
import com.nityam.attendancesystem.data.model.response.TodayAttendanceResponse
import com.nityam.attendancesystem.data.repository.AttendanceRepository
import com.nityam.attendancesystem.domain.model.Attendance
import com.nityam.attendancesystem.network.NetworkResult
import com.nityam.attendancesystem.presentation.components.avatarInitials
import com.nityam.attendancesystem.presentation.components.formatClockTime
import dagger.hilt.android.lifecycle.HiltViewModel
import hilt_aggregated_deps._com_nityam_attendancesystem_presentation_register_RegisterViewModel_HiltModules_BindsModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: AttendanceRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uistate = MutableStateFlow(HomeUiState())
    val uistate = _uistate.asStateFlow()

    private val _attendanceHistory = MutableStateFlow<List<Attendance>>(emptyList())
    val attendanceHistory: StateFlow<List<Attendance>> = _attendanceHistory.asStateFlow()

    init {
        observeAttendanceHistory()
        observeProfile()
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


    // Same locally-cached profile the Profile screen reads (see TokenManager/LocalProfile) -
    // once a real GET /me endpoint exists, this is the only place that needs to change.
    private fun observeProfile() {
        viewModelScope.launch {
            tokenManager.profile.collect { profile ->
                _uistate.update {
                    it.copy(profileInitials = avatarInitials(profile.firstName, profile.lastName))
                }
            }
        }
    }

    /** Pull-to-refresh / retry entry point: reloads today's status and the recent history preview. */
    fun refresh() {
        loadDashboard(isRefresh = true)
    }

    fun getTodayAttendance() {
        loadDashboard(isRefresh = false)
    }

    private fun loadDashboard(isRefresh: Boolean) {
        viewModelScope.launch {

            _uistate.update {
                if (isRefresh) it.copy(isRefreshing = true, error = null)
                else it.copy(isLoading = true, error = null)
            }

            when (val result = repository.getTodayAttendance()) {

                is NetworkResult.Success -> {
                    applyToday(result.data)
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

    private fun applyToday(response: TodayAttendanceResponse) {
        val buttonText = when (response.status) {
            TodayAttendanceResponse.STATUS_NOT_STARTED -> "Clock In"
            TodayAttendanceResponse.STATUS_ACTIVE -> "Clock Out"
            TodayAttendanceResponse.STATUS_COMPLETED -> "Completed"
            else -> "Clock In"
        }

        val buttonEnabled = response.status != TodayAttendanceResponse.STATUS_COMPLETED

        _uistate.update {
            it.copy(
                status = response.status,
                clockIn = formatClockTime(response.clockIn),
                clockOut = formatClockTime(response.clockOut),
                workingTime = "${response.workingMinutes} min",
                buttonText = buttonText,
                buttonEnabled = buttonEnabled,
                isLoading = false
            )
        }
    }

    private suspend fun loadRecentAttendance() {
        when (repository.refreshHistory()) {

            is NetworkResult.Success -> {
                // API response has been saved to Room.
                // Room Flow will update recentAttendance automatically.
                _uistate.update {
                    it.copy(isRefreshing = false)
                }
            }

            is NetworkResult.Error -> {
                // Cached Room data remains available.
                _uistate.update {
                    it.copy(isRefreshing = false)
                }
            }
        }
    }

    fun clockIn() {
        viewModelScope.launch {

            _uistate.update {
                it.copy(isLoading = true)
            }

            when (val result = repository.clockIn()) {
                is NetworkResult.Success -> {
                    loadDashboard(isRefresh = false)
                }

                is NetworkResult.Error -> {
                    _uistate.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }


    fun clockOut() {
        viewModelScope.launch {

            _uistate.update {
                it.copy(isLoading = true)
            }

            when (val result = repository.clockOut()) {

                is NetworkResult.Success -> {
                    loadDashboard(isRefresh = false)
                }

                is NetworkResult.Error -> {
                    _uistate.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }


    fun attendanceAction() {

        when (_uistate.value.status) {

            TodayAttendanceResponse.STATUS_NOT_STARTED -> clockIn()

            TodayAttendanceResponse.STATUS_ACTIVE -> clockOut()

            TodayAttendanceResponse.STATUS_COMPLETED -> Unit
        }
    }


}