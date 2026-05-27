package com.eam.blog.models

data class Comment(
    val id: String,
    val postId: String,
    val content: String,
    val author: User,
    val timestamp: Long = System.currentTimeMillis()
)
