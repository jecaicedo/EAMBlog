package com.eam.blog.data.repository

import com.eam.blog.data.local.CommentDao
import com.eam.blog.data.local.CommentEntity
import com.eam.blog.data.local.PostDao
import com.eam.blog.models.Comment
import com.eam.blog.models.User
import com.eam.blog.models.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CommentRepository(
    private val commentDao: CommentDao,
    private val postDao: PostDao
) {

    fun getCommentsForPost(postId: String): Flow<List<Comment>> =
        commentDao.getCommentsForPost(postId).map { entities ->
            entities.map { it.toComment() }
        }

    suspend fun addComment(comment: Comment) {
        commentDao.insertComment(comment.toEntity())
        syncCommentCount(comment.postId)
    }

    suspend fun deleteComment(commentId: String, postId: String) {
        commentDao.deleteComment(commentId)
        syncCommentCount(postId)
    }

    suspend fun deleteCommentsForPost(postId: String) {
        commentDao.deleteCommentsForPost(postId)
    }

    private suspend fun syncCommentCount(postId: String) {
        val count = commentDao.getCommentCount(postId)
        postDao.updateCommentCount(postId, count)
    }

    private fun CommentEntity.toComment(): Comment = Comment(
        id        = id,
        postId    = postId,
        content   = content,
        author    = User(authorId, authorName, authorEmail, UserRole.valueOf(authorRole)),
        timestamp = timestamp
    )

    private fun Comment.toEntity(): CommentEntity = CommentEntity(
        id          = id,
        postId      = postId,
        content     = content,
        authorId    = author.id,
        authorName  = author.name,
        authorEmail = author.email,
        authorRole  = author.role.name,
        timestamp   = timestamp
    )
}
