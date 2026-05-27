package com.eam.blog.data.repository

import com.eam.blog.data.local.PostDao
import com.eam.blog.data.local.PostEntity
import com.eam.blog.models.Post
import com.eam.blog.models.User
import com.eam.blog.models.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PostRepository(private val postDao: PostDao) {

    val allPosts: Flow<List<Post>> = postDao.getAllPosts().map { entities ->
        entities.map { it.toPost() }
    }

    suspend fun getCount(): Int = postDao.getCount()

    suspend fun insertPost(post: Post) {
        postDao.insertPost(post.toEntity())
    }

    suspend fun insertPosts(posts: List<Post>) {
        postDao.insertPosts(posts.map { it.toEntity() })
    }

    suspend fun deletePost(postId: String) {
        postDao.deletePostById(postId)
    }

    suspend fun updateLikes(postId: String, likes: Int) {
        postDao.updateLikes(postId, likes)
    }

    suspend fun updatePost(postId: String, title: String, content: String, imageUrl: String?) {
        postDao.updatePostFull(postId, title, content, imageUrl)
    }

    private fun PostEntity.toPost(): Post = Post(
        id            = id,
        title         = title,
        content       = content,
        author        = User(
            id    = authorId,
            name  = authorName,
            email = authorEmail,
            role  = UserRole.valueOf(authorRole)
        ),
        timestamp     = timestamp,
        imageUrl      = imageUrl,
        likes         = likes,
        commentsCount = commentsCount
    )

    private fun Post.toEntity(): PostEntity = PostEntity(
        id            = id,
        title         = title,
        content       = content,
        authorId      = author.id,
        authorName    = author.name,
        authorEmail   = author.email,
        authorRole    = author.role.name,
        timestamp     = timestamp,
        imageUrl      = imageUrl,
        likes         = likes,
        commentsCount = commentsCount
    )
}
