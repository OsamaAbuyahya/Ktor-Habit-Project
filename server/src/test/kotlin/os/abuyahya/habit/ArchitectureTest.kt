package os.abuyahya.habit

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Guards the dependency rule: `domain` code is pure Kotlin.
 * It may use `core` (shared DTOs and rules) and other domains, but never Ktor or Exposed.
 */
class ArchitectureTest {

    private val sourceRoot = File("src/main/kotlin")

    private fun sourcesIn(folderName: String) = sourceRoot.walkTopDown()
        .filter { it.isFile && it.extension == "kt" && it.parentFile.name == folderName }
        .toList()

    @Test
    fun domainDoesNotDependOnFrameworks() {
        val forbidden = listOf("io.ktor", "org.jetbrains.exposed", ".api.", ".data.")
        val domainFiles = sourcesIn("domain")
        assertTrue(domainFiles.isNotEmpty(), "No domain files found; is the test running from the server folder?")

        val violations = domainFiles.flatMap { file ->
            file.readLines()
                .filter { line -> line.startsWith("import ") && forbidden.any { it in line } && !line.startsWith("import os.abuyahya.habit.api.") }
                .map { "${file.relativeTo(sourceRoot)}: $it" }
        }
        if (violations.isNotEmpty()) fail("Domain code must not import frameworks or outer layers:\n" + violations.joinToString("\n"))
    }
}
