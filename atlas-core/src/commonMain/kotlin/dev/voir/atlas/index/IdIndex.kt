package dev.voir.atlas.index

import dev.voir.atlas.AtlasInternalApi

/**
 * Values looked up by identifier, matched regardless of case.
 *
 * Holding the rule here means a catalog cannot index or look up an identifier any other way: a
 * caller who stored `us` or typed `EUROPE/PARIS` still finds `US` and `Europe/Paris`.
 *
 * @param V Value held per identifier: a record, or the records related to it.
 */
@AtlasInternalApi
public class IdIndex<V> private constructor(
    /** Values keyed by [key]. */
    private val entries: Map<String, V>,
) {
    /**
     * Looks up the value held for an identifier.
     * @param id Identifier in any case, as published or as a caller supplied it.
     * @return Value held for that identifier, or null when there is none.
     */
    public operator fun get(id: String): V? = entries[key(id)]

    /** Builders for the shapes of index catalogs need. */
    public companion object {
        /**
         * Indexes records by their own identifier.
         * @param records Records to index; their identifiers are unique regardless of case.
         * @param id Reads a record's identifier.
         * @return Index from identifier to record.
         */
        public fun <T> of(records: Iterable<T>, id: (T) -> String): IdIndex<T> =
            IdIndex(records.associateBy { key(id(it)) })

        /**
         * Groups records by the identifier of something they belong to, such as a parent region.
         * @param records Records to group, in the order each group should keep.
         * @param id Reads the identifier a record is grouped under.
         * @return Index from identifier to the records grouped under it.
         */
        public fun <T> grouped(records: Iterable<T>, id: (T) -> String): IdIndex<List<T>> =
            IdIndex(records.groupBy { key(id(it)) })

        /**
         * Groups records under every identifier they list, such as each currency a country uses.
         * @param records Records to group, in the order each group should keep.
         * @param ids Reads the identifiers a record is grouped under; repeats are ignored.
         * @return Index from identifier to the records grouped under it.
         */
        public fun <T> groupedByEach(records: Iterable<T>, ids: (T) -> Iterable<String>): IdIndex<List<T>> {
            val groups = LinkedHashMap<String, MutableList<T>>()
            for (record in records) {
                for (key in ids(record).mapTo(LinkedHashSet(), ::key)) {
                    groups.getOrPut(key) { ArrayList() } += record
                }
            }
            return IdIndex(groups)
        }

        /**
         * Returns the key an identifier is indexed and looked up under.
         * @param id Identifier as published, or as a caller supplied it.
         * @return Trimmed, lowercased identifier.
         */
        private fun key(id: String): String = id.trim().lowercase()
    }
}
