package com.gdgocwidyatama.sukiwalls.ui.components.expressive

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R

private val collageImages = listOf(
    R.drawable.hyperos_amber_gold,
    R.drawable.hyperos_ocean_blue,
    R.drawable.hyperos_rose_gold,
    R.drawable.hyperos_emerald_glass,
)

@Composable
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun WallpaperCollage(
    selectedIndex: Int,
    onShuffle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tilt by animateFloatAsState(
        targetValue = if (selectedIndex % 2 == 0) -5f else 5f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "collageTilt",
    )
    val tapLabel = stringResource(R.string.setup_shuffle_artwork)
    BoxWithConstraints(
        modifier = modifier
            .testTag("setup_collage")
            .semantics { contentDescription = tapLabel }
            .clip(RoundedCornerShape(32.dp))
            .expressiveClickable(onClickLabel = tapLabel, onClick = onShuffle),
        contentAlignment = Alignment.Center,
    ) {
        // Scale the composition as a whole on narrow phones, keeping all three prints visible.
        val artworkScale = (maxWidth / 340.dp).coerceAtMost(1f)
        Box(
            modifier = Modifier.size(340.dp, 280.dp).graphicsLayer {
                scaleX = artworkScale
                scaleY = artworkScale
            }.clearAndSetSemantics { },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(240.dp).rotate(tilt * 2)
                    .background(MaterialTheme.colorScheme.secondaryContainer, MaterialShapes.Cookie9Sided.toShape()),
            )
            CollagePrint(
                imageIndex = selectedIndex + 1,
                modifier = Modifier.offset(x = (-83).dp, y = 12.dp).rotate(-17f).size(125.dp, 184.dp),
            )
            CollagePrint(
                imageIndex = selectedIndex + 2,
                modifier = Modifier.offset(x = 83.dp, y = 6.dp).rotate(16f).size(125.dp, 184.dp),
            )
            CollagePrint(
                imageIndex = selectedIndex,
                modifier = Modifier.rotate(tilt).size(143.dp, 218.dp),
            )
            SukiEmblem(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 16.dp, end = 13.dp).size(62.dp),
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 5.dp).rotate(-4f),
            ) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.TouchApp, null, modifier = Modifier.size(16.dp))
                    Text(stringResource(R.string.setup_tap_to_remix), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun CollagePrint(imageIndex: Int, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Crossfade(
        targetState = collageImages[imageIndex.mod(collageImages.size)],
        modifier = modifier.clip(shape).border(4.dp, MaterialTheme.colorScheme.surface, shape),
        label = "wallpaperPrint",
    ) { image ->
        Image(
            painter = painterResource(image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
