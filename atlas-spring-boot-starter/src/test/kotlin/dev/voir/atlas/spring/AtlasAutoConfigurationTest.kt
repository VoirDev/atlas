package dev.voir.atlas.spring

import dev.voir.atlas.Atlas
import dev.voir.atlas.countries.CountryCatalog
import dev.voir.atlas.currencies.Currencies
import dev.voir.atlas.currencies.CurrencyCatalog
import dev.voir.atlas.media.Flags
import dev.voir.atlas.states.StateCatalog
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.test.context.FilteredClassLoader
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class AtlasAutoConfigurationTest {
    private val runner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(AtlasAutoConfiguration::class.java, AtlasCatalogAutoConfiguration::class.java))

    @Test
    fun `listed datasets are installed and exposed as catalogs`() {
        runner.withPropertyValues("atlas.datasets=currencies, Countries").run { context ->
            val atlas = context.getBean(Atlas::class.java)

            assertSame(atlas[Currencies], context.getBean(CurrencyCatalog::class.java))
            assertEquals("Germany", context.getBean(CountryCatalog::class.java)["DE"]?.name?.base)
            assertFalse(atlas.isInstalled(Flags))
            assertTrue(context.getBeansOfType(StateCatalog::class.java).isEmpty())
        }
    }

    @Test
    fun `states and cities are installed for their countries`() {
        runner.withPropertyValues("atlas.states.countries=US,de", "atlas.cities.countries=ALL").run { context ->
            assertEquals(listOf("DE", "US"), context.getBean(StateCatalog::class.java).countryCodes.map { it.value })
            assertEquals(250, context.getBean(dev.voir.atlas.cities.CityCatalog::class.java).countryCodes.size)
        }
    }

    @Test
    fun `locales and the asset base url apply`() {
        runner.withPropertyValues(
            "atlas.datasets=currencies,flags",
            "atlas.locales=de",
            "atlas.asset-base-url=https://cdn.example.com/atlas/",
        ).run { context ->
            val atlas = context.getBean(Atlas::class.java)

            assertEquals(listOf("de"), atlas.locales.available)
            assertEquals("https://cdn.example.com/atlas/flags/de_4x3.svg", atlas[Flags]["de"]?.wide?.svg?.url)
        }
    }

    @Test
    fun `customizers adjust the atlas after the properties`() {
        runner.withBean(AtlasCustomizer::class.java, { AtlasCustomizer { it.install(Flags) } }).run { context ->
            assertTrue(context.getBean(Atlas::class.java).isInstalled(Flags))
        }
    }

    @Test
    fun `an application atlas replaces the configured one`() {
        val own = Atlas { install(Currencies) }

        runner.withBean(Atlas::class.java, { own }).withPropertyValues("atlas.datasets=currencies").run { context ->
            assertSame(own, context.getBean(Atlas::class.java))
            assertNotNull(context.getBean(CurrencyCatalog::class.java)["USD"])
        }
    }

    @Test
    fun `an unknown dataset fails startup`() {
        runner.withPropertyValues("atlas.datasets=planets").run { context ->
            assertStartupFails(context.startupFailure, "Unknown dataset 'planets' in atlas.datasets")
        }
    }

    @Test
    fun `states listed as a whole dataset fail startup`() {
        runner.withPropertyValues("atlas.datasets=states").run { context ->
            assertStartupFails(context.startupFailure, "list its countries in atlas.states.countries")
        }
    }

    @Test
    fun `a listed dataset whose module is missing fails startup`() {
        runner.withClassLoader(FilteredClassLoader("dev.voir.atlas.currencies"))
            .withPropertyValues("atlas.datasets=currencies")
            .run { context ->
                assertStartupFails(context.startupFailure, "dev.voir.atlas:atlas-currencies is not on the classpath")
            }
    }

    @Test
    fun `nothing is installed without properties`() {
        runner.run { context ->
            assertFalse(context.getBean(Atlas::class.java).isInstalled(Currencies))
            assertTrue(context.getBeansOfType(CurrencyCatalog::class.java).isEmpty())
        }
    }

    private fun assertStartupFails(failure: Throwable?, message: String) {
        val messages = generateSequence(failure) { it.cause }.mapNotNull { it.message }.toList()
        assertTrue(messages.any { message in it }, "Expected '$message' in $messages")
    }
}
