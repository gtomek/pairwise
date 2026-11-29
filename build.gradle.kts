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

        // Never analyze code the build generates (Compose resource accessors, ...).
        // Source roots are individual directories, so exclude patterns cannot see the
        // `build/generated` prefix, and the Compose plugin registers those directories
        // late, hence filtering the resolved sources after the project is configured.
        // In multiplatform modules the plain `detekt` task only ever holds those late
        // generated directories; real sources are covered by the per-source-set tasks.
        afterEvaluate {
            val isMultiplatform = plugins.hasPlugin("org.jetbrains.kotlin.multiplatform")
            tasks.withType<Detekt>().configureEach {
                setSource(
                    if (isMultiplatform && name == "detekt") {
                        // The plain task only holds late-registered generated directories;
                        // its real sources are covered by the per-source-set tasks.
                        emptyList<Any>()
                    } else {
                        getSource().filter { file -> "/build/generated/" !in file.invariantSeparatorsPath }
                    }
                )
            }
            tasks.withType<DetektCreateBaselineTask>().configureEach {
                setSource(getSource().filter { file -> "/build/generated/" !in file.invariantSeparatorsPath })
            }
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

/** Fails when the human version, platform build numbers, or an optional release tag disagree. */
tasks.register("verifyVersion") {
    group = "verification"
    description = "Checks semantic versioning and Android/iOS version parity."

    val iosConfig = rootProject.file("iosApp/Configuration/Config.xcconfig")
    val releaseTag = providers.gradleProperty("releaseTag")
    val version = project.version.toString()
    val declaredVersionCode = providers.gradleProperty("versionCode")
    inputs.file(rootProject.file("gradle.properties"))
    inputs.file(iosConfig)

    doLast {
        require(version.matches(Regex("""\d+\.\d+\.\d+"""))) {
            "Expected a plain MAJOR.MINOR.PATCH version in gradle.properties, but found '$version'."
        }

        val (major, minor, patch) = version.split('.').map(String::toInt)
        require(minor in 0..99 && patch in 0..99) {
            "The Android versionCode formula requires minor and patch to stay below 100; found '$version'."
        }
        val expectedVersionCode = major * 10_000 + minor * 100 + patch
        check(declaredVersionCode.isPresent) {
            "gradle.properties must declare the explicit versionCode used by Android, iOS, and F-Droid."
        }
        val versionCode = declaredVersionCode.get().toIntOrNull()
            ?: error("versionCode must be an integer, but was '${declaredVersionCode.get()}'.")
        check(versionCode == expectedVersionCode) {
            "versionCode is '$versionCode', expected '$expectedVersionCode' for version '$version'."
        }

        val iosValues = iosConfig.readLines()
            .map { it.trim() }
            .filter { '=' in it && !it.startsWith("//") }
            .associate { line ->
                line.substringBefore('=').trim() to line.substringAfter('=').trim()
            }
        check(iosValues["MARKETING_VERSION"] == version) {
            "iOS MARKETING_VERSION is '${iosValues["MARKETING_VERSION"]}', expected '$version'."
        }
        check(iosValues["CURRENT_PROJECT_VERSION"] == versionCode.toString()) {
            "iOS CURRENT_PROJECT_VERSION is '${iosValues["CURRENT_PROJECT_VERSION"]}', " +
                "expected '$versionCode' to match Android."
        }

        if (releaseTag.isPresent) {
            check(releaseTag.get() == "v$version") {
                "Release tag '${releaseTag.get()}' does not match project version 'v$version'."
            }
        }

        val desktopVersion = version.split('.').mapIndexed { index, part ->
            if (index == 0 && part == "0") "1" else part
        }.joinToString(".")
        logger.lifecycle(
            "Verified version $version (Android/iOS build $versionCode; desktop package $desktopVersion)",
        )
    }
}
