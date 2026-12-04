package dev.voir.atlas.regions

import dev.voir.atlas.index.EncodedData
import dev.voir.atlas.regions.wire.RegionsWire
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/**
 * Decodes the bundled regions, which [Regions] and [Subregions] both build from.
 * @return Every region with its subregions.
 */
internal fun decodeRegions(): RegionsWire = ProtoBuf.decodeFromByteArray(EncodedData.decode(RegionsEncoded.chunks))
