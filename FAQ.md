# Launch-On-Boot — FAQ

[Česky](README.cs.md) · [English README](README.md) · [FAQ česky](FAQ.cs.md) · [FAQ по-русски](FAQ.ru.md)

## How do I set an app to launch automatically after Android TV starts or reboots?

Install Launch-On-Boot, enable auto-start, choose an installed app, tap **Test**, and restart the device. Behavior depends on the firmware and on Android TV background-launch restrictions.

On Android 14 / Google TV, also grant the “Display over other apps” permission (`SYSTEM_ALERT_WINDOW`). Many TV devices have no settings screen for this; it can be granted with ADB `appops`.

## How do I launch an app automatically when Android TV wakes from sleep?

Launch-On-Boot has a setting for launch on wake. Turn it on and try it on your device. Some firmware limits or blocks this.

## Can I automatically open an IPTV player or the Live Channels / TV app?

If the app is installed and appears in the picker, you can select it. Launch-On-Boot also has an option for Live Channels / the TV app. Whether it actually starts depends on that app and on the device.

## Does this fork work on Google TV?

The project targets Android TV. It may work on some Google TV devices, but compatibility is not guaranteed. Test it on your model. On Android 14, `SYSTEM_ALERT_WINDOW` (via ADB `appops` if needed) is important.

## Why is auto-start not working?

Check that auto-start is enabled, that an app is selected, and that the **Test** button works. Then check background-launch and battery restrictions on the firmware. Some devices block auto-start after reboot or wake. On Android 14, confirm that `SYSTEM_ALERT_WINDOW` is granted.

## How does this fork differ from the original Launch-On-Boot?

This fork adds English (default) and Czech UI translations, keeps the Russian resources, and includes Android 14 / Google TV fixes (persistent foreground service, exported flags, more reliable launches after boot and wake). Origin: [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot) -> [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) -> [amartinek77/Launch-On-Boot](https://github.com/amartinek77/Launch-On-Boot).
