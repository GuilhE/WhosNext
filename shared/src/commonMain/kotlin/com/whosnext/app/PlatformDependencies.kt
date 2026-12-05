package com.whosnext.app

import com.russhwolf.settings.Settings

internal expect class PlatformDependencies() {
    fun getSettings(): Settings
}