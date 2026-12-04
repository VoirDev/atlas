package dev.voir.atlas

import kotlin.time.Instant

/**
 * Release of the bundled reference data, as `data/meta.json` records it.
 *
 * Every dataset artifact of one Atlas version is built from the same data release.
 *
 * @property number Data release number; higher is newer.
 * @property date When the data release was cut.
 */
public class DataVersion internal constructor(
    public val number: Int,
    public val date: Instant,
) {
    /** @return `DataVersion(10, 2026-10-21T12:24:20.607815Z)`. */
    override fun toString(): String = "DataVersion($number, $date)"
}
