<h1 align="center">AxionOS 2.9 NOESIS — Galaxy S21 FE 5G (<code>SM-G990B2</code> / <code>r9q2</code>)</h1>

<p align="center">
  <img alt="Android" src="https://img.shields.io/badge/Android-16%20QPR2%20(BP4A)-3DDC84?style=for-the-badge&logo=android&logoColor=white">
  <img alt="AxionOS" src="https://img.shields.io/badge/AxionOS-2.9%20NOESIS-6C5CE7?style=for-the-badge">
  <img alt="Device" src="https://img.shields.io/badge/device-SM--G990B2%20(r9q2)-orange?style=for-the-badge">
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/badge/license-Apache--2.0%20%2F%20GPL--2.0-blue?style=for-the-badge"></a>
</p>

<p align="center">
  Unofficial build configuration, device bringup additions, and custom patches for running<br>
  <b><a href="https://github.com/AxionAOSP/android">AxionOS 2.9 NOESIS (Android 16 QPR2)</a></b> on the<br>
  <b>Samsung Galaxy S21 FE 5G Snapdragon 888 rev. 2 (<code>SM-G990B2</code> / <code>r9q2</code>)</b>.
</p>

---

## Overview

This repository stores the exact delta patches, local manifest, custom properties, and helper script layered on top of **[AxionAOSP](https://github.com/AxionAOSP/android)** (`lineage-23.2`) and **[RaikaShinohara/lineage-r9qb2](https://github.com/RaikaShinohara/lineage-r9qb2)** (`v0.1`) to build **`axion-2.9-NOESIS-20261230-UNOFFICIAL-CORE-r9q2.zip`**.

## What's Included in These Patches

- **AxionOS Device Bringup (`device/samsung/r9q`, `device/samsung/sm8350-common`):**
  - Enabled AxionOS flags (`TARGET_DISABLE_EPPE`, `TARGET_ENABLE_BLUR`, `TARGET_INCLUDE_AXFX`) placed cleanly before `common_full_phone.mk`.
  - Lean **Core GMS** subset (`core` variant + `TARGET_INCLUDE_PARTNER_SETUP`, `TARGET_INCLUDE_GOOGLE_TELECOMM`, `Velvet` — without bloat apps).
  - Unlocked full physical `super` partition size (`11,739,856,896` B / `10.93 GiB`).
  - Symmetric status bar padding (`rounded_corner_content_padding=12dp`, `status_bar_padding_start=12dp`, `status_bar_padding_end=5dp`) and raised lockscreen indication (`148dp`) above the optical UDFPS ring.
  - Clean display identifiers (`ro.build.display.id=AxionOS 2.9 (r9q2)`, `ro.axion.version` / `ro.axion.display.version`).
- **Enhanced Double-Press Power Gesture (`frameworks/base`, `packages/apps/Settings`):**
  - Added **Flashlight** toggle and **Open any app** picker alongside Camera/Wallet (`config_doubleTapPowerGestureMode=2`).
  - Fixed screen-lock race in `PhoneWindowManager` (`getMaxMultiPressPowerCount()` + `mSingleKeyGestureDetector.reset()`) so double-pressing Power opens the chosen app/torch directly without locking the screen.
- **Polish & UX Tweaks (`packages/apps/Settings`, `build/make`, `vendor/lineage`):**
  - Removed non-functional unofficial OTA `Updater` package and Settings entry.
  - Removed `en_XA` / `ar_XB` QA pseudolocales from `languages_default.mk` and `LocalePicker`.
  - Localized EN/PL Build Number developer easter-egg strings (`axion_r9q2_strings.xml`).
  - Dynamic ASCII recovery progress installer in `build/make/tools/releasetools/common.py` + `releasetools.py`.

## Upstream Base Sources

| Component | Repository | Base / Revision |
| --- | --- | --- |
| ROM Source | [AxionAOSP/android](https://github.com/AxionAOSP/android) | `lineage-23.2` |
| `r9q2` Bringup & Blobs | [RaikaShinohara/lineage-r9qb2](https://github.com/RaikaShinohara/lineage-r9qb2) | `v0.1` (37 patches + vendor blobs) |
| Device Tree (`r9q`) | [samsung-sm8350/android_device_samsung_r9q](https://github.com/samsung-sm8350/android_device_samsung_r9q) | `9d1c26a` (`next-r9q`) |
| Common Tree (`sm8350-common`) | [samsung-sm8350/android_device_samsung_sm8350-common](https://github.com/samsung-sm8350/android_device_samsung_sm8350-common) | `a91b81f` (`lineage-23.0`) |
| Kernel (`5.4`, GPL-2.0) | [samsung-sm8350/android_kernel_samsung_sm8350](https://github.com/samsung-sm8350/android_kernel_samsung_sm8350) | `f408093` (`lineage-22`) |
| Hardware (`samsung`) | [LineageOS/android_hardware_samsung](https://github.com/LineageOS/android_hardware_samsung) | `adf3779` (`lineage-23.2`) |

Pinned commit SHAs for every patched repository are recorded in [`bases.txt`](bases.txt).

## Reproducing the Build

1. Initialize and sync `AxionAOSP/android` (`lineage-23.2`) with `manifests/r9q2.xml` in `.repo/local_manifests/`.
2. Run `setup.sh` and `prebuilts.sh` from [RaikaShinohara/lineage-r9qb2](https://github.com/RaikaShinohara/lineage-r9qb2) (note: remove the `sm7325-common` entry from `device/samsung/r9q/lineage.dependencies` if `roomservice.py` attempts to pull it).
3. Apply this repository's patches on top:
   ```bash
   ./scripts/apply-patches.sh /path/to/axion
   ```
4. Generate signing keys and build:
   ```bash
   cd /path/to/axion
   gk -s
   source build/envsetup.sh
   axion r9q userdebug core
   m bacon
   ```

## Download & Verification (Latest Release)

- **Download (Google Drive):** [axion-2.9-NOESIS-20261230-UNOFFICIAL-CORE-r9q2.zip](https://drive.google.com/file/d/1Yry5IAYg9oGttWeSIPeD_5-kvtL027W2/view?usp=drive_link)
- **Size:** `2,389,273,475` bytes (`2.22 GiB`)
- **SHA-256:** `a0df838d61f715f56f800c04f705006afab0ea66f8dde0a6026d1dbd1fdfa61d`
- **Recommended Recovery:** [GORP 1.0.4 for r9q2](https://github.com/kubaklawiatura/gorp-r9q2) (with Device ID toggle set to `r9q`)

## Credits

- **[RaikaShinohara](https://github.com/RaikaShinohara)** — `r9q2` (`SM-G990B2`) LineageOS 23.2 bringup, 37 patches, and vendor blobs ([lineage-r9qb2](https://github.com/RaikaShinohara/lineage-r9qb2))
- **[AxionAOSP](https://github.com/AxionAOSP)** — AxionOS 2.9 NOESIS ROM base
- **[samsung-sm8350](https://github.com/samsung-sm8350)** & **[LineageOS](https://github.com/LineageOS)** — device, common, kernel, and hardware trees
- Maintained & customized for `SM-G990B2` (`r9q2`) by **Kuba** (`kubaklawiatura`)
