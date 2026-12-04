package dev.voir.atlas

import dev.voir.atlas.index.SearchQuery
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocalizedNameTest {
    private val context = DatasetContext(TranslationLocales.select(TranslationLocales.SUPPORTED), DEFAULT_ASSET_BASE_URL)

    private val name = context.localizedName(
        base = "United States",
        translations = listOf("ru" to "Соединенные Штаты", "de" to "Vereinigte Staaten"),
        baseAliases = listOf("USA", "America"),
        translatedAliases = listOf("ru" to listOf("США", "Америка")),
    )

    @Test
    fun `a locale reads its translation`() {
        assertEquals("Vereinigte Staaten", name["de"])
        assertEquals("Vereinigte Staaten", name["DE"])
    }

    @Test
    fun `english and unknown locales read the base name`() {
        assertEquals("United States", name[null])
        assertEquals("United States", name["en"])
        assertEquals("United States", name["en-GB"])
        assertEquals("United States", name["fr"])
    }

    @Test
    fun `a regional tag falls back to its language`() {
        assertEquals("Vereinigte Staaten", name["de-AT"])
    }

    @Test
    fun `the bare language locale wins the fallback`() {
        val portuguese = context.localizedName(
            base = "Germany",
            translations = listOf("pt-BR" to "Alemanha BR", "pt" to "Alemanha"),
        )

        assertEquals("Alemanha", portuguese["pt-PT"])
        assertEquals("Alemanha BR", portuguese["pt-br"])
    }

    @Test
    fun `a language without a bare locale falls back to the one it has`() {
        val chinese = context.localizedName(base = "Germany", translations = listOf("zh-CN" to "德国"))

        assertEquals("德国", chinese["zh-TW"])
        assertEquals("德国", chinese["zh-Hans-CN"])
    }

    @Test
    fun `aliases resolve in the locale of the name`() {
        assertEquals(listOf("USA", "America"), name.aliases(null))
        assertEquals(listOf("США", "Америка"), name.aliases("ru"))
    }

    @Test
    fun `a translated name without aliases has none rather than english ones`() {
        assertEquals(emptyList(), name.aliases("de"))
    }

    @Test
    fun `aliases fall back to english together with the name`() {
        assertEquals(listOf("USA", "America"), name.aliases("fr"))
    }

    @Test
    fun `every alias is searchable whatever the reader reads`() {
        val query = requireNotNull(SearchQuery.of("сша"))

        assertEquals(0, name.score(query, 100))
        assertEquals(98, name.scoreAliases(query, 98))
        assertTrue(name.matches(query))
    }

    @Test
    fun `a record without aliases scores nothing for them`() {
        val plain = context.localizedName(base = "Sylvania", translations = emptyList())

        assertEquals(0, plain.scoreAliases(requireNotNull(SearchQuery.of("sylvania")), 98))
        assertEquals(emptyList(), plain.aliases(null))
    }

    @Test
    fun `translations outside the selected locales are dropped`() {
        val germanOnly = DatasetContext(TranslationLocales.select(listOf("de")), DEFAULT_ASSET_BASE_URL)
        val dropped = germanOnly.localizedName(
            base = "Russia",
            translations = listOf("ru" to "Россия", "de" to "Russland"),
        )

        assertEquals("Russia", dropped["ru"])
        assertEquals("Russland", dropped["de"])
        assertEquals(0, dropped.score(requireNotNull(SearchQuery.of("Россия")), 100))
    }
}
