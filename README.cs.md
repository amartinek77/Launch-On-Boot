# Launch-On-Boot — autostart aplikací na Android TV

[Česky](#) · [English](README.md) · [FAQ](FAQ.cs.md)

> Fork ruské varianty [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) (původně [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot)). Všechny zásluhy za aplikaci patří původním autorům; tento fork jen přidává překlady a úpravy pro Android 14.

**Launch-On-Boot** je bezplatná utilita pro Android TV, která po zapnutí nebo restartu zařízení automaticky spustí vybranou nainstalovanou aplikaci. Hodí se pro TV boxy, mediální přehrávače, informační obrazovky nebo režim kiosku, kdy má naskočit aplikace místo plochy.

Tento repozitář je veřejný fork Aleše Martinka (`amartinek77/Launch-On-Boot`). Aktuální verze aplikace je **1.4.5** (`versionCode` 146). APK zatím není vydané jako GitHub Release; odkaz na stažení z release tu proto není.

![Spustit po startu](screenshots/banner-cs.png)

## Původ forku

ITVlab/Launch-On-Boot -> d-p4d-67/Launch-On-Boot -> amartinek77/Launch-On-Boot (tento fork)

Tento repozitář je fork [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) (ruská varianta, licence MIT, `targetSdk 34`), který vychází z [jeff2900/Launch-On-Boot](https://github.com/jeff2900/Launch-On-Boot) a původního [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot). Soubor [LICENSE](LICENSE) (MIT) je zachován. Poděkování patří autorům původních verzí.

## Co je v tomto forku nového

- **Překlady do angličtiny a češtiny.** Výchozí jazyk rozhraní je angličtina (`res/values/strings.xml`). Přibyl český překlad v `res/values-cs/`. Ruština zůstává v `res/values-ru/`. Dokumentace je anglicky ([README.md](README.md)) a česky (tento soubor), včetně českých verzí propagačních obrázků ve složce `screenshots/`.
- **Úpravy pro Android 14 / Google TV (API 34):** trvalá popřední služba typu `specialUse` (upstream typ `shortService` končí asi po třech minutách), správné příznaky `exported`, dynamická registrace broadcastů pro probuzení a spořič, spolehlivější spuštění cílové aplikace na pozadí po udělení `SYSTEM_ALERT_WINDOW`.
- **Test internetu před spuštěním (verze 1.4.2):** volitelné čekání na *ověřené* připojení k internetu (`NET_CAPABILITY_VALIDATED`) před startem vybrané aplikace. Nastavitelný časový limit (výchozí 60 s, šipkami vlevo/vpravo po 5 s); akce, když test neprojde — spustit i tak (výchozí), nespouštět nic, nebo zkusit znovu po X sekundách nejvýše N-krát a pak spustit / nespustit; volitelné zpoždění startu po ověření sítě; volitelná krátká zpráva (Toast) o výsledku na obrazovce. Vyžaduje jen oprávnění `ACCESS_NETWORK_STATE` (ne `INTERNET`).
- Pevně zadané popisky v layoutech jsou přesunuté do řetězců.
- Aktuální verze: **1.4.5** (`versionCode` 146). Release na GitHubu z tohoto forku zatím nevychází.
- **1.4.3 — ostření ovladačem:** tlačítka a řádky nastavení mají vysoce kontrastní stav focusu (světlé pozadí a silný rámeček), aby bylo na televizi jasně vidět, co je vybrané.
- **1.4.4:** focus už nezvětšuje ovládací prvek (kvůli tomu se na okraji obrazovky ořezával text). Číselné hodnoty (limit, interval opakování, počet pokusů, zpoždění startu) se upravují křížovým ovladačem: doleva snižuje, doprava zvyšuje (držení opakuje krok); nahoru/dolů přepíná **OK** a **Zrušit**. Předvolby v dialogu nejsou.
- **1.4.5:** text pod bannerem na hlavní obrazovce teď popisuje tento fork (odvozeno od Interactive TV Lab přes d-p4d-67, upravil Jubilant.cz) a už nepřipisuje aplikaci výhradně Interactive TV Lab.

## Možnosti

- Autostart vybrané aplikace po startu Android TV.
- Volitelný start po probuzení zařízení (pokud to firmware dovolí).
- Výběr aplikací s televizním rozhraním Leanback.
- Spuštění aplikace „Živé kanály“ / Live Channels.
- Tlačítko pro vyzkoušení vybrané aplikace.
- Čekání na internet před spuštěním (tlačítko **Nastavení testu internetu**; ve výchozím stavu zapnuto). Podrobnosti o limitu, opakováních, akci při neúspěchu, zpoždění startu a Toastu jsou výše.
- Rozhraní v angličtině, češtině a ruštině.

## Instalace (ADB)

Příkazy předpokládají připojené zařízení Android TV / Google TV s povoleným laděním přes USB nebo síť (`adb devices` ho vypíše). APK se sestavuje lokálně; **není** přiložené k GitHub Release.

1. Nainstalujte nebo aktualizujte aplikaci bez ztráty stávajícího nastavení:

   ```bash
   adb install -r Launch-On-Boot-1.4.5-amartinek77-release.apk
   ```

2. Udělte oprávnění „Zobrazit přes jiné aplikace“. Mnoho televizních zařízení pro něj nemá nabídku v nastavení:

   ```bash
   adb shell appops set news.androidtv.launchonboot SYSTEM_ALERT_WINDOW allow
   ```

3. **Po instalaci Launch on Boot jednou ručně otevřete.** Zapněte autostart, vyberte cílovou aplikaci a volitelně nastavte spouštění po probuzení a test internetu.

4. Doporučeno: vyjměte aplikaci z optimalizace baterie / režimu Doze, aby systém spíš nezastavil službu při čekání na internet:

   ```bash
   adb shell dumpsys deviceidle whitelist +news.androidtv.launchonboot
   ```

5. Zařízení restartujte a ověřte, že se vybraná aplikace spustí.

Parametry sestavení: `minSdk 21`, `targetSdk 34`, verze `1.4.5` (`versionCode` 146). Tyto hodnoty nezaručují kompatibilitu se všemi telefony, TV boxy ani zařízeními Google TV.

### Odinstalace

```bash
adb uninstall news.androidtv.launchonboot
```

## Známá omezení

- Chování autostartu závisí na verzi Androidu, firmwaru, pravidlech výrobce a spoření energie. Na Google TV / Android 14 je typicky potřeba oprávnění „Zobrazit přes jiné aplikace“ (`SYSTEM_ALERT_WINDOW`), jinak se cílová aplikace z pozadí nemusí spustit.
- Spuštění po probuzení je volitelné a závisí na firmwaru; některá zařízení ho omezují nebo blokují.
- Verze **1.4.1** byla vyzkoušená na Skyworth HY4600_Strong (Amlogic, Google TV, Android 14) s aplikací Oneplay po bootu. Nové volby testu internetu ve verzi **1.4.2** na zařízení zatím ověřené nebyly.

## Snímky obrazovky

![Hlavní obrazovka](screenshots/LaunchOnBoot-1-cs.png)

![Výběr aplikace](screenshots/LaunchOnBoot-2-cs.png)

## Časté otázky

Odpovědi česky jsou v [FAQ.cs.md](FAQ.cs.md). Anglicky: [FAQ.md](FAQ.md).

## Licence

[MIT](LICENSE). Viz oddíl o původu forku výše.
