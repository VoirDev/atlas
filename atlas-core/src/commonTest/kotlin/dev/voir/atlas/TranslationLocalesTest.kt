package dev.voir.atlas

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TranslationLocalesTest {
    private val locales = TranslationLocales.select(TranslationLocales.SUPPORTED)

    @Test
    fun `resolves a supported locale`() {
        assertEquals("ru", locales.resolve("ru"))
    }

    @Test
    fun `resolves a regional tag to its canonical spelling`() {
        assertEquals("pt-BR", locales.resolve("pt-br"))
        assertEquals("zh-CN", locales.resolve("zh-cn"))
    }

    @Test
    fun `falls back from an unsupported region to its language`() {
        assertEquals("de", locales.resolve("de-AT"))
    }

    @Test
    fun `a language falls back to the locale spelled as the bare language`() {
        assertEquals("pt", locales.resolve("pt-PT"))
        assertEquals("pt", locales.resolve("pt"))
    }

    @Test
    fun `a language without a bare locale falls back to the one it has`() {
        assertEquals("zh-CN", locales.resolve("zh"))
        assertEquals("zh-CN", locales.resolve("zh-TW"))
        assertEquals("zh-CN", locales.resolve("zh-Hans-CN"))
    }

    @Test
    fun `english unknown blank and missing tags read base names`() {
        assertNull(locales.resolve("en"))
        assertNull(locales.resolve("sv"))
        assertNull(locales.resolve("   "))
        assertNull(locales.resolve(null))
    }

    @Test
    fun `only available locales resolve`() {
        val narrowed = TranslationLocales.select(listOf("pt-BR"))

        assertEquals("pt-BR", narrowed.resolve("pt"))
        assertNull(narrowed.resolve("de"))
    }

    @Test
    fun `every supported id round-trips`() {
        for (id in TranslationLocales.SUPPORTED) {
            assertEquals(id, locales.resolve(id), "id $id should round-trip")
        }
    }

    @Test
    fun `accept language prefers the highest quality range`() {
        assertEquals("ru", locales.fromAcceptLanguage("de;q=0.2, ru;q=0.9"))
    }

    @Test
    fun `accept language keeps header order for equal qualities`() {
        assertEquals("de", locales.fromAcceptLanguage("de, ru"))
    }

    @Test
    fun `accept language ignores refused ranges`() {
        assertEquals("de", locales.fromAcceptLanguage("ru;q=0, de"))
    }

    @Test
    fun `accept language stops at english`() {
        assertNull(locales.fromAcceptLanguage("en"))
        assertNull(locales.fromAcceptLanguage("en-US,en;q=0.8,ru;q=0.7"))
    }

    @Test
    fun `accept language wildcard reads base names`() {
        assertNull(locales.fromAcceptLanguage("*"))
    }

    @Test
    fun `accept language skips unsupported ranges`() {
        assertNull(locales.fromAcceptLanguage("sv"))
        assertEquals("de", locales.fromAcceptLanguage("sv, de;q=0.5"))
    }

    @Test
    fun `missing and blank headers read base names`() {
        assertNull(locales.fromAcceptLanguage(null))
        assertNull(locales.fromAcceptLanguage("   "))
    }
}
