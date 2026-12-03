# Launch-On-Boot — autostart aplikací na Android TV

[Česky](#česky) · [English](README.en.md) · [Русский](#русский) · [FAQ](FAQ.md)

**Launch-On-Boot** je bezplatná utilita pro Android TV, která po zapnutí nebo restartu zařízení automaticky spustí vybranou nainstalovanou aplikaci. Hodí se pro TV boxy, mediální přehrávače, informační obrazovky nebo režim kiosku, kdy má naskočit aplikace místo plochy.

## Origin / původ forku

ITVlab/Launch-On-Boot -> d-p4d-67/Launch-On-Boot -> amartinek77/Launch-On-Boot (this fork)

Tento repozitář je fork [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) (ruská varianta, licence MIT, `targetSdk 34`), který vychází z [jeff2900/Launch-On-Boot](https://github.com/jeff2900/Launch-On-Boot) a původního [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot). Soubor [LICENSE](LICENSE) (MIT) je zachován. Poděkování patří autorům původních verzí.

## Česky

### Změny v tomto forku

- Výchozí jazyk rozhraní je angličtina (`res/values/strings.xml`). Ruština zůstává v `res/values-ru/`. Přibyl český překlad v `res/values-cs/`.
- Úpravy pro Android 14 / Google TV (API 34): trvalá popřední služba typu `specialUse` (upstream typ `shortService` končí asi po třech minutách), správné příznaky `exported`, dynamická registrace broadcastů pro probuzení a spořič, spolehlivější spuštění cílové aplikace na pozadí po udělení `SYSTEM_ALERT_WINDOW`.
- Pevně zadané popisky v layoutech jsou přesunuté do řetězců.
- Release na GitHubu z tohoto forku zatím nevychází.

> Chování autostartu závisí na verzi Android TV, firmwaru a omezeních spouštění z pozadí. Na Google TV / Android 14 je potřeba oprávnění „Zobrazit přes jiné aplikace“ (`SYSTEM_ALERT_WINDOW`) — typicky přes ADB `appops`.

### Možnosti

- Autostart vybrané aplikace po startu Android TV.
- Volitelný start po probuzení zařízení (pokud to firmware dovolí).
- Výběr aplikací s televizním rozhraním Leanback.
- Spuštění aplikace „Živé kanály“ / Live Channels.
- Tlačítko pro vyzkoušení vybrané aplikace.
- Rozhraní v angličtině, češtině a ruštině.

### Instalace a nastavení

1. Nainstalujte APK na televizní zařízení. Při ruční instalaci může zařízení chtít povolení instalace z daného zdroje.
2. Otevřete **Spustit po startu** (Launch on Boot).
3. Povolte oprávnění „Zobrazit přes jiné aplikace“, pokud zařízení tu obrazovku nabízí (jinak ho udělte přes ADB).
4. Zapněte autostart a vyberte aplikaci.
5. Volitelně zapněte spouštění po probuzení.
6. Stiskněte **Vyzkoušet**, poté zařízení restartujte a ověřte chování.

Parametry sestavení: `minSdk 21`, `targetSdk 34`, verze `1.4.1`.

### Časté otázky

Další odpovědi anglicky a rusky jsou v [FAQ.md](FAQ.md).

---

## Русский

**Launch-On-Boot** — бесплатная утилита для Android TV, которая автоматически запускает выбранное установленное приложение после включения или перезагрузки устройства.

Исходный русскоязычный форк: [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot). В этой версии сохранён русский перевод интерфейса (`res/values-ru/`), добавлены английский (по умолчанию) и чешский, а также правки для Android 14 / Google TV. Релиз на GitHub из этого форка пока не публикуется.

Поведение автозапуска зависит от версии Android TV, прошивки и ограничений фонового запуска. На Android 14 необходимо разрешение `SYSTEM_ALERT_WINDOW` (его можно выдать через ADB `appops`).

Больше ответов — в [FAQ.md](FAQ.md).

## License

[MIT](LICENSE). См. раздел Origin выше.
