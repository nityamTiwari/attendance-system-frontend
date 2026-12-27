package com.nityam.attendancesystem.di

import android.content.Context
import androidx.room.Room
import com.nityam.attendancesystem.data.local.AttendanceDatabase
import com.nityam.attendancesystem.data.local.dao.AttendanceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAttendanceDatabase(
        @ApplicationContext context : Context
    ) : AttendanceDatabase{

        return  Room.databaseBuilder(
            context,
            AttendanceDatabase::class.java,
            "clockedin_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideAttendanceDao(
        database: AttendanceDatabase
    ): AttendanceDao{
        return database.attendanceDao()
    }
}