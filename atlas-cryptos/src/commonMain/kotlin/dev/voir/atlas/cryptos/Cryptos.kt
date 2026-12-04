package dev.voir.atlas.cryptos

import dev.voir.atlas.Atlas
import dev.voir.atlas.Dataset
import dev.voir.atlas.DatasetContext
import dev.voir.atlas.DatasetInstallation
import dev.voir.atlas.MediaAssetId
import dev.voir.atlas.cryptos.wire.CryptosWire
import dev.voir.atlas.index.EncodedData
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/**
 * The cryptocurrency dataset: widely used coins and tokens.
 *
 * ```
 * val atlas = Atlas { install(Cryptos) }
 * atlas.cryptos["btc"]
 * ```
 */
public object Cryptos : Dataset<CryptoCatalog>, DatasetInstallation<CryptoCatalog> {
    override val name: String = "cryptos"

    /** This dataset, which is always loaded whole. */
    override val dataset: Dataset<CryptoCatalog> get() = this

    override fun load(context: DatasetContext): CryptoCatalog {
        val wire = ProtoBuf.decodeFromByteArray<CryptosWire>(EncodedData.decode(CryptosEncoded.chunks))
        val cryptos = wire.cryptos.map { crypto ->
            Crypto(
                id = CryptoId(crypto.id),
                code = crypto.code,
                name = crypto.name,
                description = crypto.description,
                websiteUrl = crypto.websiteUrl,
                introducedYear = crypto.introducedYear,
                decimalDigits = crypto.decimalDigits,
                logoId = crypto.logoId?.let(::MediaAssetId),
                popularity = crypto.popularity,
            )
        }
        return CryptoCatalog(cryptos, context.locales)
    }
}

/**
 * Cryptocurrencies installed in this Atlas.
 * @throws dev.voir.atlas.DatasetNotInstalledException When [Cryptos] was not installed.
 */
public val Atlas.cryptos: CryptoCatalog get() = this[Cryptos]
