package dev.voir.atlas

/**
 * One body of reference data an [Atlas] can hold, such as currencies or cities.
 *
 * Each dataset artifact exposes an object implementing this interface. It is the key an application
 * reads the data back with: `atlas[Currencies]`, or the artifact's shorter extension property such
 * as `atlas.currencies`. What gets loaded is decided by the [DatasetInstallation] passed to
 * [AtlasBuilder.install].
 *
 * @param C Catalog the dataset loads: the queryable view an application reads.
 */
@SubclassOptInRequired(AtlasInternalApi::class)
public interface Dataset<out C : Any> {
    /** Stable lowercase name, such as `currencies`, used in configuration and error messages. */
    public val name: String
}
