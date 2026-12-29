package no.nav.klage.pdfgen

import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GenerateInnholdsfortegnelsePDFTest {
    private val outputSubfolder = javaClass.simpleName

    @BeforeAll
    fun emptyFileDiffFolder() {
        cleanOutputFolder(outputSubfolder)
    }

    @Test
    fun `generate pdf from full input`() {
        comparePdf(resource = "vedleggsoversikt", actualPdfBytes = vedleggsoversikt(), outputSubfolder = outputSubfolder)
    }
}
