package dev.voir.atlas.media

import dev.voir.atlas.MediaAssetId

/**
 * An image, such as a flag at one shape or a cryptocurrency logo, with all of its files.
 *
 * One instance exists per image in an [dev.voir.atlas.Atlas]; compare images by [id].
 *
 * @property id Image identifier, such as `flag-us-wide`.
 * @property key Name of the picture shown, shared by every shape of it, such as `us`.
 * @property description What the image shows, in English, for alternative text.
 * @property aspectRatio Shape of the image.
 * @property svg The vector source.
 * @property files Every file of the image: the SVG, then each raster format from smallest to largest.
 */
public class MediaAsset internal constructor(
    public val id: MediaAssetId,
    public val key: String,
    public val description: String,
    public val aspectRatio: ImageAspectRatio,
    public val svg: ImageFile,
    public val files: List<ImageFile>,
) {
    /**
     * Returns one file of the image.
     * @param format File format.
     * @param size Raster size; an SVG is the same file at every size.
     * @return The file, or null when the image is not rendered in that format.
     */
    public fun file(format: ImageFormat, size: ImageSize = ImageSize.MD): ImageFile? =
        if (format == ImageFormat.SVG) {
            svg
        } else {
            files.firstOrNull { it.format == format && it.width == size.pixels }
        }

    /** @return `MediaAsset(flag-us-wide)`. */
    override fun toString(): String = "MediaAsset($id)"
}
