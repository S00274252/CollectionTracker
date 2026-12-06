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

data class CameraUiState(
    val isCapturing: Boolean = false,
    val capturedPhotoPath: String? = null,
    val errorMessage: String? = null
)

class CameraViewModel(private val appContext: Context) : ViewModel() {
    private val _surfaceRequest = MutableStateFlow<SurfaceRequest?>(null)
    val surfaceRequest: StateFlow<SurfaceRequest?> = _surfaceRequest.asStateFlow()

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var photoAccepted = false

    private val preview = Preview.Builder().build().apply {
        setSurfaceProvider { request -> _surfaceRequest.value = request }
    }

    private val imageCapture = ImageCapture.Builder()
        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
        .build()

    suspend fun bindToCamera(lifecycleOwner: LifecycleOwner, displayRotation: Int) {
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
            awaitCancellation()
        } catch (e: IllegalArgumentException) {
            _uiState.update { it.copy(errorMessage = "No camera available on this device.") }
        } finally {
            provider.unbindAll()
            _surfaceRequest.value = null
        }
    }

    fun takePhoto() {
        if (_uiState.value.isCapturing) return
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

        return withContext(Dispatchers.IO) {
            image.use { proxy ->
                val file = PhotoStorage.createPhotoFile(appContext)
                PhotoStorage.saveUpright(proxy.toBitmap(), proxy.imageInfo.rotationDegrees, file)
                file.absolutePath
            }
        }
    }

    fun retake() {
        PhotoStorage.deletePhoto(_uiState.value.capturedPhotoPath)
        _uiState.update { it.copy(capturedPhotoPath = null) }
    }

    fun acceptPhoto(): String? {
        photoAccepted = true
        return _uiState.value.capturedPhotoPath
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    override fun onCleared() {
        if (!photoAccepted) PhotoStorage.deletePhoto(_uiState.value.capturedPhotoPath)
        super.onCleared()
    }
}