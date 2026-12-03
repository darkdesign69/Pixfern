# Pixfern

A privacy-first Android gallery with a built-in file manager. Photos, albums, collections, search, editing,
and a **Files** tab right in the bottom bar. No ads, no accounts, everything stays on your device.

## Build

Android Studio (current stable), JDK 17+, Android SDK 37.2.

```bash
./gradlew assembleRelease   # app/build/outputs/apk/release/
```

## Release

GitHub: **Actions → Make Release → Run workflow**, enter a tag such as `v1.0.0`.
The APK's version (shown in App info and About) is taken from that tag, and each higher tag installs as an update over the previous one.

## Updates

Every build is signed with the same key (`pixfern.jks`), so a newer APK installs over an older one without uninstalling.
That key is public in this repo and meant for sideloading only.

## Credits and license

GPL-3.0. Pixfern is an unofficial fork built from Photon Gallery (Bn5prS) and Material Files (Hai Zhang).
Their copyright notices and license terms are kept in `LICENSE` and `LICENSES.md`.
