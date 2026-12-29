package com.nityam.attendancesystem.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS attendance_sessions (
                localId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                remoteId INTEGER,
                attendanceDate TEXT NOT NULL,
                clockIn TEXT,
                clockOut TEXT,
                sessionMinutes INTEGER,
                FOREIGN KEY(attendanceDate)
                REFERENCES attendance(attendanceDate)
                ON UPDATE NO ACTION
                ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS index_attendance_sessions_attendanceDate
            ON attendance_sessions(attendanceDate)
            """.trimIndent()
        )
    }
}