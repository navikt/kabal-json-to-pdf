package no.nav.klage.pdfgen

import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GenerateSvarbrevPDFTest {
    private val outputSubfolder = javaClass.simpleName

    @BeforeAll
    fun emptyFileDiffFolder() {
        cleanOutputFolder(outputSubfolder)
    }

    @Test
    fun `generate pdf from full input`() {
        comparePdf(resource = "svarbrev_klage_full", actualPdfBytes = svarbrevKlageFull(), outputSubfolder = outputSubfolder)
    }

    @Test
    fun `generate pdf from full anke input`() {
        comparePdf(resource = "svarbrev_anke_full", actualPdfBytes = svarbrevAnkeFull(), outputSubfolder = outputSubfolder)
    }

    @Test
    fun `generate begjæring om gjenopptak svarbrev`() {
        comparePdf(
            resource = "svarbrev_gjenopptak_full",
            actualPdfBytes = svarbrevGjenopptakFull(),
            outputSubfolder = outputSubfolder,
        )
    }
}
