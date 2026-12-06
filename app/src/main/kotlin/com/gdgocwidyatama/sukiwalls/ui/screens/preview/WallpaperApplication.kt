package com.gdgocwidyatama.sukiwalls.ui.screens.preview

import java.io.IOException
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive

internal suspend fun <Image : Any> applyWallpaper(
    target: Int,
    loadImage: suspend () -> Image?,
    setImage: (Image, Int) -> Int,
    onImageReady: suspend () -> Unit = {},
) {
    val image = loadImage() ?: throw IOException("Wallpaper image unavailable")
    coroutineContext.ensureActive()
    onImageReady()
    coroutineContext.ensureActive()
    if (setImage(image, target) <= 0) throw IOException("Wallpaper application failed")
}
