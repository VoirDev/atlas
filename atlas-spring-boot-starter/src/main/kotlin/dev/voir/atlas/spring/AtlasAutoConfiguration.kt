package dev.voir.atlas.spring

import dev.voir.atlas.Atlas
import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Bean

/**
 * Builds the application's [Atlas] from the `atlas.*` properties and any [AtlasCustomizer] beans.
 *
 * An application that declares its own `Atlas` bean replaces this one.
 */
@AutoConfiguration
@EnableConfigurationProperties(AtlasProperties::class)
public class AtlasAutoConfiguration {
    /**
     * Builds the Atlas, loading every configured dataset at startup.
     * @param properties The `atlas.*` properties.
     * @param customizers Code adjustments, applied in their order after the properties.
     * @param context Supplies the environment and the class loader dataset modules are found in.
     * @return The Atlas.
     * @throws IllegalStateException When the properties name a dataset that is unknown or missing.
     */
    @Bean
    @ConditionalOnMissingBean
    public fun atlas(
        properties: AtlasProperties,
        customizers: ObjectProvider<AtlasCustomizer>,
        context: ApplicationContext,
    ): Atlas {
        val installations = AtlasDatasets.installations(properties, context.classLoader)
        val assetBaseUrl = properties.assetBaseUrl ?: properties.assets.takeIf { it.serve }?.let {
            context.environment.getProperty("server.servlet.context-path", "").trimEnd('/') + it.path
        }

        return Atlas {
            installations.forEach(::install)
            if (properties.locales.isNotEmpty()) {
                locales(*properties.locales.toTypedArray())
            }
            assetBaseUrl?.let(::assetBaseUrl)
            customizers.orderedStream().forEach { it.customize(this) }
        }
    }
}
