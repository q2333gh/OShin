# AGENTS.md — privacy-hardened OShin fork (`q2333gh/OShin`)

## Purpose

This repository is a **privacy-hardened fork** of [suqi8/OShin](https://github.com/suqi8/OShin) (LSPosed / ColorOS module).

Goals of this fork:

- Zero third-party analytics / ad SDKs (Umeng common / asms / uyumao / union removed)
- No remote promo carousel (`lunbo.json` / Gitee fetch removed)
- No China-region launch verification gate
- No silent root sysfs harvesting on home load (battery details are opt-in)
- Root shell access only via an explicit command whitelist (no cpufreq / device-name write toys)
- Soft-update points at `q2333gh/OShin` Releases; auto-check defaults **OFF**; no GitHub PAT stored in prefs
- No local MCP / `ServerSocket` control plane in this fork
- Module hooks / features remain available but stay **default-off** (unchanged upstream policy)

Package name remains `com.suqi8.oshin` (same as upstream) — uninstalling the upstream APK may be required before installing this fork.

## Root / agent policy

- Do **not** reintroduce Umeng, ad SDKs, remote carousel feeds, open-ended `su -c <arbitrary string>`, MCP listeners, or GitHub token paste UX.
- Prefer PackageInstaller / system installer over root `pm install`.
- Keep new module features default-off.
- Prefer English or clear Chinese commit messages.
- Never print secret tokens in logs or commits.
- AGPL-3.0 license is retained. Author attribution on the About page is kept; Umeng / China verify requirements from upstream README are intentionally **not** retained (documented deviation).

## What was removed / neutralized

| Area | Change |
|------|--------|
| Umeng SDK | Dependencies + `UMConfigure` / `UMUnionSdk` / ads UI removed |
| `PrivacyDialog` | Consent UI kept; telemetry claims rewritten; no LSPosed/`su` harvest |
| `VerifyDialog` | Neutralized (no blocking start) |
| Home carousel / ads | Gitee `lunbo.json` + Umeng native banner removed; dead carousel strings dropped |
| About promo | Forced QQ/CoolApk community card, donate + mikusignal website links removed; GitHub links → `q2333gh/OShin`; author thanks kept |
| Softupdate | Repos → `q2333gh/OShin`; auto-check default OFF; GitHub PAT storage UX removed (legacy `github_pat` cleared on launch) |
| MCP | Not present in this fork (README claims scrubbed) |
| `executeCommand` | `AllowedRootCommand` whitelist; cpufreq + `SetDeviceName` entries removed with UI |
| Manifest | Dropped `READ_PHONE_STATE`, `ACCESS_WIFI_STATE`, Umeng deep-links, unused `KILL_BACKGROUND_PROCESSES` / `DETECT_SCREEN_CAPTURE` / `READ_MEDIA_VIDEO` / `READ_MEDIA_AUDIO`; cleartext traffic disabled |
| Network | `network_security_config` cleartext denied |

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
