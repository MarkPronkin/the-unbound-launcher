# Firmware gate

Introduced in build 2948. Build 2979 adds the November 23 One-series firmware.

The connection adapter checks firmware immediately after USB access and model
identification, before SKU queries, Ethernet readiness, native SDK initialization,
SDK display-mode commands or AR launch. The existing OTA manager supplies read-only
USB firmware queries. Firmware flashing and boot-mode entry remain disabled.

`FirmwarePolicy` pins each model's stable components to the public XREAL updater
response checked on 2026-12-04. The source endpoint is
`https://app-api.xreal.com/api/nebula/v1/isc/device/package?packageName=ai.nreal.web&hardwareCode=MODEL&versionCode=1`.
The updater's public JavaScript calls this endpoint without beta enrollment.
Matching is exact, including software build timestamps and prerelease suffixes;
only filename wrappers, terminal padding and an omitted MCU/DSP packaging date
are normalized. Recommendations need an explicit source update for future releases.
There is no network dependency during connection.

One, One Pro, 1S and 1 Pro+ use Pilot `2.1.0.20261111160643` and MCU
`15.1.03.714_20261119` in the November release. One uses DSP
`15.A.00.069_20241211`. One Pro, 1S and 1 Pro+ use `15.A.01.103_20260710`.
A read-only USB check on a Mac on 2026-12-04 returned all three listed versions
from an XREAL One (USB `3318:0438`). Replaying those readings against the
launcher policy reproduced the warning in the previous build and passed in
build 2979. The signed 0.3.1 beta APK upgraded the published build 2978 in
place on a OnePlus 15 running Android 17 and on an Android 13 ARM64 emulator.
Both retained the app UID and original install time and opened the launcher.
Android AR startup with the glasses still needs a physical test.

The previously supported Pilot builds are `1.9.1.20260914175625` for One,
One Pro and 1S, and `2.0.0.20260920102250` for 1 Pro+. Each Pilot build
selects the matching MCU and DSP for that model.
Mixing components from different releases triggers the warning.

Air-family profiles check MCU, DP and DSP. Native models 10/11 also check LUT
and OSD. Unknown models require an explicit override rather than inheriting
another model's recommendation.

Build 2960 adds a separate ROG XREAL R1 policy (identity 1003), selected only for
its exact ASUS USB identities. ASUS's stable `ASUS_R1_MCM103.104.zip`, published
2026-10-08 and inspected on 2026-10-30, supplies glasses MCU release `MCM103`,
Pilot/software `1.9.0.20260709183133`, and DSP `15.A.01.097_20250430`.
The dock's version is separate. All three components must match. R1 warnings
link to ASUS's updater, including read errors and timeouts. Native SDK startup
still uses type 6 and its existing SKU; 1003 is only a policy/UI identity.
See the [R1 evidence and package provenance](rog-xreal-r1.md#firmware-detection).
Read-only queries on physical R1 hardware still need a retest; the submitted
bundle contains no firmware response. Debug traces now retain each successfully
returned firmware component, including a mismatching value.

The warning includes the model, actual mismatching component, recommended
version, official updater link, prominent Exit button and small override text.
A read that exceeds 15 seconds also opens the warning. The override remains
disabled until the native read completes, preventing overlapping commands.
Exit works immediately, and a late response cannot resume a cancelled session.
Waiting at the warning does not expire the normal startup deadline. Duplicate
USB callbacks, normal retry controls and asynchronous AR launches cannot dismiss it.

Read failures and timeouts are classified as unverified, separately from a
confirmed version mismatch. They display **Firmware check paused**, explain that
the firmware may already be current, and offer reconnect guidance. The override
after an unsuccessful completed read is **Continue without verification**.
The entire warning updates if a late response proves a mismatch. Diagnostics
record each component before its read and include completed read durations.
The [S26 Ultra report](samsung-s26-ultra-one-pro-v025.md) confirms why a timeout
must not be presented as old or unsupported firmware: one attempt verifies all
recommended components while other attempts stall reading them.

The override is stored only in the connection session. A new connection checks
again. The SDK's deliberate MTP/USB reconfiguration remains part of the same
connection and preserves the decision for that model's USB boot/app identity
pair. A changed device during a firmware read or before an override cannot
inherit the result. Disconnecting closes the paused screen.

Validation uses the production adapter with simulated USB/native callbacks,
per-model firmware policy tests, Android runtime view checks, and a packaged DEX
audit that checks the gate precedes SKU/SDK startup. These checks do not establish
that each hardware family's firmware reader behaves identically on real glasses.
