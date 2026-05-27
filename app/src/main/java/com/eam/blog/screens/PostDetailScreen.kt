package com.eam.blog.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.eam.blog.components.TopBar
import com.eam.blog.models.Comment
import com.eam.blog.models.Post
import com.eam.blog.models.User
import com.eam.blog.models.UserRole
import com.eam.blog.utils.ImageStorageHelper
import com.eam.blog.viewmodel.CommentViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PostDetailScreen(
    post: Post?,
    currentUser: User?,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onLikeUpdate: (postId: String, likes: Int) -> Unit = { _, _ -> }
) {
    val commentViewModel: CommentViewModel = viewModel()
    val comments by commentViewModel.comments.collectAsState()
    val commentsLoading by commentViewModel.isLoading.collectAsState()

    LaunchedEffect(post?.id) {
        post?.id?.let { commentViewModel.loadComments(it) }
    }

    var isLiked          by remember { mutableStateOf(false) }
    var likesCount       by remember { mutableStateOf(post?.likes ?: 0) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var newCommentText   by remember { mutableStateOf("") }

    val isAuthor = currentUser?.id == post?.author?.id

    Scaffold(
        topBar = {
            TopBar(
                title          = "Detalle del post",
                showBackButton = true,
                onBackClick    = onBackClick
            )
        }
    ) { paddingValues ->

        if (post == null) {
            Box(
                modifier         = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Post no encontrado", color = MaterialTheme.colorScheme.error)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color    = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier          = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape    = MaterialTheme.shapes.large,
                        color    = when (post.author.role) {
                            UserRole.TEACHER -> MaterialTheme.colorScheme.primary
                            UserRole.ADMIN   -> MaterialTheme.colorScheme.tertiary
                            else             -> MaterialTheme.colorScheme.secondary
                        }
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Avatar",
                                modifier           = Modifier.size(32.dp),
                                tint               = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    Spacer(Modifier.width(16.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            post.author.name,
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            getRoleName(post.author.role),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            formatTimestamp(post.timestamp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (isAuthor) {
                        var expanded by remember { mutableStateOf(false) }
                        IconButton(onClick = { expanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Más opciones")
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Editar") },
                                onClick = { expanded = false; onEditClick() },
                                leadingIcon = { Icon(Icons.Default.Edit, null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Eliminar", color = MaterialTheme.colorScheme.error) },
                                onClick = { expanded = false; showDeleteDialog = true },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Delete,
                                        null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text(
                    post.title,
                    style      = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(16.dp))

                if (ImageStorageHelper.imageExists(post.imageUrl)) {
                    AsyncImage(
                        model              = File(post.imageUrl!!),
                        contentDescription = "Imagen del post",
                        modifier           = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale       = ContentScale.FillWidth
                    )
                    Spacer(Modifier.height(16.dp))
                }

                Text(
                    post.content,
                    style      = MaterialTheme.typography.bodyLarge,
                    color      = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                )

                Spacer(Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(Modifier.height(16.dp))

                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            isLiked = !isLiked
                            val newLikes = if (isLiked) likesCount + 1 else likesCount - 1
                            likesCount = newLikes
                            onLikeUpdate(post.id, newLikes)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isLiked) MaterialTheme.colorScheme.error
                                   else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("$likesCount Me gusta")
                    }

                    OutlinedButton(
                        onClick  = {},
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Comment, contentDescription = "Comentarios")
                        Spacer(Modifier.width(8.dp))
                        Text("${comments.size} Comentarios")
                    }
                }

                Spacer(Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(Modifier.height(16.dp))

                Text(
                    "Comentarios",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(16.dp))

                if (currentUser != null) {
                    Row(
                        modifier          = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value         = newCommentText,
                            onValueChange = { newCommentText = it },
                            label         = { Text("Escribe un comentario...") },
                            modifier      = Modifier.weight(1f),
                            maxLines      = 4,
                            shape         = RoundedCornerShape(16.dp)
                        )
                        IconButton(
                            onClick = {
                                if (newCommentText.isNotBlank()) {
                                    commentViewModel.addComment(
                                        Comment(
                                            id        = "comment_${System.currentTimeMillis()}",
                                            postId    = post.id,
                                            content   = newCommentText.trim(),
                                            author    = currentUser,
                                            timestamp = System.currentTimeMillis()
                                        )
                                    )
                                    newCommentText = ""
                                }
                            },
                            enabled = newCommentText.isNotBlank()
                        ) {
                            Icon(
                                Icons.Default.Send,
                                contentDescription = "Enviar comentario",
                                tint = if (newCommentText.isNotBlank())
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }

                when {
                    commentsLoading -> {
                        Box(
                            modifier         = Modifier.fillMaxWidth().height(80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(Modifier.size(24.dp))
                        }
                    }

                    comments.isEmpty() -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors   = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier            = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.ChatBubbleOutline,
                                    contentDescription = null,
                                    modifier           = Modifier.size(40.dp),
                                    tint               = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "No hay comentarios aún",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Sé el primero en comentar 💬",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            comments.forEach { comment ->
                                CommentItem(
                                    comment     = comment,
                                    currentUser = currentUser,
                                    onDelete    = {
                                        commentViewModel.deleteComment(comment.id, post.id)
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title  = { Text("Eliminar publicación") },
            text   = { Text("¿Estás seguro? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = { showDeleteDialog = false; onDeleteClick() },
                    colors  = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun CommentItem(
    comment: Comment,
    currentUser: User?,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val isOwner = currentUser?.id == comment.author.id

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier          = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape    = CircleShape,
                color    = when (comment.author.role) {
                    UserRole.TEACHER -> MaterialTheme.colorScheme.primary
                    UserRole.ADMIN   -> MaterialTheme.colorScheme.tertiary
                    else             -> MaterialTheme.colorScheme.secondary
                }
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text  = comment.author.name.first().uppercaseChar().toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        comment.author.name,
                        style      = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        getRoleName(comment.author.role),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    comment.content,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    formatTimestamp(comment.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isOwner) {
                IconButton(
                    onClick  = { showDeleteDialog = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "Eliminar comentario",
                        modifier           = Modifier.size(18.dp),
                        tint               = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title  = { Text("Eliminar comentario") },
            text   = { Text("¿Deseas eliminar este comentario?") },
            confirmButton = {
                TextButton(
                    onClick = { showDeleteDialog = false; onDelete() },
                    colors  = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

private fun getRoleName(role: UserRole): String = when (role) {
    UserRole.STUDENT -> "Estudiante"
    UserRole.TEACHER -> "Profesor"
    UserRole.ADMIN   -> "Administrador"
}

private fun formatTimestamp(timestamp: Long): String =
    SimpleDateFormat("dd/MM/yyyy 'a las' HH:mm", Locale.getDefault()).format(Date(timestamp))
