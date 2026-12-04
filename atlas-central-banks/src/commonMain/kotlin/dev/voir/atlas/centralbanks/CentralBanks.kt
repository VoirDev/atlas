package dev.voir.atlas.centralbanks

import dev.voir.atlas.Atlas
import dev.voir.atlas.CountryCode
import dev.voir.atlas.CurrencyCode
import dev.voir.atlas.Dataset
import dev.voir.atlas.DatasetContext
import dev.voir.atlas.DatasetInstallation
import dev.voir.atlas.centralbanks.wire.CentralBanksWire
import dev.voir.atlas.index.EncodedData
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/**
 * The central bank dataset: central banks with the countries they serve and the currencies they issue.
 *
 * ```
 * val atlas = Atlas { install(CentralBanks) }
 * atlas.centralBanks.byCurrency("EUR")
 * ```
 */
public object CentralBanks : Dataset<CentralBankCatalog>, DatasetInstallation<CentralBankCatalog> {
    override val name: String = "central-banks"

    /** This dataset, which is always loaded whole. */
    override val dataset: Dataset<CentralBankCatalog> get() = this

    override fun load(context: DatasetContext): CentralBankCatalog {
        val wire = ProtoBuf.decodeFromByteArray<CentralBanksWire>(EncodedData.decode(CentralBanksEncoded.chunks))
        val banks = wire.banks.map { bank ->
            CentralBank(
                id = CentralBankId(bank.id),
                name = bank.name,
                nativeName = bank.nativeName,
                websiteUrl = bank.websiteUrl,
                establishmentYear = bank.establishmentYear,
                countryCodes = bank.countryIds.map(::CountryCode),
                currencyCodes = bank.currencyIds.map(::CurrencyCode),
            )
        }
        return CentralBankCatalog(banks, context.locales)
    }
}

/**
 * Central banks installed in this Atlas.
 * @throws dev.voir.atlas.DatasetNotInstalledException When [CentralBanks] was not installed.
 */
public val Atlas.centralBanks: CentralBankCatalog get() = this[CentralBanks]
