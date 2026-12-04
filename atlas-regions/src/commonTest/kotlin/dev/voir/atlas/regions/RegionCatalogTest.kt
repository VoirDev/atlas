package dev.voir.atlas.regions

import dev.voir.atlas.Atlas
import dev.voir.atlas.RegionId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class RegionCatalogTest {
    private val atlas = Atlas {
        install(Regions)
        install(Subregions)
    }

    @Test
    fun `every bundled region and subregion loads`() {
        assertEquals(6, atlas.regions.all.size)
        assertEquals(23, atlas.subregions.all.size)
    }

    @Test
    fun `a region is found by identifier in any case`() {
        val europe = atlas.regions["europe"]

        assertEquals("Europa", europe?.name?.get("de"))
        assertSame(europe, atlas.regions["EUROPE"])
        assertSame(europe, atlas.regions[RegionId("europe")])
        assertNull(atlas.regions["atlantis"])
    }

    @Test
    fun `subregions are grouped under their region`() {
        val european = atlas.subregions.byRegion("europe").map { it.id.value }

        assertEquals(listOf("eastern-europe", "northern-europe", "southern-europe", "western-europe"), european)
        assertEquals(RegionId("europe"), atlas.subregions["western-europe"]?.regionId)
        assertEquals(emptyList(), atlas.subregions.byRegion("atlantis"))
    }

    @Test
    fun `search finds translated names`() {
        assertEquals("europe", atlas.regions.search("europa").first().id.value)
        assertEquals("western-europe", atlas.subregions.search("westeuropa").first().id.value)
    }
}
