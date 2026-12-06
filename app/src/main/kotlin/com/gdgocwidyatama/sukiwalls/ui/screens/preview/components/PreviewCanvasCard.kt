package com.gdgocwidyatama.sukiwalls.ui.screens.preview.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockColor
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenClockStyle
import com.gdgocwidyatama.sukiwalls.data.model.LockscreenConfig
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.ui.components.ImageFailurePresentation
import com.gdgocwidyatama.sukiwalls.ui.components.NetworkImage
import kotlin.math.roundToInt

@Composable
internal fun PreviewCanvasCard(
    wallpaper: Wallpaper,
    config: LockscreenConfig,
    mode: PreviewMode,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(vertical = 24.dp),
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
    ) {
            NetworkImage(
                url = wallpaper.imageUrl,
                drawableResId = wallpaper.drawableResId,
                contentDescription = wallpaper.title,
                modifier = Modifier.fillMaxSize(),
                failurePresentation = ImageFailurePresentation.EXPANDED,
                errorContentPadding = contentPadding,
            )
            // All simulated overlays are decorative; image retry remains a separate accessible control.
            Column(
                modifier = Modifier.fillMaxSize().clearAndSetSemantics {}.then(
                    if (config.isDepthEnabled) Modifier.background(Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent, Color.Black.copy(alpha = 0.4f))))
                    else Modifier,
                ).padding(contentPadding).padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedContent(targetState = mode, modifier = Modifier.weight(1f),
                    transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "preview_mode") { screen ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (screen == PreviewMode.LOCK) {
                            Icon(Icons.Rounded.Lock, null, tint = config.clockColor.color ?: MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp))
                        }
                        ScaledPreviewClock(
                            if (screen == PreviewMode.LOCK) config.clockStyle else LockscreenClockStyle.MINIMALIS,
                            if (screen == PreviewMode.LOCK) config.clockColor else LockscreenClockColor.PURE_WHITE,
                        )
                    }
                }
                if (mode == PreviewMode.HOME) {
                    Surface(color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f), shape = RoundedCornerShape(24.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly) {
                            listOf(Icons.Rounded.Phone, Icons.AutoMirrored.Rounded.Chat,
                                Icons.AutoMirrored.Rounded.Send, Icons.Rounded.CameraAlt).forEach { icon ->
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                    Icon(icon, null, modifier = Modifier.padding(8.dp).size(16.dp),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                        }
                    }
                } else {
                    Box(Modifier.size(width = 56.dp, height = 4.dp).clip(CircleShape)
                        .background((config.clockColor.color ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.8f)))
                }
            }
    }
}

/** Scale a simulated phone clock to its canvas, independently of the app's readable control text. */
@Composable
internal fun ScaledPreviewClock(style: LockscreenClockStyle, color: LockscreenClockColor, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1f)) {
        Layout(content = { LockscreenClockWidget(style, color) }, modifier = modifier.fillMaxWidth()) { measurables, constraints ->
            // Measure the complete decorative clock before fitting it into either viewport dimension.
            val clock = measurables.single().measure(Constraints.fixedWidth(280.dp.roundToPx()))
            val width = constraints.maxWidth
            val scale = minOf(1f, width.toFloat() / clock.width, constraints.maxHeight.toFloat() / clock.height)
            val height = (clock.height * scale).roundToInt().coerceIn(constraints.minHeight, constraints.maxHeight)
            layout(width, height) {
                clock.placeWithLayer(((width - clock.width * scale) / 2).roundToInt(), 0) {
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(0f, 0f)
                }
            }
        }
    }
}
