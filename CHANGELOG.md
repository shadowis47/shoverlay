# История изменений

Формат основан на [Keep a Changelog](https://keepachangelog.com/ru/1.1.0/).
Нумерация: пре-релизы `0.0.1-preN`, первый стабильный релиз — `0.0.1`, далее `0.0.2` / `0.1.0` / `1.0.0`.

## [Unreleased]

## [0.0.1-pre15] - 2026-12-30

### Changed
- Старые три пресета графики (`MAX_FPS`, `BALANCED`, `ULTRA`) заменены на пять ступеней от абсолютного минимума до максимума:
  - **Минимум (`MINIMAL`)**: дальность 2, симуляция 5, FAST, AO выкл., частицы MINIMAL, тени выкл., сглаживание биомов 0 (1×1), mipmap 0.
  - **Низкие (`LOW`)**: дальность 6, симуляция 5, FAST, AO выкл., частицы MINIMAL, тени выкл., сглаживание биомов 1 (3×3), mipmap 1.
  - **Средние (`MEDIUM`)**: дальность 12, симуляция 8, FANCY, AO вкл., частицы DECREASED, тени вкл., сглаживание биомов 2 (5×5), mipmap 2.
  - **Высокие (`HIGH`)**: дальность 16, симуляция 10, FANCY, AO вкл., частицы ALL, тени вкл., сглаживание биомов 4 (9×9), mipmap 3.
  - **Максимум (`MAX`)**: дальность 24, симуляция 16, FABULOUS, AO вкл., частицы ALL, тени вкл., сглаживание биомов 7 (15×15), mipmap 4.
- Во всех пяти пресетах облака строго отключены (`cloudStatus = OFF`), V-Sync выключен, лимит 260 FPS; применяются только стандартные настройки Minecraft (`options.save()` и перестройка чанков).
- Вкладка «Графика» и страница Sodium «ShOverlay: Графика» обновлены под выбор 5 пресетов; кнопки на экране настроек расположены сеткой 3+2 без наложений на переключатель языка даже на небольших окнах.
- Локализации `en_us.json` и `ru_ru.json` синхронно обновлены: старые ключи трёх пресетов удалены, добавлены ключи пяти новых пресетов и описаний.
- Обновлены `README.md`, `README.en.md`, `docs/*`, `IDEAS.md`, `forAI/RULES.md` и описание мода в `fabric.mod.json`.
- Версия мода поднята до `0.0.1-pre15`.

### Tests
- `ShOverlayGraphicsPresetTest` обновлён под все 5 пресетов: точные табличные значения, порядок ступеней, отключённые облака/V-Sync/лимит 260 FPS и уникальные ключи переводов.

## [0.0.1-pre14] - 2026-12-30

### Added
- Быстрый переключатель языка игры **RU / EN** (`ru_ru` ↔ `en_us`) на вкладке «Графика» экрана настроек и на странице Sodium «ShOverlay: Графика».
- Чистая логика определения/переключения языка (`ShOverlayLanguage`) и JUnit 5-тесты `ShOverlayLanguageTest`.
- Безопасное переключение языка (`ShOverlayLanguageSwitcher`) только штатным механизмом Minecraft 1.21.11, как в `LanguageSelectScreen`: `options.languageCode`, `options.save()`, `languageManager.setSelected(...)` и `reloadResourcePacks()` — без самописных хакеров, безопасно для FerriteCore и ImmediatelyFast.
- Полный проверенный стек совместимости в `fabric.mod.json` (`suggests`): `sodium`, `lithium`, `ferritecore`, `entityculling`, `zakoopt`, `immediatelyfast`, `modmenu`, `placeholder-api`.
- Класс `compat/OptimizationStackCompat.java` с единым списком интеграций, логированием версий при запуске и JUnit 5-тестами `OptimizationStackCompatTest`.
- Вкладка «О моде» показывает статус совместимости полного стека: Sodium, Lithium, FerriteCore, EntityCulling, ZakoOpt, ImmediatelyFast, Mod Menu и Placeholder API.
- Локализации `en_us.json` и `ru_ru.json` синхронно дополнены ключами переключателя языка, статуса совместимости и обновлённым описанием мода.

### Changed
- Таблица «Совместимость и интеграции» / «Compatibility & Integrations» в `README.md` и `README.en.md` дополнена проверенным стеком: Sodium 0.8.15+, Lithium 0.21.4+, FerriteCore 8.2.0+, EntityCulling 1.12.3+, ZakoOpt 2.0.4+, ImmediatelyFast 1.14.5+, Mod Menu 17.1.0+, Placeholder API 2.8.2+, а также описанием переключателя языка RU / EN.
- Обновлена документация (`docs/*`, `IDEAS.md`) и правила разработки `forAI/RULES.md`.
- Версия мода поднята до `0.0.1-pre14`.

## [0.0.1-pre13] - 2026-12-30

### Added
- Полная опциональная совместимость с **ZakoOpt 2.0.4+**: класс `compat/ZakoOptCompat.java` определяет наличие `zakoopt` и `immediatelyfast` через `FabricLoader.isModLoaded(...)`, логирует обнаруженные версии при запуске и не содержит жёстких ссылок на классы этих модов.
- Автоматическое временное скрытие FPS-счётчика ShOverlay при включённом оверлее мониторинга ZakoOpt (`F6`): активность определяется безопасной рефлексией с кэшированием `Class`/`Field`/`Method` при старте и полной защитой `try-catch`. Счётчики предметов продолжают работать.
- Переключатель «Авто-скрытие FPS при оверлее ZakoOpt» (`autoHideFpsOnZakoOpt`, по умолчанию `true`) на вкладке «FPS» экрана настроек и на странице Sodium.
- Вкладка «О моде» показывает статус обнаруженных интеграций: Sodium, Mod Menu, ZakoOpt, ImmediatelyFast.
- В `fabric.mod.json` опциональные моды (`modmenu`, `sodium`, `zakoopt`, `immediatelyfast`) перенесены в `suggests`; в `depends` остались только `fabricloader`, `minecraft`, `java` и `fabric-api >=0.135.1+1.21.11`.
- Раздел «Совместимость и интеграции» / «Compatibility & Integrations» в `README.md` и `README.en.md` со списком поддерживаемых модов (Sodium, Mod Menu, ZakoOpt, ImmediatelyFast, Placeholder API).
- JUnit 5-тесты `ZakoOptCompatTest` для чистой логики авто-скрытия FPS, проверки минимальных версий и безопасной рефлексии без ZakoOpt.

### Changed
- Отрисовка фона FPS-счётчика и счётчиков предметов отделена от текста/иконок через `GuiGraphics.nextStratum()`, чтобы батчинг ImmediatelyFast и кэширование HUD в ZakoOpt не давали артефактов и «заморозки» динамических значений.
- Версия мода поднята до `0.0.1-pre13`.
- Обновлена документация (`README.md`, `README.en.md`, `docs/*`, `CHANGELOG.md`, `IDEAS.md`) и правила разработки `forAI/RULES.md`.

## [0.0.1-pre12] - 2026-12-30

### Added
- Три пресета графики Minecraft: **Максимальный FPS** (`renderDistance = 6`, `simulationDistance = 5`, FAST, AO выкл., частицы MINIMAL, тени выкл., сглаживание биомов 0, V-Sync выкл., лимит FPS 260, mipmap 0), **Среднее** (`12` / `8`, FANCY, AO вкл., частицы DECREASED, тени вкл., сглаживание биомов 5×5, mipmap 2) и **Ультраграфика** (`20` / `12`, FABULOUS, AO вкл., частицы ALL, тени вкл., сглаживание биомов 15×15, mipmap 4).
- Облака принудительно отключены (`cloudStatus = OFF`) во всех трёх пресетах.
- Вкладка «Графика» на экране настроек ShOverlay: три кнопки применения, описание параметров и текущие значения (дальность прорисовки, графика, облака, V-Sync, лимит FPS, mipmap, сглаживание биомов, AO и тени).
- Страница «ShOverlay: Графика» в интеграции Sodium 0.8 Config API с выбором пресета через публичный API.
- Чистый класс `ShOverlayGraphicsPreset` без зависимостей от Minecraft/Fabric и JUnit 5-тесты табличных значений пресетов.
- Пресеты применяются только к стандартным настройкам `Minecraft.getInstance().options` (без внутренних классов Sodium), сохраняют `options.txt` и перестраивают чанки через `levelRenderer.allChanged()`.

### Changed
- Версия мода поднята до `0.0.1-pre12`.
- Обновлена документация (`README.md`, `README.en.md`, `docs/*`, `CHANGELOG.md`, `IDEAS.md`) и описание мода в `fabric.mod.json`.

## [0.0.1-pre11] - 2026-12-30

### Added
- Совместимость с ранними сборками Fabric для Minecraft 1.21.11: минимальные требования снижены до Fabric Loader 0.17.3+ и Fabric API 0.135.1+1.21.11.
- Компиляция и тесты проверены против минимальной Fabric API 0.135.1+1.21.11.

### Changed
- Автор проекта указан как `shadowis47` в метаданных мода, локализациях, лицензии и документации.
- История Git пересоздана без служебной папки `forAI/` и личных путей.
- Публичная документация: `README.md`, `README.en.md`, `CHANGELOG.md`, `CONTRIBUTING.md`, `IDEAS.md`, `docs/DEVELOPMENT.md`, `docs/CONFIGURATION.md`, `docs/FAQ.md`.
- Шаблоны GitHub Issue и Pull Request, GitHub Actions для сборки и релизов по тегам `v*`.
- `gradle/wrapper/gradle-wrapper.jar` хранится в репозитории; `.gitignore` и `.gitattributes` приведены в порядок.

### Fixed
- Ссылка на Releases в README вела на несуществующий репозиторий `ShOverlay mod`.

## [0.0.1-pre10] - 2026-12-30

### Added
- JUnit 5-тесты чистой логики HUD (`ShOverlayLayout`) и расчёта прочности (`ShOverlayDurabilityMath`).
- Лицензия MIT, метаданные релиза и зависимость `fabric-api >=0.141.7`.

### Changed
- Версия хранится в одном месте — `mod_version` в `gradle.properties`; `build.bat` и экран «О моде» берут её оттуда.
- `build.bat` без личных путей, с автопоиском JDK 25 и печатью путей к собранным jar.

## [0.0.1-pre9] - 2026-12-30

### Added
- Пакет `com.shadowis.shoverlay` (группа Maven `com.shadowis`) вместо `com.example.shoverlay`.
- Атомарная запись `config/shoverlay.json` (временный файл + переименование).
- Битый или пустой конфиг сохраняется как `shoverlay.json.broken-<время>` и не затирается молча.

## [0.0.1-pre8] - 2026-12-30

### Added
- Прочность предмета в описании (подсказке): «Прочность: осталось / максимум (%)» с цветом по остатку (>50% зелёный, >25% жёлтый, иначе красный).
- Настройка `durabilityTooltip` (по умолчанию включена), вкладка «Подсказки» и третья страница Sodium «ShOverlay: Подсказки».

## [0.0.1-pre7] - 2026-12-30

### Added
- Клавиша **H** (по умолчанию, переназначается в «Управлении» → ShOverlay) открывает экран настроек в игре.

## [0.0.1-pre6] - 2026-12-30

### Added
- Счётчики предметов на HUD: стрелы (все виды), тотемы бессмертия, золотые и зачарованные золотые яблоки.
- Иконка 16×16 + количество под ней, скрытие при нуле, общий стиль и отдельные позиции, перетаскивание мышью.
- Блок `itemCounters` в конфиге, вкладка «Счётчики» и вторая страница Sodium «ShOverlay: Счётчики».

## [0.0.1-pre5] - 2026-12-30

### Added
- Возвращены настройки из FPS Mod 1.1.0: цвет, размер, тень, фон и подпись FPS; они доступны в экране настроек и на странице Sodium.

### Changed
- `posY` по умолчанию — `0.0` (верх экрана).

## [0.0.1-pre4] - 2026-12-30

### Added
- Настройки ShOverlay на экране настроек Sodium через официальный Sodium 0.8 Config API (entrypoint `sodium:config_api_user`).

## [0.0.1-pre3] - 2026-12-30

### Added
- Опциональная совместимость с Sodium: `recommends.sodium`, определение мода и запись версии в лог (`compat/SodiumCompat.java`).

## [0.0.1-pre2] - 2026-12-30

### Added
- FPS-счётчик на HUD, конфиг `config/shoverlay.json` и экран настроек с вкладками «FPS» (вкл/выкл, перетаскивание, сброс) и «О моде».

## [0.0.1-pre1] - 2026-12-30

### Added
- Визуальная оболочка ShOverlay: имя, иконка и экран-заглушка.

[Unreleased]: https://github.com/shadowis47/shoverlay/compare/v0.0.1-pre15...HEAD
[0.0.1-pre15]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre15
[0.0.1-pre14]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre14
[0.0.1-pre13]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre13
[0.0.1-pre12]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre12
[0.0.1-pre11]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre11
[0.0.1-pre10]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre10
[0.0.1-pre9]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre09
[0.0.1-pre8]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre08
[0.0.1-pre7]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre07
[0.0.1-pre6]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre06
[0.0.1-pre5]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre05
[0.0.1-pre4]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre04
[0.0.1-pre3]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre03
[0.0.1-pre2]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre02
[0.0.1-pre1]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1-pre01
