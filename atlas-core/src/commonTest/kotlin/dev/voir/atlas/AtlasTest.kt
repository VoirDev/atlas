package dev.voir.atlas

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class AtlasTest {
    @Test
    fun `an installed dataset is loaded once and read back`() {
        val dataset = CountingDataset("planets")

        val atlas = Atlas { install(dataset) }

        assertTrue(atlas.isInstalled(dataset))
        assertEquals(1, dataset.loads)
        assertSame(atlas[dataset], atlas[dataset])
        assertEquals("planets", atlas[dataset].datasetName)
    }

    @Test
    fun `installing a dataset twice fails the build`() {
        val dataset = CountingDataset("planets")

        val error = assertFailsWith<IllegalArgumentException> {
            Atlas {
                install(dataset)
                install(dataset)
            }
        }

        assertEquals("Dataset 'planets' is installed twice.", error.message)
    }

    @Test
    fun `selected locales describe themselves in the held locales`() {
        val atlas = Atlas { locales("de", "pt-BR") }
        val german = atlas.locales.all.first()

        assertEquals("de", german.id)
        assertEquals(LanguageCode("de"), german.languageCode)
        assertEquals("German", german.name.base)
        assertEquals("Deutsch", german.nativeName)
        assertEquals("Alemão", german.name["pt-BR"])
        assertEquals("German", german.name["fr"])
    }

    @Test
    fun `the data version comes from the data`() {
        assertTrue(Atlas {}.dataVersion.number > 0)
    }

    @Test
    fun `reading a dataset that was not installed names it`() {
        val atlas = Atlas {}
        val dataset = CountingDataset("moons")

        val error = assertFailsWith<DatasetNotInstalledException> { atlas[dataset] }

        assertFalse(atlas.isInstalled(dataset))
        assertEquals("moons", error.datasetName)
        assertEquals(0, dataset.loads)
    }

    @Test
    fun `every supported locale is kept by default`() {
        assertEquals(TranslationLocales.SUPPORTED, Atlas {}.locales.available)
    }

    @Test
    fun `selected locales are canonical and english needs no entry`() {
        val atlas = Atlas { locales("PT-br", "en", "de") }

        assertEquals(listOf("de", "pt-BR"), atlas.locales.available)
    }

    @Test
    fun `datasets are built with the selected locales`() {
        val dataset = CountingDataset("planets")

        val atlas = Atlas {
            install(dataset)
            locales("de")
        }

        assertEquals(listOf("de"), atlas[dataset].locales)
    }

    @Test
    fun `an unknown locale fails the build`() {
        val error = assertFailsWith<IllegalArgumentException> { Atlas { locales("de", "sv") } }

        assertTrue("'sv'" in error.message.orEmpty())
    }

    @Test
    fun `datasets are built with the asset base url without its trailing slash`() {
        val dataset = CountingDataset("planets")

        val atlas = Atlas {
            install(dataset)
            assetBaseUrl(" https://cdn.example.com/atlas/ ")
        }

        assertEquals("https://cdn.example.com/atlas", atlas[dataset].assetBaseUrl)
    }

    @Test
    fun `datasets are built with the hosted copy of this release by default`() {
        val dataset = CountingDataset("planets")

        assertEquals(
            "https://atlas-assets.voir.dev/$ASSETS_HASH",
            Atlas { install(dataset) }[dataset].assetBaseUrl,
        )
    }

    @Test
    fun `a blank asset base url fails the build`() {
        assertFailsWith<IllegalArgumentException> { Atlas { assetBaseUrl("/") } }
    }

    private class Catalog(val datasetName: String, val locales: List<String>, val assetBaseUrl: String)

    private class CountingDataset(override val name: String) : Dataset<Catalog>, DatasetInstallation<Catalog> {
        override val dataset: Dataset<Catalog> get() = this

        var loads = 0

        override fun load(context: DatasetContext): Catalog {
            loads++
            return Catalog(name, context.locales.available, context.assetBaseUrl)
        }
    }
}
