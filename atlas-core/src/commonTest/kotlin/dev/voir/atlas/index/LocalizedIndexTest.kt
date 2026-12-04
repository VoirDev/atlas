package dev.voir.atlas.index

import dev.voir.atlas.TranslationLocales
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.test.assertSame

class LocalizedIndexTest {
    private val records = listOf(
        Record(id = "1", base = "Zurich", translations = mapOf("de" to "Aachen")),
        Record(id = "2", base = "Amsterdam"),
        Record(id = "3", base = "Berlin"),
        Record(id = "4", base = "Zzz", translations = mapOf("de" to "Ärgerlich")),
    )

    private val index = LocalizedIndex(
        records = records,
        locales = TranslationLocales.select(listOf("de")),
        displayName = { record, locale -> record.name(locale) },
        tieBreaker = Record::id,
    )

    @Test
    fun `records are ordered by the name the reader sees`() {
        assertEquals(listOf("2", "3", "1", "4"), index.sorted(null).map { it.id })

        // In German the first record reads "Aachen" and the last "Ärgerlich", so both move, and the
        // umlaut sorts where a German reader expects it: between Amsterdam and Berlin.
        assertEquals(listOf("1", "2", "4", "3"), index.sorted("de").map { it.id })
    }

    @Test
    fun `an ordering is built once per locale and then reused`() {
        assertSame(index.sorted(null), index.sorted(null))
        assertSame(index.sorted("de"), index.sorted("de"))
        assertNotSame(index.sorted(null), index.sorted("de"))
    }

    @Test
    fun `a regional tag shares its language ordering`() {
        assertSame(index.sorted("de"), index.sorted("de-AT"))
    }

    @Test
    fun `a locale the instance does not hold reads english`() {
        assertSame(index.sorted(null), index.sorted("fr"))
    }

    @Test
    fun `the whole set as a subset is answered from the cached ordering`() {
        assertSame(index.sorted(null), index.sortSubset(records, null))
        assertSame(index.sorted("de"), index.sortSubset(records, "de"))
    }

    @Test
    fun `a narrowed subset is ordered the same way as the whole set`() {
        val subset = listOf(records[3], records[0], records[1])

        assertEquals(listOf("2", "1", "4"), index.sortSubset(subset, null).map { it.id })
        assertEquals(listOf("1", "2", "4"), index.sortSubset(subset, "de").map { it.id })
    }

    @Test
    fun `equal names keep identifier order`() {
        val twins = listOf(Record(id = "b", base = "Same"), Record(id = "a", base = "Same"))
        val twinIndex = LocalizedIndex(twins, TranslationLocales.select(emptyList()), { r, l -> r.name(l) }, Record::id)

        assertEquals(listOf("a", "b"), twinIndex.sorted(null).map { it.id })
    }

    private class Record(
        val id: String,
        private val base: String,
        private val translations: Map<String, String> = emptyMap(),
    ) {
        fun name(locale: String?): String = locale?.let { translations[it] } ?: base
    }
}
