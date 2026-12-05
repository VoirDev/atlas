# Releasing

Atlas releases from a tag. Pushing `vX.Y.Z` on a commit of `main` runs **Publish Release**, which
publishes every artifact to GitHub Packages, uploads any new images to
`https://atlas-assets.voir.dev/<hash>`, and creates the GitHub Release with the image archive.
Pull requests run **Verify** first.

## Verify

`.github/workflows/verify.yml` runs on every pull request to `main`:

| Job | Runner | Runs |
| --- | --- | --- |
| Build and check on Linux | `ubuntu-latest` | `ci/verify` |
| Build and check Apple targets | `macos-latest` | `ci/verify-apple` |
| Build and check whole repository | `ubuntu-latest` | Fails unless both jobs succeeded; the required check |

`[skip verify]` in the pull request body skips the jobs, except on `release/v*` branches. Test
reports of a failed job are uploaded for seven days.

Run the same checks locally:

```bash
./ci/verify
```

On a Mac it covers everything both jobs do. It checks the `atlas-v0` skill names every public type,
builds and tests every module, stages the
publications in `build/local-maven/`, checks that `ci/release/packages` lists every staged
artifact, and runs `ci/verify-consumer`, which builds `samples/consumer` against the staged
artifacts:

- `jvm` installs every dataset and reads each one;
- `spring` boots the starter from `application.yaml` and fetches a flag image it serves;
- `multiplatform` compiles shared code for Android, JVM, JS and Wasm, and on macOS for iOS, linking
  a simulator framework;
- `opt-in-check` uses an `@AtlasInternalApi` declaration without opting in, and must fail to
  compile.

`samples/consumer` resolves `dev.voir.atlas` only from `build/local-maven/`, at the version in
`VERSION`. Build it by hand with `./gradlew -p samples/consumer :jvm:test` after staging.

## One-time setup

- Repository admins are the maintainers. Two rulesets let only them change `main` and release
  tags; everyone else works through pull requests:

  | Ruleset | Applies to | Rules | Bypass |
  | --- | --- | --- | --- |
  | Protect main | The default branch | No deletion or force push. Changes go through a pull request with one approval from someone with write access, given after the last push; stale approvals are dismissed and review threads must be resolved. Squash merges only. `Build and check whole repository` must pass on a branch that is up to date | Repository admins |
  | Protect release tags | `refs/tags/v*` | No creating, moving or deleting | Repository admins |

- Workflows of pull requests from outside contributors wait for a maintainer's approval before
  they run.
- `GITHUB_TOKEN` is read-only by default and cannot approve pull requests; Publish Release grants
  each job the `contents` or `packages` write access it needs.
- The hosted images live in an R2 bucket served at `https://atlas-assets.voir.dev`. Publish Release
  uploads to it with an R2 API token that has Object Read & Write on that bucket only:

  | Kind | Name | Value |
  | --- | --- | --- |
  | Variable | `R2_ACCOUNT_ID` | Cloudflare account id, as in `https://<account_id>.r2.cloudflarestorage.com` |
  | Variable | `R2_BUCKET` | Bucket name |
  | Secret | `R2_ACCESS_KEY_ID` | The token's access key id |
  | Secret | `R2_SECRET_ACCESS_KEY` | The token's secret access key |

## Cutting a release

1. In a pull request, set `VERSION` to the new version, following the version rules of
   `CHANGELOG.md`, and rename its `## [Unreleased]` section to `## [X.Y.Z] - YYYY-MM-DD`. When the
   skill describes the version, as in `skills/atlas-v0/reference/setup.md`, update it, and raise
   the plugin `version` in `.claude-plugin/plugin.json`.
2. Merge it after Verify passes.
3. Tag the merge commit and push the tag:

   ```bash
   git tag vX.Y.Z origin/main && git push origin vX.Y.Z
   ```

Publish Release then runs four jobs:

| Job | Runner | Does |
| --- | --- | --- |
| Check tag | `ubuntu-latest` | `ci/release/check-tag`: the tag is `v` + `VERSION`, its commit is on `main`, and `CHANGELOG.md` has its section |
| Publish packages | `macos-latest` | `ci/release/publish-packages`: builds and uploads every publication; Kotlin/Native builds the Apple targets only on macOS |
| Upload images | `ubuntu-latest` | `ci/release/upload-assets`: uploads `flags/` and `cryptos/` to `https://atlas-assets.voir.dev/<hash>/`, the folder the release's default image URLs name, with a one-year immutable cache. `<hash>` changes only when an image does, so a release that changes no image uploads nothing |
| Create GitHub Release | `ubuntu-latest` | After both uploads: `ci/release/create-github-release` builds `atlas-assets-X.Y.Z.zip` and creates the release with the changelog section as notes |

`<hash>` is a SHA-256 over the published image files, computed by the build (`assetsHash` in
`build-logic/src/main/kotlin/AssetFiles.kt`); `atlas-core` carries it as `ASSETS_HASH`.
`upload-assets` copies with `rclone --immutable`: it skips identical files, adds missing ones, and
fails on a file that differs, so a hosted folder never changes once published. With an rclone remote of the same token, it also runs locally:

```bash
ATLAS_ASSETS_REMOTE=r2:<bucket> ./ci/release/upload-assets
```

Publication builds the tagged commit again rather than reusing Verify's build; Verify already
tested the same sources on `main`.

## When something fails

| Failure | Recovery |
| --- | --- |
| Check tag: the tag does not match `VERSION` | Delete the tag (`git push origin :refs/tags/vX.Y.Z`), fix `VERSION` in a pull request, and tag again |
| Check tag: the commit is not on `main` | Delete the tag and tag the merge commit on `main` |
| Check tag: no changelog section | Delete the tag, add the section in a pull request, and tag its merge commit |
| Publish packages fails before uploading | Re-run the failed jobs |
| Publish packages: only some artifacts are published | GitHub Packages never replaces a version. Delete the partial package versions in the repository's package settings, then re-run the failed jobs |
| Upload images: the bucket is not set, or access is denied | Set the R2 variables and secrets, then re-run the failed jobs |
| Upload images: a file differs from the one already hosted | The hosted folder was written by something other than this script; investigate before touching it |
| Upload images fails midway | Re-run the failed jobs; identical files already uploaded are kept |
| Create GitHub Release fails | Re-run the failed jobs; the packages and images are already published and are skipped |

## Scripts

| Script | Does |
| --- | --- |
| `ci/verify` | The whole verification; Verify's Linux job |
| `ci/verify-apple` | iOS simulator tests, iOS device compilation and the consumer's iOS build; Verify's macOS job |
| `ci/check-docs-coverage` | Checks the `atlas-v0` skill names every public type |
| `ci/verify-consumer` | Builds `samples/consumer` against `build/local-maven/` |
| `ci/runner.gradle.properties` | Gradle memory and worker limits for hosted runners |
| `ci/release/common.sh` | `read_version`, `read_packages`, `changelog_section`, `fail` |
| `ci/release/packages` | The artifacts a release publishes |
| `ci/release/check-tag` | Checks a tag may be released |
| `ci/release/publish-packages` | Publishes to GitHub Packages, skipping a version already published |
| `ci/release/create-github-release` | Creates the GitHub Release with the image archive |
| `ci/release/upload-assets` | Uploads the release's images to `https://atlas-assets.voir.dev/<hash>`, skipping files already there; the Upload images job |
