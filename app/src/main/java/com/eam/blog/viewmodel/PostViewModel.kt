package com.eam.blog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.eam.blog.data.local.AppDatabase
import com.eam.blog.data.repository.PostRepository
import com.eam.blog.models.Post
import com.eam.blog.models.User
import com.eam.blog.models.UserRole
import com.eam.blog.utils.ImageStorageHelper
import com.eam.blog.utils.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed class PostsUiState {
    object Loading : PostsUiState()
    data class Success(val posts: List<Post>) : PostsUiState()
    data class Error(val message: String) : PostsUiState()
}

class PostViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PostRepository

    private val _uiState = MutableStateFlow<PostsUiState>(PostsUiState.Loading)
    val uiState: StateFlow<PostsUiState> = _uiState.asStateFlow()

    init {
        val postDao = AppDatabase.getDatabase(application).postDao()
        repository  = PostRepository(postDao)
        loadPosts()
    }

    private fun loadPosts() {
        viewModelScope.launch {
            try {
                if (repository.getCount() == 0) seedInitialData()

                repository.allPosts
                    .catch { e ->
                        _uiState.value = PostsUiState.Error("Error al cargar los posts: ${e.message}")
                    }
                    .collect { posts ->
                        _uiState.value = PostsUiState.Success(posts)
                    }
            } catch (e: Exception) {
                _uiState.value = PostsUiState.Error("Error al inicializar la base de datos: ${e.message}")
            }
        }
    }

    fun createPost(post: Post) {
        viewModelScope.launch {
            try {
                repository.insertPost(post)
                NotificationHelper.sendNewPostNotification(
                    context    = getApplication(),
                    authorName = post.author.name,
                    postTitle  = post.title
                )
            } catch (e: Exception) {
                _uiState.value = PostsUiState.Error("Error al crear el post: ${e.message}")
            }
        }
    }

    fun deletePost(postId: String, imageUrl: String? = null) {
        viewModelScope.launch {
            try {
                repository.deletePost(postId)
                ImageStorageHelper.deleteImage(imageUrl)
            } catch (e: Exception) {
                _uiState.value = PostsUiState.Error("Error al eliminar el post: ${e.message}")
            }
        }
    }

    fun updatePost(postId: String, title: String, content: String, imageUrl: String?) {
        viewModelScope.launch {
            try {
                repository.updatePost(postId, title, content, imageUrl)
            } catch (e: Exception) {
                _uiState.value = PostsUiState.Error("Error al editar el post: ${e.message}")
            }
        }
    }

    fun updateLikes(postId: String, likes: Int) {
        viewModelScope.launch {
            try {
                repository.updateLikes(postId, likes)
            } catch (_: Exception) {}
        }
    }

    private suspend fun seedInitialData() {
        val seedPosts = listOf(
            Post(
                id            = "seed_1",
                title         = "Bienvenidos al nuevo semestre",
                content       = "Esperamos que este semestre sea lleno de aprendizajes y nuevas experiencias. ¡Éxitos a todos!",
                author        = User("teacher1", "Prof. María García", "m.garcia@eam.edu.co", UserRole.TEACHER),
                timestamp     = System.currentTimeMillis() - 3_600_000L,
                likes         = 15,
                commentsCount = 3
            ),
            Post(
                id            = "seed_2",
                title         = "Proyecto de Investigación — IA",
                content       = "Estoy buscando compañeros para un proyecto de investigación sobre inteligencia artificial. ¿Alguien interesado?",
                author        = User("student1", "Carlos Rodríguez", "c.rodriguez@estudiantes.eam.edu.co", UserRole.STUDENT),
                timestamp     = System.currentTimeMillis() - 7_200_000L,
                likes         = 8,
                commentsCount = 5
            ),
            Post(
                id            = "seed_3",
                title         = "Recordatorio: Fechas de exámenes",
                content       = "Les recordamos revisar el calendario académico para las próximas fechas de evaluación. Pueden consultarlo en el portal estudiantil.",
                author        = User("admin1", "Admin EAM", "admin@eam.edu.co", UserRole.ADMIN),
                timestamp     = System.currentTimeMillis() - 10_800_000L,
                likes         = 25,
                commentsCount = 0
            )
        )
        repository.insertPosts(seedPosts)
    }
}
