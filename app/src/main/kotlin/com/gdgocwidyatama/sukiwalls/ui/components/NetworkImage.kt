package com.gdgocwidyatama.sukiwalls.ui.components

import android.content.Context
import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Size
import com.gdgocwidyatama.sukiwalls.data.network.SukiHttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val LocalImageRetryGeneration = staticCompositionLocalOf { 0 }

object ImageCacheManager {
    @Volatile private var imageLoader: ImageLoader? = null

    fun getImageLoader(context: Context): ImageLoader = imageLoader ?: synchronized(this) {
        imageLoader ?: ImageLoader.Builder(context.applicationContext)
            .okHttpClient(SukiHttpClient.client)
            .build()
            .also { imageLoader = it }
    }

    suspend fun loadImage(context: Context, url: String): Bitmap? = withContext(Dispatchers.IO) {
        val request = ImageRequest.Builder(context.applicationContext)
            .data(url)
            .allowHardware(false)
            .size(Size.ORIGINAL)
            .build()
        val result = getImageLoader(context).execute(request)
        if (result is SuccessResult) {
            result.drawable.toBitmap()
        } else {
            null
        }
    }
}

@Composable
fun NetworkImage(
    url: String? = null,
    @DrawableRes drawableResId: Int = 0,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val model: Any? = when {
        drawableResId != 0 -> drawableResId
        !url.isNullOrBlank() -> url
        else -> null
    }

    if (model == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        )
        return
    }

    // Restart failed painters on explicit retry while retaining the URL's image cache.
    key(LocalImageRetryGeneration.current) {
        SubcomposeAsyncImage(
            imageLoader = ImageCacheManager.getImageLoader(LocalContext.current),
            model = ImageRequest.Builder(LocalContext.current)
                .data(model)
                .crossfade(300)
                .build(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier.fillMaxSize(),
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                    )
                }
            },
            error = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                )
            },
        )
    }
}
