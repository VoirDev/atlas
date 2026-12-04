package dev.voir.atlas.currencies

import dev.voir.atlas.Atlas
import dev.voir.atlas.CurrencyCode
import dev.voir.atlas.Dataset
import dev.voir.atlas.DatasetContext
import dev.voir.atlas.DatasetInstallation
import dev.voir.atlas.FlagId
import dev.voir.atlas.currencies.wire.CurrenciesWire
import dev.voir.atlas.currencies.wire.CurrencyWire
import dev.voir.atlas.index.EncodedData
import kotlinx.datetime.LocalDate
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/**
 * The currency dataset: ISO 4217 currencies with localized names.
 *
 * ```
 * val atlas = Atlas { install(Currencies) }
 * atlas.currencies["USD"]
 * ```
 */
public object Currencies : Dataset<CurrencyCatalog>, DatasetInstallation<CurrencyCatalog> {
    override val name: String = "currencies"

    /** This dataset, which is always loaded whole. */
    override val dataset: Dataset<CurrencyCatalog> get() = this

    override fun load(context: DatasetContext): CurrencyCatalog {
        val wire = ProtoBuf.decodeFromByteArray<CurrenciesWire>(EncodedData.decode(CurrenciesEncoded.chunks))
        return CurrencyCatalog(wire.currencies.map { it.toCurrency(context) }, context.locales)
    }

    /**
     * Builds a currency from its wire form.
     * @param context Selects the translations to keep.
     * @return The currency.
     */
    private fun CurrencyWire.toCurrency(context: DatasetContext): Currency = Currency(
        code = CurrencyCode(id),
        numericCode = isoNumeric,
        name = context.localizedName(base = name, translations = translations.map { it.locale to it.name }),
        nativeName = nativeName,
        symbol = symbol,
        decimalDigits = decimalDigits,
        popularity = popularity,
        year = year,
        introducedDate = introducedDate?.let(LocalDate::parse),
        isObsolete = obsolete,
        obsoleteAt = obsoleteAt?.let(LocalDate::parse),
        replacedBy = replacedBy?.let(::CurrencyCode),
        flagId = FlagId(flagId),
    )
}

/**
 * Currencies installed in this Atlas.
 * @throws dev.voir.atlas.DatasetNotInstalledException When [Currencies] was not installed.
 */
public val Atlas.currencies: CurrencyCatalog get() = this[Currencies]
