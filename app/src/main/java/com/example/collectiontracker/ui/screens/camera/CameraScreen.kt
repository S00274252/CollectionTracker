package com.example.collectiontracker.ui.screens.camera

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.compose.CameraXViewfinder
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.collectiontracker.ui.AppViewModelProvider
import com.example.collectiontracker.ui.components.AppTopBar
import com.example.collectiontracker.ui.components.ItemPhoto
import com.example.collectiontracker.ui.theme.spacing
import com.example.collectiontracker.ui.util.isWideLayout

/** True if camera permission is already granted */
private fun Context.hasCameraPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED

/** Handles the camera permission, then shows the preview, capture button and review step */
@Composable
fun CameraScreen(
    onBack: () -> Unit,
    onPhotoTaken: (String) -> Unit,
    viewModel: CameraViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(context.hasCameraPermission()) }
    // Don't ask again just because the screen rotated
    var permissionAsked by rememberSaveable { mutableStateOf(false) }

    // Shows the system permission dialog and gives back the answer
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        permissionAsked = true
    }

    // Ask automatically the first time
    LaunchedEffect(Unit) {
        if (!hasPermission && !permissionAsked) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Check again when coming back from system Settings
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasPermission = context.hasCameraPermission()
    }

    Scaffold(
        topBar = { AppTopBar(title = "Take photo", onBack = onBack) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (hasPermission) {
                CameraContent(viewModel = viewModel, onPhotoTaken = onPhotoTaken)
            } else {
                PermissionRationale(
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onOpenSettings = {
                        // Blocked twice - only option is the app's page in system Settings
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        context.startActivity(intent)
                    }
                )
            }
        }
    }
}

/** Live preview + capture button, or the review step after a photo */
@Composable
private fun CameraContent(
    viewModel: CameraViewModel,
    onPhotoTaken: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val surfaceRequest by viewModel.surfaceRequest.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val rotation = LocalView.current.display?.rotation ?: Surface.ROTATION_0

    // Bind the camera while on screen, runs again after rotation
    LaunchedEffect(lifecycleOwner, rotation) {
        viewModel.bindToCamera(lifecycleOwner, rotation)
    }

    val capturedPath = uiState.capturedPhotoPath
    if (capturedPath != null) {
        PhotoReview(
            photoPath = capturedPath,
            onRetake = viewModel::retake,
            onUsePhoto = { viewModel.acceptPhoto()?.let(onPhotoTaken) }
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)   // black behind the camera image in both themes
        ) {
            surfaceRequest?.let { request ->
                CameraXViewfinder(
                    surfaceRequest = request,
                    modifier = Modifier.fillMaxSize()
                )
            }

            LargeFloatingActionButton(
                onClick = viewModel::takePhoto,
                modifier = Modifier
                    // in landscape right edge, where your thumb is
                    .align(if (isWideLayout()) Alignment.CenterEnd else Alignment.BottomCenter)
                    .padding(MaterialTheme.spacing.large)
            ) {
                if (uiState.isCapturing) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                } else {
                    Icon(Icons.Filled.CameraAlt, contentDescription = "Capture photo")
                }
            }
        }
    }

    // Error dialog - no camera, capture failed
    uiState.errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::dismissError,
            title = { Text("Camera problem") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = viewModel::dismissError) { Text("OK") } }
        )
    }
}

/** The captured photo with Retake/Use photo. Buttons go beside the photo in landscape. */
@Composable
private fun PhotoReview(
    photoPath: String,
    onRetake: () -> Unit,
    onUsePhoto: () -> Unit
) {
    val spacing = MaterialTheme.spacing

    if (isWideLayout()) {
        Row(modifier = Modifier.fillMaxSize()) {
            ItemPhoto(
                photoPath = photoPath,
                contentDescription = "Captured photo",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                maxSizePx = 1600,
                contentScale = ContentScale.Fit
            )
            Column(
                modifier = Modifier
                    .width(200.dp)
                    .fillMaxHeight()
                    .padding(spacing.medium),
                verticalArrangement = Arrangement.spacedBy(spacing.small, Alignment.CenterVertically)
            ) {
                Button(onClick = onUsePhoto, modifier = Modifier.fillMaxWidth()) { Text("Use photo") }
                OutlinedButton(onClick = onRetake, modifier = Modifier.fillMaxWidth()) { Text("Retake") }
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            ItemPhoto(
                photoPath = photoPath,
                contentDescription = "Captured photo",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                maxSizePx = 1600,
                contentScale = ContentScale.Fit
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(spacing.small)
            ) {
                OutlinedButton(onClick = onRetake, modifier = Modifier.weight(1f)) { Text("Retake") }
                Button(onClick = onUsePhoto, modifier = Modifier.weight(1f)) { Text("Use photo") }
            }
        }
    }
}

/** Shown without camera permission, explains why it's needed */
@Composable
private fun PermissionRationale(
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Outlined.NoPhotography,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text("Camera access needed", style = MaterialTheme.typography.titleLarge)
        Text(
            "Collection Tracker uses the camera only to photograph your items. " +
                    "Photos stay on your phone.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onRequestPermission) { Text("Allow camera") }
        TextButton(onClick = onOpenSettings) { Text("Open app settings") }
    }
}