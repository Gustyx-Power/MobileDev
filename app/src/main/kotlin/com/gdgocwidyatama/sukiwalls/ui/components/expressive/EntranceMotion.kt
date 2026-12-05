package com.gdgocwidyatama.sukiwalls.ui.components.expressive

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/** A finite entrance; Compose applies the system's motion duration scale. */
@Composable
fun EntranceMotion(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val progress by animateFloatAsState(
        if (entered) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 280f),
        label = "entrance",
    )
    Box(modifier.graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * 24.dp.toPx()
        scaleX = 0.96f + 0.04f * progress
        scaleY = scaleX
    }) { content() }
}
