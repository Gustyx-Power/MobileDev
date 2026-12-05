package com.gdgocwidyatama.sukiwalls.ui.screens.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun WallpaperCard(
    wallpaper: Wallpaper,
    onWallpaperClick: (Wallpaper) -> Unit,
    modifier: Modifier = Modifier,
    alternateShape: Boolean = false,
) {
    val imageShape = if (alternateShape) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 40.dp, bottomEnd = 16.dp, bottomStart = 40.dp)
    } else {
        RoundedCornerShape(topStart = 40.dp, topEnd = 16.dp, bottomEnd = 40.dp, bottomStart = 16.dp)
    }
    val openLabel = stringResource(R.string.home_open_wallpaper, wallpaper.title)
    Column(
        modifier = modifier.fillMaxWidth().testTag("wallpaper_${wallpaper.id}")
            .clip(RoundedCornerShape(20.dp))
            .expressiveClickable(onClickLabel = openLabel, onClick = { onWallpaperClick(wallpaper) }),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(0.76f).clip(imageShape)) {
            NetworkImage(
                url = wallpaper.thumbUrl,
                drawableResId = wallpaper.drawableResId,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = CircleShape,
                modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp).size(32.dp),
            ) {
                Icon(Icons.Rounded.ArrowOutward, null, modifier = Modifier.padding(7.dp))
            }
        }
        Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                wallpaper.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                wallpaper.author,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
