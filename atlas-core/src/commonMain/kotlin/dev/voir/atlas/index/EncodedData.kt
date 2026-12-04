package dev.voir.atlas.index

import dev.voir.atlas.AtlasInternalApi
import kotlin.io.encoding.Base64

/** Decodes the data a dataset module compiles in as Base64 chunks. */
@AtlasInternalApi
public object EncodedData {
    /**
     * Joins and decodes Base64 chunks.
     * @param chunks Chunks in order; each is a whole number of Base64 quanta.
     * @return The encoded bytes the chunks hold.
     */
    public fun decode(chunks: Array<String>): ByteArray {
        val parts = chunks.map { Base64.decode(it) }
        val bytes = ByteArray(parts.sumOf { it.size })
        var offset = 0
        for (part in parts) {
            part.copyInto(bytes, offset)
            offset += part.size
        }
        return bytes
    }
}
