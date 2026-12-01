# Building and releasing Pandora’s Box

## Build from source

Use Android Studio or a JDK with Android SDK Platform 36 installed. Set `NUVIO_RELEASE_STORE_FILE`, `NUVIO_RELEASE_STORE_PASSWORD`, `NUVIO_RELEASE_KEY_ALIAS`, and `NUVIO_RELEASE_KEY_PASSWORD` when signing. Run the Gradle wrapper from the checkout.

- Development build. `./gradlew :app:assembleFullDebug --configure-on-demand`
- Signed APK for either channel. `./gradlew :app:assembleFullRelease --configure-on-demand -PnexusUniversalApk=true`

## Release flow

Work on `codex/beta`. Use a prerelease version such as `0.1.2-beta.2` and increase the Android version code across both channels. Publish the signed APKs from their matching source tag as a GitHub prerelease with **Latest** off. The Beta release script sets those flags.

Once a Beta is verified on Android TV, promote its tested source to `codex/stable` and set a final version without the prerelease suffix. Verify the signed Stable APK upgrades earlier installs with the same app ID. The verifier checks side-by-side installation when a baseline uses the earlier Android app ID. Publish the signed universal and device APKs, then mark that release **Latest** so the [Downloader code](../README.md#install) serves `Pandoras-Box.apk`. Build both channels with the `app.pandorasbox.tv` package ID and the existing signing key.

## Upstream releases

The **Nexus Media Upstream Releases** Windows task runs at sign-in and hourly while the release PC is signed in. It checks Nuvio TV's published Stable and Beta tags and prepares each merge in a separate Git worktree. A reusable detached build checkout for each channel keeps Gradle outputs across releases. The verifier keeps incremental outputs in the reusable checkout. It checks that Windows can commit at least 9 GiB, then runs optimization, lint and release tests before assembling the APK in a separate Gradle process. Each APK must pass the app and updater unit tests, keep the Pandora’s Box signing certificate, and pass the Android TV install check on a disposable emulator. The verifier checks that both installs coexist when it tests an earlier `app.nexusmedia.tv` release. The existing signing setup is used locally after the build has finished.

Beta and Stable publish `Pandoras-Box.apk` as the main installer. Each release also publishes the same signed universal APK as `Nexus-Media.apk` for existing links and clients. The automated publisher includes smaller signed APKs for ARM64, ARMv7 and Intel. The TV updater selects the matching download. Both Intel architectures share one asset for compatibility with existing installations. The smaller builds use the pinned Android NDK r29 (`29.0.14206865`) at `.gradle/nexus-upstream/toolchains/android-ndk-r29`. The verification output keeps the native debug symbols separately for crash diagnosis.

The task records its last result in `.gradle/nexus-upstream/last-run.json`. A merge conflict leaves its worktree at `.gradle/nexus-upstream/preview-<channel>-<upstream-tag>`. Resolve and commit the merge there so a later run can build it. Failed builds include a verification log in `.gradle/nexus-upstream/candidates/<version>/verification.log`.

The default build checkouts are `.gradle/nexus-upstream/build-stable` and `.gradle/nexus-upstream/build-beta`. The release PC can reuse existing compiled checkouts by recording their directory names under `stable` and `beta` in `.gradle/nexus-upstream/build-worktrees.json`. Build checkouts must belong to Pandora’s Box and have a clean, detached HEAD.

Run `python scripts/sync_nuvio_releases.py --check` to check the release feeds without publishing. The Windows task can be disabled in Task Scheduler.

## Attribution

Pandora’s Box is based on [Nuvio TV](https://github.com/NuvioMedia/NuvioTV) and is licensed under the [GNU General Public License v3.0](../LICENSE). Key upstream projects include [Nuvio Engine](https://github.com/NuvioMedia/nuvio-engine), [Nuvio libass](https://github.com/NuvioMedia/nuvio-libass), and [AndroidX Media3](https://github.com/androidx/media).
