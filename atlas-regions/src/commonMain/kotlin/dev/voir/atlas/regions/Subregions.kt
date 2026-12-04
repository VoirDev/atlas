package dev.voir.atlas.regions

import dev.voir.atlas.Atlas
import dev.voir.atlas.Dataset
import dev.voir.atlas.DatasetContext
import dev.voir.atlas.DatasetInstallation
import dev.voir.atlas.RegionId
import dev.voir.atlas.SubregionId

/**
 * The subregion dataset: parts of the continental regions, such as Western Europe.
 *
 * ```
 * val atlas = Atlas { install(Subregions) }
 * atlas.subregions.byRegion("europe")
 * ```
 */
public object Subregions : Dataset<SubregionCatalog>, DatasetInstallation<SubregionCatalog> {
    override val name: String = "subregions"

    /** This dataset, which is always loaded whole. */
    override val dataset: Dataset<SubregionCatalog> get() = this

    override fun load(context: DatasetContext): SubregionCatalog {
        val subregions = decodeRegions().regions.flatMap { region ->
            region.subregions.map { wire ->
                Subregion(
                    id = SubregionId(wire.id),
                    regionId = RegionId(region.id),
                    name = context.localizedName(
                        base = wire.name,
                        translations = wire.translations.map { it.locale to it.name },
                    ),
                    wikiDataId = wire.wikiDataId,
                )
            }
        }
        return SubregionCatalog(subregions, context.locales)
    }
}

/**
 * Subregions installed in this Atlas.
 * @throws dev.voir.atlas.DatasetNotInstalledException When [Subregions] was not installed.
 */
public val Atlas.subregions: SubregionCatalog get() = this[Subregions]
