package dev.voir.atlas.centralbanks.wire

import kotlinx.serialization.Serializable

/**
 * Every central bank, as `atlas-central-banks` encodes them.
 * @property banks Central banks in `data/central_banks.json` order.
 */
@Serializable
internal class CentralBanksWire(
    val banks: List<CentralBankWire> = emptyList(),
)

/**
 * One record of `data/central_banks.json`.
 * @property id Bank identifier.
 * @property name English name.
 * @property nativeName Name in the bank's own language, when known.
 * @property websiteUrl Official website, when known.
 * @property establishmentYear Year the bank was founded, when known.
 * @property countryIds Countries the bank serves.
 * @property currencyIds Currencies the bank issues.
 */
@Serializable
internal class CentralBankWire(
    val id: String,
    val name: String,
    val nativeName: String? = null,
    val websiteUrl: String? = null,
    val establishmentYear: Int? = null,
    val countryIds: List<String> = emptyList(),
    val currencyIds: List<String> = emptyList(),
)
