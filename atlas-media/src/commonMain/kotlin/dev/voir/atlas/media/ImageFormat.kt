package dev.voir.atlas.media

/** File format of an image file. */
public enum class ImageFormat {
    /** Scalable vector source, one file for every size. */
    SVG,

    /** PNG raster. */
    PNG,

    /** JPEG raster, rendered for flags only. */
    JPG,

    /** WebP raster. */
    WEBP,
}
