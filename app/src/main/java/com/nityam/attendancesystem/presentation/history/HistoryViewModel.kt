package com.nityam.attendancesystem.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nityam.attendancesystem.data.repository.AttendanceRepository
import com.nityam.attendancesystem.network.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeHistory()
        loadHistory(isRefresh = false)
    }

    private fun observeHistory() {
        viewModelScope.launch {
            repository.observeHistory().collect { records ->
                _uiState.update {
                    it.copy(
                        records = records.sortedByDescending { record -> record.attendanceDate }
                    )
                }
            }
        }
    }

    fun retry() {
        loadHistory(isRefresh = false)
    }

    fun refresh() {
        loadHistory(isRefresh = true)
    }

    private fun loadHistory(isRefresh: Boolean) {
        viewModelScope.launch {

            _uiState.update {
                if (isRefresh) it.copy(isRefreshing = true, error = null)
                else if (it.records.isEmpty()) it.copy(isLoading = true, error = null)
                else it.copy(error = null)
            }

            when (val result = repository.refreshHistory()) {

                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false
                        )
                    }
                }

                is NetworkResult.Error -> {
                    _uiState.update {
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
}

