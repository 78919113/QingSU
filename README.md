# QingSU

QingSU （小晴， "clear sky after rain") is a personal fork of
[KernelSU](https://github.com/tiann/KernelSU), the kernel-based root solution
for Android. It is licensed under the **GPLv3**, same as upstream; all upstream
copyright and attribution remain intact. QingSU is not affiliated with or
endorsed by the KernelSU project.

## Status

- **Brand v1**: renamed manager (`QingSU`, package `com.qingsu.manager`),
  new launcher/splash icon (sun rising over a cloud), sky-blue default theme
  color, rebranded home/about/support/uninstall strings (English and
  Simplified Chinese; other locales still say KernelSU for now).
- Kernel, `ksud`, module system and internal names are intentionally
  unchanged: Kotlin package `me.weishu.kernelsu`, JNI/kernel symbols,
  `/data/adb/ksu` paths and the `kernelsu.ko` file name stay as upstream so
  modules keep working and upstream changes stay easy to merge.
- **Not yet tested on a real device.** Compilation is verified by CI only.
- The manager's built-in update check is disabled until this fork has its own
  release repository (it previously queried upstream KernelSU releases, which
  would offer the upstream manager as an "update").

> ⚠️ **Before flashing anything, back up your stock `init_boot` (or `boot`)
> image** and make sure you know how to restore it from fastboot. A bad LKM
> or a mismatched manager can leave you without root or, in the worst case,
> in a bootloop. Only flash builds whose manager and LKM came from the same
> CI run.

## How CI builds it

Pushing to `qingsu-brand` (or `main`/`dev`), or opening a pull request,
runs `.github/workflows/build-manager.yml`, which builds:

1. **LKM** (`kernelsu.ko` for each GKI KMI) via `build-lkm.yml` → `ddk-lkm.yml`
2. **ksud** for arm64 / x86_64 / riscv64, with the LKM packed in
3. **Manager APK**, repacked with ksud and signed; download the `manager`
   artifact from the workflow run

Pull-request builds use a throwaway key and the package name
`com.qingsu.manager.pr` ("QingSU PR"), so they can coexist with a release
install. Release builds use `com.qingsu.manager`.

## Signing: the part that must match

The kernel only recognizes the manager APK whose **package name** and
**signing-certificate size + SHA-256 hash** match what was compiled into the
LKM (`KSU_PACKAGE_NAME`, `KSU_EXPECTED_SIZE`, `KSU_EXPECTED_HASH` in
`kernel/Kbuild`). Upstream hardcodes its own certificate there, so a fork
signed with a different key would never be recognized as manager.

In this fork, CI does it for you: the `generate-key` job in
`build-manager.yml` decodes your release keystore from secrets, exports the
certificate with `keytool -exportcert`, computes its size and SHA-256, and
passes `package_name` / `expected_size` / `expected_hash` into the LKM build.
The manager APK is then signed with the same keystore, so the pair matches.

If the secrets are missing, CI prints a warning and the LKM falls back to a
placeholder (the upstream certificate hash, kept in `kernel/Kbuild` only so
the tree still compiles standalone, with a loud build warning). Such an LKM
will **not** recognize your manager — don't flash it expecting root.

### Secrets you must create

In your GitHub repo: **Settings → Secrets and variables → Actions**, add:

| Secret | Value |
| --- | --- |
| `KEYSTORE` | Base64 of your release keystore file (one line) |
| `KEYSTORE_PASSWORD` | Keystore (store) password |
| `KEY_ALIAS` | Key alias inside the keystore |
| `KEY_PASSWORD` | Key password (for PKCS12 keystores this must equal the store password) |

Create a keystore once and **back it up offline** — losing it means you can
never update the manager or build a matching LKM again:

```bash
keytool -genkeypair -alias qingsu -keyalg RSA -keysize 4096 \
  -validity 10000 -keystore qingsu-release.jks
base64 -w 0 qingsu-release.jks   # paste this as the KEYSTORE secret
```

Never commit the keystore or any password to the repository.

## Renaming / repackaging

The brand name is tentative and kept easy to change. To rename the fork or
change the package name, update all of these together, then rebuild manager
**and** LKM from the same CI run (an old LKM will not recognize a manager
with a new package name):

- `manager/app/build.gradle.kts` — `defaultManagerName` /
  `defaultManagerPackageName` (plain `./gradlew assembleRelease` uses these;
  `-PKSU_NAME=` / `-PKSU_PACKAGE_NAME=` still override)
- `kernel/Kbuild` — `KSU_PACKAGE_NAME` defaults (release + `.pr`)
- `userspace/ksud/build.rs` — default `KSU_PACKAGE_NAME`
- `.github/workflows/build-manager.yml` — "Determine manager package name" step
- `.github/workflows/ksud.yml` — `KSU_PACKAGE_NAME` export
- User-visible strings in `manager/app/src/main/res/values/strings.xml` and
  `values-zh-rCN/strings.xml`, icon vectors in `res/drawable/ic_launcher_*.xml`,
  brand color `qingSuBrandKeyColor` in `ui/theme/Colors.kt`

## Upstream

KernelSU by [tiann](https://github.com/tiann) and contributors:
<https://github.com/tiann/KernelSU> · <https://kernelsu.org>

QingSU keeps the upstream module ecosystem (module registry, templates and
WebUI) pointing at upstream services for compatibility.
