package dev.voir.atlas.regions

import dev.voir.atlas.Atlas
import dev.voir.atlas.Dataset
import dev.voir.atlas.DatasetContext
import dev.voir.atlas.DatasetInstallation
import dev.voir.atlas.RegionId

/**
 * The region dataset: the world's continental regions, such as Europe.
 *
 * ```
 * val atlas = Atlas { install(Regions) }
 * atlas.regions["europe"]
 * ```
 */
public object Regions : Dataset<RegionCatalog>, DatasetInstallation<RegionCatalog> {
    override val name: String = "regions"

    /** This dataset, which is always loaded whole. */
    override val dataset: Dataset<RegionCatalog> get() = this

    override fun load(context: DatasetContext): RegionCatalog {
        val regions = decodeRegions().regions.map { wire ->
            Region(
                id = RegionId(wire.id),
                name = context.localizedName(base = wire.name, translations = wire.translations.map { it.locale to it.name }),
                wikiDataId = wire.wikiDataId,
            )
        }
        return RegionCatalog(regions, context.locales)
    }
}

/**
 * Regions installed in this Atlas.
 * @throws dev.voir.atlas.DatasetNotInstalledException When [Regions] was not installed.
 */
public val Atlas.regions: RegionCatalog get() = this[Regions]
