package dev.voir.atlas.media

import dev.voir.atlas.Atlas
import dev.voir.atlas.FlagId
import dev.voir.atlas.MediaAssetId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.assertSame

class MediaCatalogTest {
    private val atlas = Atlas {
        install(Flags)
        install(MediaAssets)
        assetBaseUrl("https://cdn.example.com/atlas/")
    }

    @Test
    fun `every bundled flag and image loads`() {
        assertEquals(252, atlas.flags.all.size)
        assertEquals(642, atlas.mediaAssets.all.size)
    }

    @Test
    fun `a flag is found by identifier with both of its images`() {
        val germany = requireNotNull(atlas.flags["DE"])

        assertEquals("Germany", germany.caption)
        assertEquals("🇩🇪", germany.emoji)
        assertSame(germany, atlas.flags[FlagId("de")])
        assertEquals(ImageAspectRatio.SQUARE, germany.square?.aspectRatio)
        assertEquals(ImageAspectRatio.WIDE, germany.wide?.aspectRatio)
        assertEquals("de", germany.wide?.key)
        assertNull(atlas.flags["zz"])
    }

    @Test
    fun `a flag without images has none`() {
        val pirate = requireNotNull(atlas.flags["pirate"])

        assertNull(pirate.square)
        assertNull(pirate.wide)
    }

    @Test
    fun `files carry their path size and url`() {
        val wide = requireNotNull(atlas.flags["de"]?.wide)
        val png = requireNotNull(wide.file(ImageFormat.PNG, ImageSize.MD))

        assertEquals("flags/de_256x192.png", png.path)
        assertEquals("https://cdn.example.com/atlas/flags/de_256x192.png", png.url)
        assertEquals(256, png.width)
        assertEquals(192, png.height)
        assertEquals("flags/de_4x3.svg", wide.svg.path)
        assertSame(wide.svg, wide.file(ImageFormat.SVG, ImageSize.XL))
        assertEquals(16, wide.files.size)
    }

    @Test
    fun `a format that is not rendered has no file`() {
        val logo = requireNotNull(atlas.mediaAssets[MediaAssetId("crypto-btc-square")])

        assertEquals("Bitcoin logo", logo.description)
        assertNull(logo.file(ImageFormat.JPG))
        assertEquals(64, logo.file(ImageFormat.WEBP, ImageSize.XS)?.height)
    }

    @Test
    fun `without a base url images point at the hosted copy of the release files`() {
        val svg = requireNotNull(Atlas { install(Flags) }.flags["de"]?.square?.svg)

        assertEquals("flags/de_1x1.svg", svg.path)
        assertTrue(svg.url.startsWith("https://atlas-assets.voir.dev/"), svg.url)
        assertTrue(svg.url.endsWith("/flags/de_1x1.svg"), svg.url)
    }

    @Test
    fun `search finds captions and emoji`() {
        assertEquals("de", atlas.flags.search("germany").first().id.value)
        assertEquals("de", atlas.flags.search("🇩🇪").first().id.value)
    }
}
