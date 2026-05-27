package com.eam.blog.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {

    @Query("SELECT * FROM posts ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT COUNT(*) FROM posts")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deletePostById(postId: String)

    @Query("UPDATE posts SET likes = :likes WHERE id = :postId")
    suspend fun updateLikes(postId: String, likes: Int)

    @Query("UPDATE posts SET title = :title, content = :content WHERE id = :postId")
    suspend fun updatePostContent(postId: String, title: String, content: String)

    @Query("UPDATE posts SET title = :title, content = :content, imageUrl = :imageUrl WHERE id = :postId")
    suspend fun updatePostFull(postId: String, title: String, content: String, imageUrl: String?)

    @Query("UPDATE posts SET commentsCount = :count WHERE id = :postId")
    suspend fun updateCommentCount(postId: String, count: Int)
}
