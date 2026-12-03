# Launch-On-Boot — Android TV app auto-start

[Česky](README.cs.md) · [English](#) · [FAQ](FAQ.md)

> Fork of the Russian-language variant [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) (originally [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot)). All credit for the app belongs to the original authors; this fork only adds translations and Android 14 fixes.

**Launch-On-Boot** is a free Android TV utility that can automatically open a selected installed application when the device boots. It is useful for TV boxes, media players, kiosk-style installations, and digital signage, where you want an app to open after startup instead of choosing it from the home screen.

![Launch on Boot](promo/banner2.png)

## Origin

ITVlab/Launch-On-Boot -> d-p4d-67/Launch-On-Boot -> amartinek77/Launch-On-Boot (this fork)

This repository is a fork of [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) (the Russian-language variant, MIT, `targetSdk 34`), which itself is a fork of [jeff2900/Launch-On-Boot](https://github.com/jeff2900/Launch-On-Boot), based on the original [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot). The [MIT license](LICENSE) is unchanged. Credit belongs to the upstream contributors.

## Changes in this fork

- Default UI language is English (`res/values/strings.xml`). Russian is kept in `res/values-ru/`. A Czech translation was added in `res/values-cs/`.
- Documentation is in English ([README.md](README.md)) and Czech ([README.cs.md](README.cs.md)), including Czech versions of the promo images in `screenshots/`.
- Adjustments for Android 14 / Google TV (API 34), including a persistent special-use foreground service (the upstream `shortService` type is limited to about three minutes), correct exported flags, dynamic registration of wake/screensaver broadcasts, and more reliable background activity launches when `SYSTEM_ALERT_WINDOW` is granted.
- Hardcoded layout labels were moved into string resources.
- No GitHub Release is published from this fork yet.

**Compatibility note:** Automatic background launching depends on device firmware, Android version, vendor policies, and power management. On Google TV / Android 14, grant “Display over other apps” (`SYSTEM_ALERT_WINDOW`) — for example with ADB `appops` — or the target app may not start from the background.

## Features

- Automatically launch a selected app after Android TV boot or restart.
- Optional launch when the device wakes from sleep, subject to device restrictions.
- Select TV/Leanback-compatible apps.
- Support for launching the Live Channels / TV app.
- Test the selected app from the interface.
- Wait for internet before launching (1.4.2, **Internet check settings** button; on by default): the app is started once the network has validated internet access (`NET_CAPABILITY_VALIDATED`). Options: check timeout (10/30/60/120 s or custom, default 60 s); what to do when the check fails — launch anyway (default), launch nothing, or retry every X seconds up to N times and then launch / not launch; optional start delay after internet is OK; optional short on-screen message about the result. Uses only `ACCESS_NETWORK_STATE`, no `INTERNET` permission.
- English, Czech, and Russian UI.

## How to automatically launch an app when Android TV starts

1. Install the APK on your TV device. Sideloading may require allowing installations from the selected source.
2. Open **Launch on Boot**.
3. Grant the “Display over other apps” permission if the device offers that screen (otherwise grant it over ADB, for example `appops`).
4. Enable automatic launch.
5. Select the app you want to launch on boot.
6. Optionally enable launch after wake-up.
7. Use the test button, then restart your device to verify behavior.

Build parameters: `minSdk 21`, `targetSdk 34`, version `1.4.1`. These SDK values do not imply that all Android phones, TV boxes, or Google TV devices are supported.

## Screenshots

![Main screen](promo/LaunchOnBoot-1.png)

![App picker](promo/LaunchOnBoot-2.png)

Czech-language screenshots are in the [Czech README](README.cs.md).

## FAQ and troubleshooting

See [FAQ.md](FAQ.md) (English) and [FAQ.cs.md](FAQ.cs.md) (Czech), including:

- How to start an app automatically after Android TV reboot
- Starting an app when Android TV wakes up
- Whether the app works on Google TV
- Why auto-start might fail on some devices

## License and credits

[MIT license](LICENSE). See the Origin section above.
