package com.whosnext.app

import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.Settings
import platform.Foundation.NSUserDefaults

internal actual class PlatformDependencies actual constructor() {
    actual fun getSettings(): Settings = NSUserDefaultsSettings(NSUserDefaults())
}