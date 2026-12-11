import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.metro)
    alias(libs.plugins.detekt)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}
dependencies {
    implementation(projects.androidWidget)
    implementation(projects.shared)
    implementation(libs.kermit)
    implementation(libs.androidx.activity.compose)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)

    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

/**
 * The explicit build number from gradle.properties. The root `verifyVersion` task checks that it
 * matches the semantic version, while keeping a literal value available to tooling such as
 * F-Droid's update checker.
 */
val appVersionCode = providers.gradleProperty("versionCode").get().toInt()

// Optional release signing. The release workflow points these at a disposable debug keystore;
// without them, local release builds stay unsigned.
val releaseStoreFile = providers.gradleProperty("pairwiseReleaseStoreFile")
    .orElse(providers.environmentVariable("PAIRWISE_RELEASE_STORE_FILE"))
    .getOrElse("")
val releaseStorePassword = providers.gradleProperty("pairwiseReleaseStorePassword")
    .orElse(providers.environmentVariable("PAIRWISE_RELEASE_STORE_PASSWORD"))
    .getOrElse("")
val releaseKeyAlias = providers.gradleProperty("pairwiseReleaseKeyAlias")
    .orElse(providers.environmentVariable("PAIRWISE_RELEASE_KEY_ALIAS"))
    .getOrElse("")
val releaseKeyPassword = providers.gradleProperty("pairwiseReleaseKeyPassword")
    .orElse(providers.environmentVariable("PAIRWISE_RELEASE_KEY_PASSWORD"))
    .getOrElse("")

android {
    namespace = "uk.org.tomek.pairwise"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    signingConfigs {
        if (releaseStoreFile.isNotBlank()) {
            create("release") {
                storeFile = file(releaseStoreFile)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    defaultConfig {
        applicationId = "uk.org.tomek.pairwise"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = appVersionCode
        versionName = project.version.toString()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    dependenciesInfo {
        // F-Droid's binary scanner rejects the Play-only dependency metadata
        // signing block, and the block is not reproducible. Keep it out of the
        // APK and the bundle.
        includeInApk = false
        includeInBundle = false
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            if (releaseStoreFile.isNotBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}