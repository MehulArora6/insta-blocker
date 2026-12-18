# InstaBlock

An Android app for the Motorola Edge 60 Fusion (works on any Android 8+ phone) that:

- **Blocks the Instagram app**: if it opens, you're sent to the home screen and asked to uninstall it.
- **Blocks installing Instagram**: the Play Store page for Instagram (with an Install/Update button) is closed immediately. If Instagram gets installed some other way (an APK file, another store), the uninstall screen pops up right away.
- **Blocks instagram.com** in Chrome, Firefox, Edge, Brave, Opera, DuckDuckGo, Samsung Internet and any other browser on the phone. Play Store's website page for Instagram is blocked too.

Nothing leaves your phone. The app has no internet permission.

## Build the APK

### Option A: GitHub (no Android Studio needed)
1. On a computer, unzip this folder.
2. Make a new **private** repository on github.com.
3. On the empty repo page click **uploading an existing file**, then drag **everything inside** the `InstaBlock` folder (including the hidden `.github` folder) into the page and commit.
   - On Mac, press Cmd+Shift+. in Finder to see the `.github` folder; on Windows, turn on View → Hidden items.
4. Open the **Actions** tab. The "Build APK" run takes about 3 minutes.
5. Open the finished run, download **InstaBlock-apk** (a zip), and unzip it to get `app-debug.apk`.

### Option B: Android Studio
1. Open the `InstaBlock` folder in Android Studio and let Gradle sync (accept if it offers to set up the Gradle wrapper).
2. **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
3. The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Install and turn on (on the Motorola)
1. Copy `app-debug.apk` to the phone and open it. Allow "Install unknown apps" for your file manager or browser when asked.
2. Open **InstaBlock** and follow the steps on screen:
   1. **Turn on the blocker**: Accessibility → Downloaded apps → InstaBlock → On → Allow.
      - If the switch is greyed out ("Restricted setting"), tap step 2 in the app: App info → ⋮ (top-right) → **Allow restricted settings**, then try again.
   2. **Make it harder to uninstall** (optional): turns on Device admin, so the app can't be uninstalled until that's switched off first.
   3. **Keep it running**: allows the app to ignore battery optimisation so Motorola's battery saver doesn't stop it.
3. Status at the top should show all ✅.

## Good to know
- It's a self-control tool, not a parental lock: you can still turn it off in Accessibility settings. Device admin adds a step to removing it.
- On the Play Store, pages where "Instagram" is the developer name (e.g. Threads, Edits) may also be closed.
- To block more sites or apps, edit the lists at the top of `Blocklist.java`.
