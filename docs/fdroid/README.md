# F-Droid submission

The official F-Droid build metadata lives in the
[fdroiddata](https://gitlab.com/fdroid/fdroiddata) repository, not in this repository. The file in
this directory is a ready-to-copy draft for the first submission.

## Release source

The first submission targets the annotated `v0.1.2` tag:

```text
57e6f2814b20a993675979628d94d8c8a41106ba
```

Version `0.1.2` uses Android version code `102`. The Fastlane listing files are under
`fastlane/metadata/android/en-US/` and are part of that tagged source.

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

F-Droid builds and signs its own APK. Its signature is separate from the disposable-debug-signed
GitHub release, so switching installations may require an uninstall.
