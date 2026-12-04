package dev.voir.atlas.tools

import dev.voir.atlas.currencies.wire.CurrencyTranslationWire
import dev.voir.atlas.currencies.wire.CurrencyWire
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CurrencySourcesTest {
    private val root: File = createTempDirectory("atlas-data").toFile().apply {
        resolve("locales.json").writeText("""[{"id": "de"}]""")
        resolve("flags.json").writeText("""[{"id": "us"}]""")
    }

    private val data = DataDirectory(root)

    @AfterTest
    fun deleteData() {
        root.deleteRecursively()
    }

    @Test
    fun `valid currencies pass`() {
        CurrencySources.validate(listOf(currency("USD")), data)
    }

    @Test
    fun `every problem is reported together`() {
        val problems = assertFailsWith<DataProblemsException> {
            CurrencySources.validate(
                listOf(
                    currency("USD"),
                    currency("usd", numeric = "841"),
                    currency("EUR", numeric = "978", replacedBy = "XYZ", introducedDate = "2002-13-01"),
                    currency("GBP", numeric = "826", locale = "sv", flagId = "gb"),
                ),
                data,
            )
        }

        val message = problems.message.orEmpty()
        assertTrue("duplicate id USD / usd" in message, message)
        assertTrue("currency usd: id is not an ISO 4217 alphabetic code" in message, message)
        assertTrue("currency EUR replacedBy: unknown reference 'XYZ'" in message, message)
        assertTrue("currency EUR introducedDate: '2002-13-01' is not an ISO 8601 date" in message, message)
        assertTrue("currency GBP: translation in undeclared locale 'sv'" in message, message)
        assertTrue("currency GBP flagId: unknown reference 'gb'" in message, message)
    }

    @Test
    fun `an unknown field in the json fails parsing`() {
        root.resolve("currencies.json").writeText(
            """[{"id": "USD", "isoNumeric": "840", "name": "Dollar", "nativeName": "Dollar", "obsolete": false,
                "symbol": "$", "flagId": "us", "decimalDigits": 2, "popularity": 1, "description": null}]""",
        )

        assertFailsWith<IllegalArgumentException> { CurrencySources.generate(data) }
    }

    private fun currency(
        id: String,
        numeric: String = "840",
        replacedBy: String? = null,
        introducedDate: String? = null,
        locale: String = "de",
        flagId: String = "us",
    ) = CurrencyWire(
        id = id,
        isoNumeric = numeric,
        name = "Name",
        nativeName = "Native",
        introducedDate = introducedDate,
        obsolete = false,
        replacedBy = replacedBy,
        symbol = "$",
        flagId = flagId,
        translations = listOf(CurrencyTranslationWire(locale, "Name")),
        decimalDigits = 2,
        popularity = 50,
    )
}
