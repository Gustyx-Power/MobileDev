package com.gdgocwidyatama.sukiwalls.ui.components

import android.content.Context
import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.gdgocwidyatama.sukiwalls.data.network.ConnectionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val LocalImageRetryGeneration = staticCompositionLocalOf { 0 }
val LocalConnectionState = staticCompositionLocalOf { ConnectionState.UNKNOWN }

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
    failurePresentation: ImageFailurePresentation = ImageFailurePresentation.COMPACT,
    errorFallback: (@Composable () -> Unit)? = null,
    errorContentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val model: Any? = when {
        drawableResId != 0 -> drawableResId
        !url.isNullOrBlank() -> url
        else -> null
    }

    if (model == null) {
        Box(modifier = modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().padding(errorContentPadding)) {
                if (errorFallback != null) errorFallback() else ImageUnavailable(false, null, failurePresentation)
            }
        }
        return
    }

    val signal = LocalImageRetryGeneration.current
    val tracker = remember(model) { ImageRetryTracker(signal) }
    var attempt by remember(model) { mutableIntStateOf(0) }
    val offline = LocalConnectionState.current == ConnectionState.UNAVAILABLE
    LaunchedEffect(model, signal) {
        if (tracker.consumeSignal(signal)) attempt++
    }
    val retry = { if (tracker.retry()) attempt++ }
    // Recreate only this failed painter, keeping Coil's URL-based memory/disk identity.
    key(model, attempt) {
        SubcomposeAsyncImage(
            imageLoader = ImageCacheManager.getImageLoader(LocalContext.current),
            model = ImageRequest.Builder(LocalContext.current)
                .data(model)
                .crossfade(300)
                .build(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier.fillMaxSize(),
            onSuccess = { tracker.markSucceeded() },
            onError = { tracker.markFailed() },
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
                Box(Modifier.fillMaxSize().padding(errorContentPadding)) {
                    if (errorFallback != null) errorFallback() else ImageUnavailable(offline, retry, failurePresentation)
                }
            },
        )
    }
}
