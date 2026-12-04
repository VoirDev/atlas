package dev.voir.atlas.media

import dev.voir.atlas.Atlas
import dev.voir.atlas.Dataset
import dev.voir.atlas.DatasetContext
import dev.voir.atlas.DatasetInstallation

/**
 * The image dataset: every flag image and cryptocurrency logo, by identifier.
 *
 * Records of other datasets reference images by [dev.voir.atlas.MediaAssetId], such as a
 * cryptocurrency's `logoId`. Image URLs point at the hosted copy of this release's files unless
 * [dev.voir.atlas.AtlasBuilder.assetBaseUrl] sets another location:
 *
 * ```
 * val atlas = Atlas { install(MediaAssets) }
 * atlas.mediaAssets["crypto-btc-square"]?.file(ImageFormat.PNG, ImageSize.SM)?.url
 * ```
 */
public object MediaAssets : Dataset<MediaAssetCatalog>, DatasetInstallation<MediaAssetCatalog> {
    override val name: String = "media-assets"

    /** This dataset, which is always loaded whole. */
    override val dataset: Dataset<MediaAssetCatalog> get() = this

    override fun load(context: DatasetContext): MediaAssetCatalog = MediaAssetCatalog(decodeMediaAssets(context))
}

/**
 * Images installed in this Atlas.
 * @throws dev.voir.atlas.DatasetNotInstalledException When [MediaAssets] was not installed.
 */
public val Atlas.mediaAssets: MediaAssetCatalog get() = this[MediaAssets]
