package com.eam.blog.screens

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
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.eam.blog.components.TopBar
import com.eam.blog.models.Post
import com.eam.blog.utils.ImageStorageHelper
import java.io.File

@Composable
fun EditPostScreen(
    post: Post?,
    onSaveClick: (title: String, content: String, imageUrl: String?) -> Unit,
    onCancel: () -> Unit
) {
    if (post == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Post no encontrado", color = MaterialTheme.colorScheme.error)
        }
        return
    }

    val context = LocalContext.current

    var title   by remember { mutableStateOf(post.title) }
    var content by remember { mutableStateOf(post.content) }
    var localImagePath by remember { mutableStateOf<String?>(post.imageUrl) }
    var tempImageFile  by remember { mutableStateOf<File?>(null) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            tempImageFile?.let { file ->
                if (localImagePath != post.imageUrl) {
                    ImageStorageHelper.deleteImage(localImagePath)
                }
                localImagePath = ImageStorageHelper.savePermanently(context, file)
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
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
                title          = "Editar publicación",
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
                modifier      = Modifier.fillMaxWidth(),
                singleLine    = true
            )

            OutlinedTextField(
                value         = content,
                onValueChange = { content = it },
                label         = { Text("Contenido") },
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
                    if (ImageStorageHelper.imageExists(localImagePath)) {
                        AsyncImage(
                            model              = File(localImagePath!!),
                            contentDescription = "Foto adjunta",
                            modifier           = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale       = ContentScale.Crop
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { openCamera() }) {
                                Icon(Icons.Default.CameraAlt, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Cambiar foto")
                            }
                            OutlinedButton(
                                onClick = {
                                    if (localImagePath != post.imageUrl) {
                                        ImageStorageHelper.deleteImage(localImagePath)
                                    }
                                    localImagePath = null
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(Icons.Default.DeleteForever, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Quitar")
                            }
                        }
                    } else {
                        Text(
                            "Foto opcional",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { openCamera() },
                            colors  = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor   = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Icon(Icons.Default.CameraAlt, null, Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Tomar nueva foto")
                        }
                    }
                }
            }

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick  = onCancel,
                    modifier = Modifier.weight(1f)
                ) { Text("Cancelar") }

                Button(
                    onClick = {
                        if (title.isNotBlank() && content.isNotBlank()) {
                            onSaveClick(title.trim(), content.trim(), localImagePath)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled  = title.isNotBlank() && content.isNotBlank()
                ) {
                    Text("Guardar cambios", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title  = { Text("Permiso de cámara requerido") },
            text   = {
                Text(
                    "Para cambiar la foto necesitas conceder acceso a la cámara. " +
                    "Ve a Ajustes → Aplicaciones → EAMBlog → Permisos → Cámara."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPermissionDialog = false }) { Text("Entendido") }
            }
        )
    }
}
