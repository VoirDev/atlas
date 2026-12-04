package dev.voir.atlas.tools

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CountryFileSourcesTest {
    private val root: File = createTempDirectory("atlas-data").toFile().apply {
        resolve("locales.json").writeText("""[{"id": "de"}]""")
    }

    private val data = DataDirectory(root)

    @AfterTest
    fun deleteData() {
        root.deleteRecursively()
    }

    @Test
    fun `states and cities are encoded once per country`() {
        country("deu", "DE", state("DE-BY", city(1)))
        country("fra", "FR", state("FR-IDF", city(2)))

        val output = root.resolve("out")
        StateSources.generate(data).forEach { it.writeTo(output) }
        CitySources.generate(data).forEach { it.writeTo(output) }

        val states = output.resolve("dev/voir/atlas/states")
        assertEquals(
            setOf("StatesEncoded.kt", "StatesEncodedDe.kt", "StatesEncodedFr.kt"),
            states.list().orEmpty().toSet(),
        )
        val index = states.resolve("StatesEncoded.kt").readText()
        assertTrue(Regex(""""DE",\s+"FR",""").containsMatchIn(index), index)
        assertTrue(output.resolve("dev/voir/atlas/cities/CitiesEncodedFr.kt").isFile)
    }

    @Test
    fun `every state problem is reported together`() {
        country("deu", "DE", state("FR-IDF", latitude = "48.8"), state("DE-BE", latitude = "95.0, \"longitude\": 13.4"))

        val message = assertFailsWith<DataProblemsException> { StateSources.generate(data) }.message.orEmpty()

        assertTrue("state FR-IDF: id does not start with its country code DE" in message, message)
        assertTrue("state FR-IDF: latitude and longitude must both be present or both absent" in message, message)
        assertTrue("state DE-BE: latitude 95.0 outside -90..90" in message, message)
    }

    @Test
    fun `every city problem is reported together`() {
        country("deu", "DE", state("DE-BY", city(7), city(7, longitude = 181.0)))

        val message = assertFailsWith<DataProblemsException> { CitySources.generate(data) }.message.orEmpty()

        assertTrue("cities: duplicate id 7 / 7" in message, message)
        assertTrue("city 7: longitude 181.0 outside -180..180" in message, message)
    }

    @Test
    fun `an unknown field in a state fails parsing`() {
        country("deu", "DE", state("DE-BY", extra = ", \"capital\": \"Munich\""))

        assertFailsWith<IllegalArgumentException> { StateSources.generate(data) }
    }

    private fun country(directory: String, id: String, vararg states: String) {
        root.resolve("countries/$directory").apply { mkdirs() }.resolve("data.json").writeText(
            """{"id": "$id", "name": "$id", "nativeName": "$id", "iso3": "${id}X", "numericCode": "001",
                "phoneCode": "1", "tld": ".x", "latitude": 0, "longitude": 0, "flagId": "x", "regionId": "x",
                "subregionId": "x", "states": [${states.joinToString()}]}""",
        )
    }

    private fun state(id: String, vararg cities: String, latitude: String? = null, extra: String = ""): String =
        """{"id": "$id", "name": "$id"${latitude?.let { ", \"latitude\": $it" }.orEmpty()}$extra,
            "cities": [${cities.joinToString()}]}"""

    private fun city(id: Int, longitude: Double = 11.5): String =
        """{"id": $id, "name": "City $id", "latitude": 48.1, "longitude": $longitude}"""
}
