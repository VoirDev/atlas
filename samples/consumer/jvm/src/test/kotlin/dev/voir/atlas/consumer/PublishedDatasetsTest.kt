package dev.voir.atlas.consumer

import dev.voir.atlas.Atlas
import dev.voir.atlas.centralbanks.CentralBanks
import dev.voir.atlas.centralbanks.centralBanks
import dev.voir.atlas.cities.Cities
import dev.voir.atlas.cities.cities
import dev.voir.atlas.countries.Countries
import dev.voir.atlas.countries.countries
import dev.voir.atlas.cryptos.Cryptos
import dev.voir.atlas.cryptos.cryptos
import dev.voir.atlas.currencies.Currencies
import dev.voir.atlas.currencies.currencies
import dev.voir.atlas.languages.Languages
import dev.voir.atlas.languages.languages
import dev.voir.atlas.media.Flags
import dev.voir.atlas.media.flags
import dev.voir.atlas.regions.Regions
import dev.voir.atlas.regions.regions
import dev.voir.atlas.states.States
import dev.voir.atlas.states.states
import dev.voir.atlas.timezones.Timezones
import dev.voir.atlas.timezones.timezones
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PublishedDatasetsTest {
    private val atlas = Atlas {
        install(Countries)
        install(Currencies)
        install(States.forCountries("DE"))
        install(Cities.forCountries("DE"))
        install(Regions)
        install(Languages)
        install(Timezones)
        install(CentralBanks)
        install(Cryptos)
        install(Flags)
        locales("de", "fr")
        assetBaseUrl("https://cdn.example.com/atlas")
    }

    @Test
    fun `every published dataset decodes`() {
        assertEquals("Allemagne", atlas.countries["DE"]?.name?.get("fr"))
        assertEquals("EUR", atlas.currencies.search("euro", limit = 1).single().code.value)
        assertTrue(atlas.states.byCountry("DE").isNotEmpty())
        assertTrue(atlas.cities.byState("DE-BY").isNotEmpty())
        assertTrue(atlas.regions.all.isNotEmpty())
        assertTrue(atlas.languages.all.isNotEmpty())
        assertTrue(atlas.timezones.all.isNotEmpty())
        assertTrue(atlas.centralBanks.all.isNotEmpty())
        assertTrue(atlas.cryptos.all.isNotEmpty())
        assertEquals("https://cdn.example.com/atlas/flags/de_4x3.svg", atlas.flags["de"]?.wide?.svg?.url)
    }
}
