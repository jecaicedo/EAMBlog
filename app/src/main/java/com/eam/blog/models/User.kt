package com.eam.blog.models

enum class UserRole {
    STUDENT,
    TEACHER,
    ADMIN
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole
)