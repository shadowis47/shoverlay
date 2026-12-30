# ShOverlay

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-62B47A)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Fabric-Loader%200.17.3%2B-DBB69C)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-21%2B-orange)](https://adoptium.net/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Latest release](https://img.shields.io/github/v/release/shadowis47/shoverlay?include_prereleases&label=release)](https://github.com/shadowis47/shoverlay/releases)
[![Build](https://github.com/shadowis47/shoverlay/actions/workflows/build.yml/badge.svg)](https://github.com/shadowis47/shoverlay/actions/workflows/build.yml)

[English version](README.en.md)

**ShOverlay** — лёгкий клиентский HUD-мод для **Minecraft 1.21.11** на **Fabric**.
Показывает FPS-счётчик, счётчики полезных предметов и прочность предмета в его описании, настраивается прямо в игре.

> Текущая версия: смотрите [Releases](https://github.com/shadowis47/shoverlay/releases/latest).

## Возможности

- **FPS-счётчик** — цвет, размер (50–200%, шаг 25), тень текста, полупрозрачный фон, подпись «FPS:» и перетаскивание мышью.
- **Счётчики предметов** — стрелы (все виды), тотемы бессмертия, золотые и зачарованные золотые яблоки: иконка 16×16 + количество под ней. Счётчик скрывается при нуле, у всех счётчиков общий стиль и отдельные позиции.
- **Прочность в описании предмета** — строка «Прочность: осталось / максимум (%)» с цветом по остатку: больше 50% — зелёный, больше 25% — жёлтый, иначе красный.
- **Пресеты графики Minecraft** — «Максимальный FPS» (дальность 6, FAST, без AO, теней и облаков, лимит 260), «Среднее» (дальность 12, FANCY, сглаживание биомов 5×5, mipmap 2) и «Ультраграфика» (дальность 20, FABULOUS, сглаживание биомов 15×15, mipmap 4). Облака отключены во всех пресетах; меняются только стандартные настройки Minecraft (`options.txt`), совместимость с Sodium сохранена.
- **Настройки в игре** — клавиша **H** (переназначается в «Управлении» → ShOverlay) открывает экран настроек с вкладками «FPS», «Счётчики», «Подсказки», «Графика» и «О моде».
- **Mod Menu** — полный экран настроек мода в Mod Menu (опционально).
- **Sodium** — четыре страницы настроек через официальный Sodium Config API (опционально, Sodium 0.8.12+).

## Требования

| Компонент | Версия |
|-----------|--------|
| Minecraft | 1.21.11 |
| Fabric Loader | 0.17.3+ |
| Fabric API | 0.135.1+1.21.11 |
| Java | 21+ |
| Mod Menu (опционально) | 17.0.1+ |
| Sodium (опционально) | 0.8.12+mc1.21.11 |

Мод **клиентский**: на сервере он не нужен, остальные игроки его не видят.

## Установка

1. Скачайте последний `shoverlay-<версия>.jar` со страницы [Releases](https://github.com/shadowis47/shoverlay/releases/latest).
   Файлы `-sources.jar` — исходники для разработчиков, в `mods` их класть не нужно.
2. Установите [Fabric Loader](https://fabricmc.net/use/installer/) и [Fabric API](https://modrinth.com/mod/fabric-api) для Minecraft 1.21.11.
3. Положите jar мода в папку `mods` вашего инстанса.
4. По желанию установите [Mod Menu](https://modrinth.com/mod/modmenu) и/или [Sodium](https://modrinth.com/mod/sodium) 0.8.12+.
5. Запустите игру — мод появится в списке модов и в настройках управления.

## Использование

- **H** (по умолчанию) — открыть экран настроек ShOverlay. Клавишу можно изменить в «Управлении» → ShOverlay.
- На экране настроек можно перетаскивать FPS-счётчик и счётчики предметов мышью, менять цвет, размер, тень, фон и подпись.
- На вкладке **«Графика»** выбираются пресеты «Максимальный FPS», «Среднее» и «Ультраграфика»; там же показаны текущие значения Minecraft. Облака отключены во всех пресетах.
- Настройки ShOverlay хранятся в `config/shoverlay.json` рядом с папкой `mods`. При первом запуске старые настройки из `config/fpsmod.json` переносятся автоматически. Пресеты графики сохраняются в стандартный `options.txt` Minecraft.
- Все параметры конфига и значения по умолчанию описаны в [`docs/CONFIGURATION.md`](docs/CONFIGURATION.md).

## Сборка из исходников

Нужен **JDK 25** (байткод мода компилируется под Java 21):

```bat
build.bat
```

Скрипт сам находит JDK 25, запускает `gradlew.bat build` с тестами, копирует готовые jar в `versions\<версия>\` и печатает пути к файлам.

Ручной вариант:

```bat
gradlew.bat clean build
gradlew.bat test
```

Результат сборки — `build\libs\shoverlay-<версия>.jar` и `-sources.jar`.
Подробнее о структуре проекта, версионировании и релизном процессе — в [`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md).

## Документация

- [`CHANGELOG.md`](CHANGELOG.md) — история изменений по версиям.
- [`IDEAS.md`](IDEAS.md) — идеи и план развития.
- [`docs/CONFIGURATION.md`](docs/CONFIGURATION.md) — описание `config/shoverlay.json`.
- [`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md) — сборка, тесты, правила разработки и релиза.
- [`docs/FAQ.md`](docs/FAQ.md) — частые вопросы.
- [`CONTRIBUTING.md`](CONTRIBUTING.md) — как сообщить о баге или предложить изменение.

## Лицензия

Проект распространяется под лицензией [MIT](LICENSE).

Автор: **shadowis47**.

ShOverlay не является официальным модом Minecraft и не связан с Mojang Studios или Microsoft.
