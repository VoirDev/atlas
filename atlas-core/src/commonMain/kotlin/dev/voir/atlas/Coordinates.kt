package dev.voir.atlas

/**
 * A point on the globe, in decimal degrees (WGS 84).
 *
 * @property latitude Degrees north of the equator, from -90 to 90.
 * @property longitude Degrees east of the prime meridian, from -180 to 180.
 * @throws IllegalArgumentException When either value is outside its range.
 */
public data class Coordinates(
    public val latitude: Double,
    public val longitude: Double,
) {
    init {
        require(latitude in -90.0..90.0) { "Latitude must be within -90..90: $latitude" }
        require(longitude in -180.0..180.0) { "Longitude must be within -180..180: $longitude" }
    }
}
