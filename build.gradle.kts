plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.compose.hotReload) apply false
}

// Xcode's CONFIGURATION may be a custom name; the Kotlin build type is what maps to Debug/Release.
val swiftPackageBuildType = providers.environmentVariable("KOTLIN_FRAMEWORK_BUILD_TYPE")
    .orElse("debug")
    .map { it.replaceFirstChar(Char::uppercase) }
    .get()
    .also { require(it in listOf("Debug", "Release")) { "Unsupported KOTLIN_FRAMEWORK_BUILD_TYPE: $it" } }

// The static Swift Export library has no bundle of its own, so Compose Multiplatform reads its resources from the app bundle.
val syncComposeResourcesForXcode = tasks.register<Sync>("syncComposeResourcesForXcode") {
    description = "Copies the Compose Multiplatform resources into the app bundle being built by Xcode"
    val kotlinTarget = providers.environmentVariable("SDK_NAME")
        .map { if (it.startsWith("iphoneos")) "IosArm64" else "IosSimulatorArm64" }
        .orElse("IosSimulatorArm64")
        .get()
    val appBundle = providers.environmentVariable("TARGET_BUILD_DIR")
        .zip(providers.environmentVariable("CONTENTS_FOLDER_PATH")) { buildDir, contents -> "$buildDir/$contents" }
    onlyIf { appBundle.isPresent }
    dependsOn(":shared-ui:assemble${kotlinTarget}MainResources")
    from(layout.projectDirectory.dir("shared-ui/build/kotlin-multiplatform-resources/aggregated-resources/${kotlinTarget.replaceFirstChar(Char::lowercase)}/composeResources"))
    into(appBundle.map { "$it/compose-resources/composeResources" }.orElse(layout.buildDirectory.dir("composeResourcesPlaceholder").map { it.asFile.path }))
}

tasks.register("exportFrameworkForXcode") {
    description = "Exports the Swift package consumed by iosApp (Debug/Release from KOTLIN_FRAMEWORK_BUILD_TYPE, defaults to debug)"
    dependsOn(":shared-ui:export${swiftPackageBuildType}SwiftPackage", syncComposeResourcesForXcode)
}
