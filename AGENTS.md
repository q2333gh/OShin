# AGENTS.md — privacy-hardened OShin fork (`q2333gh/OShin`)

## Purpose

This repository is a **privacy-hardened fork** of [suqi8/OShin](https://github.com/suqi8/OShin) (LSPosed / ColorOS module).

Goals of this fork:

- Zero third-party analytics / ad SDKs (Umeng common / asms / uyumao / union removed)
- No remote promo carousel (`lunbo.json` / Gitee fetch removed)
- No China-region launch verification gate
- No silent root sysfs harvesting on home load (battery details are opt-in)
- Root shell access only via an explicit command whitelist
- Soft-update points at `q2333gh/OShin` Releases; auto-check defaults **OFF**
- Module hooks / features remain available but stay **default-off** (unchanged upstream policy)

Package name remains `com.suqi8.oshin` (same as upstream) — uninstalling the upstream APK may be required before installing this fork.

## Root / agent policy

- Do **not** reintroduce Umeng, ad SDKs, remote carousel feeds, or open-ended `su -c <arbitrary string>`.
- Prefer PackageInstaller / system installer over root `pm install`.
- Keep new module features default-off.
- Prefer English or clear Chinese commit messages.
- Never print secret tokens in logs or commits.
- AGPL-3.0 license is retained. Author attribution on the About page is kept; Umeng / China verify requirements from upstream README are intentionally **not** retained (documented deviation).

## What was removed / neutralized

| Area | Change |
|------|--------|
| Umeng SDK | Dependencies + `UMConfigure` / `UMUnionSdk` / ads UI removed |
| `PrivacyDialog` | Consent UI kept; telemetry + LSPosed version `su` harvest removed |
| `VerifyDialog` | Neutralized (no blocking start) |
| Home carousel / ads | Gitee `lunbo.json` + Umeng native banner removed |
| `executeCommand` | Replaced with `AllowedRootCommand` whitelist |
| Auto update check | Pref `auto_check_update` default `false` |
| Manifest | `READ_PHONE_STATE`, `ACCESS_WIFI_STATE`, Umeng deep-link schemes removed |
| Softupdate repos | `suqi8/*` → `q2333gh/OShin` |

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
