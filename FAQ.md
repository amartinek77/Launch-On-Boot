# Launch-On-Boot — FAQ

[Česky](README.cs.md) · [English README](README.md) · [FAQ česky](FAQ.cs.md)

## How do I set an app to launch automatically after Android TV starts or reboots?

Install Launch-On-Boot (for example `adb install -r Launch-On-Boot-1.4.4-amartinek77-release.apk`), grant “Display over other apps” if needed (`adb shell appops set news.androidtv.launchonboot SYSTEM_ALERT_WINDOW allow`), **open the app once manually**, enable auto-start, choose an installed app, tap **Test**, and restart the device. Behavior depends on the firmware and on Android TV background-launch restrictions.

On Android 14 / Google TV, the overlay permission (`SYSTEM_ALERT_WINDOW`) is typically required. Many TV devices have no settings screen for this; grant it with the ADB `appops` command above. It can also help to exempt the app from battery optimization:

```bash
adb shell dumpsys deviceidle whitelist +news.androidtv.launchonboot
```

## How do I launch an app automatically when Android TV wakes from sleep?

Launch-On-Boot has a setting for launch on wake. Turn it on and try it on your device. Some firmware limits or blocks this.

## Can I wait for internet before the selected app launches?

Yes (version 1.4.2). Open **Internet check settings**. The toggle is on by default: Launch-On-Boot waits until the network has validated internet access, then starts the selected app (plus any start delay you set). You can change the check timeout (default 60 s) in a dialog: D-pad left decreases the value, right increases it (hold to repeat; times change in steps of 5 seconds). Up/down moves between OK and Cancel. If the check fails, choose to launch anyway (default), launch nothing, or retry every X seconds up to N times and then launch or not launch. An optional short Toast can report the result. This uses only `ACCESS_NETWORK_STATE`; the app does not request the `INTERNET` permission.

The 1.4.2 internet-check options have not yet been verified on a device. Version 1.4.1 (launch after boot, without this check) was tested on a Skyworth HY4600_Strong with Oneplay.

## Can I automatically open an IPTV player or the Live Channels / TV app?

If the app is installed and appears in the picker, you can select it. Launch-On-Boot also has an option for Live Channels / the TV app. Whether it actually starts depends on that app and on the device.

## Does this fork work on Google TV?

The project targets Android TV. It may work on some Google TV devices, but compatibility is not guaranteed. Test it on your model. On Android 14, `SYSTEM_ALERT_WINDOW` (via ADB `appops` if needed) is important.

## Why is auto-start not working?

Check that auto-start is enabled, that an app is selected, and that the **Test** button works. Open the app once after install. Confirm that `SYSTEM_ALERT_WINDOW` is granted and consider adding the app to the device-idle whitelist (see the commands above). Then check background-launch and battery restrictions on the firmware. Some devices block auto-start after reboot or wake. If the internet check is on and the failure action is “do not launch”, the target app will not start when the network is not validated before the timeout.

## How do I uninstall the app?

```bash
adb uninstall news.androidtv.launchonboot
```

## How does this fork differ from the original Launch-On-Boot?

This fork adds English (default) and Czech UI translations, keeps the Russian resources, includes Android 14 / Google TV fixes (persistent foreground service, exported flags, more reliable launches after boot and wake), and in version 1.4.2 adds a configurable wait-for-internet check. Origin: [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot) -> [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) -> [amartinek77/Launch-On-Boot](https://github.com/amartinek77/Launch-On-Boot). The APK is not published as a GitHub Release yet.
