package com.gdgocwidyatama.sukiwalls.ui.screens.preview.components

import android.animation.ValueAnimator
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.theme.SukiTheme
import com.gdgocwidyatama.sukiwalls.ui.components.NetworkImage
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperApplyStage
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperApplyStatus
import com.gdgocwidyatama.sukiwalls.ui.screens.preview.WallpaperTarget
import kotlinx.coroutines.delay

/** Visual effects never alter the image passed to WallpaperManager. */
@Composable
internal fun WallpaperApplyFeedbackDialog(
    wallpaper: Wallpaper,
    target: WallpaperTarget?,
    status: WallpaperApplyStatus,
    stage: WallpaperApplyStage,
    onRetry: () -> Unit,
    onDismissRequest: () -> Unit,
    onSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val success = status == WallpaperApplyStatus.SUCCESS
    val error = status == WallpaperApplyStatus.ERROR
    val applying = status == WallpaperApplyStatus.APPLYING
    val currentOnSuccess by rememberUpdatedState(onSuccess)
    LaunchedEffect(status) {
        if (success) {
            delay(900)
            currentOnSuccess()
        }
    }
    val motionEnabled = ValueAnimator.areAnimatorsEnabled()
    val blur by animateDpAsState(if (success) 0.dp else 22.dp,
        animationSpec = tween(if (motionEnabled) 550 else 0), label = "applyImageReveal")
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val description = stringResource(R.string.apply_popup_description)
    val title = stringResource(when {
        success -> R.string.wallpaper_applied_success
        error -> R.string.apply_failure_title
        stage == WallpaperApplyStage.PREPARING -> R.string.apply_preparing
        target == WallpaperTarget.LOCK -> R.string.apply_installing_lock
        target == WallpaperTarget.HOME -> R.string.apply_installing_home
        else -> R.string.apply_installing_both
    })
    Dialog(onDismissRequest = { if (error) onDismissRequest() },
        properties = DialogProperties(dismissOnBackPress = error, dismissOnClickOutside = false,
            usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        // Dialog creates its own Compose owner; retain the caller's font scaling.
        CompositionLocalProvider(LocalDensity provides density) {
            BoxWithConstraints(modifier.fillMaxSize().background(colors.scrim.copy(alpha = 0.36f))
                .safeDrawingPadding().padding(24.dp), contentAlignment = Alignment.Center) {
                val cardWidth = minOf(maxWidth, maxHeight * (9f / 16f), 360.dp)
                val compact = cardWidth < 240.dp
                val contentPadding = if (compact) 8.dp else 20.dp
                Surface(Modifier.width(cardWidth).aspectRatio(9f / 16f).testTag("apply_popup_card")
                    .semantics { contentDescription = description },
                    shape = RoundedCornerShape(32.dp), color = colors.surfaceContainerHigh,
                    shadowElevation = 16.dp) {
                    Box(Modifier.fillMaxSize()) {
                        NetworkImage(url = wallpaper.imageUrl.ifBlank { wallpaper.downloadUrl },
                            drawableResId = wallpaper.drawableResId,
                            modifier = Modifier.fillMaxSize().clearAndSetSemantics { }
                                .graphicsLayer { scaleX = 1.08f; scaleY = 1.08f }
                                .blur(blur),
                            errorFallback = { Box(Modifier.fillMaxSize().background(colors.primaryContainer)) })
                        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
                            colors.scrim.copy(alpha = if (success) 0.08f else 0.20f),
                            colors.scrim.copy(alpha = 0.55f)))))
                        // Compose blur requires Android 12; a soft color wash keeps older devices legible.
                        if (!success && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                            Box(Modifier.fillMaxSize().background(colors.surface.copy(alpha = 0.38f)))
                        }
                        if (applying && motionEnabled) ApplyLightSweep(Modifier.fillMaxSize())
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(contentPadding),
                            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Bottom),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(shape = RoundedCornerShape(50), color = colors.surface.copy(alpha = 0.86f)) {
                                Text("SUKIWALLS", Modifier.padding(horizontal = if (compact) 8.dp else 16.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.labelMedium)
                            }
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                                .background(colors.surface.copy(alpha = 0.94f)).padding(contentPadding),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                if (applying && motionEnabled) {
                                    CircularProgressIndicator(Modifier.size(40.dp).testTag("apply_popup_progress"), strokeWidth = 3.dp)
                                } else Icon(when {
                                    success -> Icons.Rounded.CheckCircle
                                    error -> Icons.Rounded.ErrorOutline
                                    else -> Icons.Rounded.AutoAwesome
                                }, null, Modifier.size(40.dp), tint = if (error) colors.error else colors.primary)
                                Text(title, Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                                    style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                                Text(stringResource(when {
                                    success -> R.string.apply_returning_home
                                    error -> R.string.wallpaper_applied_failure
                                    stage == WallpaperApplyStage.PREPARING -> R.string.apply_preparing_description
                                    else -> R.string.apply_installing_description
                                }), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                                    color = colors.onSurfaceVariant)
                                if (error) {
                                    Button(onClick = onRetry, Modifier.fillMaxWidth().testTag("apply_popup_retry"),
                                        contentPadding = if (compact) PaddingValues(8.dp) else ButtonDefaults.ContentPadding) {
                                        Text(stringResource(R.string.preview_save_retry), textAlign = TextAlign.Center)
                                    }
                                    TextButton(onClick = onDismissRequest, Modifier.fillMaxWidth().testTag("apply_popup_back"),
                                        contentPadding = if (compact) PaddingValues(8.dp) else ButtonDefaults.TextButtonContentPadding) {
                                        Text(stringResource(R.string.action_back), textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApplyLightSweep(modifier: Modifier = Modifier) {
    val sweep = rememberInfiniteTransition(label = "applyLightSweep")
    val phase by sweep.animateFloat(0f, 1f,
        infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart), label = "applyLightPosition")
    val light = MaterialTheme.colorScheme.primaryContainer
    Canvas(modifier.clearAndSetSemantics { }) {
        val y = (phase * 2f - 0.6f) * size.height
        drawRect(Brush.linearGradient(listOf(light.copy(alpha = 0f), light.copy(alpha = 0.34f), light.copy(alpha = 0f)),
            start = Offset(0f, y), end = Offset(size.width, y + size.height * 0.5f)))
    }
}

@Preview
@Composable
private fun ApplyPopupLoadingPreview() {
    SukiTheme(dynamicColor = false) {
        WallpaperApplyFeedbackDialog(Wallpaper("popup", "Ocean", "Suki Studio", "Nature",
            drawableResId = R.drawable.hyperos_ocean_blue), WallpaperTarget.BOTH,
            WallpaperApplyStatus.APPLYING, WallpaperApplyStage.PREPARING, {}, {}, {})
    }
}

@Preview
@Composable
private fun ApplyPopupErrorDarkPreview() {
    SukiTheme(darkTheme = true, dynamicColor = false) {
        WallpaperApplyFeedbackDialog(Wallpaper("popup", "Ocean", "Suki Studio", "Nature",
            drawableResId = R.drawable.hyperos_ocean_blue), WallpaperTarget.LOCK,
            WallpaperApplyStatus.ERROR, WallpaperApplyStage.INSTALLING, {}, {}, {})
    }
}
