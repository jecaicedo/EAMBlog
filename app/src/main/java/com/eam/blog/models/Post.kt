package com.eam.blog.models

data class Post(
    val id: String,
    val title: String,
    val content: String,
    val author: User,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrl: String? = null,
    val likes: Int = 0,
    val commentsCount: Int = 0
)