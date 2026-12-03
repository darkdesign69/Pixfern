# Licenses

## Font Licenses
The following typeface from the [Google Fonts collection](https://fonts.google.com) is bundled in this application (`app/src/main/res/font/`). It is licensed under the SIL Open Font License 1.1 — full license text: https://openfontlicense.org

### Google Sans Flex (variable)
- **Source:** https://fonts.google.com
- **License:** SIL Open Font License 1.1
- **Use:** M3 Expressive typography hierarchy across all typography roles (`ui/theme/Type.kt`)

---

## Icon Licenses
All icons are official **Material Symbols** (Rounded style, Apache 2.0) sourced from Google's `material-design-icons` repository (https://github.com/google/material-design-icons), provided via the Android vector drawables at `symbols/android/<name>/materialsymbolsrounded/`.

---

## Upstream projects (Pixfern is a combined work)

| Project | Author | License | Used as |
|---|---|---|---|
| [Photon Gallery](https://github.com/Bn5prS/Photon_Gallery) | Bn5prS | GPL-3.0 + §7 terms (see `LICENSE`) | Base app (`app/`) |
| [Material Files](https://github.com/zhanghai/MaterialFiles) | Hai Zhang | GPL-3.0 | File explorer library (`materialfiles/`, v1.7.5, Firebase removed) |

Material Files' own third-party dependencies (sshj, smbj, jcifs-ng, libarchive, etc.) keep their original licenses; see `materialfiles/build.gradle.kts`.
