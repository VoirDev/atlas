package dev.voir.atlas.countries

import dev.voir.atlas.CountryCode
import dev.voir.atlas.CurrencyCode
import dev.voir.atlas.LanguageCode
import dev.voir.atlas.RegionId
import dev.voir.atlas.SubregionId
import dev.voir.atlas.TimezoneId
import dev.voir.atlas.TranslationLocales
import dev.voir.atlas.index.IdIndex
import dev.voir.atlas.index.LocalizedIndex
import dev.voir.atlas.index.Ranking
import dev.voir.atlas.index.SearchQuery

/**
 * Every country an [dev.voir.atlas.Atlas] holds, with lookups, relations, ordering and search.
 *
 * Relations such as [byCurrency] take a locale and return countries in that locale's alphabetical
 * order, English by default.
 *
 * @param records Every country, in data order.
 * @param locales Translation locales the Atlas holds.
 */
public class CountryCatalog internal constructor(
    records: List<Country>,
    locales: TranslationLocales,
) {
    /** Countries by alpha-2 code. */
    private val byCode = IdIndex.of(records) { it.code.value }

    /** Countries by alpha-3 code. */
    private val byAlpha3Code = IdIndex.of(records) { it.alpha3Code }

    /** Countries by numeric code. */
    private val byNumericCode = IdIndex.of(records) { it.numericCode }

    /** Alphabetical orderings per locale. */
    private val names = LocalizedIndex(records, locales, { country, locale -> country.name[locale] }, { it.code.value })

    /** Countries by region, each group in English alphabetical order. */
    private val byRegionId by lazy { IdIndex.grouped(all) { it.regionId.value } }

    /** Countries by subregion, each group in English alphabetical order. */
    private val bySubregionId by lazy { IdIndex.grouped(all) { it.subregionId.value } }

    /** Countries by currency in use, each group in English alphabetical order. */
    private val byCurrencyCode by lazy {
        IdIndex.groupedByEach(all) { country -> country.currencyCodes.map { it.value } }
    }

    /** Countries by official or other language, each group in English alphabetical order. */
    private val byLanguageCode by lazy {
        IdIndex.groupedByEach(all) { country ->
            (country.officialLanguageCodes + country.otherLanguageCodes).map { it.value }
        }
    }

    /** Countries by time zone, each group in English alphabetical order. */
    private val byTimezoneId by lazy {
        IdIndex.groupedByEach(all) { country -> country.timezoneIds.map { it.value } }
    }

    /** Every country in English alphabetical order. */
    public val all: List<Country> get() = names.sorted(null)

    /**
     * Looks up a country by any of its ISO 3166-1 codes.
     * @param code Alpha-2, alpha-3 or numeric code in any case, such as `DE`, `deu` or `276`.
     * @return The country, or null when no country has that code.
     */
    public operator fun get(code: String): Country? = byCode[code] ?: byAlpha3Code[code] ?: byNumericCode[code]

    /**
     * Looks up a country by its alpha-2 code.
     * @param code Country code.
     * @return The country, or null when no country has that code.
     */
    public operator fun get(code: CountryCode): Country? = byCode[code.value]

    /**
     * Returns every country in alphabetical order of its name in a locale.
     * @param locale Locale tag such as `de` or `pt-BR`, or null for English.
     * @return Countries collated the way readers of that locale expect.
     */
    public fun sortedByName(locale: String? = null): List<Country> = names.sorted(locale)

    /**
     * Returns the countries of a region.
     * @param regionId Region identifier in any case, such as `europe`.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return The region's countries; empty for an unknown region.
     */
    public fun byRegion(regionId: String, locale: String? = null): List<Country> =
        inOrder(byRegionId[regionId].orEmpty(), locale)

    /**
     * Returns the countries of a region.
     * @param regionId Region identifier.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return The region's countries; empty for an unknown region.
     */
    public fun byRegion(regionId: RegionId, locale: String? = null): List<Country> = byRegion(regionId.value, locale)

    /**
     * Returns the countries of a subregion.
     * @param subregionId Subregion identifier in any case, such as `western-europe`.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return The subregion's countries; empty for an unknown subregion.
     */
    public fun bySubregion(subregionId: String, locale: String? = null): List<Country> =
        inOrder(bySubregionId[subregionId].orEmpty(), locale)

    /**
     * Returns the countries of a subregion.
     * @param subregionId Subregion identifier.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return The subregion's countries; empty for an unknown subregion.
     */
    public fun bySubregion(subregionId: SubregionId, locale: String? = null): List<Country> =
        bySubregion(subregionId.value, locale)

    /**
     * Returns the countries using a currency.
     * @param currencyCode ISO 4217 alphabetic code in any case, such as `EUR`.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return Countries using the currency; empty when none does.
     */
    public fun byCurrency(currencyCode: String, locale: String? = null): List<Country> =
        inOrder(byCurrencyCode[currencyCode].orEmpty(), locale)

    /**
     * Returns the countries using a currency.
     * @param currencyCode Currency code.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return Countries using the currency; empty when none does.
     */
    public fun byCurrency(currencyCode: CurrencyCode, locale: String? = null): List<Country> =
        byCurrency(currencyCode.value, locale)

    /**
     * Returns the countries where a language is official or widely spoken.
     * @param languageCode ISO 639-1 code in any case, such as `de`.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return Countries speaking the language; empty when none does.
     */
    public fun byLanguage(languageCode: String, locale: String? = null): List<Country> =
        inOrder(byLanguageCode[languageCode].orEmpty(), locale)

    /**
     * Returns the countries where a language is official or widely spoken.
     * @param languageCode Language code.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return Countries speaking the language; empty when none does.
     */
    public fun byLanguage(languageCode: LanguageCode, locale: String? = null): List<Country> =
        byLanguage(languageCode.value, locale)

    /**
     * Returns the countries using a time zone.
     * @param timezoneId IANA zone name in any case, such as `Europe/Berlin`.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return Countries using the time zone; empty when none does.
     */
    public fun byTimezone(timezoneId: String, locale: String? = null): List<Country> =
        inOrder(byTimezoneId[timezoneId].orEmpty(), locale)

    /**
     * Returns the countries using a time zone.
     * @param timezoneId Time zone identifier.
     * @param locale Locale tag whose alphabetical order to use, or null for English.
     * @return Countries using the time zone; empty when none does.
     */
    public fun byTimezone(timezoneId: TimezoneId, locale: String? = null): List<Country> =
        byTimezone(timezoneId.value, locale)

    /**
     * Finds countries by name or alias in any locale, ISO code, native name, calling code or
     * top-level domain.
     *
     * Matching ignores case and accents and tolerates typos. Exact matches rank above prefixes,
     * prefixes above substrings, and typo matches last.
     *
     * @param query Text to search for, such as `germany`, `usa`, `deu`, `49` or `.de`.
     * @param limit Most results to return, or null for every match.
     * @return Matching countries, most relevant first; empty for a blank query.
     * @throws IllegalArgumentException When [limit] is negative.
     */
    public fun search(query: String, limit: Int? = null): List<Country> =
        Ranking.search(all, query, limit, ::score) { it.code.value }

    /**
     * Orders a group, already in English order, for a locale.
     * @param group Countries in English alphabetical order.
     * @param locale Locale tag, or null for English.
     * @return The group in that locale's alphabetical order.
     */
    private fun inOrder(group: List<Country>, locale: String?): List<Country> =
        if (locale == null) group else names.sortSubset(group, locale)

    /**
     * Scores a country against a query by its strongest matching field.
     * @param country Country to score.
     * @param query Prepared query.
     * @return Relevance, or 0 when nothing matches.
     */
    private fun score(country: Country, query: SearchQuery): Int = maxOf(
        country.name.score(query, NAME_WEIGHT),
        country.name.scoreAliases(query, ALIAS_WEIGHT),
        query.score(country.code.value, CODE_WEIGHT),
        query.score(country.alpha3Code, ALPHA_3_CODE_WEIGHT),
        query.score(country.numericCode, NUMERIC_CODE_WEIGHT),
        query.score(country.nativeName, NATIVE_NAME_WEIGHT),
        query.score(country.phoneCode, PHONE_CODE_WEIGHT),
        query.score(country.topLevelDomain, TOP_LEVEL_DOMAIN_WEIGHT),
    )

    private companion object {
        /** Weight of a name match in any locale. */
        const val NAME_WEIGHT = 100

        /** Weight of an alias match in any locale. */
        const val ALIAS_WEIGHT = 98

        /** Weight of an alpha-2 code match. */
        const val CODE_WEIGHT = 75

        /** Weight of an alpha-3 code match. */
        const val ALPHA_3_CODE_WEIGHT = 70

        /** Weight of a numeric code match. */
        const val NUMERIC_CODE_WEIGHT = 65

        /** Weight of a native name match. */
        const val NATIVE_NAME_WEIGHT = 50

        /** Weight of a calling code match. */
        const val PHONE_CODE_WEIGHT = 40

        /** Weight of a top-level domain match. */
        const val TOP_LEVEL_DOMAIN_WEIGHT = 30
    }
}
