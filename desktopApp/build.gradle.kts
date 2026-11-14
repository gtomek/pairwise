import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinJvm)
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
    implementation(projects.shared)

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "uk.org.tomek.pairwise.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "uk.org.tomek.pairwise"
            // jpackage rejects native-distribution versions whose first number is 0
            // (also true for the previous hardcoded "0.0.1"), so 0.x semantic versions
            // bundle as their 1.x equivalent. The real app version lives in
            // gradle.properties.
            packageVersion = project.version.toString().split('.').mapIndexed { index, part ->
                if (index == 0 && part == "0") "1" else part
            }.joinToString(".")
        }
    }
}