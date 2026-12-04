package dev.voir.atlas.spring

import dev.voir.atlas.Atlas
import dev.voir.atlas.media.Flags
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.test.context.FilteredClassLoader
import org.springframework.boot.test.context.runner.WebApplicationContextRunner
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration
import org.springframework.core.io.ClassPathResource
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.test.web.servlet.get
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AtlasAssetsAutoConfigurationTest {
    private val runner = WebApplicationContextRunner()
        .withConfiguration(
            AutoConfigurations.of(
                WebMvcAutoConfiguration::class.java,
                AtlasAutoConfiguration::class.java,
                AtlasAssetsAutoConfiguration::class.java,
            ),
        )

    @Test
    fun `image files are served with a day of caching`() {
        runner.withPropertyValues("atlas.assets.serve=true").run { context ->
            val mvc = MockMvcBuilders.webAppContextSetup(context).build()

            val response = mvc.get("/atlas/assets/flags/de_4x3.svg").andReturn().response

            assertEquals(200, response.status)
            assertEquals("image/svg+xml", response.contentType)
            assertEquals("max-age=86400, public", response.getHeader("Cache-Control"))
        }
    }

    @Test
    fun `served files become the asset base url`() {
        runner.withPropertyValues(
            "atlas.assets.serve=true",
            "atlas.assets.path=/static/atlas/",
            "atlas.datasets=flags",
            "server.servlet.context-path=/app",
        ).run { context ->
            val url = context.getBean(Atlas::class.java)[Flags]["de"]?.wide?.svg?.url

            assertEquals("/app/static/atlas/flags/de_4x3.svg", url)
            val mvc = MockMvcBuilders.webAppContextSetup(context).build()
            assertEquals(200, mvc.get("/static/atlas/flags/de_4x3.svg").andReturn().response.status)
        }
    }

    @Test
    fun `nothing is served unless enabled`() {
        runner.run { context ->
            val mvc = MockMvcBuilders.webAppContextSetup(context).build()

            assertEquals(404, mvc.get("/atlas/assets/flags/de_4x3.svg").andReturn().response.status)
        }
    }

    @Test
    fun `serving without the assets artifact fails startup`() {
        runner.withClassLoader(FilteredClassLoader(ClassPathResource("dev/voir/atlas/assets/flags/")))
            .withPropertyValues("atlas.assets.serve=true")
            .run { context ->
                val messages = generateSequence(context.startupFailure) { it.cause }.mapNotNull { it.message }.toList()
                assertTrue(messages.any { "atlas-assets is not on the classpath" in it }, messages.toString())
            }
    }
}
