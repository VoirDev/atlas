package dev.voir.atlas.media

import dev.voir.atlas.Atlas
import dev.voir.atlas.Dataset
import dev.voir.atlas.DatasetContext
import dev.voir.atlas.DatasetInstallation
import dev.voir.atlas.FlagId
import dev.voir.atlas.index.EncodedData
import dev.voir.atlas.media.wire.FlagsWire
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/**
 * The flag dataset: flags with their emoji and images.
 *
 * Countries, currencies and languages reference flags by [FlagId]. Image URLs point at the hosted
 * copy of this release's files unless [dev.voir.atlas.AtlasBuilder.assetBaseUrl] sets another location:
 *
 * ```
 * val atlas = Atlas { install(Flags) }
 * atlas.flags["de"]?.wide?.svg?.url // https://atlas-assets.voir.dev/<hash>/flags/de_4x3.svg
 * ```
 */
public object Flags : Dataset<FlagCatalog>, DatasetInstallation<FlagCatalog> {
    override val name: String = "flags"

    /** This dataset, which is always loaded whole. */
    override val dataset: Dataset<FlagCatalog> get() = this

    override fun load(context: DatasetContext): FlagCatalog {
        val images = decodeMediaAssets(context).associateBy { it.id.value }
        val wire = ProtoBuf.decodeFromByteArray<FlagsWire>(EncodedData.decode(FlagsEncoded.chunks))
        val flags = wire.flags.map { flag ->
            Flag(
                id = FlagId(flag.id),
                caption = flag.caption,
                emoji = flag.emoji,
                square = flag.square?.let(images::getValue),
                wide = flag.wide?.let(images::getValue),
            )
        }
        return FlagCatalog(flags, context.locales)
    }
}

/**
 * Flags installed in this Atlas.
 * @throws dev.voir.atlas.DatasetNotInstalledException When [Flags] was not installed.
 */
public val Atlas.flags: FlagCatalog get() = this[Flags]
