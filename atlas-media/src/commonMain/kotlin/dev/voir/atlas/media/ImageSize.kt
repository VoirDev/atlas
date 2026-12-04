package dev.voir.atlas.media

/**
 * Size of a raster rendition.
 *
 * @property pixels Length of the image's long side in pixels. A [ImageAspectRatio.WIDE] image is
 *   three quarters as tall.
 */
public enum class ImageSize(public val pixels: Int) {
    /** 64 pixels. */
    XS(64),

    /** 128 pixels. */
    SM(128),

    /** 256 pixels. */
    MD(256),

    /** 512 pixels. */
    LG(512),

    /** 1024 pixels. */
    XL(1024),
}
