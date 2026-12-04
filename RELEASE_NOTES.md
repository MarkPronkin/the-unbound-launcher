# Unbound Launcher 0.3.2 beta

December 4, 2026 · Android build **2980**

## Changes since 0.3.1 beta

Unbound now recognizes XREAL’s November 23 stable firmware,
**2.1.0.20261111160643**, on One, One Pro, 1S and 1 Pro+. This fixes the
unsupported-firmware warning that appeared after updating the glasses.
The launcher also accepts the previously supported stable release for each
model. Unknown releases or mismatched software, MCU and DSP versions still
show a warning.

## Installing or upgrading

Install **the-unbound-launcher-0.3.2-beta.apk** from the release assets or use
**Settings → About → Check for updates**. Build 2980 updates 0.3.1 beta and
the local firmware-fix build 2979 in place, preserving app data, settings and
pairing. On Wi-Fi, restart the helper under **Settings → On-device ADB →
Connect and start**, then reconnect the glasses. [Installation guide](https://github.com/MarkPronkin/the-unbound-launcher/blob/v0.3.2-beta/README.md#install-and-set-up)

## Validation

All 274 host regression tests passed. On an Android 13 ARM64 emulator, the
signed APK upgraded both the published 0.3.1 beta (2978) and the local hotfix
(2979). Both upgrades preserved the app UID and original install time, and
the launcher opened successfully. The APK passed v3 signature verification
and 16 KB ZIP alignment checks.

Read-only USB checks on a physical XREAL One confirmed all three firmware
versions. Full AR startup with this firmware on build 2980 still needs a
physical test. [Firmware check details](https://github.com/MarkPronkin/the-unbound-launcher/blob/v0.3.2-beta/reports/firmware-gate.md)

Unbound Launcher is an independent, fan-made project based on XREAL’s Beam Pro
software. XREAL retains the rights to its code and artwork. The APK includes
third-party notices and pairing-library sources.
