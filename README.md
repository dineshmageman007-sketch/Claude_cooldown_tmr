# Claude Cooldown

A tiny, offline Android app to track Claude account token cooldowns. Tick an account when you run out of tokens—it starts a 6-hour timer, shows the full account name without cutting it off, sends an alert notification when it resets, and automatically unticks it after 6 hours.

## How to Get the APK (GitHub Actions)

1. Push this `ClaudeCooldown` folder to a GitHub repository.
2. Open the **Actions** tab in your GitHub repo.
3. Click the latest **Build APK** workflow run.
4. Download **ClaudeCooldown-apk** from the **Artifacts** section at the bottom, unzip it, and install `app-debug.apk` on your Android phone.
   - If you push a tag like `v1.0.0` (`git tag v1.0.0 && git push origin v1.0.0`), GitHub Actions also attaches the APK to a **Release**.

## How to Use

1. Tap **+** to add a Claude account (e.g., `dinesh007ro...@gmail.com`). Long names wrap across lines so the full name is always visible.
2. When you run out of tokens on an account, tap it (or its checkbox) to tick it.
3. It shows the remaining time (`5h 59m left`) and the exact clock time it will be ready.
4. After **6 hours**, you get a notification alert and the account automatically unticks.
5. Tap a ticked account again if you want to untick it early. Use the edit/delete icons on a row to rename or remove an account.

## How to Develop & Test

- **Headless structure check** (Windows `cmd`):
  ```cmd
  python tools\verify_project.py
  ```
- **Unit tests & APK build** (with Android SDK + Gradle installed):
  ```cmd
  gradle testDebugUnitTest assembleDebug
  ```

## Docs

- `progress.md` — Project state, design rules, architecture map, and milestone history.
