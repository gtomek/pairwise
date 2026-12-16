# Screenshot capture notes

These are the commands and settings used to produce the images in this directory. They are kept
here so the shots can be regenerated after UI changes. Only the two widget shots are manual.

Phones are captured at full resolution and downscaled to 540 px wide with
`sips --resampleWidth 540`; each PNG is kept under ~250 KB. When a gradient wallpaper pushes a
shot over that budget, quantize it to a 256-colour palette with ffmpeg (`palettegen` +
`paletteuse`) after resampling.

## Android

Use an emulator or a device you are happy to show, and make the status bar deterministic with
SystemUI demo mode:

```bash
adb -s emulator-5554 shell settings put global sysui_demo_allowed 1
adb -s emulator-5554 shell am broadcast -a com.android.systemui.demo -e command enter
adb -s emulator-5554 shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0941
adb -s emulator-5554 shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false
adb -s emulator-5554 shell am broadcast -a com.android.systemui.demo -e command network -e wifi hide
adb -s emulator-5554 shell am broadcast -a com.android.systemui.demo -e command network -e mobile show -e datatype lte -e level 4
adb -s emulator-5554 shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false
for s in window_animation_scale transition_animation_scale animator_duration_scale; do
  adb -s emulator-5554 shell settings put global $s 0
done
```

Install a release build rather than a debug build: it is minified, starts faster, and does not
show the debug banner. The release APK is unsigned by default, so sign it with the debug
keystore for local use;

```bash
./gradlew :androidApp:assembleRelease
~/Library/Android/sdk/build-tools/36.0.0/apksigner sign \
  --ks ~/.android/debug.keystore --ks-pass pass:android --key-pass pass:android \
  --ks-key-alias androiddebugkey \
  --out /tmp/pairwise-release-signed.apk \
  androidApp/build/outputs/apk/release/androidApp-release-unsigned.apk
adb -s emulator-5554 install /tmp/pairwise-release-signed.apk
adb -s emulator-5554 shell am start -n uk.org.tomek.pairwise/.MainActivity
```

Then capture each screen with `adb exec-out screencap -p`:

| File | Screen |
|---|---|
| `android-rates.png` | Rates board, light theme, default pair |
| `android-dark.png` | Rates board in dark theme after `adb shell cmd uimode night yes`, or by tapping the theme toggle when no manual choice is saved |
| `android-detail.png` | Detail screen for EUR → USD with the 3M range selected |
| `android-convert.png` | Detail screen scrolled to the converter, with the data table expanded |
| `android-sheet.png` | Pair sheet open from the pair pill in the top bar |

The home-screen widget shot (`android-widget.png`) is manual: long-press the home screen, add
the Pairwise widget, pick a pair and appearance, add two more configured as 1×1 mini widgets
(one light and one dark), resize the wide one to the regular layout, and screencap the home
screen. The 2×2+ layout shows the 7D sparkline stretched through the available space; enable the
7D change toggle in widget configuration to show the weekly delta instead of the previous-day
default.

```bash
adb -s emulator-5554 exec-out screencap -p > android-rates.png
```

## iOS

```bash
xcrun simctl boot "iPhone 18 Pro"
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug \
  -sdk iphonesimulator -destination 'platform=iOS Simulator,name=iPhone 18 Pro' \
  CODE_SIGNING_ALLOWED=NO build
xcrun simctl install booted ~/Library/Developer/Xcode/DerivedData/iosApp-*/Build/Products/Debug-iphonesimulator/Pairwise.app
xcrun simctl launch booted uk.org.tomek.pairwise.Pairwise
xcrun simctl status_bar booted override --time "9:41" --batteryState charged --batteryLevel 100 \
  --wifiBars 3 --cellularBars 4
xcrun simctl io booted screenshot ios-rates.png
```

If a "Open in Pairwise?" sheet appears over the app, restart SpringBoard with
`xcrun simctl spawn booted launchctl kickstart -k system/com.apple.SpringBoard`, relaunch the
app, and set the status bar override again.

The widget shot (`ios-widget.png`) is manual: from the home screen, long-press, choose Edit →
Add Widget, pick Pairwise, and add one small and one medium widget, then capture the home
screen with `xcrun simctl io booted screenshot ios-widget.png`. Add the widgets from the
gallery rather than injecting them into `IconState.plist`; injected widgets have no AppIntent
configuration and stay on the placeholder. For the lock-screen rectangular and circular
widgets, edit the lock screen and add Pairwise to both accessory slots.

## Desktop

```bash
./gradlew :desktopApp:run
```

Resize the window until it is at least 840 dp wide so the expanded two-pane layout is used.
`screen recording` permission is required for `screencapture`, so on a machine without it the
window is captured from inside the app instead: temporarily render the window's
`org.jetbrains.skiko.SkiaLayer` to a PNG after the rates have loaded, using
`Image.makeFromBitmap(layer.screenshot()).encodeToData(EncodedImageFormat.PNG)`, then revert
the temporary code.

## Web

```bash
./gradlew :webApp:wasmJsBrowserDevelopmentRun
```

Headless Chrome drops some text runs in the Compose Wasm canvas, so the published shot comes
from a normal Chrome window driven over the DevTools protocol:

```bash
"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" \
  --remote-debugging-port=9222 --user-data-dir=/tmp/chrome-cdp \
  --window-size=1440,900 --app=http://localhost:8080/ &
```

Then capture with `Page.captureScreenshot` once the rates have loaded, downscale the shot to
1000 px wide (1440×867 viewport → 1000×602). If labels are missing,
toggle `Emulation.setEmulatedMedia` `prefers-color-scheme` dark → light to force a full repaint
before capturing.
