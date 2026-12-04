package dev.voir.atlas.tools

import dev.voir.atlas.countries.wire.CountriesWire
import dev.voir.atlas.countries.wire.CountryWire
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/** Generates the encoded data of `atlas-countries`: every country file without its states. */
object CountrySources {
    /** Shape of an ISO 3166-1 alpha-2 code. */
    private val ALPHA_2 = Regex("[A-Z]{2}")

    /** Shape of an ISO 3166-1 alpha-3 code. */
    private val ALPHA_3 = Regex("[A-Z]{3}")

    /** Shape of an ISO 3166-1 numeric code. */
    private val NUMERIC = Regex("[0-9]{3}")

    /**
     * Validates the countries and encodes them.
     * @param data The data directory.
     * @return The generated files.
     * @throws DataProblemsException When the countries are invalid.
     */
    fun generate(data: DataDirectory): List<GeneratedSource> {
        val countries = data.countries.map { it.country }
        validate(countries, data)

        val bytes = ProtoBuf.encodeToByteArray(CountriesWire(countries))
        return listOf(
            GeneratedSource.encoded("dev.voir.atlas.countries", "CountriesEncoded", "countries/<code>/data.json", bytes),
        )
    }

    /**
     * Checks every country against the rules the catalog relies on.
     * @param countries Parsed countries.
     * @param data The data directory, for references to other files.
     * @throws DataProblemsException When any rule is broken.
     */
    private fun validate(countries: List<CountryWire>, data: DataDirectory) {
        val problems = DataProblems()
        problems.uniqueIds("countries", countries.map { it.id })
        problems.uniqueIds("country alpha-3 codes", countries.map { it.iso3 })
        problems.uniqueIds("country numeric codes", countries.map { it.numericCode })

        for (country in countries) {
            val what = "country ${country.id}"
            problems.expect(ALPHA_2.matches(country.id)) { "$what: id is not an ISO 3166-1 alpha-2 code" }
            problems.expect(ALPHA_3.matches(country.iso3)) { "$what: iso3 is not an ISO 3166-1 alpha-3 code" }
            problems.expect(NUMERIC.matches(country.numericCode)) { "$what: numericCode is not three digits" }
            problems.resolves("$what regionId", country.regionId, data.regionIds)
            problems.resolves("$what subregionId", country.subregionId, data.subregionRegions.keys)
            problems.expect(data.subregionRegions[country.subregionId] in setOf(null, country.regionId)) {
                "$what: subregion ${country.subregionId} is not in region ${country.regionId}"
            }
            problems.resolves("$what flagId", country.flagId, data.flagIds)
            problems.allResolve("$what currencyIds", country.currencyIds, data.currencyIds)
            problems.allResolve("$what timezoneIds", country.timezoneIds, data.timezoneIds)
            problems.allResolve("$what officialLanguageIds", country.officialLanguageIds, data.languageIds)
            problems.allResolve("$what otherLanguageIds", country.otherLanguageIds, data.languageIds)
            problems.coordinates(what, country.latitude, country.longitude)
            problems.translations(what, country.translations.map { it.locale }, data.localeIds)
        }

        checkAliases(countries, problems)
        problems.throwIfAny()
    }

    /**
     * Checks that every alias is a usable, unambiguous name.
     *
     * Aliases are compared the way search compares them, folded. One that folds to a name or alias
     * of a different country is ambiguous: an exact query for it would rank a country the caller did
     * not mean alongside the one they did. One that repeats a name or alias of its own locale adds
     * nothing.
     *
     * @param countries Parsed countries.
     * @param problems Where problems are recorded.
     */
    private fun checkAliases(countries: List<CountryWire>, problems: DataProblems) {
        val owners = HashMap<String, MutableSet<String>>()
        for (country in countries) {
            val names = listOf(country.name) + country.aliases +
                country.translations.flatMap { listOf(it.name) + it.aliases }
            names.forEach { owners.getOrPut(Folding.fold(it)) { mutableSetOf() } += country.id }
        }

        for (country in countries) {
            val lists = listOf(Triple("en", country.name, country.aliases)) +
                country.translations.map { Triple(it.locale, it.name, it.aliases) }

            for ((locale, name, aliases) in lists) {
                val seen = mutableSetOf(Folding.fold(name))
                for (alias in aliases) {
                    val what = "country ${country.id} $locale alias '$alias'"
                    if (alias.isBlank() || alias != alias.trim()) {
                        problems.expect(false) { "$what: blank or padded" }
                        continue
                    }

                    val folded = Folding.fold(alias)
                    problems.expect(seen.add(folded)) { "$what: repeats a name or alias of its locale" }
                    val others = owners[folded].orEmpty() - country.id
                    problems.expect(others.isEmpty()) { "$what: also names ${others.sorted().joinToString("/")}" }
                }
            }
        }
    }
}
