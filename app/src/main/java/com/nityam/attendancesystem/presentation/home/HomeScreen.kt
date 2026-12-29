package com.nityam.attendancesystem.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nityam.attendancesystem.domain.model.Attendance
import com.nityam.attendancesystem.domain.model.AttendanceSession
import com.nityam.attendancesystem.presentation.components.StatusChip
import com.nityam.attendancesystem.presentation.components.formatAttendanceDate
import com.nityam.attendancesystem.presentation.components.formatClockTime
import com.nityam.attendancesystem.presentation.components.formatWorkingMinutes
import com.nityam.attendancesystem.presentation.components.getGreeting

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onClockInClick: () -> Unit
) {
    val showInitialFullLoader = uiState.isLoading &&
            uiState.recentAttendance.isEmpty() &&
            uiState.status == "NOT_STARTED" &&
            uiState.clockIn == "--"

    Scaffold(
        topBar = { DashboardTopBar(initials = uiState.profileInitials) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->

        when {
            showInitialFullLoader -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null && uiState.recentAttendance.isEmpty() && uiState.status == "NOT_STARTED" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Error: ${uiState.error}",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onRetry) {
                            Text("Retry")
                        }
                    }
                }
            }
            else -> {
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    HomeDashboardContent(
                        uiState = uiState,
                        onClockInClick = onClockInClick,
                        isActionLoading = uiState.isLoading
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardTopBar(initials: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .statusBarsPadding(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Search your colleagues",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun HomeDashboardContent(
    uiState: HomeUiState,
    modifier: Modifier = Modifier,
    onClockInClick: () -> Unit,
    isActionLoading: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        GreetingSection()

        AttendanceCard(
            status = uiState.status,
            clockIn = uiState.clockIn,
            clockOut = uiState.clockOut,
            workingTime = uiState.workingTime,
            buttonText = uiState.buttonText,
            buttonEnabled = uiState.buttonEnabled,
            isActionLoading = isActionLoading,
            onClockInClick = onClockInClick
        )

        if (uiState.sessions.isNotEmpty()) {
            SessionsSection(sessions = uiState.sessions)
        }

        RecentAttendanceSection(recentAttendance = uiState.recentAttendance)
    }
}

@Composable
fun GreetingSection() {
    Column {
        Text(
            text = getGreeting(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AttendanceCard(
    status: String,
    clockIn: String,
    clockOut: String,
    workingTime: String,
    buttonText: String,
    buttonEnabled: Boolean,
    isActionLoading: Boolean,
    onClockInClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Today's Attendance",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AttendanceInfoRow(label = "Status", value = status)
                AttendanceInfoRow(label = "Clock In", value = clockIn)
                AttendanceInfoRow(label = "Clock Out", value = clockOut)
                AttendanceInfoRow(label = "Working Time", value = workingTime)
            }

            val isClockOut = buttonText.equals("Clock Out", ignoreCase = true)
            val buttonColors = if (isClockOut) {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            } else {
                ButtonDefaults.buttonColors()
            }

            Button(
                onClick = onClockInClick,
                enabled = buttonEnabled && !isActionLoading,
                colors = buttonColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isActionLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onError,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(buttonText)
                }
            }
        }
    }
}

@Composable
fun SessionsSection(sessions: List<AttendanceSession>) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Today's Sessions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        sessions.forEachIndexed { index, session ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Session ${index + 1}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${formatClockTime(session.clockIn)} - ${formatClockTime(session.clockOut)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    Text(
                        text = formatWorkingMinutes(session.sessionMinutes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun AttendanceInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RecentAttendanceSection(recentAttendance: List<Attendance>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Recent Attendance",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (recentAttendance.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "No attendance yet.", color = MaterialTheme.colorScheme.outline)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                recentAttendance.forEach { record ->
                    RecentAttendanceRow(record)
                }
            }
        }
    }
}

@Composable
fun RecentAttendanceRow(record: Attendance) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatAttendanceDate(record.attendanceDate),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${formatClockTime(record.clockIn)} - ${formatClockTime(record.clockOut)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusChip(status = record.status)
        }
    }
}
