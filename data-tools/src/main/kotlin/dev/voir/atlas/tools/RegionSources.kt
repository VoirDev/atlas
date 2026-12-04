package dev.voir.atlas.tools

import dev.voir.atlas.regions.wire.RegionWire
import dev.voir.atlas.regions.wire.RegionsWire
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/** Generates the encoded data of `atlas-regions`. */
object RegionSources {
    /**
     * Validates `regions.json` and encodes it.
     * @param data The data directory.
     * @return The generated files.
     * @throws DataProblemsException When the regions are invalid.
     */
    fun generate(data: DataDirectory): List<GeneratedSource> {
        val regions = data.read("regions.json", ListSerializer(RegionWire.serializer()))

        val problems = DataProblems()
        problems.uniqueIds("regions", regions.map { it.id })
        problems.uniqueIds("subregions", regions.flatMap { region -> region.subregions.map { it.id } })
        for (region in regions) {
            problems.translations("region ${region.id}", region.translations.map { it.locale }, data.localeIds)
            for (subregion in region.subregions) {
                problems.translations(
                    "subregion ${subregion.id}",
                    subregion.translations.map { it.locale },
                    data.localeIds,
                )
            }
        }
        problems.throwIfAny()

        val bytes = ProtoBuf.encodeToByteArray(RegionsWire(regions))
        return listOf(GeneratedSource.encoded("dev.voir.atlas.regions", "RegionsEncoded", "regions.json", bytes))
    }
}
