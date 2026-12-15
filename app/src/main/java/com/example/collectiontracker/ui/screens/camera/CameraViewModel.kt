package com.example.collectiontracker.ui.screens.camera

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.collectiontracker.data.PhotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Everything the camera screen shows besides the live preview */
data class CameraUiState(
    val isCapturing: Boolean = false,
    val capturedPhotoPath: String? = null,   // not null = show the review step
    val errorMessage: String? = null
)

/** Owns the CameraX use cases, so they and the captured photo survive rotation */
class CameraViewModel(private val appContext: Context) : ViewModel() {
    // CameraXViewfinder draws the preview into this
    private val _surfaceRequest = MutableStateFlow<SurfaceRequest?>(null)
    val surfaceRequest: StateFlow<SurfaceRequest?> = _surfaceRequest.asStateFlow()

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    // Set on Use photo, so the file isn't deleted in onCleared
    private var photoAccepted = false

    // Use case 1 - live preview
    private val preview = Preview.Builder().build().apply {
        setSurfaceProvider { request -> _surfaceRequest.value = request }
    }

    // Use case 2 - photo capture
    private val imageCapture = ImageCapture.Builder()
        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
        .build()

    /** Connects the camera to the screen's lifecycle. Released when the effect is cancelled */
    suspend fun bindToCamera(lifecycleOwner: LifecycleOwner, displayRotation: Int) {
        // Current rotation so photos come out the right way up
        preview.targetRotation = displayRotation
        imageCapture.targetRotation = displayRotation

        val provider = ProcessCameraProvider.awaitInstance(appContext)
        try {
            provider.unbindAll()
            provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                imageCapture
            )
            awaitCancellation()   // stay bound until the composable leaves
        } catch (e: IllegalArgumentException) {
            // Device has no back camera
            _uiState.update { it.copy(errorMessage = "No camera available on this device.") }
        } finally {
            provider.unbindAll()
            _surfaceRequest.value = null
        }
    }

    /** Event - capture button pressed */
    fun takePhoto() {
        if (_uiState.value.isCapturing) return   // ignore double taps
        _uiState.update { it.copy(isCapturing = true) }

        viewModelScope.launch {
            try {
                val path = captureToFile()
                _uiState.update { it.copy(isCapturing = false, capturedPhotoPath = path) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isCapturing = false, errorMessage = "Couldn't take photo: ${e.message}")
                }
            }
        }
    }

    /** Turns the CameraX callback into a suspend function, then saves the photo upright */
    private suspend fun captureToFile(): String {
        val image: ImageProxy = suspendCancellableCoroutine { continuation ->
            imageCapture.takePicture(
                ContextCompat.getMainExecutor(appContext),
                object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image: ImageProxy) {
                        continuation.resume(image)
                    }

                    override fun onError(exception: ImageCaptureException) {
                        continuation.resumeWithException(exception)
                    }
                }
            )
        }

        // Image processing is slow, keep it off the main thread
        return withContext(Dispatchers.IO) {
            image.use { proxy ->   // use closes the ImageProxy so the camera can reuse it
                val file = PhotoStorage.createPhotoFile(appContext)
                PhotoStorage.saveUpright(proxy.toBitmap(), proxy.imageInfo.rotationDegrees, file)
                file.absolutePath
            }
        }
    }

    /** Event - Retake. Deletes the rejected photo */
    fun retake() {
        PhotoStorage.deletePhoto(_uiState.value.capturedPhotoPath)
        _uiState.update { it.copy(capturedPhotoPath = null) }
    }

    /** Event - Use photo. Returns the path to send back to the form */
    fun acceptPhoto(): String? {
        photoAccepted = true
        return _uiState.value.capturedPhotoPath
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /** Left without accepting - delete the photo so no orphan file is left */
    override fun onCleared() {
        if (!photoAccepted) PhotoStorage.deletePhoto(_uiState.value.capturedPhotoPath)
        super.onCleared()
    }
}