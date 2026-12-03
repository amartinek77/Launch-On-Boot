# Launch-On-Boot — autostart aplikací na Android TV

[Česky](#) · [English](README.md) · [FAQ](FAQ.cs.md)

> Fork ruské varianty [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) (původně [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot)). Všechny zásluhy za aplikaci patří původním autorům; tento fork jen přidává překlady a úpravy pro Android 14.

**Launch-On-Boot** je bezplatná utilita pro Android TV, která po zapnutí nebo restartu zařízení automaticky spustí vybranou nainstalovanou aplikaci. Hodí se pro TV boxy, mediální přehrávače, informační obrazovky nebo režim kiosku, kdy má naskočit aplikace místo plochy.

![Spustit po startu](screenshots/banner-cs.png)

## Původ forku

ITVlab/Launch-On-Boot -> d-p4d-67/Launch-On-Boot -> amartinek77/Launch-On-Boot (tento fork)

Tento repozitář je fork [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) (ruská varianta, licence MIT, `targetSdk 34`), který vychází z [jeff2900/Launch-On-Boot](https://github.com/jeff2900/Launch-On-Boot) a původního [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot). Soubor [LICENSE](LICENSE) (MIT) je zachován. Poděkování patří autorům původních verzí.

## Změny v tomto forku

- Výchozí jazyk rozhraní je angličtina (`res/values/strings.xml`). Ruština zůstává v `res/values-ru/`. Přibyl český překlad v `res/values-cs/`.
- Dokumentace je anglicky ([README.md](README.md)) a česky (tento soubor), včetně českých verzí propagačních obrázků ve složce `screenshots/`.
- Úpravy pro Android 14 / Google TV (API 34): trvalá popřední služba typu `specialUse` (upstream typ `shortService` končí asi po třech minutách), správné příznaky `exported`, dynamická registrace broadcastů pro probuzení a spořič, spolehlivější spuštění cílové aplikace na pozadí po udělení `SYSTEM_ALERT_WINDOW`.
- Pevně zadané popisky v layoutech jsou přesunuté do řetězců.
- Release na GitHubu z tohoto forku zatím nevychází.

> Chování autostartu závisí na verzi Android TV, firmwaru a omezeních spouštění z pozadí. Na Google TV / Android 14 je potřeba oprávnění „Zobrazit přes jiné aplikace“ (`SYSTEM_ALERT_WINDOW`) — typicky přes ADB `appops`. Bez tohoto oprávnění se cílová aplikace z pozadí nemusí spustit.

## Možnosti

- Autostart vybrané aplikace po startu Android TV.
- Volitelný start po probuzení zařízení (pokud to firmware dovolí).
- Výběr aplikací s televizním rozhraním Leanback.
- Spuštění aplikace „Živé kanály“ / Live Channels.
- Tlačítko pro vyzkoušení vybrané aplikace.
- Čekání na internet před spuštěním (1.4.2, tlačítko **Nastavení testu internetu**; ve výchozím stavu zapnuto): aplikace se spustí, jakmile síť potvrdí skutečný přístup k internetu (`NET_CAPABILITY_VALIDATED`). Nastavitelné: časový limit testu (10/30/60/120 s nebo vlastní, výchozí 60 s); co dělat, když test neprojde — spustit i tak (výchozí), nespouštět nic, nebo zkusit znovu po X sekundách nejvýše N-krát a pak spustit / nespustit; volitelné zpoždění startu po ověření internetu; volitelná krátká zpráva o výsledku na obrazovce. Vyžaduje jen `ACCESS_NETWORK_STATE`, ne `INTERNET`.
- Rozhraní v angličtině, češtině a ruštině.

## Instalace a nastavení

1. Nainstalujte APK na televizní zařízení. Při ruční instalaci může zařízení chtít povolení instalace z daného zdroje.
2. Otevřete **Spustit po startu** (Launch on Boot).
3. Povolte oprávnění „Zobrazit přes jiné aplikace“, pokud zařízení tu obrazovku nabízí. Jinak ho udělte přes ADB, například pomocí `appops`.
4. Zapněte autostart a vyberte aplikaci.
5. Volitelně zapněte spouštění po probuzení.
6. Stiskněte **Vyzkoušet**, poté zařízení restartujte a ověřte chování.

Parametry sestavení: `minSdk 21`, `targetSdk 34`, verze `1.4.1`. Tyto hodnoty nezaručují kompatibilitu se všemi telefony, TV boxy ani zařízeními Google TV.

## Snímky obrazovky

![Hlavní obrazovka](screenshots/LaunchOnBoot-1-cs.png)

![Výběr aplikace](screenshots/LaunchOnBoot-2-cs.png)

## Časté otázky

Odpovědi česky jsou v [FAQ.cs.md](FAQ.cs.md). Anglicky: [FAQ.md](FAQ.md).

## Licence

[MIT](LICENSE). Viz oddíl o původu forku výše.
