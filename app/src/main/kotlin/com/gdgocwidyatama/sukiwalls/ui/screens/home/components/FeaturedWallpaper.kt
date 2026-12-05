package com.gdgocwidyatama.sukiwalls.ui.screens.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.ui.components.NetworkImage
import com.gdgocwidyatama.sukiwalls.ui.components.expressive.expressiveClickable

@Composable
fun FeaturedWallpaper(
    wallpaper: Wallpaper,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pageOffset: Float = 0f,
    settled: Boolean = true,
) {
    val shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomEnd = 32.dp, bottomStart = 12.dp)
    val openLabel = stringResource(R.string.home_open_wallpaper, wallpaper.title)
    val reveal by animateFloatAsState(if (settled) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(), label = "spotlightText")
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = modifier.fillMaxWidth().testTag("home_featured_${wallpaper.id}")
            .clip(shape).expressiveClickable(onClickLabel = openLabel, onClick = onClick),
    ) {
        Column {
            Box(Modifier.fillMaxWidth().height(192.dp).clip(RoundedCornerShape(bottomEnd = 28.dp))) {
                NetworkImage(
                    url = wallpaper.thumbUrl, drawableResId = wallpaper.drawableResId,
                    modifier = Modifier.matchParentSize().graphicsLayer {
                        translationX = pageOffset.coerceIn(-1f, 1f) * 10.dp.toPx()
                    },
                )
            }
            Column(
                Modifier.fillMaxWidth().padding(20.dp).graphicsLayer {
                    alpha = 0.7f + 0.3f * reveal
                    translationY = (1f - reveal) * 8.dp.toPx()
                }, verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(wallpaper.title, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.home_preview_play), style = MaterialTheme.typography.labelLarge)
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
