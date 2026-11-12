package uk.org.tomek.pairwise.i18n

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Compose Resources silently falls back to the default `values/` file when a key is
 * missing from a translation, so a missing French or German string would ship as English
 * without anyone noticing. These tests keep every locale in lockstep with English.
 */
class TranslationParityTest {

    @Test
    fun everyLocaleDefinesTheSameKeys() {
        val root = composeResourcesDir()
        val defaultKeys = stringsOf(root.resolve("values/strings.xml")).keys

        assertTrue(defaultKeys.isNotEmpty(), "values/strings.xml must define at least one string")

        localeFiles(root).forEach { file ->
            assertEquals(
                defaultKeys,
                stringsOf(file).keys,
                "${file.parentFile.name}/strings.xml does not define the same keys as values/strings.xml",
            )
        }
    }

    @Test
    fun everyLocaleUsesTheSamePlaceholders() {
        val root = composeResourcesDir()
        val defaultPlaceholders = stringsOf(root.resolve("values/strings.xml"))
            .mapValues { (_, value) -> placeholdersOf(value) }

        for (file in localeFiles(root)) {
            val translated = stringsOf(file)
            for ((key, expected) in defaultPlaceholders) {
                val actual = translated[key] ?: continue
                assertEquals(
                    expected,
                    placeholdersOf(actual),
                    "${file.parentFile.name}/strings.xml drops or renames a placeholder in \"$key\"",
                )
            }
        }
    }

    @Test
    fun noStringIsBlank() {
        val root = composeResourcesDir()
        for (file in localeFiles(root) + root.resolve("values/strings.xml")) {
            for ((key, value) in stringsOf(file)) {
                assertTrue(
                    value.isNotBlank(),
                    "${file.parentFile.name}/strings.xml defines \"$key\" as blank",
                )
            }
        }
    }

    @Test
    fun everyLocaleDefinesTheSamePlurals() {
        val root = composeResourcesDir()
        val defaultPlurals = pluralsOf(root.resolve("values/strings.xml"))

        assertTrue(defaultPlurals.isNotEmpty(), "values/strings.xml must define at least one plural")

        localeFiles(root).forEach { file ->
            assertEquals(
                defaultPlurals.mapValues { (_, quantities) -> quantities.keys }.keys,
                pluralsOf(file).mapValues { (_, quantities) -> quantities.keys }.keys,
                "${file.parentFile.name}/strings.xml does not define the same plurals as values/strings.xml",
            )
        }
    }

    @Test
    fun everyLocaleDefinesTheSamePluralQuantities() {
        val root = composeResourcesDir()
        val defaultPlurals = pluralsOf(root.resolve("values/strings.xml"))

        for (file in localeFiles(root)) {
            val translated = pluralsOf(file)
            for ((key, quantities) in defaultPlurals) {
                assertEquals(
                    quantities.keys,
                    translated[key]?.keys,
                    "${file.parentFile.name}/strings.xml drops a quantity in \"$key\"",
                )
                for ((quantity, value) in quantities) {
                    assertEquals(
                        placeholdersOf(value),
                        placeholdersOf(translated[key]?.get(quantity).orEmpty()),
                        "${file.parentFile.name}/strings.xml drops or renames a placeholder in \"$key\"",
                    )
                }
            }
        }
    }
}

private val StringEntryRegex = Regex("""<string\s+name="([^"]+)"\s*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
private val PluralBlockRegex = Regex("""<plurals\s+name="([^"]+)"\s*>(.*?)</plurals>""", RegexOption.DOT_MATCHES_ALL)
private val PluralItemRegex = Regex("""<item\s+quantity="([^"]+)"\s*>(.*?)</item>""", RegexOption.DOT_MATCHES_ALL)
private val PlaceholderRegex = Regex("""%(\d+)\$[sd]""")

private fun stringsOf(file: File): Map<String, String> {
    assertTrue(file.isFile, "Missing resource file: $file")
    return StringEntryRegex.findAll(file.readText())
        .associate { match -> match.groupValues[1] to match.groupValues[2] }
}

/** Maps each plural name to its quantity-to-text map. */
private fun pluralsOf(file: File): Map<String, Map<String, String>> {
    assertTrue(file.isFile, "Missing resource file: $file")
    return PluralBlockRegex.findAll(file.readText())
        .associate { match ->
            match.groupValues[1] to PluralItemRegex.findAll(match.groupValues[2])
                .associate { item -> item.groupValues[1] to item.groupValues[2] }
        }
}

private fun placeholdersOf(value: String): Set<String> =
    PlaceholderRegex.findAll(value).map { it.value }.toSet()

private fun localeFiles(root: File): List<File> {
    val files = root.listFiles()
        .orEmpty()
        .filter { it.isDirectory && it.name.startsWith("values-") }
        .map { it.resolve("strings.xml") }
        .filter { it.isFile }
        .sortedBy { it.path }

    assertTrue(files.isNotEmpty(), "Expected at least one values-<locale>/strings.xml next to values/")
    return files
}

/** Locates `src/commonMain/composeResources` from the Gradle test working directory. */
private fun composeResourcesDir(): File {
    val candidates = listOf("src/commonMain/composeResources", "commonMain/composeResources")
    var dir: File? = File(System.getProperty("user.dir")).absoluteFile

    while (dir != null) {
        candidates.forEach { candidate ->
            val resolved = File(dir, candidate)
            if (resolved.isDirectory) return resolved
        }
        dir = dir.parentFile
    }

    error("Could not find src/commonMain/composeResources from ${System.getProperty("user.dir")}")
}
