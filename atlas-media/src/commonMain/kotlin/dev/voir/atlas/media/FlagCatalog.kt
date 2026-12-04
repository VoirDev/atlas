package dev.voir.atlas.media

import dev.voir.atlas.FlagId
import dev.voir.atlas.TranslationLocales
import dev.voir.atlas.index.IdIndex
import dev.voir.atlas.index.LocalizedIndex
import dev.voir.atlas.index.Ranking
import dev.voir.atlas.index.SearchQuery

/**
 * Every flag an [dev.voir.atlas.Atlas] holds, with lookups and search.
 *
 * @param records Every flag, in data order.
 * @param locales Translation locales the Atlas holds; captions are not translated.
 */
public class FlagCatalog internal constructor(
    records: List<Flag>,
    locales: TranslationLocales,
) {
    /** Flags by identifier. */
    private val byId = IdIndex.of(records) { it.id.value }

    /** English alphabetical ordering. */
    private val captions = LocalizedIndex(records, locales, { flag, _ -> flag.caption }, { it.id.value })

    /** Every flag in alphabetical order of its caption. */
    public val all: List<Flag> get() = captions.sorted(null)

    /**
     * Looks up a flag by identifier.
     * @param id Identifier in any case, such as `us` or `gb-sct`.
     * @return The flag, or null when none has that identifier.
     */
    public operator fun get(id: String): Flag? = byId[id]

    /**
     * Looks up a flag by identifier.
     * @param id Flag identifier.
     * @return The flag, or null when none has that identifier.
     */
    public operator fun get(id: FlagId): Flag? = byId[id.value]

    /**
     * Finds flags by caption or by emoji.
     *
     * An emoji is searchable because it is what a caller often has in hand and cannot name. Matching
     * ignores case and accents and tolerates typos.
     *
     * @param query Text to search for, such as `germany` or `🇩🇪`.
     * @param limit Most results to return, or null for every match.
     * @return Matching flags, most relevant first; empty for a blank query.
     * @throws IllegalArgumentException When [limit] is negative.
     */
    public fun search(query: String, limit: Int? = null): List<Flag> =
        Ranking.search(all, query, limit, ::score) { it.id.value }

    /**
     * Scores a flag against a query by its strongest matching field.
     * @param flag Flag to score.
     * @param query Prepared query.
     * @return Relevance, or 0 when nothing matches.
     */
    private fun score(flag: Flag, query: SearchQuery): Int = maxOf(
        query.score(flag.caption, CAPTION_WEIGHT),
        query.score(flag.emoji, EMOJI_WEIGHT),
    )

    private companion object {
        /** Weight of a caption match. */
        const val CAPTION_WEIGHT = 100

        /** Weight of an emoji match. */
        const val EMOJI_WEIGHT = 95
    }
}
