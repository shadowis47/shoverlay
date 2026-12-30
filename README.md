# ShOverlay

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-62B47A)](https://www.minecraft.net/)
[![Fabric](https://img.shields.io/badge/Fabric-Loader%200.17.3%2B-DBB69C)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-21%2B-orange)](https://adoptium.net/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Latest release](https://img.shields.io/github/v/release/shadowis47/shoverlay?label=release)](https://github.com/shadowis47/shoverlay/releases/latest)
[![Build](https://github.com/shadowis47/shoverlay/actions/workflows/build.yml/badge.svg)](https://github.com/shadowis47/shoverlay/actions/workflows/build.yml)

[English version](README.en.md)

**ShOverlay** — лёгкий клиентский HUD-мод для **Minecraft 1.21.11** на **Fabric**.
Показывает FPS-счётчик, счётчики полезных предметов и прочность предмета в его описании, настраивается прямо в игре.

> Текущая версия: **0.0.1**. Скачать — в [Releases](https://github.com/shadowis47/shoverlay/releases/latest).

## Возможности

- **FPS-счётчик** — цвет, размер (50–200%, шаг 25), тень текста, полупрозрачный фон, подпись «FPS:» и перетаскивание мышью.
- **Счётчики предметов** — стрелы (все виды), тотемы бессмертия, золотые и зачарованные золотые яблоки: иконка 16×16 + количество под ней. Счётчик скрывается при нуле, у всех счётчиков общий стиль и отдельные позиции.
- **Прочность в описании предмета** — строка «Прочность: осталось / максимум (%)» с цветом по остатку: больше 50% — зелёный, больше 25% — жёлтый, иначе красный.
- **Пять пресетов графики Minecraft** — от абсолютного минимума до максимума: «Минимум» (дальность 2, симуляция 5, FAST, без AO, теней, сглаживания биомов и mipmap), «Низкие» (дальность 6, симуляция 5, FAST, сглаживание биомов 3×3, mipmap 1), «Средние» (дальность 12, симуляция 8, FANCY, сглаживание биомов 5×5, mipmap 2), «Высокие» (дальность 16, симуляция 10, FANCY, сглаживание биомов 9×9, mipmap 3) и «Максимум» (дальность 24, симуляция 16, FABULOUS, сглаживание биомов 15×15, mipmap 4). Во всех пресетах облака отключены, V-Sync выключен, лимит 260 FPS; меняются только стандартные настройки Minecraft (`options.txt`), совместимость с Sodium сохранена.
- **Переключатель языка RU / EN** — быстрая смена языка игры между русским (`ru_ru`) и английским (`en_us`) на вкладке «Графика» и на странице Sodium «ShOverlay: Графика». Используется штатный механизм Minecraft (`options.languageCode`, `options.save()`, `languageManager.setSelected(...)`, `reloadResourcePacks()`), безопасный для FerriteCore и ImmediatelyFast.
- **Настройки в игре** — клавиша **H** (переназначается в «Управлении» → ShOverlay) открывает экран настроек с вкладками «FPS», «Счётчики», «Подсказки», «Графика» и «О моде».
- **Mod Menu** — полный экран настроек мода в Mod Menu (опционально).
- **Sodium** — четыре страницы настроек через официальный Sodium Config API (опционально, Sodium 0.8.15+).
- **Стек оптимизаций** — проверенная совместимость с Lithium, FerriteCore, EntityCulling, ZakoOpt, ImmediatelyFast, Mod Menu и Placeholder API; статус всех интеграций виден на вкладке «О моде».

## Требования

| Компонент | Версия |
|-----------|--------|
| Minecraft | 1.21.11 |
| Fabric Loader | 0.17.3+ |
| Fabric API | 0.135.1+1.21.11 |
| Java | 21+ |
| Sodium (опционально) | 0.8.15+ |
| Lithium (опционально) | 0.21.4+ |
| FerriteCore (опционально) | 8.2.0+ |
| EntityCulling (опционально) | 1.12.3+ |
| ZakoOpt (опционально) | 2.0.4+ |
| ImmediatelyFast (опционально) | 1.14.5+ |
| Mod Menu (опционально) | 17.1.0+ |
| Placeholder API (опционально) | 2.8.2+ |

Мод **клиентский**: на сервере он не нужен, остальные игроки его не видят.

## Совместимость и интеграции

Все интеграции опциональны: без них ShOverlay работает как обычно. В `fabric.mod.json` они указаны только в `suggests`, а не в обязательных зависимостях.

| Мод | Версия | Что даёт интеграция |
|-----|--------|---------------------|
| **Sodium** | `0.8.15+` | 4 встроенные страницы настроек прямо в настройках графики (официальный Config API), включая переключатель языка RU / EN на странице «ShOverlay: Графика». |
| **Lithium** | `0.21.4+` | Полная совместимость с оптимизациями игровой логики; ShOverlay не использует внутренние классы Lithium. |
| **FerriteCore** | `8.2.0+` | Совместимость с кэшированием памяти. Переключение языка RU / EN идёт штатной перезагрузкой ресурсов Minecraft, без ручной очистки кэшей FerriteCore. |
| **EntityCulling** | `1.12.3+` | Полная совместимость с отсечением невидимых сущностей; HUD ShOverlay не вмешивается в рендер сущностей. |
| **ZakoOpt** | `2.0.4+` | Полная совместимость с кэшированием HUD и автоматическое скрытие FPS-счётчика ShOverlay при включении оверлея мониторинга ZakoOpt (`F6`). Счётчики предметов при этом продолжают работать. |
| **ImmediatelyFast** | `1.14.5+` | Совместимость с батчингом отрисовки текста и иконок HUD; переключение языка обновляет шрифты и кэши штатной перезагрузкой ресурсов. |
| **Mod Menu** | `17.1.0+` | Кнопка открытия настроек ShOverlay из списка модов. |
| **Placeholder API** | `2.8.2+` | Полная совместимость в клиентских сборках. |

- Переключатель языка **RU / EN** доступен на вкладке «Графика» экрана настроек и на странице Sodium «ShOverlay: Графика». Он меняет только стандартные настройки языка Minecraft (`options.txt`) через штатный механизм ванильного `LanguageSelectScreen` (`options.languageCode`, `options.save()`, `languageManager.setSelected(...)`, `reloadResourcePacks()`), поэтому не создаёт собственных кэшей и безопасен для FerriteCore и ImmediatelyFast.
- Авто-скрытие FPS при оверлее ZakoOpt включено по умолчанию (`autoHideFpsOnZakoOpt: true`) и переключается на вкладке «FPS» экрана настроек и на странице Sodium.
- Вкладка «О моде» показывает статус совместимости полного стека: Sodium, Lithium, FerriteCore, EntityCulling, ZakoOpt, ImmediatelyFast, Mod Menu и Placeholder API.
- Связь с ZakoOpt и ImmediatelyFast выполнена без жёстких ссылок на их классы (`FabricLoader.isModLoaded` и безопасная рефлексия с кэшированием и полной защитой `try-catch`), поэтому отсутствие или обновление этих модов не ломает ShOverlay. Остальные интеграции определяются только по id мода через `FabricLoader`. Код ZakoOpt не копируется и не линкуется — лицензия ZakoOpt LGPL-3.0 соблюдается.

## Установка

1. Скачайте последний `shoverlay-<версия>.jar` со страницы [Releases](https://github.com/shadowis47/shoverlay/releases/latest).
   Файлы `-sources.jar` — исходники для разработчиков, в `mods` их класть не нужно.
2. Установите [Fabric Loader](https://fabricmc.net/use/installer/) и [Fabric API](https://modrinth.com/mod/fabric-api) для Minecraft 1.21.11.
3. Положите jar мода в папку `mods` вашего инстанса.
4. По желанию установите [Sodium](https://modrinth.com/mod/sodium) 0.8.15+, [Lithium](https://modrinth.com/mod/lithium) 0.21.4+, [FerriteCore](https://modrinth.com/mod/ferrite-core) 8.2.0+, [EntityCulling](https://modrinth.com/mod/entityculling) 1.12.3+, ZakoOpt 2.0.4+, ImmediatelyFast 1.14.5+, [Mod Menu](https://modrinth.com/mod/modmenu) 17.1.0+ и/или Placeholder API 2.8.2+.
5. Запустите игру — мод появится в списке модов и в настройках управления.

## Использование

- **H** (по умолчанию) — открыть экран настроек ShOverlay. Клавишу можно изменить в «Управлении» → ShOverlay.
- На экране настроек можно перетаскивать FPS-счётчик и счётчики предметов мышью, менять цвет, размер, тень, фон и подпись.
- На вкладке **«Графика»** выбираются пять пресетов «Минимум», «Низкие», «Средние», «Высокие» и «Максимум»; там же показаны текущие значения Minecraft и находится переключатель языка **RU / EN**. Облака отключены во всех пресетах.
- На вкладке **«О моде»** отображается статус совместимости с Sodium, Lithium, FerriteCore, EntityCulling, ZakoOpt, ImmediatelyFast, Mod Menu и Placeholder API. Если ZakoOpt установлен и включён его оверлей мониторинга (`F6`), FPS-счётчик ShOverlay временно скрывается; это можно отключить переключателем «Авто-скрытие FPS при оверлее ZakoOpt» на вкладке «FPS» или на странице Sodium.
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
