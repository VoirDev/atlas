package dev.voir.atlas.media

import dev.voir.atlas.MediaAssetId
import dev.voir.atlas.index.IdIndex

/**
 * Every image an [dev.voir.atlas.Atlas] holds, by identifier.
 *
 * @param records Every image, in data order.
 */
public class MediaAssetCatalog internal constructor(
    records: List<MediaAsset>,
) {
    /** Images by identifier. */
    private val byId = IdIndex.of(records) { it.id.value }

    /** Every image, in identifier order. */
    public val all: List<MediaAsset> = records.sortedBy { it.id.value }

    /**
     * Looks up an image by identifier.
     * @param id Identifier in any case, such as `flag-us-wide`.
     * @return The image, or null when none has that identifier.
     */
    public operator fun get(id: String): MediaAsset? = byId[id]

    /**
     * Looks up an image by identifier.
     * @param id Image identifier.
     * @return The image, or null when none has that identifier.
     */
    public operator fun get(id: MediaAssetId): MediaAsset? = byId[id.value]
}
