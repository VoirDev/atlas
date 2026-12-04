package dev.voir.atlas.tools

import dev.voir.atlas.centralbanks.wire.CentralBankWire
import dev.voir.atlas.centralbanks.wire.CentralBanksWire
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/** Generates the encoded data of `atlas-central-banks`. */
object CentralBankSources {
    /**
     * Validates `central_banks.json` and encodes it.
     * @param data The data directory.
     * @return The generated files.
     * @throws DataProblemsException When the central banks are invalid.
     */
    fun generate(data: DataDirectory): List<GeneratedSource> {
        val banks = data.read("central_banks.json", ListSerializer(CentralBankWire.serializer()))
        val countryIds = data.countries.map { it.country.id }.toSet()

        val problems = DataProblems()
        problems.uniqueIds("central banks", banks.map { it.id })
        for (bank in banks) {
            val what = "central bank ${bank.id}"
            problems.allResolve("$what countryIds", bank.countryIds, countryIds)
            problems.allResolve("$what currencyIds", bank.currencyIds, data.currencyIds)
        }
        problems.throwIfAny()

        val bytes = ProtoBuf.encodeToByteArray(CentralBanksWire(banks))
        return listOf(
            GeneratedSource.encoded("dev.voir.atlas.centralbanks", "CentralBanksEncoded", "central_banks.json", bytes),
        )
    }
}
