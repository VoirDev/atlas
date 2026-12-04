package dev.voir.atlas

/**
 * Countries a per-country dataset, such as states or cities, loads data for.
 *
 * Per-country datasets have no default: an application lists the countries it needs, or chooses
 * every country explicitly, so loading all 150,000 cities is never an accident.
 */
@AtlasInternalApi
public class CountrySelection private constructor(
    /** Selected countries, or null for every country. */
    private val countries: Set<CountryCode>?,
) {
    /**
     * Resolves the selection against the countries the data covers.
     * @param available Every country code the bundled data has, in data order.
     * @return Selected codes in data order.
     * @throws IllegalArgumentException When the selection names a country the data does not have.
     */
    public fun resolve(available: List<String>): List<String> {
        val selected = countries ?: return available
        val unknown = selected.map { it.value }.filter { it !in available }
        require(unknown.isEmpty()) { "Unknown country code(s): ${unknown.joinToString()}." }
        return available.filter { CountryCode(it) in selected }
    }

    /** Builders for the two kinds of selection. */
    public companion object {
        /** Every country. */
        public val ALL: CountrySelection = CountrySelection(null)

        /**
         * Selects the listed countries.
         * @param codes ISO 3166-1 alpha-2 codes in any case, such as `us` or `DE`.
         * @return The selection.
         * @throws IllegalArgumentException When the list is empty or holds a malformed code.
         */
        public fun of(codes: Iterable<String>): CountrySelection {
            val parsed = codes.map { CountryCode(it.trim().uppercase()) }.toSet()
            require(parsed.isNotEmpty()) { "List at least one country, or select every country." }
            return CountrySelection(parsed)
        }
    }
}
