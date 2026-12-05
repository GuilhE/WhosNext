package com.whosnext.app

import com.russhwolf.settings.PreferencesSettings
import com.russhwolf.settings.Settings

internal actual class PlatformDependencies actual constructor() {
    actual fun getSettings(): Settings = PreferencesSettings.Factory().create("TimerSettings")
}