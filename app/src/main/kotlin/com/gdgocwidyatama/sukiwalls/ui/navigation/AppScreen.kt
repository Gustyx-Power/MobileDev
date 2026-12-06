package com.gdgocwidyatama.sukiwalls.ui.navigation

import androidx.compose.runtime.saveable.listSaver
import com.gdgocwidyatama.sukiwalls.data.model.Wallpaper
import com.gdgocwidyatama.sukiwalls.ui.restoreWallpaperState
import com.gdgocwidyatama.sukiwalls.ui.wallpaperSavedState

sealed interface AppScreen {
    data class MainTab(val tab: SukiTab) : AppScreen
    data class Preview(val wallpaper: Wallpaper) : AppScreen
    data object Settings : AppScreen
}

internal val AppScreenSaver = listSaver<AppScreen, Any>(
    save = { screen ->
        when (screen) {
            is AppScreen.Preview -> listOf("preview") + wallpaperSavedState(screen.wallpaper)
            is AppScreen.MainTab -> listOf("tab", screen.tab.name)
            AppScreen.Settings -> listOf("settings")
        }
    },
    restore = { saved ->
        when (saved[0]) {
            "preview" -> AppScreen.Preview(restoreWallpaperState(saved.drop(1)))
            "tab" -> AppScreen.MainTab(SukiTab.valueOf(saved[1] as String))
            else -> AppScreen.Settings
        }
    },
)
