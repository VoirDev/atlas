package dev.voir.atlas.tools

import dev.voir.atlas.currencies.wire.CurrenciesWire
import dev.voir.atlas.currencies.wire.CurrencyWire
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/** Generates the encoded data of `atlas-currencies`. */
object CurrencySources {
    /** Range a popularity score may fall in. */
    private val POPULARITY = 0..100

    /** Shape of an ISO 4217 alphabetic code. */
    private val ALPHA_CODE = Regex("[A-Z]{3}")

    /** Shape of an ISO 4217 numeric code. */
    private val NUMERIC_CODE = Regex("[0-9]{3}")

    /**
     * Validates `currencies.json` and encodes it.
     * @param data The data directory.
     * @return The generated files.
     * @throws DataProblemsException When the currencies are invalid.
     */
    fun generate(data: DataDirectory): List<GeneratedSource> {
        val currencies = data.read("currencies.json", ListSerializer(CurrencyWire.serializer()))
        validate(currencies, data)

        val bytes = ProtoBuf.encodeToByteArray(CurrenciesWire(currencies))
        return listOf(GeneratedSource.encoded("dev.voir.atlas.currencies", "CurrenciesEncoded", "currencies.json", bytes))
    }

    /**
     * Checks every currency against the rules the catalog relies on.
     * @param currencies Parsed currencies.
     * @param data The data directory, for references to other files.
     * @throws DataProblemsException When any rule is broken.
     */
    internal fun validate(currencies: List<CurrencyWire>, data: DataDirectory) {
        val problems = DataProblems()
        val codes = currencies.map { it.id }.toSet()

        problems.uniqueIds("currencies", currencies.map { it.id })
        problems.uniqueIds("currency numeric codes", currencies.map { it.isoNumeric })

        for (currency in currencies) {
            val what = "currency ${currency.id}"
            problems.expect(ALPHA_CODE.matches(currency.id)) { "$what: id is not an ISO 4217 alphabetic code" }
            problems.expect(NUMERIC_CODE.matches(currency.isoNumeric)) { "$what: isoNumeric is not three digits" }
            problems.expect(currency.popularity in POPULARITY) { "$what: popularity outside $POPULARITY" }
            problems.expect(currency.decimalDigits >= 0) { "$what: negative decimalDigits" }
            problems.isoDate("$what introducedDate", currency.introducedDate)
            problems.isoDate("$what obsoleteAt", currency.obsoleteAt)
            problems.resolves("$what replacedBy", currency.replacedBy, codes)
            problems.resolves("$what flagId", currency.flagId, data.flagIds)
            problems.translations(what, currency.translations.map { it.locale }, data.localeIds)
        }

        problems.throwIfAny()
    }
}
