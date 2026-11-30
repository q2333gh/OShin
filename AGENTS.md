# AGENTS.md — privacy-hardened OShin fork (`q2333gh/OShin`)

## Purpose

This repository is a **privacy-hardened fork** of [suqi8/OShin](https://github.com/suqi8/OShin) (LSPosed / ColorOS module).

Goals of this fork:

- Zero third-party analytics / ad SDKs (Umeng common / asms / uyumao / union removed)
- No remote promo carousel (`lunbo.json` / Gitee fetch removed)
- No home **今日亮点** feature carousel / Official channel promo surfaces
- No China-region launch verification gate
- No one-time **PrivacyDialog** startup gate (nothing left to consent to)
- No silent root sysfs harvesting on home load (battery details are opt-in)
- Root shell access only via an explicit command whitelist (no cpufreq / device-name write toys)
- **In-app SoftUpdate /「检查更新」fully removed** (no GitHub API, no APK download, no PAT UX, dead strings purged)
- No local MCP / `ServerSocket` control plane in this fork
- **No `INTERNET` / `ACCESS_NETWORK_STATE`** on the module app; no Coil/OkHttp remote image stack
- Contributor / author thanks kept as **plain attribution text** (no CoolApk / GitHub / QQ deep-links or remote avatars)
- Module hooks / features remain available but stay **default-off** (unchanged upstream policy)
- **Dual SIM signal stack** (`enable_dual_sim_signal_stack`, default off): minimal first-principles hook that vertically stacks status-bar mobile/signal/sim icons when a dual-SIM container is found. Public upstream source lacked the closed dual-signal implementation; this fork adds a small default-off stand-in.

Package name remains `com.suqi8.oshin` (same as upstream) — uninstalling the upstream APK may be required before installing this fork.

## Root / agent policy

- Do **not** reintroduce Umeng, ad SDKs, remote carousel feeds, Official channel / Telegram / QQ promo UI, open-ended `su -c <arbitrary string>`, MCP listeners, GitHub token paste UX, SoftUpdate, PrivacyDialog gates, remote avatars, or `INTERNET` solely for promo/update/avatar.
- Prefer PackageInstaller / system installer over root `pm install`.
- Keep new module features default-off.
- Prefer English or clear Chinese commit messages.
- Never print secret tokens in logs or commits.
- AGPL-3.0 license is retained. Author attribution on the About page is kept; Umeng / China verify requirements from upstream README are intentionally **not** retained (documented deviation).

## What was removed / neutralized

| Area | Change |
|------|--------|
| Umeng SDK | Dependencies + `UMConfigure` / `UMUnionSdk` / ads UI removed |
| `PrivacyDialog` | **Removed entirely** (no blocking startup dialog) |
| `VerifyDialog` | Neutralized (no blocking start) |
| Home carousel / ads | Gitee `lunbo.json` + Umeng native banner removed; dead carousel strings dropped |
| **今日亮点** | Home `TodayHighlightsSection` + `randomFeatures` generation removed |
| **Official channel** | Home card + About entry + `about_group` Telegram/QQ page/route removed |
| About promo | Forced QQ/CoolApk community card, donate + mikusignal website links removed; GitHub links → `q2333gh/OShin`; author thanks kept |
| Contributor cards | CoolApk / GitHub / QQ **clickable deep-links + QQ remote avatars removed**; names / CoolApk@ / Github@ / QQ@ text kept |
| Softupdate / 检查更新 | UI + settings + nav + `softupdate/` package + dead strings + `REQUEST_INSTALL_PACKAGES` removed; launch scrubs legacy `github_pat` / `auto_check_update` / `privacy` prefs |
| mikusignal docs | Status-bar clock format `UrlAction` to mikusignal.top removed |
| MCP | Not present in this fork (README claims scrubbed) |
| `executeCommand` | `AllowedRootCommand` whitelist; cpufreq + `SetDeviceName` entries removed with UI |
| Manifest | Dropped `INTERNET`, `ACCESS_NETWORK_STATE`, `READ_PHONE_STATE`, `ACCESS_WIFI_STATE`, Umeng deep-links, unused media/kill/capture/install perms; cleartext traffic disabled |
| Network / images | Coil network + OkHttp deps removed; markdown no longer uses Coil remote transformer |
| Network security | `network_security_config` cleartext denied |

## Remaining network / privacy surface

- **Module app process:** no `INTERNET`. About page still offers **user-initiated** browser opens to this fork’s GitHub / translation tree, and open-source **reference** license URLs (AGPL attribution). Those use the system browser via `ACTION_VIEW`, not in-app networking.
- **Xposed hooks:** any hook that touches HTTP runs inside the **target app process** and relies on that app’s permissions (e.g. `com.oplus.ota`). The module APK does not need `INTERNET` for hooks. Features stay **default-off**.
- Local prefs / root whitelist / package queries remain for module configuration (no phone-home).

## Build locally

Requires JDK 21, Android SDK (compileSdk as in `app/build.gradle.kts`), NDK/CMake as upstream.

```bash
./gradlew :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/`.

## CI / CD (dev pipeline)

Workflow: `.github/workflows/build-debug-release.yml`

- Name: **Hardened Debug APK Release**
- Triggers: `workflow_dispatch` and `push` to `master` (markdown-only paths ignored)
- Builds `assembleDebug` and publishes a GitHub Release with the debug APK

Ship hardening work on a feature branch, then merge to `master` so CI produces a Release artifact.
