package com.eam.blog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.eam.blog.data.local.AppDatabase
import com.eam.blog.data.repository.CommentRepository
import com.eam.blog.models.Comment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class CommentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CommentRepository

    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = CommentRepository(db.commentDao(), db.postDao())
    }

    fun loadComments(postId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getCommentsForPost(postId)
                .catch { e ->
                    _error.value = "Error al cargar comentarios: ${e.message}"
                    _isLoading.value = false
                }
                .collect { list ->
                    _comments.value = list
                    _isLoading.value = false
                }
        }
    }

    fun addComment(comment: Comment) {
        viewModelScope.launch {
            try {
                repository.addComment(comment)
            } catch (e: Exception) {
                _error.value = "Error al agregar comentario: ${e.message}"
            }
        }
    }

    fun deleteComment(commentId: String, postId: String) {
        viewModelScope.launch {
            try {
                repository.deleteComment(commentId, postId)
            } catch (e: Exception) {
                _error.value = "Error al eliminar comentario: ${e.message}"
            }
        }
    }

    fun clearError() { _error.value = null }
}
