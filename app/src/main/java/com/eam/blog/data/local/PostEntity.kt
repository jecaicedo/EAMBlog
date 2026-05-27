package com.eam.blog.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val content: String,
    val authorId: String,
    val authorName: String,
    val authorEmail: String,
    val authorRole: String,
    val timestamp: Long,
    val imageUrl: String?,
    val likes: Int,
    val commentsCount: Int
)
