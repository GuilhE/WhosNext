@file:OptIn(ExperimentalSwiftExportDsl::class, org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)

import org.jetbrains.kotlin.gradle.swiftexport.ExperimentalSwiftExportDsl

plugins {
    id("buildlogic.plugins.kmp.library")
    id("buildlogic.plugins.kmp.compose")
    alias(libs.plugins.composeuiviewcontroller)
}

ComposeUiViewController {
    iosAppName = "WhosNext"
    targetName = "WhosNext"
}

kotlin {
    jvm("desktop")
    wasmJs { browser() }

    android {
        namespace = "com.whosnext.ui"
        androidResources.enable = true
    }

    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.compilerOptions { freeCompilerArgs.add("-Xbinary=bundleId=com.whosnext.ui") }
    }

    export {
        swift {
            moduleName = "WhosNextUI"
            rootPackage = "com.whosnext.ui"
            swiftPackageIntegration()
        }
    }

    sourceSets {
        commonMain.dependencies { implementation(libs.bundles.jetbrains.compose) }
        androidMain.dependencies { implementation(libs.jetbrains.compose.ui.tooling) }
        iosMain.dependencies { api(projects.shared) }
    }
}