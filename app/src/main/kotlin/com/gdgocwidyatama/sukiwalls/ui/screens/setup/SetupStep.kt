package com.gdgocwidyatama.sukiwalls.ui.screens.setup

import com.gdgocwidyatama.sukiwalls.R

enum class SetupStep(val eyebrow: Int, val title: Int, val subtitle: Int, val action: Int) {
    WELCOME(R.string.setup_welcome_eyebrow, R.string.setup_welcome_title, R.string.setup_welcome_subtitle, R.string.setup_first_action),
    APPEARANCE(R.string.setup_theme_eyebrow, R.string.setup_theme_title, R.string.setup_theme_subtitle, R.string.setup_theme_action),
    LOCKSCREEN(R.string.setup_clock_eyebrow, R.string.setup_clock_title, R.string.setup_clock_subtitle, R.string.setup_theme_action),
    READY(R.string.setup_done_eyebrow, R.string.setup_done_title, R.string.setup_done_subtitle, R.string.setup_done_action),
}
