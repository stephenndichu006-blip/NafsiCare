package com.stephen.nafsicare.models

/**
 * User model for NafsiCare application.
 * Note: We don't store passwords here for security reasons.
 */
data class User(
    val fullName: String = "",
    val email: String = "",
    val uid: String = "",
    val role: String = "user",
    val streak: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)
