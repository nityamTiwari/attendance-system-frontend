package com.nityam.attendancesystem.presentation.components

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

private val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("hh:mm a")
private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")

fun formatClockTime(raw: String?): String {
    if (raw.isNullOrBlank()) return "--"

    return try {
        val trimmed = raw.trim()

        // 1. Check if Instant (e.g. "2026-03-28T19:16:00Z")
        val instant = try {
            Instant.parse(trimmed)
        } catch (_: Exception) {
            null
        }
        if (instant != null) {
            return instant.atZone(ZoneId.systemDefault()).format(TIME_FORMAT)
        }

        // 2. Check if ZonedDateTime (e.g. "2026-03-28T19:16:00+00:00")
        val zdt = try {
            ZonedDateTime.parse(trimmed)
        } catch (_: Exception) {
            null
        }
        if (zdt != null) {
            return zdt.withZoneSameInstant(ZoneId.systemDefault()).format(TIME_FORMAT)
        }

        // 3. Check if LocalDateTime (e.g. "2026-03-28T19:16:00" - UTC from backend)
        val ldt = try {
            LocalDateTime.parse(trimmed)
        } catch (_: Exception) {
            null
        }
        if (ldt != null) {
            return ldt.atZone(ZoneId.of("UTC"))
                .withZoneSameInstant(ZoneId.systemDefault())
                .format(TIME_FORMAT)
        }

        // 4. Check if LocalTime (e.g. "19:16:00" or "19:16" - UTC from backend)
        val lt = try {
            LocalTime.parse(trimmed)
        } catch (_: Exception) {
            null
        }
        if (lt != null) {
            return lt.atDate(LocalDate.now())
                .atZone(ZoneId.of("UTC"))
                .withZoneSameInstant(ZoneId.systemDefault())
                .format(TIME_FORMAT)
        }

        raw
    } catch (_: Exception) {
        raw
    }
}

fun formatAttendanceDate(raw: String): String {
    if (raw.isBlank()) return "--"

    return try {
        val trimmed = raw.trim()

        val instant = try {
            Instant.parse(trimmed)
        } catch (_: Exception) {
            null
        }
        if (instant != null) {
            return instant.atZone(ZoneId.systemDefault()).format(DATE_FORMAT)
        }

        val ldt = try {
            LocalDateTime.parse(trimmed)
        } catch (_: Exception) {
            null
        }
        if (ldt != null) {
            return ldt.atZone(ZoneId.of("UTC"))
                .withZoneSameInstant(ZoneId.systemDefault())
                .format(DATE_FORMAT)
        }

        val ld = try {
            LocalDate.parse(trimmed)
        } catch (_: Exception) {
            null
        }
        if (ld != null) {
            return ld.format(DATE_FORMAT)
        }

        raw
    } catch (_: Exception) {
        raw
    }
}

fun formatWorkingMinutes(totalMinutes: Int?): String {
    if (totalMinutes == null || totalMinutes <= 0) return "0m"
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
        hours > 0 -> "${hours}h"
        else -> "${minutes}m"
    }
}

fun getGreeting(): String {
    val hour = LocalTime.now().hour
    return when (hour) {
        in 5..11 -> "👋 Good Morning"
        in 12..16 -> "👋 Good Afternoon"
        else -> "👋 Good Evening"
    }
}