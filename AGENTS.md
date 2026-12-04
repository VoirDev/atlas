# Atlas

Kotlin Multiplatform library that ships world reference data in-process. Apply the Voir handbook
skills `working-agreement`, `kotlin-style` and `library-maintenance`.

## Release stage

**Pre-release.** No version is published yet. Change the public API and the data format in place;
do not add compatibility shims or deprecated aliases.

## Layout

- Every published module applies the `atlas.kmp-library` convention plugin from `build-logic/`. It
  sets the targets, explicit API mode, ABI validation and the GitHub Packages publication. Module
  build files only add a description and dependencies.
- Maven coordinates are `dev.voir.atlas:<module name>`, at the version in `VERSION`.
- Declarations dataset modules need from `atlas-core` (indexes, search, `DatasetContext`) are
  public but marked `@AtlasInternalApi`, an opt-in that errors in consumer code. Dataset modules
  opt in module-wide; never widen consumer-facing API to serve them.
- Platform behavior (Unicode decomposition, collation) lives behind `expect`/`actual` in
  `PlatformText.*.kt`; `webMain` serves both JS and Wasm.
- `data/` is the source of truth for every dataset. Change data there, never in generated code.
- Dataset modules apply `atlas.dataset`. Their wire classes live in `src/wire/kotlin`, mirror the
  JSON file field for field, and are compiled both into the module and into `:data-tools`, so data
  is encoded and decoded with the same classes. A JSON field the wire classes lack fails the build.
- `generateDataSources` runs `:data-tools` before compilation. It validates the data (unique ids,
  references, translation locales, dates) and writes ProtoBuf bytes as Base64 chunks under
  `build/generated/atlas-data`. Nothing generated is committed. `atlas-core` generates its locale
  list from `data/locales.json` the same way.
- Adding a dataset: create `atlas-<name>` applying `atlas.dataset`, add its wire classes, add a
  `<Name>Sources` generator with validation to `:data-tools` and a branch for it in `Main.kt`, and
  include the module in `settings.gradle.kts`.
- A `Dataset` is the key a catalog is read back with; a `DatasetInstallation` says what to load.
  Datasets loaded whole are their own installation (`install(Countries)`). States and cities are
  encoded once per country (`GeneratedSource.encodedPerCountry`) and installed through a
  `CountrySelection` (`States.forCountries("US")`), so only the selected countries are decoded.
- Record identifiers other datasets reference (`CountryCode`, `CurrencyCode`, `LanguageCode`,
  `RegionId`, `SubregionId`, `StateId`, `TimezoneId`, `FlagId`, `MediaAssetId`) are value classes
  in `atlas-core`, so no dataset depends on another's data. A reverse relation, such as
  `countries.byCurrency`, lives in the dataset that holds the forward reference.
- `:data-tools` cannot depend on `atlas-core`, which it generates sources for. `Folding.kt` there
  mirrors `TextIndex.normalize` for the alias-ambiguity check; change both together.
- `assets/` holds the images. `atlas-media` carries only their metadata; its generation reads
  `assets/` to check that every listed file exists, and checks that each flag's images have the
  right shape, show one picture, and match the territory its emoji names.
- `atlas-spring-boot-starter` applies `atlas.jvm-library`. Spring Boot and every dataset module are
  `compileOnly`, so the starter never forces a Boot version or a dataset on an application.
  `AtlasDatasets` touches a dataset object only after finding its class, and each catalog bean
  lives in its own nested configuration guarded by `@ConditionalOnClass(name = ...)`. A new dataset
  module is added to its registry, the catalog configurations, the build file and
  `docs/spring-boot.md`.
- Image URLs default to `https://atlas-assets.voir.dev/<hash>`. `<hash>` hashes the published
  image files (`assetFiles` and `assetsHash` in `build-logic/src/main/kotlin/AssetFiles.kt`);
  `atlas-core` generates `ASSETS_HASH` from it and `atlas-assets` writes it to
  `build/assets-hash.txt`, so both always agree. Publish Release uploads the files of a new hash
  (`docs/releasing.md`).
- `atlas-assets` is not a Kotlin module: it packs `assets/flags` and `assets/cryptos` into a jar
  (published) and a zip (for the GitHub Release). Every published project applies
  `atlas.publishing` for the repositories and shares the POM through `atlasDefaults`.

## Verifying a change

```bash
./ci/verify
```

It runs `./gradlew build`, which compiles every target, runs the tests on JVM, Android host, iOS
simulator, JS and Wasm (browser and Node.js) and checks the ABI dumps, then stages the
publications in `build/local-maven/` and builds `samples/consumer` against them. During
development `./gradlew build` or a module's targeted tasks are enough. After a deliberate public
API change, run `./gradlew updateKotlinAbi` and review the dump diff under `<module>/api/`.

The `atlas-v0` skill in `skills/` is how coding agents in consuming projects learn Atlas; it ships
as the `atlas` Claude Code plugin (`.claude-plugin/`), and `.agents/skills/atlas-v0` links to it.
Change it in the same change as the public API or documented behavior it describes, and keep it
self-contained: it names no other skills, plugins or projects. `ci/check-docs-coverage` fails
`ci/verify` when a public type is missing from it. The plugin's `version` in
`.claude-plugin/plugin.json` is its own: raise it whenever the skill changes.

A new published artifact goes into `ci/release/packages`; `ci/verify` fails until it does.
`samples/consumer` is a separate build that resolves Atlas only from the staged publications;
never make it depend on the projects of this repository. CI and releases are described in
`docs/releasing.md`.

A dependency that brings npm packages to JS or Wasm changes `kotlin-js-store/`. Run
`./gradlew kotlinUpgradeYarnLock kotlinWasmUpgradeYarnLock` and commit the lock files.

## Departures from the handbook

- `github-release-workflow`: there is no Prepare Release workflow and no `Build release artifacts`
  job that keeps artifacts from the release pull request. Pushing the tag `vX.Y.Z` on a commit of
  `main` runs Publish Release, which builds and publishes that commit on macOS and then creates the
  GitHub Release. The maintainers chose one tag push over the reviewed-release flow while Atlas has
  a single maintainer and no outside users; `ci/release/check-tag` still requires the commit to be
  on `main`, where Verify has run.
