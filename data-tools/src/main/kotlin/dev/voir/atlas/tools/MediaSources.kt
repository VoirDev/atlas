package dev.voir.atlas.tools

import dev.voir.atlas.media.wire.FlagWire
import dev.voir.atlas.media.wire.FlagsWire
import dev.voir.atlas.media.wire.MediaAssetWire
import dev.voir.atlas.media.wire.MediaAssetsWire
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf
import java.io.File

/** Generates the encoded data of `atlas-media`: the image index and the flags. */
object MediaSources {
    /** Aspect ratio names `media_assets.json` uses. */
    private const val SQUARE = "square"

    /** Aspect ratio names `media_assets.json` uses. */
    private const val WIDE = "wide"

    /** Code points of the regional indicator symbols 🇦 to 🇿, which spell flag emoji. */
    private val REGIONAL_INDICATOR = 0x1F1E6..0x1F1FF

    /**
     * Validates the images and flags and encodes them.
     * @param data The data directory.
     * @param assets The `assets/` directory holding the image files.
     * @return The generated files.
     * @throws DataProblemsException When the images or flags are invalid.
     */
    fun generate(data: DataDirectory, assets: File): List<GeneratedSource> {
        val media = data.read("media_assets.json", ListSerializer(MediaAssetWire.serializer()))
        val flags = data.read("flags.json", ListSerializer(FlagWire.serializer()))
        validate(media, flags, assets)

        return listOf(
            GeneratedSource.encoded(
                "dev.voir.atlas.media",
                "MediaAssetsEncoded",
                "media_assets.json",
                ProtoBuf.encodeToByteArray(MediaAssetsWire(media)),
            ),
            GeneratedSource.encoded(
                "dev.voir.atlas.media",
                "FlagsEncoded",
                "flags.json",
                ProtoBuf.encodeToByteArray(FlagsWire(flags)),
            ),
        )
    }

    /**
     * Checks the images and the flags that show them.
     * @param media Every image.
     * @param flags Every flag.
     * @param assets The `assets/` directory holding the image files.
     * @throws DataProblemsException Listing every problem found.
     */
    internal fun validate(media: List<MediaAssetWire>, flags: List<FlagWire>, assets: File) {
        val problems = DataProblems()
        problems.uniqueIds("media assets", media.map { it.id })
        for (asset in media) {
            val what = "media asset ${asset.id}"
            problems.expect(asset.imageAspectRatio in setOf(SQUARE, WIDE)) {
                "$what: imageAspectRatio '${asset.imageAspectRatio}' is neither $SQUARE nor $WIDE"
            }
            for (path in asset.paths()) {
                problems.expect(isRelative(path)) { "$what: '$path' is not a path relative to assets/" }
                problems.expect(!isRelative(path) || assets.resolve(path).isFile) {
                    "$what: assets/$path does not exist"
                }
            }
        }

        val assetsById = media.associateBy { it.id }
        problems.uniqueIds("flags", flags.map { it.id })
        for (flag in flags) {
            val what = "flag ${flag.id}"
            problems.resolves("$what square", flag.square, assetsById.keys)
            problems.resolves("$what wide", flag.wide, assetsById.keys)

            val square = flag.square?.let(assetsById::get)
            val wide = flag.wide?.let(assetsById::get)

            // A flag naming an image of the wrong shape serves the wrong picture, and nothing
            // downstream would notice: the id resolves and the record is well formed.
            problems.expect(square == null || square.imageAspectRatio == SQUARE) {
                "$what square: ${square?.id} is ${square?.imageAspectRatio}, not $SQUARE"
            }
            problems.expect(wide == null || wide.imageAspectRatio == WIDE) {
                "$what wide: ${wide?.id} is ${wide?.imageAspectRatio}, not $WIDE"
            }

            // Both images of one flag are the same picture at two shapes, so they share a key. This
            // catches a flag that copied a neighbour's image id for one of them.
            problems.expect(square == null || wide == null || square.key == wide.key) {
                "$what: square shows '${square?.key}' but wide shows '${wide?.key}'"
            }

            // Copying a neighbour's images wholesale keeps both in step, so the check above cannot
            // see it. The emoji says which country the flag is for and the key which country the
            // picture shows; when they disagree the flag shows another country's colours.
            val territory = territoryOf(flag.emoji)
            problems.expect(territory == null || square == null || square.key == territory) {
                "$what: emoji is for '$territory' but its images show '${square?.key}'"
            }
        }
        problems.throwIfAny()
    }

    /** @return Every file path the image lists. */
    private fun MediaAssetWire.paths(): List<String> = with(imageFormats) {
        listOf(svg) + listOfNotNull(png, jpg, webp).flatMap { listOf(it.xs, it.sm, it.md, it.lg, it.xl) }
    }

    /**
     * Tests that a path stays inside the asset root.
     * @param path Path from the data.
     * @return True for a plain relative path.
     */
    private fun isRelative(path: String): Boolean =
        path.isNotBlank() && !path.startsWith("/") && "://" !in path && path.split('/').none { it == ".." }

    /**
     * Reads the territory a flag emoji stands for.
     *
     * A country flag emoji is exactly two regional indicator symbols spelling an ISO 3166-1 alpha-2
     * code. Subdivision and organisation flags are spelled some other way and name no territory.
     *
     * @param emoji Flag emoji from the record.
     * @return Lowercase alpha-2 code, or null when the emoji does not name a territory.
     */
    internal fun territoryOf(emoji: String): String? {
        val codePoints = emoji.codePoints().toArray()
        if (codePoints.size != 2 || codePoints.any { it !in REGIONAL_INDICATOR }) {
            return null
        }
        return codePoints.joinToString("") { ('a' + (it - REGIONAL_INDICATOR.first)).toString() }
    }
}
