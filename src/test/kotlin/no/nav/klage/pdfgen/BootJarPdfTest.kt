package no.nav.klage.pdfgen

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.TestInstance
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit

/**
 * Renders every snapshot case from inside the packaged boot jar (`build/libs/app.jar`) and
 * compares the result with the same expected PDFs as the regular tests.
 *
 * The regular tests load classes and resources from `build/classes` and `build/resources`, so
 * openhtmltopdf sees `file:` URLs. In production the app runs as `java -jar app.jar`, where the
 * same resources are `jar:nested:` URLs. Resource loading that works from the file system can fail
 * there (e.g. images silently missing from the PDF), and only this test catches that.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BootJarPdfTest {
    private val outputSubfolder = javaClass.simpleName
    private val renderedDir = Path.of("build", "boot-jar-pdfs")
    private lateinit var rendererOutput: String

    @BeforeAll
    fun renderAllCasesInBootJar() {
        cleanOutputFolder(outputSubfolder)
        renderedDir.toFile().deleteRecursively()
        Files.createDirectories(renderedDir)

        val bootJar = Path.of(requiredSystemProperty("boot-jar.path"))
        check(Files.isRegularFile(bootJar)) { "Boot jar not found at '$bootJar'. Run via Gradle (test depends on bootJar)." }

        val javaExecutable =
            ProcessHandle
                .current()
                .info()
                .command()
                .orElse("java")
        val process =
            ProcessBuilder(
                javaExecutable,
                "-Dloader.path=${requiredSystemProperty("test-classes.dirs")}",
                "-Dloader.main=no.nav.klage.pdfgen.BootJarPdfRendererKt",
                "-cp",
                bootJar.toString(),
                "org.springframework.boot.loader.launch.PropertiesLauncher",
                renderedDir.toAbsolutePath().toString(),
            ).redirectErrorStream(true)
                .start()

        rendererOutput = process.inputStream.bufferedReader().readText()
        check(process.waitFor(5, TimeUnit.MINUTES)) { "Rendering in boot jar timed out.\n$rendererOutput" }
        check(process.exitValue() == 0) { "Rendering in boot jar failed with exit code ${process.exitValue()}:\n$rendererOutput" }
    }

    @TestFactory
    fun `pdfs rendered from boot jar match expected`(): List<DynamicTest> =
        allPdfCases().map { case ->
            dynamicTest(case.resource) {
                comparePdf(
                    resource = case.resource,
                    actualPdfBytes = Files.readAllBytes(renderedDir.resolve("${case.resource}.pdf")),
                    outputSubfolder = outputSubfolder,
                    generatedPdfsFolder = "generated-pdfs/boot-jar",
                )
            }
        }

    @Test
    fun `openhtmltopdf reports no resource loading problems in boot jar`() {
        val problems = rendererOutput.lines().filter { it.contains("IO problem") }
        assertThat(problems)
            .describedAs("openhtmltopdf could not load resources from the boot jar")
            .isEmpty()
    }

    private fun requiredSystemProperty(name: String): String =
        checkNotNull(System.getProperty(name)) { "System property '$name' is not set. Run via Gradle." }
}
