package com.nityam.attendancesystem.presentation.leave

import androidx.compose.runtime.*
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LeaveRoute(
    onBack: () -> Unit,
    viewModel: LeaveViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    LeaveScreen(
        uiState = uiState,
        onBack = onBack,
        onApplyClick = { showDialog = true },
        onRefresh = { viewModel.loadData() }
    )

    if (showDialog) {
        ApplyLeaveDialog(
            isApplying = uiState.isApplying,
            onDismiss = { showDialog = false },
            onSubmit = { type, start, end, reason ->
                viewModel.applyLeave(type, start, end, reason) {
                    showDialog = false
                }
            }
        )
    }
}
