package no.nav.klage.pdfgen

import no.nav.klage.kodeverk.TimeUnitType
import no.nav.klage.pdfgen.api.view.ForlengetBehandlingstidRequest
import no.nav.klage.pdfgen.api.view.InnholdsfortegnelseRequest
import no.nav.klage.pdfgen.api.view.InnholdsfortegnelseRequest.Document
import no.nav.klage.pdfgen.api.view.InnholdsfortegnelseRequest.Document.JournalpostMetadata
import no.nav.klage.pdfgen.api.view.InnholdsfortegnelseRequest.Document.JournalpostMetadata.Type
import no.nav.klage.pdfgen.api.view.SvarbrevRequest
import no.nav.klage.pdfgen.service.ForlengetBehandlingstidService
import no.nav.klage.pdfgen.service.InnholdsfortegnelseService
import no.nav.klage.pdfgen.service.PDFGenService
import no.nav.klage.pdfgen.service.SvarbrevService
import java.io.File
import java.time.LocalDate

/*
 * Inputs shared by the regular snapshot tests and [BootJarPdfRenderer], which renders the same
 * cases from inside the packaged boot jar. Must not depend on test-only libraries (JUnit etc.),
 * since it is also loaded from the boot jar's classpath, where only the application's
 * runtime dependencies are available.
 */

const val TEST_RESOURCES_PATH = "src/test/resources"
const val TEST_JSON_TEST_DATA_PATH = "$TEST_RESOURCES_PATH/json-test-data"

val TEST_DATE: LocalDate = LocalDate.of(2025, 6, 11)

/** A named PDF rendering whose output is compared against `expected-pdf/<resource>.pdf`. */
class PdfCase(
    val resource: String,
    val render: () -> ByteArray,
)

/**
 * All cases with an expected snapshot: one per JSON file under `json-test-data/validation-error/<code>/`
 * and `json-test-data/validation-success/`, plus the request-based documents below.
 */
fun allPdfCases(): List<PdfCase> =
    jsonPdfCases() +
        listOf(
            PdfCase(resource = "svarbrev_klage_full", render = ::svarbrevKlageFull),
            PdfCase(resource = "svarbrev_anke_full", render = ::svarbrevAnkeFull),
            PdfCase(resource = "svarbrev_gjenopptak_full", render = ::svarbrevGjenopptakFull),
            PdfCase(resource = "forlengetbehandlingstid", render = ::forlengetBehandlingstid),
            PdfCase(resource = "vedleggsoversikt", render = ::vedleggsoversikt),
        )

private fun jsonPdfCases(): List<PdfCase> {
    val errorCases =
        jsonFilesIn(File("$TEST_JSON_TEST_DATA_PATH/validation-error"))
            .map { "validation-error/${it.parentFile.name}/${it.nameWithoutExtension}" to it }
    val successCases =
        jsonFilesIn(File("$TEST_JSON_TEST_DATA_PATH/validation-success"))
            .map { "validation-success/${it.nameWithoutExtension}" to it }

    return (errorCases + successCases).map { (resource, file) ->
        PdfCase(resource) { PDFGenService().getPDFAsByteArray(json = file.readText(), currentDate = TEST_DATE) }
    }
}

private fun jsonFilesIn(dir: File): List<File> {
    check(dir.isDirectory) { "Expected test data directory does not exist: '${dir.path}'" }
    return dir
        .walk()
        .filter { it.isFile && it.extension == "json" }
        .sortedBy { it.path }
        .toList()
}

fun svarbrevKlageFull(): ByteArray =
    SvarbrevService().getSvarbrevAsByteArray(
        svarbrevRequest =
            SvarbrevRequest(
                title = "Svarbrev",
                sakenGjelder = SvarbrevRequest.Part(name = "First Last", fnr = "12345678910"),
                klager = SvarbrevRequest.Part(name = "Second Last", fnr = "23456789120"),
                ytelseId = "31",
                fullmektigFritekst = "Fullmektig Fritekst",
                ankeReceivedDate = TEST_DATE,
                receivedDate = TEST_DATE,
                behandlingstidUnits = 12,
                behandlingstidUnitTypeId = TimeUnitType.WEEKS.id,
                avsenderEnhetId = "4291",
                type = SvarbrevRequest.Type.KLAGE,
                initialCustomText = null,
                customText = "Litt ekstra fritekst.",
            ),
        currentDate = TEST_DATE,
    )

fun svarbrevAnkeFull(): ByteArray =
    SvarbrevService().getSvarbrevAsByteArray(
        svarbrevRequest =
            SvarbrevRequest(
                title = "Svarbrev og hei og hei",
                sakenGjelder = SvarbrevRequest.Part(name = "First Last", fnr = "12345678910"),
                klager = SvarbrevRequest.Part(name = "Second Last", fnr = "23456789120"),
                ytelseId = "3",
                fullmektigFritekst = "Fullmektig fritekst",
                ankeReceivedDate = null,
                receivedDate = TEST_DATE,
                behandlingstidUnits = 12,
                behandlingstidUnitTypeId = TimeUnitType.WEEKS.id,
                avsenderEnhetId = "4291",
                type = SvarbrevRequest.Type.ANKE,
                initialCustomText = "Her har vi lagt inn litt ekstra informasjon.",
                customText = null,
            ),
        currentDate = TEST_DATE,
    )

