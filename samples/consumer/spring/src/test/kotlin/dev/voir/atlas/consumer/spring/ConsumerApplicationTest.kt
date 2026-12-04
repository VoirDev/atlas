package dev.voir.atlas.consumer.spring

import dev.voir.atlas.countries.CountryCatalog
import dev.voir.atlas.media.FlagCatalog
import dev.voir.atlas.states.StateCatalog
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import kotlin.test.Test
import kotlin.test.assertEquals

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConsumerApplicationTest {
    @Autowired
    lateinit var countries: CountryCatalog

    @Autowired
    lateinit var states: StateCatalog

    @Autowired
    lateinit var flags: FlagCatalog

    @LocalServerPort
    var port: Int = 0

    @Test
    fun `catalog beans follow the properties`() {
        assertEquals("Deutschland", countries["DE"]?.name?.get("de"))
        assertEquals(listOf("US"), states.countryCodes.map { it.value })
    }

    @Test
    fun `the application serves the image files its flags point at`() {
        val url = flags["de"]?.wide?.svg?.url
        assertEquals("/atlas/assets/flags/de_4x3.svg", url)

        val request = HttpRequest.newBuilder(URI.create("http://localhost:$port$url")).build()
        val response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())

        assertEquals(200, response.statusCode())
        assertEquals("image/svg+xml", response.headers().firstValue("Content-Type").orElse(null))
    }
}
