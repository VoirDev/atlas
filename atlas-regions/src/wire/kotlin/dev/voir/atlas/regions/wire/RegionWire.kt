package dev.voir.atlas.regions.wire

import kotlinx.serialization.Serializable

/**
 * Every region, as `atlas-regions` encodes them.
 * @property regions Regions in `data/regions.json` order.
 */
@Serializable
internal class RegionsWire(
    val regions: List<RegionWire> = emptyList(),
)

/**
 * One record of `data/regions.json`.
 * @property id Region identifier.
 * @property name English name.
 * @property wikiDataId Wikidata item of the region.
 * @property translations Names in translation locales.
 * @property subregions The region's subregions.
 */
@Serializable
internal class RegionWire(
    val id: String,
    val name: String,
    val wikiDataId: String,
    val translations: List<NameTranslationWire> = emptyList(),
    val subregions: List<SubregionWire> = emptyList(),
)

/**
 * One subregion of a region.
 * @property id Subregion identifier.
 * @property name English name.
 * @property wikiDataId Wikidata item of the subregion.
 * @property translations Names in translation locales.
 */
@Serializable
internal class SubregionWire(
    val id: String,
    val name: String,
    val wikiDataId: String,
    val translations: List<NameTranslationWire> = emptyList(),
)

/**
 * A name in one translation locale.
 * @property locale Translation locale id.
 * @property name Translated name.
 */
@Serializable
internal class NameTranslationWire(
    val locale: String,
    val name: String,
)
