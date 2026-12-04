package dev.voir.atlas.media

/**
 * One file of an image: its vector source or one raster rendition.
 *
 * @property path Path relative to the asset root, such as `flags/us_256x192.png`. The
 *   `atlas-assets` artifact holds the file at this path.
 * @property url [path] under the asset base URL: the hosted copy of this release's files,
 *   `https://atlas-assets.voir.dev/<hash>`, unless [dev.voir.atlas.AtlasBuilder.assetBaseUrl] set
 *   another location.
 * @property format File format.
 * @property width Width in pixels, or null for an SVG.
 * @property height Height in pixels, or null for an SVG.
 */
public class ImageFile internal constructor(
    public val path: String,
    public val url: String,
    public val format: ImageFormat,
    public val width: Int?,
    public val height: Int?,
) {
    /** @return The [path]. */
    override fun toString(): String = path
}
