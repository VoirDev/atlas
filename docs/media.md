# Flags and images

`atlas-media` holds two datasets: 252 flags, and the metadata of 642 images, the flag images and
100 cryptocurrency logos. The image files are hosted for every release, so image URLs work with
no setup:

```kotlin
val atlas = Atlas {
    install(Flags)
    install(MediaAssets)
}
```

## Flags

```kotlin
val germany = atlas.flags["de"]!!          // by identifier, in any case
germany.emoji                              // "🇩🇪"
germany.wide?.svg?.url                     // "https://atlas-assets.voir.dev/<hash>/flags/de_4x3.svg"
atlas.flags.search("🇩🇪")                  // by caption or emoji
```

Countries, currencies and languages reference flags by `FlagId`. Each flag has a `square` (1:1)
and a `wide` (4:3) image; a flag drawn by no image, such as `pirate`, has neither. `all` lists flags
in alphabetical order of their English caption, which is not translated.

## Images

```kotlin
val logo = atlas.mediaAssets["crypto-btc-square"]!!   // cryptocurrencies reference it as logoId
logo.svg.path                                         // "cryptos/btc_1x1.svg"
logo.file(ImageFormat.WEBP, ImageSize.SM)?.url
logo.file(ImageFormat.JPG)                            // null: logos have no JPEG renditions
```

A `MediaAsset` has an SVG source and raster renditions in PNG and WebP, and JPEG for flags, each in
five sizes. `file(format, size)` picks one; an SVG is the same file at every size. `files` lists
them all.

| `ImageSize` | Square | Wide |
| --- | --- | --- |
| `XS` | 64 × 64 | 64 × 48 |
| `SM` | 128 × 128 | 128 × 96 |
| `MD` | 256 × 256 | 256 × 192 |
| `LG` | 512 × 512 | 512 × 384 |
| `XL` | 1024 × 1024 | 1024 × 768 |

Every `ImageFile` has a `path` relative to the asset root, such as `flags/de_256x192.png`, and its
`width` and `height` in pixels (null for an SVG). Its `url` is that path under the asset base URL.

## Hosting the files

Every release's images are hosted at `https://atlas-assets.voir.dev/<hash>`, and image URLs point there by default.
`<hash>` is a hash of the image files the Atlas artifacts describe, so it changes only when an
image does: releases that change no image share one folder, and upgrading Atlas moves the URLs only
when its images changed. A folder's files never change, and they are served with a one-year
immutable cache. The hosted copy is provided as-is.

An application that needs its own availability or domain hosts the files itself and sets where:

```kotlin
val atlas = Atlas {
    install(Flags)
    assetBaseUrl("https://cdn.example.com/atlas") // or a path, such as "/assets"
}
```

`atlas-assets` holds every image file, about 95 MB, at the paths `atlas-media` gives them. It comes
in two forms:

- **Maven artifact** `dev.voir.atlas:atlas-assets`: a jar with the files under
  `dev/voir/atlas/assets/`, so a JVM application can serve them from its classpath.
- **Release zip** `atlas-assets-<version>.zip` on the GitHub Release, with `flags/` and `cryptos/`
  at its root, to upload to a CDN or object storage.

Point `assetBaseUrl` at wherever `flags/` and `cryptos/` end up: an absolute URL, or a path such
as `/assets` for files the application serves itself. File names carry no version, so host each
set of images under a path of its own, as the hosted copy does, or keep cache lifetimes short
enough for a changed image to reach clients.
