package com.nityam.attendancesystem.presentation.leave

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nityam.attendancesystem.data.model.request.ApplyLeaveRequest
import com.nityam.attendancesystem.data.repository.LeaveRepository
import com.nityam.attendancesystem.network.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LeaveViewModel @Inject constructor(
    private val repository: LeaveRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LeaveUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            // Load leaves
            when (val leaves = repository.getMyLeaves()) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(leaves = leaves.data) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(error = leaves.message) }
                }
            }

            // Load balance
            when (val balance = repository.getLeaveBalance()) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(balance = balance.data) }
                }
                is NetworkResult.Error -> {
                    // ignore or log
                }
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun applyLeave(leaveType: String, startDate: String, endDate: String, reason: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isApplying = true, error = null, successMessage = null) }
            val request = ApplyLeaveRequest(leaveType, startDate, endDate, reason)
            when (val res = repository.applyLeave(request)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isApplying = false,
                            successMessage = "Leave applied successfully!"
                        )
                    }
                    loadData()
                    onSuccess()
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isApplying = false,
                            error = res.message
                        )
                    }
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
}
