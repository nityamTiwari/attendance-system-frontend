package com.nityam.attendancesystem.data.model.response

import com.nityam.attendancesystem.common.Gender

data class ProfileResponse(
    val id: Long,
    val employeeId: String?,
    val firstName: String?,
    val lastName: String?,
    val email: String?,
    val phone: String?,
    val dob: String?,
    val gender: Gender?,
    val role: String?
)
