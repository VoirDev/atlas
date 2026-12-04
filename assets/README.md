# Assets

The image files `atlas-media` describes.

```text
flags/     Country, territory and organisation flags: {key}_1x1.svg, {key}_4x3.svg and their PNG, JPEG and WebP renditions
cryptos/   Cryptocurrency logos: {key}_1x1.svg and their PNG and WebP renditions
```

The SVGs are the source. Every raster file is generated from them by
[`asset-tools/generate-media-assets.mjs`](../asset-tools/generate-media-assets.mjs), which also
rewrites [`data/media_assets.json`](../data/media_assets.json), the index `atlas-media` is built from.
The index records each path relative to this folder, such as `flags/us_4x3.svg`; applications host
the folder and set `assetBaseUrl` to its location.

## Updating

1. Add, replace or remove SVGs in `flags/` or `cryptos/`.
2. Regenerate the renditions and the index:
   ```bash
   cd asset-tools && npm ci && npm run generate:assets
   ```
3. Commit `assets/` and `data/media_assets.json` together.

The build fails when the index names a file this folder lacks, or a flag shows the wrong image.

## Packaging

`:atlas-assets` packs `flags/` and `cryptos/` two ways: a jar with the files under
`dev/voir/atlas/assets/`, published as `dev.voir.atlas:atlas-assets`, and a zip with the folders at
its root for the GitHub Release.

```bash
./gradlew :atlas-assets:assemble
```

Both land in `atlas-assets/build/distributions/`.
