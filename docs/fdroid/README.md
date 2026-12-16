# F-Droid submission

> **Status:** submission is paused. The upstream MR
> ([fdroid/fdroiddata!61762](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/61762))
> was closed because the reviewer considered the app not yet maintained for the
> required six months. The recipe and fork branch
> (`gtomek/fdroiddata:uk.org.tomek.pairwise`) are kept up to date with the latest
> release so the MR can be reopened once the app meets that requirement.

The official F-Droid build metadata lives in the
[fdroiddata](https://gitlab.com/fdroid/fdroiddata) repository, not in this repository. The file in
this directory is a ready-to-copy draft for the first submission.

## Release source

The first submission targets the annotated `v0.1.6` tag. Version `0.1.6` uses Android version code
`106`. The Fastlane listing files are under `fastlane/metadata/android/en-US/` and are part of that
tagged source.

The GitHub release is signed with the durable Pairwise Android release key. F-Droid publishes that
same upstream-signed APK: the recipe uses `Binaries` and `AllowedAPKSigningKeys`, and the unsigned
F-Droid rebuild is compared with the GitHub APK using `apksigcopier compare --unsigned`.

`androidApp/build.gradle.kts` disables AGP's Play-only dependency metadata block because F-Droid's
binary scanner rejects it and the block is not reproducible.

## Submit

1. Fork `https://gitlab.com/fdroid/fdroiddata`.
2. Copy `uk.org.tomek.pairwise.yml` to `metadata/uk.org.tomek.pairwise.yml` in the fork.
3. Create a branch named `uk.org.tomek.pairwise`.
4. Validate the metadata:

   ```bash
   fdroid readmeta
   fdroid rewritemeta uk.org.tomek.pairwise
   fdroid checkupdates uk.org.tomek.pairwise
   fdroid lint uk.org.tomek.pairwise
   fdroid build --server uk.org.tomek.pairwise
   ```

5. Commit with `New App: uk.org.tomek.pairwise` and open a merge request against `master`.
6. Answer reviewer questions and wait for the F-Droid build cycle to publish the app.

`AntiFeatures: TetheredNet` is intentional while the Frankfurter endpoint is fixed in code. Remove
it if an API-server setting is added later.
