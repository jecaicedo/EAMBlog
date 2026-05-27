package com.eam.blog.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.eam.blog.components.TopBar
import com.eam.blog.models.Post
import com.eam.blog.models.User
import com.eam.blog.utils.ImageStorageHelper
import java.io.File

@Composable
fun CreatePostScreen(
    currentUser: User?,
    onPostCreated: (Post) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current

    var title   by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    var localImagePath by remember { mutableStateOf<String?>(null) }
    var tempImageFile  by remember { mutableStateOf<File?>(null) }

    var showPermissionDialog by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            tempImageFile?.let { file ->
                localImagePath = ImageStorageHelper.savePermanently(context, file)
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val (uri, file) = ImageStorageHelper.createTempImageUri(context)
            tempImageFile = file
            cameraLauncher.launch(uri)
        } else {
            showPermissionDialog = true
        }
    }

    fun openCamera() {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            val (uri, file) = ImageStorageHelper.createTempImageUri(context)
            tempImageFile = file
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        topBar = {
            TopBar(
                title          = "Crear publicación",
                showBackButton = true,
                onBackClick    = onCancel
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedTextField(
                value         = title,
                onValueChange = { title = it },
                label         = { Text("Título") },
                placeholder   = { Text("Escribe un título llamativo") },
                modifier      = Modifier.fillMaxWidth(),
                singleLine    = true
            )

            OutlinedTextField(
                value         = content,
                onValueChange = { content = it },
                label         = { Text("Contenido") },
                placeholder   = { Text("Comparte tus ideas, conocimientos o preguntas...") },
                modifier      = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                maxLines      = 12
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier            = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (localImagePath != null) {
                        AsyncImage(
                            model              = File(localImagePath!!),
                            contentDescription = "Foto adjunta al post",
                            modifier           = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale       = ContentScale.Crop
                        )
                        OutlinedButton(
                            onClick = {
                                ImageStorageHelper.deleteImage(localImagePath)
                                localImagePath = null
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(
                                imageVector        = Icons.Default.DeleteForever,
                                contentDescription = null,
                                modifier           = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Eliminar foto")
                        }
                    } else {
                        Text(
                            text  = "Foto opcional",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick          = { openCamera() },
                            colors           = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor   = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Icon(
                                imageVector        = Icons.Default.CameraAlt,
                                contentDescription = null,
                                modifier           = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tomar foto con la cámara")
                        }
                    }
                }
            }

            if (currentUser != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors   = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text  = "Publicando como:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text       = currentUser.name,
                            style      = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color      = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Row(
                modifier            = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick  = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancelar")
                }

                Button(
                    onClick = {
                        if (currentUser != null &&
                            title.isNotBlank() &&
                            content.isNotBlank()
                        ) {
                            val newPost = Post(
                                id        = "post_${System.currentTimeMillis()}",
                                title     = title.trim(),
                                content   = content.trim(),
                                author    = currentUser,
                                timestamp = System.currentTimeMillis(),
                                imageUrl  = localImagePath
                            )
                            onPostCreated(newPost)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled  = title.isNotBlank() && content.isNotBlank()
                ) {
                    Text("Publicar", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title  = { Text("Permiso de cámara requerido") },
            text   = {
                Text(
                    "Para adjuntar una foto al post necesitas conceder acceso a la cámara. " +
                    "Ve a Ajustes → Aplicaciones → EAMBlog → Permisos → Cámara."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text("Entendido")
                }
            }
        )
    }
}
