# Launch-On-Boot — Android TV app auto-start

[Česky](README.cs.md) · [English](#) · [FAQ](FAQ.md)

> Fork of the Russian-language variant [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) (originally [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot)). All credit for the app belongs to the original authors; this fork only adds translations and Android 14 fixes.

**Launch-On-Boot** is a free Android TV utility that can automatically open a selected installed application when the device boots. It is useful for TV boxes, media players, kiosk-style installations, and digital signage, where you want an app to open after startup instead of choosing it from the home screen.

This repository is Aleš Martinek's public fork (`amartinek77/Launch-On-Boot`). The current app version is **1.4.5** (`versionCode` 146). The APK is not published as a GitHub Release yet; there is no release download link here.

![Launch on Boot](promo/banner2.png)

## Origin

ITVlab/Launch-On-Boot -> d-p4d-67/Launch-On-Boot -> amartinek77/Launch-On-Boot (this fork)

This repository is a fork of [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) (the Russian-language variant, MIT, `targetSdk 34`), which itself is a fork of [jeff2900/Launch-On-Boot](https://github.com/jeff2900/Launch-On-Boot), based on the original [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot). The [MIT license](LICENSE) is unchanged. Credit belongs to the upstream contributors.

## What's new in this fork

- **English and Czech translations.** The default UI language is English (`res/values/strings.xml`). A Czech translation was added in `res/values-cs/`. Russian is kept in `res/values-ru/`. Documentation is in English ([README.md](README.md)) and Czech ([README.cs.md](README.cs.md)), including Czech versions of the promo images in `screenshots/`.
- **Android 14 / Google TV (API 34) fixes:** a persistent special-use foreground service (the upstream `shortService` type is limited to about three minutes), correct `exported` flags, dynamic registration of wake/screensaver broadcasts, and more reliable background activity launches when `SYSTEM_ALERT_WINDOW` is granted.
- **Internet check before launch (version 1.4.2):** optional wait for a *validated* internet connection (`NET_CAPABILITY_VALIDATED`) before starting the selected app. Configurable timeout (default 60 s, left/right on the D-pad in steps of 5 s); action when the check fails — launch anyway (default), launch nothing, or retry every X seconds up to N times and then launch or not launch; optional start delay after the network is OK; optional short on-screen Toast about the result. Uses only the `ACCESS_NETWORK_STATE` permission (no `INTERNET` permission).
- Hardcoded layout labels were moved into string resources.
- Current version: **1.4.5** (`versionCode` 146). No GitHub Release is published from this fork yet.
- **1.4.3 — TV remote focus:** buttons and settings rows use a high-contrast focused state (bright background and a thick border) so the selected control is obvious on a D-pad.
- **1.4.4:** focus no longer scales (which clipped text at the screen edge). Numeric values (timeout, retry delay, retry count, start delay) are edited with the D-pad: left decreases, right increases (hold to repeat); up/down moves between **OK** and **Cancel**. There are no presets.
- **1.4.5:** the credit text under the banner now describes this fork (derived from Interactive TV Lab via d-p4d-67, modified by Jubilant.cz) instead of attributing the app solely to Interactive TV Lab.

## Features

- Automatically launch a selected app after Android TV boot or restart.
- Optional launch when the device wakes from sleep, subject to device restrictions.
- Select TV/Leanback-compatible apps.
- Support for launching the Live Channels / TV app.
- Test the selected app from the interface.
- Wait for internet before launching (button **Internet check settings**; on by default). See above for timeout, retry, failure action, start delay, and Toast options.
- English, Czech, and Russian UI.

## Installation (ADB)

These commands assume a connected Android TV / Google TV device with USB or network debugging enabled (`adb devices` lists it). The APK is built locally; it is **not** attached to a GitHub Release.

1. Install or upgrade without removing existing settings:

   ```bash
   adb install -r Launch-On-Boot-1.4.5-amartinek77-release.apk
   ```

2. Grant the “Display over other apps” permission. Many TV devices have no settings screen for this:

   ```bash
   adb shell appops set news.androidtv.launchonboot SYSTEM_ALERT_WINDOW allow
   ```

3. **Open Launch on Boot once manually** after install. Enable automatic launch, select the target app, and optionally configure wake-up and the internet check.

4. Recommended: exempt the app from battery optimization / Doze, so the wait-for-internet service is less likely to be killed:

   ```bash
   adb shell dumpsys deviceidle whitelist +news.androidtv.launchonboot
   ```

5. Restart the device and confirm that the selected app starts.

Build parameters: `minSdk 21`, `targetSdk 34`, version `1.4.5` (`versionCode` 146). These SDK values do not imply that all phones, TV boxes, or Google TV devices are supported.

### Uninstall

```bash
adb uninstall news.androidtv.launchonboot
```

## Known limitations

- Automatic background launching depends on device firmware, Android version, vendor policies, and power management. On Google TV / Android 14, the overlay permission (`SYSTEM_ALERT_WINDOW`) is typically required, or the target app may not start from the background.
- Launch after wake-up is optional and depends on the firmware; some devices limit or block it.
- Version **1.4.1** was tested on a Skyworth HY4600_Strong (Amlogic, Google TV, Android 14) with the Oneplay app after boot. The new **1.4.2** internet-check options have not yet been verified on a device.

## Screenshots

![Main screen](promo/LaunchOnBoot-1.png)

![App picker](promo/LaunchOnBoot-2.png)

Czech-language screenshots are in the [Czech README](README.cs.md).

## FAQ and troubleshooting

See [FAQ.md](FAQ.md) (English) and [FAQ.cs.md](FAQ.cs.md) (Czech), including:

- How to start an app automatically after Android TV reboot
- Starting an app when Android TV wakes up
- Waiting for internet before launch
- Whether the app works on Google TV
- Why auto-start might fail on some devices

## License and credits

[MIT license](LICENSE). See the Origin section above.