fun svarbrevGjenopptakFull(): ByteArray =
    SvarbrevService().getSvarbrevAsByteArray(
        svarbrevRequest =
            SvarbrevRequest(
                title = "Svarbrev",
                sakenGjelder = SvarbrevRequest.Part(name = "First Last", fnr = "12345678910"),
                klager = SvarbrevRequest.Part(name = "Second Last", fnr = "23456789120"),
                ytelseId = "31",
                fullmektigFritekst = "Fullmektig Fritekst",
                ankeReceivedDate = TEST_DATE,
                receivedDate = TEST_DATE,
                behandlingstidUnits = 12,
                behandlingstidUnitTypeId = TimeUnitType.WEEKS.id,
                avsenderEnhetId = "4291",
                type = SvarbrevRequest.Type.BEGJAERING_OM_GJENOPPTAK,
                initialCustomText = null,
                customText = null,
            ),
        currentDate = TEST_DATE,
    )

fun forlengetBehandlingstid(): ByteArray =
    ForlengetBehandlingstidService().getForlengetBehandlingstidAsByteArray(
        forlengetBehandlingstidRequest =
            ForlengetBehandlingstidRequest(
                title = "Forlenget behandlingstid",
                sakenGjelder = ForlengetBehandlingstidRequest.Part(name = "First Last", fnr = "12345678910"),
                klager = ForlengetBehandlingstidRequest.Part(name = "Second Last", fnr = "23456789120"),
                fullmektigFritekst = "Fullmektig Fritekst",
                ytelseId = "14",
                mottattKlageinstans = TEST_DATE.minusMonths(1),
                behandlingstidUnits = 12,
                behandlingstidUnitTypeId = TimeUnitType.MONTHS.id,
                behandlingstidDate = TEST_DATE,
                avsenderEnhetId = "4291",
                type = ForlengetBehandlingstidRequest.Type.ANKE,
                previousBehandlingstidInfo = " Hei og hei . ",
                reason = " og her da  ",
                customText = " og her også . ",
            ),
        currentDate = TEST_DATE,
    )

fun vedleggsoversikt(): ByteArray =
    InnholdsfortegnelseService().getInnholdsfortegnelsePDFAsByteArray(
        InnholdsfortegnelseRequest(
            parentTitle = "Svar på innsynsbegjæring",
            parentDate = LocalDate.of(2025, 6, 11),
            documents =
                listOf(
                    Document(
                        tittel =
                            "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor " +
                                "incididunt ut labore et",
                        journalpostMetadataList =
                            listOf(
                                JournalpostMetadata(
                                    tema = "Kompensasjon for selvstendig næringsdrivende/frilansere",
                                    dato = TEST_DATE,
                                    avsenderMottaker = "Kalle Anka",
                                    saksnummer = "123456",
                                    type = Type.U,
                                ),
                                JournalpostMetadata(
                                    tema = "Duplikat",
                                    dato = TEST_DATE.plusWeeks(1),
                                    avsenderMottaker = "Ola Nordmann",
                                    saksnummer = "654321",
                                    type = Type.U,
                                ),
                            ),
                    ),
                    Document(
                        tittel = "ROL notat 2023",
                        journalpostMetadataList =
                            listOf(
                                JournalpostMetadata(
                                    tema = "Arbeidsrådgivning - psykologtjenester",
                                    dato = TEST_DATE,
                                    avsenderMottaker = "Kajsa Anka",
                                    saksnummer = "123456",
                                    type = Type.I,
                                ),
                            ),
                    ),
                    Document(
                        tittel = "Vedtak 2022",
                        journalpostMetadataList =
                            listOf(
                                JournalpostMetadata(
                                    tema = "Helsetjenester og ortopediske hjelpemidler",
                                    dato = TEST_DATE.minusMonths(4),
                                    avsenderMottaker = "Mette Wendy Lindberg Gulbrandsen",
                                    saksnummer = "123456",
                                    type = Type.N,
                                ),
                            ),
                    ),
                    Document(
                        tittel =
                            "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor " +
                                "incididunt ut labore et",
                        journalpostMetadataList =
                            listOf(
                                JournalpostMetadata(
                                    tema = "Foreldrepenger",
                                    dato = TEST_DATE.minusMonths(5),
                                    avsenderMottaker = "Knatte Anka",
                                    saksnummer = "123456",
                                    type = Type.U,
                                ),
                            ),
                    ),
                ),
        ),
    )
