package dev.voir.atlas.spring

import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication
import org.springframework.context.annotation.Bean
import org.springframework.core.io.ResourceLoader
import org.springframework.http.CacheControl
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.util.concurrent.TimeUnit

/**
 * Serves the image files of the `atlas-assets` jar from a Spring MVC application, when
 * `atlas.assets.serve` is on.
 *
 * Files are served under `atlas.assets.path`, cached by clients for one day: their names carry no
 * version, so a day bounds how long anyone sees an image a release replaced.
 */
@AutoConfiguration(after = [AtlasAutoConfiguration::class])
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(name = ["org.springframework.web.servlet.config.annotation.WebMvcConfigurer"])
@ConditionalOnProperty(prefix = "atlas.assets", name = ["serve"], havingValue = "true")
public class AtlasAssetsAutoConfiguration {
    /**
     * Registers the resource handler for the image files.
     * @param properties The `atlas.*` properties.
     * @param resourceLoader Finds the `atlas-assets` files on the application's classpath.
     * @return The MVC configuration.
     * @throws IllegalStateException When `atlas-assets` is not on the classpath.
     */
    @Bean
    public fun atlasAssetsWebMvcConfigurer(properties: AtlasProperties, resourceLoader: ResourceLoader): WebMvcConfigurer {
        check(resourceLoader.getResource("classpath:/$ASSET_ROOT/flags/").exists()) {
            "atlas.assets.serve is on, but dev.voir.atlas:atlas-assets is not on the classpath."
        }
        val path = "/" + properties.assets.path.trim('/')

        return object : WebMvcConfigurer {
            override fun addResourceHandlers(registry: ResourceHandlerRegistry) {
                registry.addResourceHandler("$path/**")
                    .addResourceLocations("classpath:/$ASSET_ROOT/")
                    .setCacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic())
            }
        }
    }

    private companion object {
        /** Folder of the `atlas-assets` jar holding `flags/` and `cryptos/`. */
        const val ASSET_ROOT = "dev/voir/atlas/assets"
    }
}
