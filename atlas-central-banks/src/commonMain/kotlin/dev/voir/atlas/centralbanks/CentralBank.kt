package dev.voir.atlas.centralbanks

import dev.voir.atlas.CountryCode
import dev.voir.atlas.CurrencyCode

/**
 * A central bank or monetary authority.
 *
 * Bank names are not translated. One instance exists per bank in an [dev.voir.atlas.Atlas];
 * compare banks by [id].
 *
 * @property id Bank identifier, such as `european-central-bank`.
 * @property name English name.
 * @property nativeName Name in the bank's own language, or null when unknown.
 * @property websiteUrl Official website, or null when unknown.
 * @property establishmentYear Year the bank was founded, or null when unknown.
 * @property countryCodes Countries the bank serves; empty for territories outside ISO 3166-1.
 * @property currencyCodes Currencies the bank issues.
 */
public class CentralBank internal constructor(
    public val id: CentralBankId,
    public val name: String,
    public val nativeName: String?,
    public val websiteUrl: String?,
    public val establishmentYear: Int?,
    public val countryCodes: List<CountryCode>,
    public val currencyCodes: List<CurrencyCode>,
) {
    /** @return `CentralBank(european-central-bank)`. */
    override fun toString(): String = "CentralBank($id)"
}
