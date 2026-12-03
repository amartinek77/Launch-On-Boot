# Launch-On-Boot — časté otázky

[Česky README](README.cs.md) · [English README](README.md) · [FAQ (English)](FAQ.md) · [FAQ по-русски](FAQ.ru.md)

## Jak nastavím autostart aplikace po zapnutí nebo restartu Android TV?

Nainstalujte Launch-On-Boot, zapněte autostart, vyberte nainstalovanou aplikaci, stiskněte **Vyzkoušet** a zařízení restartujte. Chování závisí na firmwaru a na omezeních spouštění z pozadí na Android TV.

Na Android 14 / Google TV je potřeba také oprávnění „Zobrazit přes jiné aplikace“ (`SYSTEM_ALERT_WINDOW`). Mnoho televizních zařízení pro něj nemá nabídku v nastavení; lze ho udělit přes ADB `appops`.

## Jak spustím aplikaci automaticky po probuzení Android TV ze spánku?

V Launch-On-Boot je volba spuštění po probuzení. Zapněte ji a vyzkoušejte na svém zařízení. Některé firmwary tuto funkci omezují nebo blokují.

## Mohu automaticky otevřít IPTV přehrávač nebo aplikaci Živé kanály / Televize?

Pokud je aplikace nainstalovaná a je ve výběru, můžete ji zvolit. Launch-On-Boot má také volbu pro Živé kanály / TV aplikaci. Zda se opravdu spustí, záleží na dané aplikaci i na zařízení.

## Funguje tento fork na Google TV?

Projekt je určený pro Android TV. Na některých zařízeních Google TV může fungovat, ale kompatibilita není zaručená. Vyzkoušejte ho na svém modelu. Na Android 14 je důležité oprávnění `SYSTEM_ALERT_WINDOW` (v případě potřeby přes ADB `appops`).

## Proč autostart nefunguje?

Ověřte, že je autostart zapnutý, že je vybraná aplikace a že funguje tlačítko **Vyzkoušet**. Pak zkontrolujte omezení spouštění z pozadí a spoření energie ve firmwaru. Některá zařízení blokují autostart po restartu nebo probuzení. Na Android 14 ověřte, že je udělené `SYSTEM_ALERT_WINDOW`.

## Čím se tento fork liší od původního Launch-On-Boot?

Tento fork přidává anglický (výchozí) a český překlad rozhraní, zachovává ruské zdroje a obsahuje úpravy pro Android 14 / Google TV (trvalá popřední služba, příznaky `exported`, spolehlivější spouštění po startu a po probuzení). Původ: [ITVlab/Launch-On-Boot](https://github.com/ITVlab/Launch-On-Boot) -> [d-p4d-67/Launch-On-Boot](https://github.com/d-p4d-67/Launch-On-Boot) -> [amartinek77/Launch-On-Boot](https://github.com/amartinek77/Launch-On-Boot).
