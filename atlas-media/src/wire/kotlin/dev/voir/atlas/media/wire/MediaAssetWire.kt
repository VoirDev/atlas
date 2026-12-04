package dev.voir.atlas.media.wire

import kotlinx.serialization.Serializable

/**
 * Every image, as `atlas-media` encodes them.
 * @property assets Images in `data/media_assets.json` order.
 */
@Serializable
internal class MediaAssetsWire(
    val assets: List<MediaAssetWire> = emptyList(),
)

/**
 * One record of `data/media_assets.json`.
 * @property id Image identifier, such as `flag-us-wide`.
 * @property key Name of the picture the image shows, such as `us`.
 * @property description What the image shows, for alternative text.
 * @property imageAspectRatio `square` (1:1) or `wide` (4:3).
 * @property imageFormats The image's files.
 */
@Serializable
internal class MediaAssetWire(
    val id: String,
    val key: String,
    val description: String,
    val imageAspectRatio: String,
    val imageFormats: ImageFormatsWire,
)

/**
 * The files of one image, as paths relative to the asset root.
 * @property svg The vector source.
 * @property png PNG renditions, when rendered.
 * @property jpg JPEG renditions, when rendered.
 * @property webp WebP renditions, when rendered.
 */
@Serializable
internal class ImageFormatsWire(
    val svg: String,
    val png: ImageSizesWire? = null,
    val jpg: ImageSizesWire? = null,
    val webp: ImageSizesWire? = null,
)

/**
 * The renditions of one raster format, smallest to largest.
 * @property xs 64 pixels on the long side.
 * @property sm 128 pixels on the long side.
 * @property md 256 pixels on the long side.
 * @property lg 512 pixels on the long side.
 * @property xl 1024 pixels on the long side.
 */
@Serializable
internal class ImageSizesWire(
    val xs: String,
    val sm: String,
    val md: String,
    val lg: String,
    val xl: String,
)
