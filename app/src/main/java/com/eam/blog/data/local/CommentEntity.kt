package com.eam.blog.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey
    val id: String,
    val postId: String,
    val content: String,
    val authorId: String,
    val authorName: String,
    val authorEmail: String,
    val authorRole: String,
    val timestamp: Long
)
