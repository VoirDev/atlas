# Flags and images

`atlas-media` describes images; it does not contain them. Every release's files are hosted at
`https://atlas-assets.voir.dev/<hash>`, and image URLs point there by default. An application can instead host the files of
`atlas-assets` itself and set `assetBaseUrl`.

```kotlin
val atlas = Atlas {
    install(Flags)          // 252 flags
    install(MediaAssets)    // metadata of every image: flags and 100 crypto logos
}
```

## Flags

`atlas.flags` is a `FlagCatalog`:

```kotlin
val germany = atlas.flags["de"]!!          // by id, any case; also flags[FlagId("de")]
germany.emoji                              // "🇩🇪"
germany.caption                            // English only
germany.wide?.svg?.url                     // "https://atlas-assets.voir.dev/<hash>/flags/de_4x3.svg"
germany.square?.file(ImageFormat.PNG, ImageSize.SM)?.url
atlas.flags.search("🇩🇪")                  // by caption or emoji
```

`Flag` has `id`, `caption`, `emoji`, `square` (1:1) and `wide` (4:3) `MediaAsset`s; a flag with no
picture, such as `pirate`, has neither. Countries, currencies and languages reference flags by
`flagId`. An app that needs only emoji installs `Flags` and never hosts files.

## Images

`atlas.mediaAssets` is a `MediaAssetCatalog`; cryptocurrencies reference logos by `logoId`:

```kotlin
val logo = atlas.mediaAssets["crypto-btc-square"]!!   // also [MediaAssetId(...)]
logo.svg.path                                         // "cryptos/btc_1x1.svg"
logo.file(ImageFormat.WEBP, ImageSize.SM)?.url
logo.file(ImageFormat.JPG)                            // null: logos have no JPEG
```

A `MediaAsset` has `id`, `key`, `description`, `aspectRatio` (`ImageAspectRatio.SQUARE` or
`WIDE`), `svg` and `files`. `file(format, size = ImageSize.MD)` picks one rendition or returns
`null`. `ImageFormat` is `SVG`, `PNG`, `WEBP` or `JPG` (flags only); `ImageSize` is `XS` (64 px),
`SM` (128), `MD` (256), `LG` (512) or `XL` (1024) on the long side.

An `ImageFile` has `path` relative to the asset root (`flags/de_256x192.png`), `url` (that path
under the asset base URL, never null), `format`, and `width` and `height` in pixels (`null` for
SVG).

Prefer SVG where the platform renders it (web); use PNG or WebP at the size drawn on mobile.

## Hosting the files

**Hosted copy, the default:** `https://atlas-assets.voir.dev/<hash>`, where `<hash>` is a hash of the image files the Atlas
artifacts describe. Nothing to configure: the hash changes only when an image does, so upgrading
Atlas moves the URLs only when its images changed. A folder's files never change and are served
with a one-year immutable cache, so clients and image loaders can cache them
indefinitely. The hosted copy is provided as-is; an application that needs its own availability
guarantees or domain hosts the files itself.

**Self-hosting:** set `assetBaseUrl("https://cdn.example.com/atlas")`. `atlas-assets` holds every
file, about 95 MB, at the paths above:

- **Maven artifact** `dev.voir.atlas:atlas-assets`: a jar with the files under
  `dev/voir/atlas/assets/`. A JVM service serves them from the classpath; Spring Boot does it with
  one property ([spring-boot.md](spring-boot.md)). Never bundle this jar into a mobile app.
- **Release zip** `atlas-assets-<version>.zip` on the Atlas GitHub Release, with `flags/` and
  `cryptos/` at its root, to upload to a CDN or object storage.

`assetBaseUrl` names the location holding `flags/` and `cryptos/`: an absolute URL for a CDN, or a
path such as `/assets` for files the application serves itself. File names carry no version, so a
release that changes an image keeps its URL: host each set of images under its own path, as the
hosted copy does, or keep cache lifetimes short, and upload each release's zip when upgrading Atlas.
