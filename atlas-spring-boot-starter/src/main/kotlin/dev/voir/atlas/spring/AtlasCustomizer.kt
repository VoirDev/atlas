package dev.voir.atlas.spring

import dev.voir.atlas.AtlasBuilder

/**
 * Adjusts the auto-configured [dev.voir.atlas.Atlas] in code, after the `atlas.*` properties are
 * applied.
 *
 * Declare one as a bean to install a dataset the properties cannot express. A dataset installed only
 * here has no catalog bean; read it from the `Atlas` bean.
 */
public fun interface AtlasCustomizer {
    /**
     * Adjusts the Atlas being built.
     * @param builder The builder, with the configured datasets and settings already applied.
     */
    public fun customize(builder: AtlasBuilder)
}
