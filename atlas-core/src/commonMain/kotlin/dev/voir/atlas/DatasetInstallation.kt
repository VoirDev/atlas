package dev.voir.atlas

/**
 * What [AtlasBuilder.install] loads for one [Dataset].
 *
 * Datasets that are always loaded whole, such as `Currencies`, are their own installation. Datasets
 * loaded per country, such as cities, are installed through a selection like
 * `Cities.forCountries("US")`.
 *
 * @param C Catalog the installation loads.
 */
@SubclassOptInRequired(AtlasInternalApi::class)
public interface DatasetInstallation<out C : Any> {
    /** Dataset the loaded catalog is read back with. */
    public val dataset: Dataset<C>

    /**
     * Decodes the bundled data and builds the catalog.
     *
     * Called once per [Atlas], while it is being built.
     *
     * @param context Startup configuration the catalog is built with.
     * @return The loaded catalog.
     */
    @AtlasInternalApi
    public fun load(context: DatasetContext): C
}
