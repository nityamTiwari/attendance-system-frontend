package com.nityam.attendancesystem.presentation.history

import com.nityam.attendancesystem.domain.model.Attendance

data class HistoryUiState(

    val records: List<Attendance> = emptyList(),

    val isLoading: Boolean = false,

    val isRefreshing: Boolean = false,

    val error: String? = null
) {
    val isEmpty: Boolean
        get() = !isLoading && error == null && records.isEmpty()
}

