package dev.voir.atlas.languages

import dev.voir.atlas.Atlas
import dev.voir.atlas.FlagId
import dev.voir.atlas.LanguageCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class LanguageCatalogTest {
    private val languages = Atlas { install(Languages) }.languages

    @Test
    fun `every bundled language loads`() {
        assertEquals(183, languages.all.size)
    }

    @Test
    fun `a language is found by code in any case`() {
        val german = requireNotNull(languages["de"])

        assertEquals("German", german.name.base)
        assertEquals("Deutsch", german.nativeName)
        assertEquals("ドイツ語", german.name["ja"])
        assertEquals(FlagId("de"), german.flagId)
        assertSame(german, languages["DE"])
        assertSame(german, languages[LanguageCode("de")])
        assertNull(languages["xx"])
    }

    @Test
    fun `a language without a single flag has none`() {
        assertNull(languages["eo"]?.flagId)
    }

    @Test
    fun `search finds names codes and native names`() {
        assertEquals("de", languages.search("german").first().code.value)
        assertEquals("de", languages.search("deutsch").first().code.value)
        assertEquals("fr", languages.search("fr").first().code.value)
    }

    @Test
    fun `names sort in the reader's language`() {
        val french = languages.sortedByName("fr").map { it.name["fr"] }

        assertTrue(french.indexOf("Allemand") < french.indexOf("Anglais"))
    }
}
