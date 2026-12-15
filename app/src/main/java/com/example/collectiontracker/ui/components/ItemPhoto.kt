package com.example.collectiontracker.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.collectiontracker.data.PhotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Shows an item's photo from disk, or a placeholder icon.
 * @param maxSizePx small for thumbnails, bigger for full views
 */
@Composable
fun ItemPhoto(
    photoPath: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    maxSizePx: Int = 1024,
    contentScale: ContentScale = ContentScale.Crop
) {
    // Loads in the background so a slow disk read never freezes the UI
    val bitmap by produceState<ImageBitmap?>(initialValue = null, photoPath, maxSizePx) {
        value = if (photoPath == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                PhotoStorage.loadBitmap(photoPath, maxSizePx)?.asImageBitmap()
            }
        }
    }

    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val image = bitmap   // local copy so Kotlin can smart-cast it
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
        } else {
            Icon(
                Icons.Outlined.Image,
                contentDescription = if (photoPath == null) "No photo" else null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}