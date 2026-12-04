package dev.voir.atlas.media

import dev.voir.atlas.DatasetContext
import dev.voir.atlas.MediaAssetId
import dev.voir.atlas.index.EncodedData
import dev.voir.atlas.media.wire.ImageSizesWire
import dev.voir.atlas.media.wire.MediaAssetWire
import dev.voir.atlas.media.wire.MediaAssetsWire
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/**
 * Decodes the bundled images, which [MediaAssets] and [Flags] both build from.
 * @param context Supplies the host image URLs are built under.
 * @return Every image, in data order.
 */
internal fun decodeMediaAssets(context: DatasetContext): List<MediaAsset> =
    ProtoBuf.decodeFromByteArray<MediaAssetsWire>(EncodedData.decode(MediaAssetsEncoded.chunks))
        .assets.map { it.toMediaAsset(context.assetBaseUrl) }

/**
 * Builds an image from its wire form.
 * @param baseUrl Host image URLs are built under.
 * @return The image.
 */
private fun MediaAssetWire.toMediaAsset(baseUrl: String): MediaAsset {
    val aspectRatio = when (imageAspectRatio) {
        "square" -> ImageAspectRatio.SQUARE
        "wide" -> ImageAspectRatio.WIDE
        else -> error("Unknown aspect ratio '$imageAspectRatio' in media asset $id")
    }

    /**
     * Builds one file.
     * @param path Path relative to the asset root.
     * @param format File format.
     * @param size Raster size, or null for the SVG.
     * @return The file.
     */
    fun file(path: String, format: ImageFormat, size: ImageSize?) = ImageFile(
        path = path,
        url = "$baseUrl/$path",
        format = format,
        width = size?.pixels,
        height = size?.let { if (aspectRatio == ImageAspectRatio.WIDE) it.pixels * 3 / 4 else it.pixels },
    )

    /**
     * Builds the renditions of one raster format.
     * @param sizes Paths per size, or null when the format is not rendered.
     * @param format File format.
     * @return The renditions, smallest first.
     */
    fun rasters(sizes: ImageSizesWire?, format: ImageFormat): List<ImageFile> {
        if (sizes == null) {
            return emptyList()
        }
        val paths = listOf(sizes.xs, sizes.sm, sizes.md, sizes.lg, sizes.xl)
        return ImageSize.entries.zip(paths) { size, path -> file(path, format, size) }
    }

    val svg = file(imageFormats.svg, ImageFormat.SVG, size = null)
    return MediaAsset(
        id = MediaAssetId(id),
        key = key,
        description = description,
        aspectRatio = aspectRatio,
        svg = svg,
        files = listOf(svg) +
            rasters(imageFormats.png, ImageFormat.PNG) +
            rasters(imageFormats.jpg, ImageFormat.JPG) +
            rasters(imageFormats.webp, ImageFormat.WEBP),
    )
}
