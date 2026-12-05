@file:OptIn(ExperimentalSwiftExportDsl::class)

import org.jetbrains.kotlin.gradle.swiftexport.ExperimentalSwiftExportDsl

plugins {
    id("buildlogic.plugins.kmp.library")
    alias(libs.plugins.kotlinx.serialization)
    alias(libs.plugins.google.ksp)
    alias(libs.plugins.composeuiviewcontroller)
}

@OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
kotlin {
    android { namespace = "com.whosnext.shared" }
    jvm()
    wasmJs { browser() }
    iosArm64()
    iosSimulatorArm64()

    export {
        swift {
            moduleName = "WhosNextShared"
            rootPackage = "com.whosnext.app"
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization)
            implementation(libs.multiplatform.settings)
            implementation(libs.multiplatform.viewmodel)
            implementation(libs.koin.core)
            implementation(libs.kermit)
        }
        androidMain.dependencies {
            api(libs.multiplatform.viewmodel)
            api(libs.koin.core)
            implementation(libs.koin.android)
        }
        jvmMain.dependencies {
            api(libs.multiplatform.viewmodel)
            api(libs.koin.core)
        }
        wasmJsMain.dependencies {
            api(libs.multiplatform.viewmodel)
            api(libs.koin.core)
        }
    }
}
