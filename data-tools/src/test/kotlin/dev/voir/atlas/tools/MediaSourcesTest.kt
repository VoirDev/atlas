package dev.voir.atlas.tools

import dev.voir.atlas.media.wire.FlagWire
import dev.voir.atlas.media.wire.ImageFormatsWire
import dev.voir.atlas.media.wire.MediaAssetWire
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MediaSourcesTest {
    private val assets: File = createTempDirectory("atlas-assets").toFile().apply {
        listOf("de_1x1.svg", "de_4x3.svg", "fr_1x1.svg", "fr_4x3.svg").forEach {
            resolve("flags").apply { mkdirs() }.resolve(it).writeText("<svg/>")
        }
    }

    @AfterTest
    fun deleteAssets() {
        assets.deleteRecursively()
    }

    @Test
    fun `consistent flags pass`() {
        MediaSources.validate(images("de") + images("fr"), listOf(flag("de", "🇩🇪")), assets)
    }

    @Test
    fun `every flag problem is reported together`() {
        val message = assertFailsWith<DataProblemsException> {
            MediaSources.validate(
                images("de") + images("fr"),
                listOf(
                    flag("de", "🇩🇪", square = "flag-de-wide"),
                    flag("fr", "🇫🇷", wide = "flag-de-wide"),
                    flag("cv", "🇨🇻", square = "flag-fr-square", wide = "flag-fr-wide"),
                    flag("xx", "🏳️", square = "flag-xx-square"),
                ),
                assets,
            )
        }.message.orEmpty()

        assertTrue("flag de square: flag-de-wide is wide, not square" in message, message)
        assertTrue("flag fr: square shows 'fr' but wide shows 'de'" in message, message)
        assertTrue("flag cv: emoji is for 'cv' but its images show 'fr'" in message, message)
        assertTrue("flag xx square: unknown reference 'flag-xx-square'" in message, message)
    }

    @Test
    fun `an image file missing from assets fails`() {
        val message = assertFailsWith<DataProblemsException> {
            MediaSources.validate(images("de") + images("it") + image("x", "square", "/etc/x.svg"), emptyList(), assets)
        }.message.orEmpty()

        assertTrue("media asset flag-it-square: assets/flags/it_1x1.svg does not exist" in message, message)
        assertTrue("media asset flag-x-square: '/etc/x.svg' is not a path relative to assets/" in message, message)
    }

    @Test
    fun `only a pair of regional indicators names a territory`() {
        assertEquals("de", MediaSources.territoryOf("🇩🇪"))
        assertNull(MediaSources.territoryOf("🏴󠁧󠁢󠁳󠁣󠁴󠁿"))
        assertNull(MediaSources.territoryOf("🏴‍☠️"))
    }

    private fun images(key: String) = listOf(
        image(key, "square", "flags/${key}_1x1.svg"),
        image(key, "wide", "flags/${key}_4x3.svg"),
    )

    private fun image(key: String, shape: String, svg: String) =
        MediaAssetWire("flag-$key-$shape", key, "$key flag", shape, ImageFormatsWire(svg = svg))

    private fun flag(
        id: String,
        emoji: String,
        square: String = "flag-$id-square",
        wide: String = "flag-$id-wide",
    ) = FlagWire(id, id, emoji, square, wide)
}
