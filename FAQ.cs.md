# Launch-On-Boot — časté otázky

[Česky README](README.cs.md) · [English README](README.md) · [FAQ (English)](FAQ.md)

## Jak nastavím autostart aplikace po zapnutí nebo restartu Android TV?

Nainstalujte Launch-On-Boot (například `adb install -r Launch-On-Boot-1.4.4-amartinek77-release.apk`), v případě potřeby udělte oprávnění „Zobrazit přes jiné aplikace“ (`adb shell appops set news.androidtv.launchonboot SYSTEM_ALERT_WINDOW allow`), **aplikaci po instalaci jednou ručně otevřete**, zapněte autostart, vyberte nainstalovanou aplikaci, stiskněte **Vyzkoušet** a zařízení restartujte. Chování závisí na firmwaru a na omezeních spouštění z pozadí na Android TV.

Na Android 14 / Google TV je oprávnění `SYSTEM_ALERT_WINDOW` typicky potřeba. Mnoho televizních zařízení pro něj nemá nabídku v nastavení; udělte ho výše uvedeným příkazem `appops`. Pomůže také vyjmout aplikaci z optimalizace baterie:

```bash
adb shell dumpsys deviceidle whitelist +news.androidtv.launchonboot
```

## Jak spustím aplikaci automaticky po probuzení Android TV ze spánku?

V Launch-On-Boot je volba spuštění po probuzení. Zapněte ji a vyzkoušejte na svém zařízení. Některé firmwary tuto funkci omezují nebo blokují.

## Mohu před spuštěním aplikace počkat na internet?

Ano (verze 1.4.2). Otevřete **Nastavení testu internetu**. Přepínač je ve výchozím stavu zapnutý: Launch-On-Boot počká, až síť potvrdí skutečný přístup k internetu, a teprve potom spustí vybranou aplikaci (plus případné zpoždění startu). Časový limit testu lze nastavit (výchozí 60 s) v dialogu: šipka doleva hodnotu snižuje, doprava zvyšuje (držení opakuje krok; časy po 5 sekundách). Nahoru/dolů přepíná OK a Zrušit. Když test neprojde, lze zvolit spuštění i tak (výchozí), nespouštět nic, nebo zkusit znovu po X sekundách nejvýše N-krát a pak spustit / nespustit. Volitelný krátký Toast umí výsledek ukázat na obrazovce. Využívá se jen oprávnění `ACCESS_NETWORK_STATE`; oprávnění `INTERNET` aplikace nepožaduje.

Volby testu internetu ve verzi 1.4.2 na zařízení zatím ověřené nebyly. Verze 1.4.1 (spuštění po bootu, bez tohoto testu) byla vyzkoušená na Skyworth HY4600_Strong s aplikací Oneplay.

## Mohu automaticky otevřít IPTV přehrávač nebo aplikaci Živé kanály / Televize?

Pokud je aplikace nainstalovaná a je ve výběru, můžete ji zvolit. Launch-On-Boot má také volbu pro Živé kanály / TV aplikaci. Zda se opravdu spustí, záleží na dané aplikaci i na zařízení.

## Funguje tento fork na Google TV?

Projekt je určený pro Android TV. Na některých zařízeních Google TV může fungovat, ale kompatibilita není zaručená. Vyzkoušejte ho na svém modelu. Na Android 14 je důležité oprávnění `SYSTEM_ALERT_WINDOW` (v případě potřeby přes ADB `appops`).

## Proč autostart nefunguje?

Ověřte, že je autostart zapnutý, že je vybraná aplikace a že funguje tlačítko **Vyzkoušet**. Po instalaci aplikaci jednou otevřete. Zkontrolujte, že je udělené `SYSTEM_ALERT_WINDOW`, a zvažte zařazení aplikace na seznam výjimek spoření energie (příkazy výše). Pak zkontrolujte omezení spouštění z pozadí a spoření energie ve firmwaru. Některá zařízení blokují autostart po restartu nebo probuzení. Pokud je zapnutý test internetu a akce při neúspěchu je „nespouštět nic“, cílová aplikace se nespustí, když se síť do uplynutí limitu neověří.

## Jak aplikaci odinstaluji?

```bash
adb uninstall news.androidtv.launchonboot
```

## Čím se tento fork liší od původního Launch-On-Boot?

Tento fork přidává anglický (výchozí) a český překlad rozhraní, zachovává ruské zdroje, obsahuje úpravy pro Android 14 / Google TV (trvalá popřední služba, příznaky `exported`, spolehlivější spouštění po startu a po probuzení) a ve verzi 1.4.2 přidává nastavitelný test internetu před spuštěním. Původ: [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot) -> [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) -> [amartinek77/Launch-On-Boot](https://github.com/amartinek77/Launch-On-Boot). APK zatím není vydané jako GitHub Release.
