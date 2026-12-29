package no.nav.klage.pdfgen

import java.nio.file.Files
import java.nio.file.Path

/**
 * Entry point run by [BootJarPdfTest] inside the packaged boot jar (via Spring Boot's
 * PropertiesLauncher), so that classpath resources resolve to `jar:nested:` URLs exactly as in
 * production. Renders every case from [allPdfCases] into the directory given as the first argument.
 */
fun main(args: Array<String>) {
    val outputDir = Path.of(args.single())
    for (case in allPdfCases()) {
        val target = outputDir.resolve("${case.resource}.pdf")
        Files.createDirectories(target.parent)
        Files.write(target, case.render())
    }
}
