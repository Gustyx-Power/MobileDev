package com.gdgocwidyatama.sukiwalls.ui.screens.setup.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gdgocwidyatama.sukiwalls.R
import com.gdgocwidyatama.sukiwalls.data.repository.AppThemeMode

@Composable
fun ThemeModePicker(
    selectedMode: AppThemeMode,
    onSelected: (AppThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf(AppThemeMode.FOLLOW_SYSTEM, AppThemeMode.LIGHT, AppThemeMode.DARK).forEach { mode ->
            val selected = mode == selectedMode
            val iconPose by animateFloatAsState(if (selected) 1f else 0f,
                animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(), label = "modeIcon")
            val (label, icon) = when (mode) {
                AppThemeMode.FOLLOW_SYSTEM -> R.string.setup_theme_system to Icons.Rounded.PhoneAndroid
                AppThemeMode.LIGHT -> R.string.setup_theme_light to Icons.Rounded.LightMode
                AppThemeMode.DARK -> R.string.setup_theme_dark to Icons.Rounded.DarkMode
            }
            val color by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                label = "appearanceColor",
            )
            val corner by animateDpAsState(
                if (selected) 28.dp else 18.dp,
                animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                label = "appearanceCorner",
            )
            Surface(
                shape = RoundedCornerShape(corner),
                color = color,
                contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.weight(1f).testTag("theme_${mode.name}"),
            ) {
                Column(
                    modifier = Modifier.selectable(
                        selected = selected,
                        role = Role.RadioButton,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = { onSelected(mode) },
                    ).heightIn(min = 92.dp).padding(horizontal = 8.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AnimatedContent(selected, label = "modeSelection") { active ->
                        Icon(if (active) Icons.Rounded.CheckCircle else icon, null,
                            modifier = Modifier.size(24.dp).graphicsLayer {
                                rotationZ = -12f * (1f - iconPose)
                                scaleX = 0.9f + 0.1f * iconPose
                                scaleY = scaleX
                            })
                    }
                    Text(stringResource(label), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
