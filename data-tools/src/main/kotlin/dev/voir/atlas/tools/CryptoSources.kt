package dev.voir.atlas.tools

import dev.voir.atlas.cryptos.wire.CryptoWire
import dev.voir.atlas.cryptos.wire.CryptosWire
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/** Generates the encoded data of `atlas-cryptos`. */
object CryptoSources {
    /**
     * Validates `cryptos.json` and encodes it.
     * @param data The data directory.
     * @return The generated files.
     * @throws DataProblemsException When the cryptocurrencies are invalid.
     */
    fun generate(data: DataDirectory): List<GeneratedSource> {
        val cryptos = data.read("cryptos.json", ListSerializer(CryptoWire.serializer()))

        val problems = DataProblems()
        problems.uniqueIds("cryptocurrencies", cryptos.map { it.id })
        problems.uniqueIds("cryptocurrency codes", cryptos.map { it.code })
        for (crypto in cryptos) {
            val what = "cryptocurrency ${crypto.id}"
            problems.inRange("$what popularity", crypto.popularity, DataProblems.POPULARITY)
            problems.expect(crypto.decimalDigits >= 0) { "$what: negative decimalDigits" }
            problems.resolves("$what logoId", crypto.logoId, data.mediaAssetIds)
        }
        problems.throwIfAny()

        val bytes = ProtoBuf.encodeToByteArray(CryptosWire(cryptos))
        return listOf(GeneratedSource.encoded("dev.voir.atlas.cryptos", "CryptosEncoded", "cryptos.json", bytes))
    }
}
