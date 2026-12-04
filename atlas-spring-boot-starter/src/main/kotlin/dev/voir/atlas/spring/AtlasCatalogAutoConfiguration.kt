package dev.voir.atlas.spring

import dev.voir.atlas.Atlas
import dev.voir.atlas.centralbanks.CentralBankCatalog
import dev.voir.atlas.centralbanks.CentralBanks
import dev.voir.atlas.cities.Cities
import dev.voir.atlas.cities.CityCatalog
import dev.voir.atlas.countries.Countries
import dev.voir.atlas.countries.CountryCatalog
import dev.voir.atlas.cryptos.CryptoCatalog
import dev.voir.atlas.cryptos.Cryptos
import dev.voir.atlas.currencies.Currencies
import dev.voir.atlas.currencies.CurrencyCatalog
import dev.voir.atlas.languages.LanguageCatalog
import dev.voir.atlas.languages.Languages
import dev.voir.atlas.media.FlagCatalog
import dev.voir.atlas.media.Flags
import dev.voir.atlas.media.MediaAssetCatalog
import dev.voir.atlas.media.MediaAssets
import dev.voir.atlas.regions.RegionCatalog
import dev.voir.atlas.regions.Regions
import dev.voir.atlas.regions.SubregionCatalog
import dev.voir.atlas.regions.Subregions
import dev.voir.atlas.states.StateCatalog
import dev.voir.atlas.states.States
import dev.voir.atlas.timezones.TimezoneCatalog
import dev.voir.atlas.timezones.Timezones
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Exposes the catalog of every dataset the `atlas.*` properties install as a bean of its own, so a
 * service injects exactly what it reads, such as a `CurrencyCatalog`.
 *
 * Each catalog is configured separately and only when its module is on the classpath, so no class
 * of a missing module is ever loaded.
 */
@AutoConfiguration(after = [AtlasAutoConfiguration::class])
public class AtlasCatalogAutoConfiguration {
    /** The currency catalog. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = ["dev.voir.atlas.currencies.Currencies"])
    @ConditionalOnAtlasDataset("currencies")
    internal class CurrencyCatalogConfiguration {
        /** @return Currencies of the application's Atlas. */
        @Bean
        fun currencyCatalog(atlas: Atlas): CurrencyCatalog = atlas[Currencies]
    }

    /** The country catalog. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = ["dev.voir.atlas.countries.Countries"])
    @ConditionalOnAtlasDataset("countries")
    internal class CountryCatalogConfiguration {
        /** @return Countries of the application's Atlas. */
        @Bean
        fun countryCatalog(atlas: Atlas): CountryCatalog = atlas[Countries]
    }

    /** The state catalog. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = ["dev.voir.atlas.states.States"])
    @ConditionalOnAtlasDataset(AtlasDatasets.STATES)
    internal class StateCatalogConfiguration {
        /** @return States of the application's Atlas. */
        @Bean
        fun stateCatalog(atlas: Atlas): StateCatalog = atlas[States]
    }

    /** The city catalog. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = ["dev.voir.atlas.cities.Cities"])
    @ConditionalOnAtlasDataset(AtlasDatasets.CITIES)
    internal class CityCatalogConfiguration {
        /** @return Cities of the application's Atlas. */
        @Bean
        fun cityCatalog(atlas: Atlas): CityCatalog = atlas[Cities]
    }

    /** The region catalog. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = ["dev.voir.atlas.regions.Regions"])
    @ConditionalOnAtlasDataset("regions")
    internal class RegionCatalogConfiguration {
        /** @return Regions of the application's Atlas. */
        @Bean
        fun regionCatalog(atlas: Atlas): RegionCatalog = atlas[Regions]
    }

    /** The subregion catalog. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = ["dev.voir.atlas.regions.Subregions"])
    @ConditionalOnAtlasDataset("subregions")
    internal class SubregionCatalogConfiguration {
        /** @return Subregions of the application's Atlas. */
        @Bean
        fun subregionCatalog(atlas: Atlas): SubregionCatalog = atlas[Subregions]
    }

    /** The language catalog. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = ["dev.voir.atlas.languages.Languages"])
    @ConditionalOnAtlasDataset("languages")
    internal class LanguageCatalogConfiguration {
        /** @return Languages of the application's Atlas. */
        @Bean
        fun languageCatalog(atlas: Atlas): LanguageCatalog = atlas[Languages]
    }

    /** The time zone catalog. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = ["dev.voir.atlas.timezones.Timezones"])
    @ConditionalOnAtlasDataset("timezones")
    internal class TimezoneCatalogConfiguration {
        /** @return Time zones of the application's Atlas. */
        @Bean
        fun timezoneCatalog(atlas: Atlas): TimezoneCatalog = atlas[Timezones]
    }

    /** The central bank catalog. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = ["dev.voir.atlas.centralbanks.CentralBanks"])
    @ConditionalOnAtlasDataset("central-banks")
    internal class CentralBankCatalogConfiguration {
        /** @return Central banks of the application's Atlas. */
        @Bean
        fun centralBankCatalog(atlas: Atlas): CentralBankCatalog = atlas[CentralBanks]
    }

    /** The cryptocurrency catalog. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = ["dev.voir.atlas.cryptos.Cryptos"])
    @ConditionalOnAtlasDataset("cryptos")
    internal class CryptoCatalogConfiguration {
        /** @return Cryptocurrencies of the application's Atlas. */
        @Bean
        fun cryptoCatalog(atlas: Atlas): CryptoCatalog = atlas[Cryptos]
    }

    /** The flag catalog. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = ["dev.voir.atlas.media.Flags"])
    @ConditionalOnAtlasDataset("flags")
    internal class FlagCatalogConfiguration {
        /** @return Flags of the application's Atlas. */
        @Bean
        fun flagCatalog(atlas: Atlas): FlagCatalog = atlas[Flags]
    }

    /** The image catalog. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = ["dev.voir.atlas.media.MediaAssets"])
    @ConditionalOnAtlasDataset("media-assets")
    internal class MediaAssetCatalogConfiguration {
        /** @return Images of the application's Atlas. */
        @Bean
        fun mediaAssetCatalog(atlas: Atlas): MediaAssetCatalog = atlas[MediaAssets]
    }
}
