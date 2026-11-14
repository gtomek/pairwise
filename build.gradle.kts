import dev.detekt.gradle.Detekt
import dev.detekt.gradle.DetektCreateBaselineTask
import dev.detekt.gradle.extensions.DetektExtension

plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.metro) apply false
}

subprojects {
    version = rootProject.version

    plugins.withId("dev.detekt") {
        extensions.configure<DetektExtension> {
            // Start from detekt's defaults and layer our committed overrides on top.
            buildUponDefaultConfig = true
            config.setFrom(rootProject.files("config/detekt/detekt.yml"))
            parallel = true
        }

        // The ktlint (formatting) ruleset ships as a separate artifact in detekt 2.x.
        dependencies {
            add("detektPlugins", rootProject.libs.detekt.rules.ktlint.wrapper)
        }

        // detekt 2.x registers one task per Kotlin source set in multiplatform modules,
        // e.g. `detektCommonMainSourceSet` / `detektBaselineCommonMainSourceSet`, and
        // leaves the plain `detekt`/`detektBaseline` tasks sourceless there. Pair every
        // task with its own baseline file (writers and readers match by task name) so
        // concurrent baseline generation never races on one shared file.
        val sourceSetSuffix = Regex("detekt(?:Baseline)?([A-Za-z]+)SourceSet")

        fun baselineFor(taskName: String) = sourceSetSuffix.matchEntire(taskName)
            ?.let { rootProject.file("config/detekt/baseline-${project.name}-${it.groupValues[1].lowercase()}.xml") }
            ?: rootProject.file("config/detekt/baseline-${project.name}.xml")

        tasks.withType<Detekt>().configureEach {
            baseline = baselineFor(name)
            jvmTarget = "21"
            // `./gradlew detekt -PdetektAutoCorrect=true` fixes ktlint formatting
            // violations in place instead of only reporting them.
            autoCorrect.set(
                project.providers.gradleProperty("detektAutoCorrect")
                    .map(String::toBoolean)
                    .getOrElse(false)
            )
        }

        tasks.withType<DetektCreateBaselineTask>().configureEach {
            baseline = baselineFor(name)
        }

        // Make the plain aggregate tasks actually run the per-source-set ones.
        tasks.withType<Detekt>().matching { it.name == "detekt" }.configureEach {
            dependsOn(tasks.withType<Detekt>().matching { it.name.endsWith("SourceSet") })
        }

        tasks.withType<DetektCreateBaselineTask>().matching { it.name == "detektBaseline" }.configureEach {
            dependsOn(tasks.withType<DetektCreateBaselineTask>().matching { it.name.endsWith("SourceSet") })
        }
    }
}
