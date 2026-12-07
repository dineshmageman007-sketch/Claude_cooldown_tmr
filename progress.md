# ClaudeCooldown - progress log (READ THIS FIRST when resuming)

Last updated: 2026-12-07 (milestone 2)

## CURRENT STATE
- Fixed `.github/workflows/build.yml`: removed `android-actions/setup-android@v3` (which failed on `ubuntu-26.04` with `Warning: Failed to find package 'tools'`) and replaced it with direct Android SDK license acceptance using the pre-installed `$ANDROID_HOME/cmdline-tools/*/bin/sdkmanager`.
- Verified in sandbox: project structure, `tools/verify_project.py` headless checks, and `progress.zip` packaging.
- NOT tested in sandbox: Gradle compilation / APK build (no Android SDK or Gradle in sandbox) and real-device behavior (6-hour alarm, Doze mode, notification permission flow).

## DESIGN RULES
- **Who & Problem**: Single user managing multiple Claude accounts; marks an account the moment tokens run out, sees cooldown status at a glance, avoids logging into exhausted accounts, and gets notified after 6 hours.
- **Main Screen**: Only the most frequent actions are one-tap on the main screen: tap an account row/checkbox to start or cancel its 6-hour cooldown, and tap `+` to add an account. Rare actions (edit name, delete) sit behind small row icons.
- **Full Name Visibility**: Account names/emails MUST never truncate or ellipsize (`dinesh007ro......com`). Always wrap across multiple lines (`maxLines = Int.MAX_VALUE`).
- **Main User Flows**:
  1. Add account: tap `+`, enter full account name/email, save.
  2. Run out of tokens: tap account/checkbox -> marks ticked, starts 6h timer, schedules exact notification.
  3. Account resets: after 6 hours, `ResetAlarmReceiver` fires high-priority notification with full account name; opening the app auto-unticks any expired accounts.
  4. Manual reset: tap a ticked account again to untick early and cancel its alarm.
- **Error & Edge-Case Handling**: Blank names are rejected; empty state shows a helpful prompt; denied notification permission shows an inline banner with a button to grant it; rebooting reschedules active alarms via `BootReceiver`.
- **Safety**: 100% offline local app (`SharedPreferences`), zero network permissions, no external servers or secrets.
- **Naming Consistency**: App name shown to user is `Claude Cooldown`; internal package ID is `com.dinesh.claudecooldown` (never rename internal IDs).

## DECISIONS
- **Language / UI**: Kotlin + Jetpack Compose (Material 3) for a minimal, modern Android APK.
- **Cooldown Duration**: Fixed 6 hours (`21,600,000` ms) per user request.
- **Scheduling**: `AlarmManager` (`setExactAndAllowWhileIdle` with `setAndAllowWhileIdle` fallback) + `BootReceiver` for reliable 6-hour alerts even when the app is closed.
- **Persistence**: Local `SharedPreferences` with `org.json` (no Room/SQLite overhead).
- **CI Build**: GitHub Actions (`.github/workflows/build.yml`) using pre-installed `$ANDROID_HOME` + `gradle/actions/setup-gradle@v4` (Gradle 8.11.1).

## RULES / DO NOT BREAK
- Never truncate or ellipsize account names in the list (`maxLines = Int.MAX_VALUE`, no `TextOverflow.Ellipsis`).
- Never change `applicationId` (`com.dinesh.claudecooldown`) or `SharedPreferences` keys (`claude_cooldown_prefs`, `accounts_json`) so existing user data and app updates do not break.
- Do not use `android-actions/setup-android@v3` on `ubuntu-latest` (`ubuntu-26.04`) because it tries to install the deprecated `tools` SDK package.
- Keep `progress.md` ONLY at the project root (`ClaudeCooldown/progress.md`).
- Keep `.github/workflows/build.yml` building the APK on every push and creating a Release on `v*` tags.

## MAP
- `README.md` — What the app does, how to get the APK from GitHub Actions, how to use and test it.
- `progress.md` — This resume and design log.
- `.gitignore` — Ignores Gradle/Android build outputs, IDE files, and local keystores.
- `.github/workflows/build.yml` — GitHub Actions workflow that runs unit tests and builds `app-debug.apk`.
- `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties` — Root Gradle configuration.
- `app/build.gradle.kts`, `app/proguard-rules.pro` — Android module config (SDK 35, minSdk 24, Compose).
- `app/src/main/AndroidManifest.xml` — Permissions (`POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`) and receivers.
- `app/src/main/java/com/dinesh/claudecooldown/MainActivity.kt` — Compose UI, live countdown ticker, permission handling.
- `app/src/main/java/com/dinesh/claudecooldown/AccountModel.kt` — Account data model, 6-hour reset logic, time formatting.
- `app/src/main/java/com/dinesh/claudecooldown/AccountStorage.kt` — `SharedPreferences` JSON persistence.
- `app/src/main/java/com/dinesh/claudecooldown/CooldownScheduler.kt` — `AlarmManager` scheduling & cancellation.
- `app/src/main/java/com/dinesh/claudecooldown/NotificationHelper.kt` — Notification channel creation and alert posting.
- `app/src/main/java/com/dinesh/claudecooldown/ResetAlarmReceiver.kt` — Fires notification at 6-hour mark and updates storage.
- `app/src/main/java/com/dinesh/claudecooldown/BootReceiver.kt` — Reschedules pending alarms after device reboot.
- `app/src/main/res/...` — App strings, theme, and adaptive launcher icon XMLs.
- `app/src/test/java/com/dinesh/claudecooldown/CooldownLogicTest.kt` — JUnit tests for 6-hour reset and formatting logic.
- `tools/verify_project.py` — Headless sandbox verification script.

## TESTS
- Headless structure check: `python3 tools/verify_project.py`
- Android unit tests (via GitHub Actions or local Android SDK): `gradle testDebugUnitTest`

## WORKFLOW + PREFS
- User works on Windows (cmd-style instructions, never PowerShell-only).
- Code lives in a GitHub repo; user builds/downloads the APK from GitHub Actions artifacts (or Releases on `v*` tags).
- Deliveries must always include `progress.zip` (with `ClaudeCooldown/` as the single top-level folder) and `progress.md`.

## REMAINING WORK
1. Push updated `ClaudeCooldown/` to GitHub and verify `.github/workflows/build.yml` builds `app-debug.apk` cleanly.
2. Install the APK on Android device and verify long account names, 6-hour countdown, and reset notification.

---

# HISTORY
- **2026-12-07 (milestone 2)**: Fixed `.github/workflows/build.yml` failure (`Warning: Failed to find package 'tools'`) by removing `android-actions/setup-android@v3` and accepting licenses directly against pre-installed `$ANDROID_HOME`.
- **2026-12-07 (milestone 1)**: Created `ClaudeCooldown` Android project from scratch (Kotlin + Compose + AlarmManager + BootReceiver + GitHub Actions CI + unit tests + `verify_project.py`). Verified file structure in sandbox; APK build and device testing pending on GitHub Actions / device.
