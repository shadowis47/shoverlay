# История изменений

Формат основан на [Keep a Changelog](https://keepachangelog.com/ru/1.1.0/).
Нумерация: пре-релизы `0.0.1-preN`, первый стабильный релиз — `0.0.1`, далее `0.0.2` / `0.0.3` / `0.0.4` / `0.0.5` / `0.0.6` / `0.0.7` / `0.0.8` / `0.1.0` / `1.0.0`.

## [Unreleased]

## [0.1.1-pre3] — 2027-01-02

Пре-релиз ветки `0.1.1`: звук видео и исправления оверлея референсов.

### Добавлено

- **Звук видео** — аудиодорожка AAC локальных MP4/M4V/MOV (H.264) декодируется встроенным в JCodec декодером JAAD и воспроизводится через Java Sound (`SourceDataLine`) в отдельном демон-потоке синхронно с видео. Пауза, скрытие оверлея, цикл, конец ролика и перемотка останавливают или пересинхронизируют звук; при отсутствии AAC-дорожки или аудиоустройства видео продолжает играть без звука. Новых зависимостей нет, ffmpeg/VLC не нужны.

### Исправлено

- **Drag-and-drop источника** — на экране источника выбирается первый поддерживаемый файл из списка (раньше брался первый файл, и при первом неподдерживаемом показывалась ошибка, даже если дальше был подходящий файл).
- **Двойное сохранение конфига** — применение источника на экране `ShOverlayReferenceSourceScreen` больше не вызывает `save()` дважды (сохранение остаётся в `onClose()`).
- **Ошибка WebP** — локальный файл `.webp` из поля ввода или drag-and-drop теперь показывает понятное сообщение «WebP не поддерживается» вместо общей ошибки неподдерживаемого формата (чистый хелпер `hasWebpExtension`, тот же выбор первого поддерживаемого файла в настройках).
- **Смена источника в настройках** — при перетаскивании нового источника, отличного от текущего, сбрасываются позиция и пауза видео.
- **Окончание и перемотка видео** — ручная перемотка и цикл сбрасывают состояние конца ролика; при `videoLoop: false` конец видео больше не переустанавливает часы и не запускает звук повторно каждый тик; пауза, перемотка и цикл корректно работают вместе со звуком.
- **GIF без полных метаданных** — при отсутствии размеров кадра в метаданных используется размер декодированного кадра, поэтому `disposal = 2` корректно очищает область.
- **Тесты** — добавлен тест `hasWebpExtension` в `ShOverlayReferenceTest`; всего 25 наборов, 163 теста.

### Изменено

- **Локализации** — синхронно обновлены RU/EN подсказки ввода источника: видео MP4 (H.264) воспроизводится со звуком AAC.
- **Документация** — обновлены `README.md`, `README.en.md`, `CHANGELOG.md`, `docs/CONFIGURATION.md`, `docs/DEVELOPMENT.md`, `docs/FAQ.md`, `IDEAS.md` и `forAI/RULES.md`.
- Версия мода поднята до `0.1.1-pre3`; архив и релиз `v0.1.1-pre2` сохранены без изменений.

## [0.1.1-pre2] — 2027-01-02

Пре-релиз ветки `0.1.1`: оверлей референсов (изображения и локальные видео).

### Добавлено

- **Оверлей референсов (`referenceOverlay`)** — один активный референс поверх экрана игры:
  - изображения PNG/JPG и анимированный GIF из локального файла, по прямой HTTP(S)-ссылке или со страницы Pinterest (best-effort разбор `og:image`/`og:image:secure_url`/`twitter:image` с разрешением относительных ссылок и HTML-сущностей);
  - локальные видео MP4/M4V/MOV с кодеком H.264 без звука: пауза, цикл и перемотка; декодирование встроенным JCodec 0.2.5 (`implementation include(...)`, ffmpeg/VLC не нужны), кадры ограничиваются 1280 px по большей стороне;
  - drag-and-drop файла в окно игры и на экраны настроек/источника (выбирается первый поддерживаемый файл);
  - настройки: включение (`enabled: false` по умолчанию), источник, позиция, масштаб 10–200% (шаг 5%), прозрачность 10–100% (шаг 5%), зеркало, пауза/цикл/перемотка видео, сброс позиции; при 100% референс вписывается в половину ширины и высоты GUI;
  - перетаскивание и превью референса в редакторе HUD; референс не привязан к профилям `LayoutProfile`, но сбрасывается в `resetHudPositions()`;
  - клавиша показа/скрытия `key.shoverlay.toggle_reference` (по умолчанию **Right Alt**, переназначается в «Управлении») переключает `referenceOverlay.enabled` и сохраняет конфиг;
  - раздел «Референс» в экране настроек и отдельный экран ввода источника `ShOverlayReferenceSourceScreen`; статусы загрузки/ошибки (включая «WebP не поддерживается» и «Видео по URL не поддерживается»), понятные размеры и формат;
  - кэш изображений, загруженных по URL, в `config/shoverlay-references/<sha256>.cache` (атомарная запись).
- **Локализации** — синхронно добавлены ключи RU/EN для раздела «Референс», экрана источника, статусов и ошибок, клавиши `key.shoverlay.toggle_reference`.
- **Тесты** — добавлены `ShOverlayReferenceTest` (классификация источников, Pinterest `og:image`, сигнатуры форматов, SHA-256/имя кэша, размеры и масштаб, перемотка, drag-and-drop) и проверки `ReferenceOverlay` в `ShOverlayConfigResetTest` и `ShOverlayLangSyncTest`; всего 25 наборов, 162 теста.

### Изменено

- **Конфиг** — добавлен блок `referenceOverlay` (`configVersion` остаётся `1`); старые конфиги без него получают значения по умолчанию с выключенным оверлеем.
- **Сборка** — в `build.gradle` добавлена встроенная зависимость `org.jcodec:jcodec:0.2.5`.
- **Документация** — обновлены `README.md`, `README.en.md`, `CHANGELOG.md`, `docs/CONFIGURATION.md`, `docs/DEVELOPMENT.md`, `docs/FAQ.md`, `IDEAS.md`, `forAI/RULES.md` и описание в `fabric.mod.json`.
- Версия мода поднята до `0.1.1-pre2`; архив и релиз `v0.1.1-pre1` сохранены без изменений.

## [0.1.1-pre1] — 2027-01-02

Пре-релиз ветки `0.1.1`: новые счётчики предметов, совместимость конфига `0.1.0` и идемпотентный release workflow.

### Добавлено

- **Новые счётчики предметов** — эндер-жемчуг (`enderPearls`), фейерверки (`fireworks`) и золотые морковки (`goldenCarrots`): иконка 16×16 + число под ней, скрытие при нуле, общий стиль счётчиков, отдельные позиции, поддержка в экране настроек, редакторе HUD и на странице Sodium «ShOverlay: Счётчики». По умолчанию новые счётчики включены в новых конфигах и в профиле PvP; в профилях «Строительство» и «Минимализм» выключены.
- **Совместимость конфига `0.1.0`** — `configVersion` остаётся `1`; при загрузке конфига, где у счётчиков нет новых полей, новые счётчики выключаются в текущих настройках и во всех профилях, чтобы HUD не изменился неожиданно после обновления. Существующие настройки и позиции старых счётчиков сохраняются. При сохранении новый конфиг получает все новые поля.
- **Тесты** — добавлены проверки новых счётчиков, загрузки конфига `0.1.0`, кругового сохранения новых полей, ограничения их позиций и локализаций (`ShOverlayConfigResetTest`, `ShOverlayLangSyncTest`).

### Исправлено

- **Release workflow** — `.github/workflows/release.yml` теперь идемпотентен: если релиз с тегом уже существует (например, создан вручную), workflow обновляет jar-ассеты через `gh release upload --clobber`, заголовок и описание вместо ошибки `release already exists`. Стабильные теги помечаются как latest, пре-релизы — как pre-release.
- **Логи тестов** — папка `logs/` добавлена в `.gitignore`.

### Изменено

- **Локализации** — синхронно добавлены ключи RU/EN `shoverlay.counter.enderPearls`, `shoverlay.counter.fireworks`, `shoverlay.counter.goldenCarrots`.
- **Документация** — обновлены `README.md`, `README.en.md`, `CHANGELOG.md`, `docs/CONFIGURATION.md`, `docs/DEVELOPMENT.md`, `docs/FAQ.md`, `IDEAS.md` и `forAI/RULES.md`.
- Версия мода поднята до `0.1.1-pre1`; архив и релиз `v0.1.0` сохранены без изменений.

## [0.1.0] — 2027-01-02

Стабильный релиз ветки `0.1.0`.

### Удалено

- **Пресет Xaero's Minimap** — удалены папка `assets/shoverlay/xaero/`, класс `XaeroMinimapCompat`, кнопка «Применить пресет Xaero», строки статуса интеграций и ключи локализации пресета (`shoverlay.integration.xaero*`, `shoverlay.option.xaero_apply_preset*`). Скрытие HUD Xaero's Minimap при зуме Ok Zoomer / Zoomify сохранено (`XaeroMinimapZoomCompat`, `ShOverlayXaeroZoom`).
- **Поддержка старых конфигов** — удалены миграция `config/fpsmod.json` и миграции старых версий `shoverlay.json` (`legacyPath`, `LegacyConfig`, `createFromLegacy`, `migrateLegacyProfiles`, `ensureMainMenuMigrated`). Конфиг теперь содержит поле `configVersion` (`1`); при несовпадении версии или повреждённом файле он сохраняется как `shoverlay.json.broken-<время>` и сбрасывается к значениям по умолчанию.
- **Раздел «Экспериментальное»** — удалён; его опции перенесены в «Главное меню».

### Изменено

- **Пересборка меню настроек** — разделы «Главное меню» и «Экспериментальное» объединены: опции `mainMenu` и пять переключателей `interfaceTweaks` (после разделителя) находятся в разделе «Главное меню»; скрытие HUD при зуме Ok Zoomer / Zoomify перенесено из «Виджетов» в «Интеграции»; выбор профиля HUD («Профиль раскладки HUD») вместе с «Сбросить профиль» и «Выровнять / сбросить позиции» перенесён в «Виджеты»; добавлены визуальные разделители групп (`RowKind.DIVIDER`).
- **Нижняя панель настроек** — остались только кнопки «Редактировать HUD» и «Готово»; переключатель профиля убран.
- **Sodium** — страница «ShOverlay: Экспериментальное» удалена, её переключатели `interfaceTweaks` перенесены на страницу «ShOverlay: Главное меню»; переключатели скрытия HUD при зуме перенесены на страницу «ShOverlay: Интеграции»; всего семь страниц.
- **Локализации** — синхронно обновлены `ru_ru.json` и `en_us.json`: удалены ключи пресета Xaero, `shoverlay.tab.experimental`, `shoverlay.page.experimental` и `shoverlay.config.profileButton`, обновлена подсказка `shoverlay.option.integrations_open_settings.tooltip`.
- **Тесты** — удалены `ShOverlayConfigMigrationTest` и `ShOverlayXaeroProfileTest`, добавлен `ShOverlayConfigResetTest`; обновлены `ShOverlayConfigLayoutTest`, `ShOverlayLangSyncTest`, `ShOverlayMainMenuTest`, `ShOverlayIrisPropertiesTest`. Всего 24 набора, 142 теста.
- **Документация** — обновлены `README.md`, `README.en.md`, `CHANGELOG.md`, `docs/CONFIGURATION.md`, `docs/DEVELOPMENT.md`, `docs/FAQ.md`, `IDEAS.md` и `forAI/RULES.md`.
- Версия мода поднята до `0.1.0`; стабильный релиз помечен как latest.

## [0.1.0-pre8] — 2027-01-01

Пре-релиз ветки `0.1.0`: скрытие Xaero's Minimap при зуме Ok Zoomer и Zoomify.

### Добавлено

- **Скрытие Xaero's Minimap при зуме** — при включённых опциях `hideHudOnOkZoomer` / `hideHudOnZoomify` (по умолчанию `true`) HUD Xaero's Minimap скрывается на время зума Ok Zoomer или Zoomify вместе с HUD ShOverlay. Реализовано опционально через официальный Fabric API `HudElementRegistry.replaceElement` для элемента `xaerohud:hud`: оригинал не вызывается, пока активен зум и включён соответствующий переключатель; классы Xaero's Minimap не используются, без мода интеграция ничего не делает. Если Xaero регистрирует элемент позже ShOverlay, установка повторяется на клиентских тиках (до 100 попыток) с записью предупреждения в лог при неудаче.
- **Чистая логика и тесты** — `ShOverlayXaeroZoom.shouldHideMinimap(...)` и JUnit 5-тест `ShOverlayXaeroZoomTest`; всего 25 наборов, 149 тестов.

### Изменено

- **Локализации** — синхронно обновлены подсказки `shoverlay.option.hide_hud_on_ok_zoomer.tooltip` и `shoverlay.option.hide_hud_on_zoomify.tooltip` в `ru_ru.json` и `en_us.json`: теперь упоминается скрытие Xaero's Minimap.
- **Документация** — обновлены `README.md`, `README.en.md`, `CHANGELOG.md`, `docs/CONFIGURATION.md`, `docs/DEVELOPMENT.md`, `docs/FAQ.md`, `IDEAS.md` и `forAI/RULES.md`.
- Версия мода поднята до `0.1.0-pre8`; архив `versions/0.1.0-pre7/` и релиз `v0.1.0-pre7` сохранены без изменений.

## [0.1.0-pre7] — 2027-01-01

Пре-релиз ветки `0.1.0`: исправление краша `0.1.0-pre6` при запуске игры.

### Исправлено

- **Краш при применении `AccessibilityOptionsScreenMixin`** — mixin использовал `@Shadow` для полей `options` и `list`, унаследованных от `OptionsSubScreen`, но Mixin не находит унаследованные поля в целевом классе `AccessibilityOptionsScreen` (`@Shadow field field_21336 was not located in the target class`), из-за чего игра падала на этапе инициализации. Доступ к полям вынесен в интерфейсный `@Accessor`-mixin `OptionsSubScreenMixin` и `ShOverlayOptionsSubScreenAccess`; поведение опции `removeNarrator` не изменилось.
- Версия мода поднята до `0.1.0-pre7`; архив `versions/0.1.0-pre6/` и релиз `v0.1.0-pre6` сохранены без изменений.

## [0.1.0-pre6] — 2027-01-01

Пре-релиз ветки `0.1.0`: доработка скрытия предупреждений несовместимых ресурспаков и полное отключение диктора.

### Добавлено

- **Полное отключение диктора (`interfaceTweaks.removeNarrator`)** — пятый переключатель по умолчанию `false` в разделе «Экспериментальное» и на странице Sodium «ShOverlay: Экспериментальное». При включении:
  - `GameNarratorMixin` подменяет библиотеку TTS на `Narrator.EMPTY`, принудительно возвращает статус `OFF` и `isActive() == false`, отключает проверку статуса, обновление статуса и очистку очереди;
  - `AccessibilityOptionsScreenMixin` убирает переключатели диктора и его горячей клавиши из раздела «Специальные возможности» (кнопка «Управление...» остаётся в сетке без пустого места);
  - `ChatOptionsScreenMixin` убирает переключатель диктора из настроек чата;
  - `AccessibilityOnboardingScreenMixin` убирает кнопку диктора с экрана первого запуска и не обращается к TTS при его закрытии;
  - Ctrl+B и озвучивание интерфейса/чата не работают.
- **Пропуск подтверждения несовместимого пака** — `TransferableSelectionListPackEntryMixin` при включённой `hideIncompatiblePackHighlight` теперь также пропускает `ConfirmScreen` в `PackEntry.handlePackSelection` и сразу выбирает несовместимый ресурспак; чистая логика — `ShOverlayInterfaceTweaks.shouldSkipIncompatiblePackConfirmation(...)`.
- **Тесты** — дополнены `ShOverlayInterfaceTweaksTest`, `ShOverlayConfigMigrationTest` и `ShOverlayLangSyncTest`; всего 24 набора, 146 тестов.

### Изменено

- **Опция `hideIncompatiblePackHighlight`** — переименована в интерфейсе в «Скрыть предупреждения несовместимых паков» / «Hide warnings for incompatible packs» и теперь убирает не только красную заливку, но и меню подтверждения выбора; предупреждение «Несовместимо» при наведении остаётся.
- **Sodium** — на странице «ShOverlay: Экспериментальное» теперь пять переключателей `interfaceTweaks`.
- **Локализации** — добавлены ключи RU/EN `shoverlay.option.remove_narrator` и `.tooltip`, обновлены тексты `hide_incompatible_pack_highlight`.
- **Документация** — обновлены `README.md`, `README.en.md`, `CHANGELOG.md`, `docs/CONFIGURATION.md`, `docs/DEVELOPMENT.md`, `docs/FAQ.md`, `IDEAS.md` и `forAI/RULES.md`.
- Версия мода поднята до `0.1.0-pre6`.

## [0.1.0-pre5] — 2027-01-01

Пре-релиз ветки `0.1.0`: опциональное скрытие лишних элементов ванильного интерфейса.

### Добавлено

- **Настройки интерфейса (`interfaceTweaks`)** — новый блок `config/shoverlay.json` с четырьмя переключателями по умолчанию `false` в разделе «Экспериментальное» экрана настроек и на странице Sodium «ShOverlay: Экспериментальное»:
  - «Скрыть „Собираемые данные...“ и „Титры и атрибуции...“» (`hideOptionsExtraButtons`) — `OptionsScreenMixin` удаляет кнопки `options.telemetry` и `options.credits_and_attribution` после `init()` через `ShOverlayScreenAccess`; остальные восемь кнопок занимают ровно четыре ряда.
  - «Пропускать меню бэкапа при входе в мир» (`skipWorldBackupPrompt`) — `WorldOpenFlowsMixin` пропускает `BackupConfirmScreen` в `openWorldCheckVersionCompatibility` (при совместимом мире) и `askForBackup`, сразу загружая мир без создания резервной копии; несовместимый мир по-прежнему показывает `AlertScreen`, а `EditWorldScreen` (Optimize World) не затрагивается.
  - «Скрыть встроенные ресурспаки» (`hideBuiltInResourcePacks`) — `PackSelectionModelMixin` фильтрует `high_contrast` и `programmer_art` только в `getUnselected()` («Доступные»); уже выбранные паки остаются в «Выбранных».
  - «Убрать красную подсветку несовместимых паков» (`hideIncompatiblePackHighlight`) — `TransferableSelectionListPackEntryMixin` через `@ModifyConstant` отключает только заливку `-8978432` в `PackEntry.renderContent`; предупреждение «Несовместимо» и `ConfirmScreen` сохраняются.
- **Чистая логика и тесты** — `ShOverlayInterfaceTweaks` (`shouldHideOptionsButton`, `isHiddenBuiltInPack`, `isIncompatiblePackHighlight`) и `ShOverlayInterfaceTweaksTest`; обновлены `ShOverlayConfigMigrationTest` (блок `interfaceTweaks` в старых конфигах) и `ShOverlayLangSyncTest`; всего 24 набора, 144 теста.

### Изменено

- **Sodium** — добавлена восьмая страница «ShOverlay: Экспериментальное» с четырьмя переключателями `interfaceTweaks`; раздел «Экспериментальное» экрана ShOverlay больше не пуст.
- **Локализации** — синхронно добавлены ключи RU/EN `shoverlay.option.{hide_options_extra_buttons,skip_world_backup_prompt,hide_builtin_resource_packs,hide_incompatible_pack_highlight}` и их `.tooltip`.
- **Документация** — обновлены `README.md`, `README.en.md`, `CHANGELOG.md`, `docs/CONFIGURATION.md`, `docs/DEVELOPMENT.md`, `docs/FAQ.md`, `IDEAS.md` и `forAI/RULES.md`.
- Версия мода поднята до `0.1.0-pre5`.

## [0.1.0-pre4] — 2027-01-01

Пре-релиз ветки `0.1.0`: отдельная вкладка «Главное меню» и рабочие интеграции с Xaero's Minimap и Iris Shaders.

### Добавлено

- **Вкладка «Главное меню»** — опции `mainMenu` перенесены из раздела «Экспериментальное» в новый раздел «Главное меню» экрана настроек ShOverlay и на страницу Sodium «ShOverlay: Главное меню»; раздел «Экспериментальное» и страница Sodium «ShOverlay: Экспериментальное» заменена страницей «ShOverlay: Главное меню» и оставлена пустой для будущих опций. Подсказка «Настройка главного меню» больше не называет функцию экспериментальной.
- **Xaero's Minimap** — раздел «Интеграции» и страница Sodium «ShOverlay: Интеграции»: кнопка «Применить пресет Xaero» по явному нажатию копирует встроенный пресет `shadowis` (`shadowis.cfg`, `entity_radar_categories/shadowis.cfg.json`, `info_display_config/shadowis.cfg.txt`) в `config/xaero/minimap/profiles/`, сохраняет существующие файлы как `*.shoverlay-backup-<время>` и выставляет `current_profile = shadowis` в `config/xaero/minimap/client.cfg` (остальные строки, комментарии и CRLF/LF сохраняются, запись атомарная). Автоматически при запуске пресет не применяется; без Xaero кнопка сообщает, что мод не установлен.
- **Iris Shaders** — блок конфига `irisShaders` (`autoApply: false`, `shadersEnabled: true`, `shaderPack: ""`): переключатели «Iris: включить шейдеры» и «Iris: авто-применение при запуске», выбор шейдерпака из папки `shaderpacks` (zip-архивы и папки, кроме `*.disabled`; «Не менять» оставляет текущее значение) и кнопка «Применить настройки Iris». `config/iris.properties` обновляется чистой логикой `ShOverlayIrisProperties` (ключи `enableShaders` и `shaderPack`, комментарии/строки/CRLF сохраняются, атомарная запись); живое применение — через безопасную кэшированную рефлексию `IrisShadersCompat` (`Iris.getIrisConfig()`, `IrisConfig.setShadersEnabled`, `setShaderPackName`, `save`, `Iris.reload()`) в полной обёртке `try-catch`. При `autoApply` настройки пишутся при старте и один раз применяются в Iris на первом экране; без Iris опции ничего не делают.
- **Sodium** — кнопка «Открыть настройки ShOverlay» и тумблеры Iris на странице «ShOverlay: Интеграции»; всего семь страниц настроек.

### Изменено

- **Чистая логика и тесты** — добавлены `ShOverlayXaeroProfile` (замена `current_profile` в `client.cfg`), `ShOverlayIrisProperties` (правка `iris.properties`), JUnit 5-тесты `ShOverlayXaeroProfileTest` и `ShOverlayIrisPropertiesTest`; обновлены `ShOverlayConfigMigrationTest` (сброс настроек с `irisShaders`) и `ShOverlayLangSyncTest` (новые ключи локализаций и вкладок); всего 23 набора, 139 тестов.
- **Локализации** — синхронно добавлены ключи RU/EN для вкладок «Главное меню» и «Интеграции», страниц Sodium, опций и статусов Xaero/Iris и строки результата.
- **Документация** — обновлены `README.md`, `README.en.md`, `CHANGELOG.md`, `docs/CONFIGURATION.md`, `docs/DEVELOPMENT.md`, `docs/FAQ.md`, `IDEAS.md` и `forAI/RULES.md`.
- Версия мода поднята до `0.1.0-pre4`.

## [0.1.0-pre3] — 2026-12-31

Пре-релиз ветки `0.1.0`: скрытие кнопки Realms в главном меню с перестройкой сетки и опциональные интеграции с Zoomify, AppleSkin, Iris Shaders и Xaero's Minimap.

### Добавлено

- **Скрытие кнопки Realms** — опция `mainMenu.hideRealms` (по умолчанию `true`, работает при `mainMenu.enabled: true`): кнопка Realms (`menu.online`) удаляется из `TitleScreen` на первом `render`/`mouseClicked` после всех событий инициализации (включая Mod Menu), уведомления Realms отключаются, а нижние ряды кнопок компактно сдвигаются вверх без пустого места. Если ряд Realms занят кнопкой Mods (режимы SHRINK/ICON) или других кнопок ниже нет, сдвиг не выполняется. Переключатель «Скрыть кнопку Realms» в разделе «Экспериментальное» и на странице Sodium «ShOverlay: Экспериментальное».
- **Zoomify** — опция `hideHudOnZoomify` (по умолчанию `true`) скрывает весь HUD ShOverlay на время основного или дополнительного зума (`ZoomifyCompat`, безопасная кэшированная рефлексия `dev.isxander.zoomify.Zoomify`, fallback-поиск `Zoomify.class`) с переключателем «Скрывать HUD при зуме (Zoomify)» в разделе «Виджеты» и на странице Sodium «ShOverlay: HUD».
- **AppleSkin** — строка прочности ShOverlay вставляется перед специальной строкой FoodOverlay AppleSkin (`FoodOverlayTextComponent`) в подсказке предмета, иначе добавляется в конец (`AppleSkinCompat`, определение по имени класса без жёстких ссылок).
- **Iris Shaders и Xaero's Minimap** — проверка через `FabricLoader` и логирование версий/статуса в `OptimizationStackCompat`, записи в `suggests`.
- **Чистые проверки** — `ShOverlayMainMenu.shouldHideRealms(...)`, `ShOverlayMainMenu.compactRowsAfterRemoval(...)`, `AppleSkinCompat.insertionIndex(...)`, `ZoomifyCompat.shouldHideHud(...)` и JUnit 5-тесты.

### Изменено

- **Список интеграций** — в `OptimizationStackCompat.INTEGRATIONS` и `fabric.mod.json` (`suggests`) добавлены `zoomify`, `appleskin`, `iris`, `xaerominimap`.
- **Локализации** — добавлены синхронные ключи RU/EN `shoverlay.option.main_menu_hide_realms[.tooltip]` и `shoverlay.option.hide_hud_on_zoomify[.tooltip]`.
- **Документация** — обновлены `README.md`, `README.en.md`, `CHANGELOG.md`, `docs/CONFIGURATION.md`, `docs/FAQ.md`, `docs/DEVELOPMENT.md`, `IDEAS.md` и `forAI/RULES.md`; из `IDEAS.md` удалена устаревшая строка «Гамма (ночное зрение)» (клиентское ночное зрение реализовано в 0.0.6 как эффект Night Vision).
- Версия мода поднята до `0.1.0-pre3`.

### Тесты

- Добавлены `ZoomifyCompatTest`, `AppleSkinCompatTest`, тесты `hideRealms` и компактного сдвига рядов, обновлены тесты интеграций и локализаций; всего 21 набор, 128 тестов.

## [0.1.0-pre2] — 2026-12-31

Пре-релиз ветки `0.1.0`: опциональное скрытие индикатора версии/загрузчика и уведомления об авторских правах в главном меню и очистка вкладки «О моде».

### Добавлено

- **Скрытие индикатора версии и загрузчика** — опция `mainMenu.hideVersion` (по умолчанию `true`): при включённом главном меню строка `Minecraft 1.21.11 / Fabric (N модов)` не рисуется; переключатель «Скрыть версию и загрузчик» в разделе «Экспериментальное» и на странице Sodium «ShOverlay: Экспериментальное».
- **Скрытие уведомления об авторских правах** — опция `mainMenu.hideCopyright` (по умолчанию `true`): кнопка `PlainTextButton` с ключом `title.credits` удаляется из `TitleScreen` после `init()`; переключатель «Скрыть уведомление об авторских правах» там же.
- **Чистые проверки** — `ShOverlayMainMenu.shouldHideVersion(...)` и `shouldHideCopyright(...)` с JUnit 5-тестами; `ShOverlayScreenAccess` и `ScreenMixin` дают безопасное удаление виджета через `Screen.removeWidget`.

### Изменено

- **Вкладка «О моде»** — убраны строки статуса интеграций; остались версия, автор и кнопка сброса всех настроек. Полный перечень поддерживаемых модов с минимальными версиями сохранён в `README.md` / `README.en.md` (раздел «Совместимость и интеграции»), а статус интеграций по-прежнему пишется в лог при запуске.
- **Локализации** — добавлены синхронные ключи RU/EN для новых опций, удалены неиспользуемые ключи `shoverlay.about.*` со списком интеграций.
- **Совместимость** — скрытие версии реализовано через `@ModifyArg` аргумента `GuiGraphics.drawString(...)` и не конфликтует с `@ModifyArg` Mod Menu; при `mainMenu.enabled: false` ни один mixin не вмешивается в главное меню.
- Версия мода поднята до `0.1.0-pre2`; обновлены `README.md`, `README.en.md`, `CHANGELOG.md`, `docs/CONFIGURATION.md`, `docs/FAQ.md`, `docs/DEVELOPMENT.md`, `IDEAS.md` и `forAI/RULES.md`.

### Тесты

- Добавлены тесты значений по умолчанию и миграции `hideVersion`/`hideCopyright`, независимого скрытия версии и копирайта, отсутствия ключей списка интеграций в локализациях и сохранения перечня модов в `README.md` / `README.en.md`; всего 19 наборов, 116 тестов.

## [0.1.0-pre1] — 2026-12-31

Пре-релиз ветки `0.1.0`: исправления по аудиту `0.0.8` и клавиша быстрого скрытия/показа HUD.

### Добавлено

- **Клавиша быстрого скрытия/показа HUD** — переназначаемая клавиша (по умолчанию `F8`) временно скрывает весь HUD ShOverlay; состояние сбрасывается при выходе из мира.
- **Текущий пресет графики** — экран настроек ShOverlay и страница Sodium показывают активный пресет или состояние «Пользовательский» / «Custom»; добавлены синхронные ключи локализации.

### Исправлено

- **Миграция `config/fpsmod.json`** — значения FPS и счётчиков переносятся после инициализации профилей и сохраняются в `profiles.pvp`; миграция также выполняется при повреждённом `shoverlay.json`.
- **Резервная копия битого конфига** — `backupBrokenConfig` пробует `Files.move`, затем `Files.copy`; если оба варианта не удались, запись конфига блокируется (`saveDisabled`), исходный файл не перезаписывается.
- **Пресеты графики** — `ShOverlayGraphics.currentPreset` возвращает `Optional` без ложного fallback по дальности прорисовки; сравнение учитывает дополнительные параметры базового пресета Minecraft и безопасно при отсутствии GPU-устройства.
- **Главное меню** — несколько полноширинных и квадратных кнопок получают отдельные строки и позиции без наложений, раскладка остаётся идемпотентной.
- **Переполнения** — `ShOverlayLayout.snapScale` и `ShOverlayGridSnap.normalizeStep` безопасно обрабатывают `Integer.MIN_VALUE` и `Integer.MAX_VALUE`.
- **Экран настроек** — значения обрезаются по области прокрутки, hover учитывает viewport, состояние переключателей берётся из boolean, клик по слайдеру вне контрола передаётся дальше.
- **Сброс настроек** — `resetToDefaults()` использует общий `copyFrom(...)`.

### Изменено

- Версия мода поднята до `0.1.0-pre1`; обновлены `README.md`, `README.en.md`, `docs/FAQ.md`, `docs/DEVELOPMENT.md`, `IDEAS.md` и `forAI/RULES.md`.

### Тесты

- Добавлены тесты миграции конфига, скрытия HUD и расширены тесты главного меню, раскладки, сетки, пресетов графики и локализаций; всего 19 наборов, 113 тестов.

## [0.0.8] — 2026-12-31

Стабильный релиз: отдельная опция удаления сплэш-надписи на главном меню.

### Добавлено

- **Отдельное скрытие сплэш-надписи** — новая опция `mainMenu.hideSplash` (по умолчанию `true`) в разделе «Экспериментальное» и на странице Sodium «ShOverlay: Экспериментальное». Позволяет убрать только жёлтый текст сплэша, оставив логотип MINECRAFT и подзаголовок Edition (`hideLogo: false`, `hideSplash: true`), или наоборот.
- **Чистые проверки** — `ShOverlayMainMenu.shouldHideLogo(...)` и `shouldHideSplash(...)` (JUnit 5-тест на независимое скрытие логотипа и сплэша).

### Изменено

- `mainMenu.hideLogo` теперь отвечает только за логотип MINECRAFT и подзаголовок Edition; сплэш управляется отдельной опцией `hideSplash`. В старых конфигах без поля `hideSplash` оно получает значение по умолчанию `true`, сохраняя прежний вид.
- Опция «Скрыть логотип и сплэш» переименована в «Скрыть логотип» (`Hide logo`), добавлена опция «Скрыть сплэш» (`Hide splash`) в `ru_ru.json` и `en_us.json`.
- Версия мода поднята до `0.0.8`; обновлены `README.md`, `README.en.md`, `docs/CONFIGURATION.md`, `docs/FAQ.md`, `docs/DEVELOPMENT.md`, `IDEAS.md` и `forAI/RULES.md`.

### Тесты

- Добавлен тест независимого скрытия логотипа и сплэша; всего 17 наборов, 102 теста.

## [0.0.7] — 2026-12-31

Стабильный релиз: настройка главного меню выключена по умолчанию и перенесена в новую вкладку «Экспериментальное».

### Изменено

- **Главное меню по умолчанию выключено** — `mainMenu.enabled` теперь `false` в новом конфиге, после сброса настроек и в Sodium (`setDefaultValue(false)`). Главное меню Minecraft остаётся полностью ванильным, пока пользователь сам не включит «Настройка главного меню».
- **Новая вкладка «Экспериментальное»** — опции главного меню перенесены из раздела «Внешний вид» в отдельную вкладку «Экспериментальное» экрана настроек ShOverlay (между «Графика» и «О моде»).
- **Sodium** — страница «ShOverlay: Главное меню» переименована в «ShOverlay: Экспериментальное» (`shoverlay.page.experimental`), её опции главного меню также выключены по умолчанию.
- **Интерфейс** — ширина боковой панели экрана настроек увеличена со 130 до 140 px, чтобы подпись «Экспериментальное» помещалась целиком.
- **Локализации** — добавлены ключи `shoverlay.tab.experimental` и `shoverlay.page.experimental`, обновлены подсказки опций главного меню в `ru_ru.json` и `en_us.json`.
- Версия мода поднята до `0.0.7`; обновлены `README.md`, `README.en.md`, `docs/CONFIGURATION.md`, `docs/FAQ.md`, `docs/DEVELOPMENT.md`, `IDEAS.md` и `forAI/RULES.md`.

### Тесты

- Обновлены тесты значений по умолчанию и миграции главного меню, геометрии пяти вкладок и локализаций; всего 17 наборов, 101 тест.

## [0.0.6] — 2026-12-31

Стабильный релиз с клиентским ночным зрением (эффект Night Vision, не гамма).

### Добавлено

- **Клиентское ночное зрение** — опция `nightVision` (по умолчанию `false`) в разделе «Графика» экрана настроек и на странице Sodium «ShOverlay: Графика». Включает эффект ночного зрения только на клиенте без зелья, без изменения гаммы и без записи в `options.txt`: мир становится ярким в темноте и пещерах, другие игроки и сервер ничего не замечают. Переключатель «Ночное зрение (клиентское): Вкл/Выкл».
- **Чистая логика `ShOverlayNightVision`** — `shouldOverride`, `overridesHasEffect`, `nightVisionScale` и `FULL_SCALE = 1.0F` без зависимостей от Minecraft/Fabric; покрыта JUnit 5-тестами `ShOverlayNightVisionTest`.
- **Клиентские mixin'ы** — `LivingEntityMixin` подменяет `hasEffect(NIGHT_VISION)` только для локального игрока при включённой опции, `GameRendererMixin` возвращает полную шкалу `getNightVisionScale` (1.0) без мигания в конце эффекта; оба зарегистрированы в `shoverlay.mixins.json` (`client`).
- **Локализации** — синхронные ключи `shoverlay.option.night_vision` и `shoverlay.option.night_vision.tooltip` в `ru_ru.json` и `en_us.json`, упоминание ночного зрения в описании мода.

### Изменено

- Версия мода поднята до `0.0.6`.
- Обновлены `README.md`, `README.en.md`, `docs/CONFIGURATION.md`, `docs/FAQ.md`, `docs/DEVELOPMENT.md`, `IDEAS.md`, `forAI/RULES.md` и описание мода в `fabric.mod.json`.

### Тесты

- Добавлен набор `ShOverlayNightVisionTest` (3 теста) и проверка новых ключей локализации в `ShOverlayLangSyncTest`; всего 17 наборов, 101 тест.

## [0.0.5] — 2026-12-30

Стабильный релиз с опциональной настройкой главного меню Minecraft (`TitleScreen`).

### Добавлено

- **Блок конфига `mainMenu`** (`enabled`, `leftAlignButtons`, `hideLogo`, `blockBackground`) с безопасными значениями по умолчанию и автоматической миграцией старых `config/shoverlay.json`, в которых этого блока ещё не было. При `enabled: false` главное меню остаётся полностью ванильным.
- **Фон главного меню** — замена панорамы тайловой текстурой блока 32×32 (`DIRT`, `COBBLESTONE`, `END_STONE`, `NETHERRACK`), режим `RANDOM` выбирает один блок один раз при открытии/инициализации `TitleScreen` без мерцания по кадрам, режим `VANILLA` оставляет ванильную панораму. Поверх текстуры рисуется полупрозрачное чёрное затемнение 50% (`0x80000000`).
- **Скрытие логотипа** — при `hideLogo: true` полностью скрываются логотип MINECRAFT, подзаголовок Edition и жёлтый текст сплэша.
- **Левое выравнивание кнопок** — при `leftAlignButtons: true` кнопки главного меню (Singleplayer, Multiplayer, Mods, Options, Quit, язык, специальные возможности и другие) сдвигаются влево с отступом 28 px и выравниваются по вертикальному центру; поддерживаются все варианты кнопки Mod Menu без наложений, а также совместимость с ImmediatelyFast и Resourcify.
- **Настройки в интерфейсе** — четыре опции главного меню добавлены в раздел «Внешний вид» встроенного экрана и на страницу Sodium «ShOverlay: Главное меню».
- **Локализации** — синхронные ключи для всех новых опций и режимов фона в `ru_ru.json` и `en_us.json`.
- **Тесты JUnit 5** — значения по умолчанию, миграция старого конфига, сериализация/десериализация, все режимы `blockBackground`, выбор случайного блока, геометрия левого выравнивания и совместимость с Mod Menu, синхронизация локализаций.

### Изменено

- Версия мода поднята до `0.0.5`.
- Обновлены `README.md`, `README.en.md`, `docs/CONFIGURATION.md`, `docs/FAQ.md`, `docs/DEVELOPMENT.md`, `IDEAS.md` и описание мода в `fabric.mod.json`.

## [0.0.4] — 2026-12-30

Стабильный релиз с удалением HUD-виджета задержки до сервера.

### Удалено

- **HUD-виджет задержки до сервера** — удалены получение, расчёт и обновление задержки, отрисовка в основном HUD и редакторе HUD, перетаскивание и превью.
- **Настройки задержки до сервера** — удалены поля `ping.enabled`, `ping.posX`, `ping.posY`, `ping.hideInSingleplayer`, класс `Ping`, геттеры/сеттеры, сброс и нормализация из `ShOverlayConfig` и всех профилей (PvP, Строительство, Минимализм).
- **Интерфейс настроек** — удалены переключатели из раздела «Виджеты» встроенного экрана и со страницы Sodium «ShOverlay: HUD».
- **Локализации** — удалены ключи `shoverlay.config.pingEnabled`, `shoverlay.config.pingHideSingleplayer`, `shoverlay.option.ping_enabled`, `shoverlay.option.ping_enabled.tooltip`, `shoverlay.option.ping_hide_singleplayer`, `shoverlay.option.ping_hide_singleplayer.tooltip` из `ru_ru.json` и `en_us.json`, а также упоминания виджета в описаниях и подсказках.
- **Тесты и документация** — удалены проверки и упоминания виджета из JUnit 5-тестов, `README.md`, `README.en.md`, `docs/*`, `IDEAS.md`, `forAI/RULES.md` и описания мода в `fabric.mod.json`.

### Изменено

- Старые `config/shoverlay.json` с блоком `ping` загружаются без ошибок и предупреждений: неизвестные поля игнорируются.
- Версия мода поднята до `0.0.4`.

## [0.0.3] — 2026-12-30

Стабильный релиз с новыми опциональными интеграциями (Just Enough Items, MezzConfig, Fabric Language Kotlin) и обновлённой совместимостью с Ok Zoomer 16.x и ZakoOpt 2.1.x.

### Добавлено

- **Just Enough Items (JEI)** (`jei`, версия `27.55.0.122+`) — статус и версия в разделе «О моде» и в логе запуска, только `FabricLoader` по id без жёстких ссылок на классы JEI; при открытых экранах (включая рецепты и оверлеи JEI) HUD ShOverlay не рисуется, поэтому не конфликтует с JEI. В `suggests` указан `"jei": "*"`.
- **MezzConfig** (`mezzconfig`, любая версия) — статус и версия в разделе «О моде» и в логе запуска через `FabricLoader`; в `suggests` — `"mezzconfig": "*"`.
- **Fabric Language Kotlin** (`fabric-language-kotlin`, любая версия) — статус и версия в разделе «О моде» и в логе запуска через `FabricLoader`; в `suggests` — `"fabric-language-kotlin": "*"`.
- **Fallback-поиск класса Ok Zoomer** — `OkZoomerCompat` дополнительно ищет `Zoom.class` в файлах мода `ok_zoomer` при смене пакета в ветке 16.x; результат кэшируется, все ошибки перехватываются. Работает и на Ok Zoomer 10.x, и на 16.x.

### Изменено

- **Ok Zoomer** — проверенная минимальная версия обновлена до `16.0.0` (поддерживаются 10.x и 16.x), `suggests`: `"ok_zoomer": ">=16.0.0"`.
- **ZakoOpt** — проверенная минимальная версия обновлена до `2.1.12`, подтверждена совместимость с кэшированием HUD и авто-скрытием FPS при оверлее мониторинга F6 (`zako.opt.bench.MonitorScreen#shown()`/поле `shown`), `suggests`: `"zakoopt": ">=2.1.12"`.
- **Экран «О моде»** — автоматически показывает все 13 интеграций стека совместимости; локализации `ru_ru.json` и `en_us.json` синхронно обновлены.
- Документация (`README.md`, `README.en.md`, `docs/*`, `IDEAS.md`, `forAI/RULES.md`) обновлена под релиз `0.0.3`.
- Версия мода поднята до `0.0.3`.

### Совместимость

- Полный стек опциональных интеграций (`suggests`): Sodium, Lithium, FerriteCore, EntityCulling, ZakoOpt 2.1.12+, ImmediatelyFast, Mod Menu, Placeholder API, Ok Zoomer 16.0.0+ (10.x также поддерживается), Resourcify, Just Enough Items, MezzConfig и Fabric Language Kotlin.
- В `depends` только `fabricloader >=0.17.3`, `minecraft ~1.21.11`, `java >=21` и `fabric-api >=0.135.1+1.21.11`.

### Тесты

- JUnit 5-тесты обновлены: `OptimizationStackCompatTest` проверяет `jei` (`27.55.0.122`, `Just Enough Items`), `mezzconfig` (`MezzConfig`) и `fabric-language-kotlin` (`Fabric Language Kotlin`), `OkZoomerCompatTest` — минимальную версию 16.0.0 и fallback-поиск класса, `ZakoOptCompatTest` — минимальную версию 2.1.12 (всего 84 теста).

## [0.0.2] — 2026-12-30

Стабильный релиз, закрывающий серию `0.0.2-pre*`: новые виджеты HUD, профили раскладки, отдельный редактор с магнитной сеткой, двухколоночный интерфейс в стиле Sodium, компактные двухцветные подписи и интеграции с Ok Zoomer и Resourcify.

### Добавлено

- **CPS-счётчик** — клики в секунду в скользящем окне 1000 мс для ЛКМ и ПКМ (`CPS 12 | 8` или `CPS 12`), перехват кликов клиентским mixin `MouseHandler` только в игровом режиме, сброс при выходе из мира.
- **Счётчик пинга** — текущий пинг до сервера (`Ping 24 ms`); в одиночной игре `Ping 0 ms` или скрытие переключателем `hideInSingleplayer`.
- **Виджет координат** — `XYZ 120, 64, -340` и направление взгляда (`N/NE/E/SE/S/SW/W/NW` или 4 стороны), выбор одной или двух строк, общий стиль CPS / Пинга / Координат (цвет, размер 50–200%, тень, фон).
- **Профили HUD** — **PvP**, **Строительство** и **Минимализм**: собственные видимость, позиции и стили виджетов, переключение одним кликом, сброс профиля и миграция конфига `0.0.1`.
- **Отдельный редактор HUD** (`ShOverlayHudEditorScreen`) — чистый экран без перекрывающих настроек, нижняя панель «Сетка: ВКЛ/ВЫКЛ», «Сбросить позиции», «Назад».
- **Магнитная сетка и направляющие** — шаг 4/8/16 px, выравнивание по центру экрана и краям/центрам других виджетов, отключение привязки удержанием **Shift**.
- **Компактные двухцветные подписи** (`compactLabels`, по умолчанию `true`) — `FPS 120`, `CPS 12 | 8`, `Ping 24 ms`, `XYZ 120, 64, -340`, `Facing N`: метки приглушённым серым, значения выбранным цветом; при выключении возвращается формат с двоеточием.
- **Единый padding подложек** (`ShOverlayLayout.paddedBounds`) — одинаковые отступы и масштабирование у FPS, счётчиков предметов, CPS, пинга и координат.
- **Интеграция с Ok Zoomer** (`ok_zoomer >=10.0.0-beta.11`, только `suggests`) — опция `hideHudOnOkZoomer` (по умолчанию `true`) скрывает весь HUD на время зума через безопасную кэшированную рефлексию `Zoom#isZooming()`.
- **Интеграция с Resourcify** (`resourcify: "*"` строго в `suggests`) — версия мода логируется при запуске, статус «Подключён (версия)» / «Не установлен» отображается в разделе «О моде»; быстрый переключатель языка RU / EN через штатный `reloadResourcePacks()` корректно работает вместе с Resourcify.
- **Новый стандарт имён архивов Modrinth** — `shoverlay-<mod_version>+1.21.11-fabric.jar` и `shoverlay-<mod_version>+1.21.11-fabric-sources.jar` (для релиза: `shoverlay-0.0.2+1.21.11-fabric.jar` и `shoverlay-0.0.2+1.21.11-fabric-sources.jar`).

### Изменено

- **Экран настроек** полностью переработан в минималистичный двухколоночный дизайн в стиле Sodium: левая панель разделов «Виджеты», «Внешний вид», «Графика», «О моде» (~130 px), правая прокручиваемая область строк 24–26 px, нижняя панель «Редактировать HUD», профиль и «Готово».
- **Sodium** — пять страниц настроек через официальный Config API, включая «ShOverlay: HUD» с профилями, CPS, пингом, координатами, сеткой и компактными подписями.
- Локализации `en_us.json` и `ru_ru.json` синхронно дополнены ключами новых виджетов, профилей, редактора HUD, компактных подписей, Ok Zoomer, Resourcify и статусов интеграций.
- Документация (`README.md`, `README.en.md`, `docs/*`, `IDEAS.md`, `forAI/RULES.md`) обновлена под стабильный релиз `0.0.2`.

### Совместимость

- Полный стек опциональных интеграций (`suggests`): Sodium, Lithium, FerriteCore, EntityCulling, ZakoOpt, ImmediatelyFast, Mod Menu, Placeholder API, Ok Zoomer и Resourcify.
- В `depends` только `fabricloader >=0.17.3`, `minecraft ~1.21.11`, `java >=21` и `fabric-api >=0.135.1+1.21.11`.

### Тесты

- 15 наборов JUnit 5 и 83 проходящих теста, включая обновлённый `OptimizationStackCompatTest` с проверкой Resourcify (`*`).

## [0.0.2-pre2.4] - 2026-12-30

Опциональная совместимость с Ok Zoomer и скрытие HUD при зуме.

### Добавлено

- **Совместимость с Ok Zoomer** (`ok_zoomer`): мод указан строго в `suggests` (`>=10.0.0-beta.11`), добавлен в `OptimizationStackCompat` и в раздел «О моде».
- **`OkZoomerCompat`** — определение установленного мода через `FabricLoader.isModLoaded("ok_zoomer")`, безопасная кэшированная рефлексия по `page.langeweile.ok_zoomer.zoom.Zoom#isZooming()` (с резервным чтением поля `zooming`) в полной обёртке `try-catch`: при отсутствии мода или смене внутреннего API интеграция отключается без исключений.
- **Опция «Скрывать HUD при зуме (Ok Zoomer)»** (`hideHudOnOkZoomer`, по умолчанию `true`) в разделе «Виджеты» экрана настроек и на странице Sodium «ShOverlay: HUD». Пока активен зум Ok Zoomer, весь оверлей ShOverlay (FPS, счётчики, CPS, пинг, координаты) скрывается и возвращается сразу после окончания зума.
- **JUnit 5-тесты `OkZoomerCompatTest`** — чистая логика скрытия, безопасность рефлексии без мода, значение по умолчанию и проверка минимальной версии.

### Изменено

- `ShOverlay.renderHud` проверяет `OkZoomerCompat.isHudHidden(config.hideHudOnOkZoomer)` до отрисовки виджетов.
- `ShOverlayConfig.resetToDefaults` сбрасывает `hideHudOnOkZoomer` в `true`.
- Локализации `ru_ru.json` и `en_us.json` синхронно дополнены ключами `shoverlay.option.hide_hud_on_ok_zoomer` и `shoverlay.option.hide_hud_on_ok_zoomer.tooltip`, описание в разделе «О моде» упоминает Ok Zoomer.
- Обновлены `README.md`, `README.en.md`, `docs/CONFIGURATION.md`, `docs/DEVELOPMENT.md`, `docs/FAQ.md`, `IDEAS.md` и `forAI/RULES.md`.
- Версия мода поднята до `0.0.2-pre2.4`.

### Тесты

- Добавлено 5 JUnit 5-тестов совместимости с Ok Zoomer и переводов (всего 83 теста).

## [0.0.2-pre2.3] - 2026-12-30

Компактные подписи, двухцветный текст и ровный padding подложек.

### Добавлено

- **Опция «Компактные подписи»** (`compactLabels`, по умолчанию `true`) в профилях HUD, разделе «Внешний вид» экрана настроек и на странице Sodium «ShOverlay: HUD».
- **Компактный формат подписей** без двоеточия: `FPS 120`, `CPS 12 | 8`, `Ping 24 ms`, `XYZ 120, 64, -340`, `Facing N`. При выключенной опции сохраняется классический формат с `: `.
- **Двухцветная отрисовка**: метки `FPS`, `CPS`, `Ping`, `XYZ`, `Facing` и разделитель ` | ` рисуются приглушённым серым, а числа и значения — выбранным ярким цветом виджета (с сохранением альфы для тусклого превью).
- **Чистый класс `ShOverlayText`** — сегменты строк (`LABEL`/`VALUE`), форматирование FPS, CPS, пинга, координат и направления, покрыт JUnit 5-тестами.
- **Единый padding подложек** (`ShOverlayLayout.paddingX/paddingY/paddedBounds`): одинаковый отступ со всех сторон у FPS, счётчиков предметов, CPS, пинга и координат; масштабируется вместе с виджетом и используется в редакторе HUD для hover/рамки.

### Изменено

- `ShOverlayConfig` и `LayoutProfile` хранят `compactLabels` (копируется в профили и сбрасывается настройками по умолчанию); добавлены методы `fpsLines`, `cpsLines`, `pingLines`, `coordinateTextLines`.
- `ShOverlay` и `ShOverlayHudEditorScreen` рисуют строки по сегментам и используют `fillWidgetBackground` / `ShOverlay.backgroundBounds`; `GuiGraphics.nextStratum()` между фоном и текстом сохранён.
- Локализации `ru_ru.json` и `en_us.json` синхронно дополнены ключами `shoverlay.option.compact_labels` и `shoverlay.option.compact_labels.tooltip`.
- Обновлены `README.md`, `README.en.md`, `docs/CONFIGURATION.md`, `docs/DEVELOPMENT.md` и `docs/FAQ.md`.
- Версия мода поднята до `0.0.2-pre2.3`.

### Тесты

- Добавлено 11 JUnit 5-тестов форматирования подписей, цветов, профилей, padding и переводов (всего 78 тестов).

## [0.0.2-pre2.2] - 2026-12-30

Минималистичный двухколоночный экран настроек.

### Добавлено

- **Двухколоночный экран настроек ShOverlay** — тёмная полупрозрачная подложка, тонкие разделители 1 px, левая панель навигации (~130 px) с разделами «Виджеты», «Внешний вид», «Графика» и «О моде», правая прокручиваемая область строк высотой 24 px.
- **Раздел «Виджеты»** — показ FPS и подписи, CPS (ЛКМ/ПКМ), пинг, координаты (направление, 8 сторон, две строки), счётчики предметов, прочность в описании, авто-скрытие FPS при оверлее ZakoOpt, магнитная сетка, шаг сетки и сброс позиций/профиля.
- **Раздел «Внешний вид»** — цвет, размер (50–200%, шаг 25), тень и фон для FPS, виджетов CPS/пинга/координат и счётчиков предметов; выбор цвета и ползунки размера.
- **Раздел «Графика»** — пять пресетов графики и переключатель языка RU / EN.
- **Раздел «О моде»** — версия, автор, статус всех интеграций и кнопка «Сбросить все настройки».
- **Нижняя панель действий** — «Редактировать HUD», переключатель «Профиль: PvP / Строительство / Минимализм» и «Готово».
- Чистая геометрия `ShOverlayConfigLayout` и JUnit 5-тесты `ShOverlayConfigLayoutTest`, а также тест синхронности локализаций `ShOverlayLangSyncTest`.

### Изменено

- `ShOverlayConfigScreen` полностью переписан под минималистичный двухколоночный интерфейс со скроллом, scissor-обрезкой строк и кастомными переключателями/ползунками.
- Локализации `en_us.json` и `ru_ru.json` синхронно дополнены ключами разделов, кнопок, применения пресетов и раздела «О моде» (по 175 ключей).
- Обновлены `README.md`, `README.en.md`, `docs/CONFIGURATION.md`, `docs/DEVELOPMENT.md` и `docs/FAQ.md` под новый экран настроек и редактор HUD.
- Версия мода поднята до `0.0.2-pre2.2`.

### Тесты

- Добавлено 13 JUnit 5-тестов разметки экрана настроек и синхронности локализаций (всего 67 тестов).

## [0.0.2-pre2.1] - 2026-12-30

Отдельный чистый экран расстановки HUD.

### Добавлено

- **ShOverlayHudEditorScreen** — отдельный экран редактирования HUD без перекрывающих настроек: видны только игровой мир, живые виджеты (FPS, CPS, пинг, координаты, счётчики предметов), магнитная сетка и направляющие выравнивания.
- **Компактная нижняя панель** по центру из трёх кнопок: «Сетка: ВКЛ/ВЫКЛ», «Сбросить позиции», «Назад».
- **Кнопка «Редактировать HUD»** на экране настроек ShOverlay.
- Чистая геометрия `ShOverlayHudEditorLayout` с JUnit 5-тестами `ShOverlayHudEditorLayoutTest`.

### Изменено

- Перетаскивание виджетов и привязка к сетке убраны с экрана настроек и перенесены на `ShOverlayHudEditorScreen`.
- Локализации `en_us.json` и `ru_ru.json` дополнены ключами редактора HUD.
- Версия мода поднята до `0.0.2-pre2.1`.

### Тесты

- Добавлено 4 JUnit 5-теста геометрии редактора HUD (всего 54 теста).

## [0.0.2-pre01] - 2026-12-30

Первый пре-релиз ветки **0.0.2**: новые HUD-виджеты, профили раскладки и магнитная сетка.

### Добавлено

- **CPS-счётчик** — клики в секунду в скользящем окне 1000 мс для ЛКМ и ПКМ: `CPS: 12 | 8`; переключатель «только ЛКМ / ЛКМ + ПКМ». Клики перехватываются клиентским mixin `MouseHandlerMixin` только в игровом режиме (без открытых экранов и оверлеев); при выходе из мира окна сбрасываются.
- **Счётчик пинга** — `Ping: 24 ms` по данным текущего сервера; в одиночной игре `Ping: 0 ms` или скрытие отдельным переключателем `hideInSingleplayer`.
- **Виджет координат** — `XYZ: 120, 64, -340` и направление взгляда по yaw Minecraft (`N/NE/E/SE/S/SW/W/NW` или 4 стороны), переключатели показа направления, 8 сторон и двухстрочного формата.
- **Единый стиль CPS, Пинга и Координат** — цвет, размер 50–200% (шаг 25), тень текста и полупрозрачный фон; фон рисуется в отдельной страте через `GuiGraphics.nextStratum()` перед текстом (безопасно для ZakoOpt и ImmediatelyFast).
- **Профили HUD** — **PvP** (FPS, CPS, пинг, все счётчики предметов; координаты выключены), **Строительство** (FPS и координаты с направлением; боевые счётчики выключены), **Минимализм** (только компактный FPS в углу). Переключение одним кликом на вкладке «HUD» и на странице Sodium «ShOverlay: HUD», сброс текущего профиля к стандартной раскладке, отдельные видимость/позиции/стили в `shoverlay.json`.
- **Магнитная сетка и направляющие** — привязка перетаскиваемых виджетов к сетке (шаг 4/8/16 px), тонкие линии выравнивания по центру экрана и краям/центрам других виджетов, отключение привязки удержанием **Shift**, переключатель сетки, кнопка «Выровнять / сбросить позиции».
- **Миграция конфига `0.0.1`** — при отсутствии блока `profiles` текущие настройки FPS и счётчиков предметов сохраняются как профиль PvP, остальные профили получают стандартные раскладки; `config/fpsmod.json` по-прежнему переносится при первом запуске.
- **Sodium** — новая страница «ShOverlay: HUD» с профилем, сеткой, CPS, пингом, координатами и общим стилем (всего 5 страниц).
- Чистые классы без зависимостей от Minecraft/Fabric: `ShOverlayCpsWindow`, `ShOverlayDirection`, `ShOverlayGridSnap`, `ShOverlayProfile`.
- Локализации `en_us.json` и `ru_ru.json` синхронно дополнены всеми новыми ключами.

### Изменено

- Экран настроек: новая вкладка **HUD** с профилями, новыми виджетами и сеткой; превью FPS, счётчиков, CPS, пинга и координат можно перетаскивать мышью; кнопки управления рисуются поверх превью.
- Чистая логика HUD (`ShOverlayLayout`) дополнена стандартными позициями новых виджетов и минималистичного FPS.
- Обновлены `README.md`, `README.en.md`, `docs/*`, `forAI/RULES.md`, `IDEAS.md`, `forAI/IDEAS.md` и описание мода в `fabric.mod.json`.
- Версия мода поднята до `0.0.2-pre01`.

### Тесты

- Добавлены JUnit 5-тесты `ShOverlayCpsWindowTest`, `ShOverlayDirectionTest`, `ShOverlayGridSnapTest`, `ShOverlayProfileTest` (19 новых тестов, всего 50 в 10 наборах).

## [0.0.1] - 2026-12-30

Первый стабильный релиз **ShOverlay** для Minecraft 1.21.11 (Fabric).

### Возможности

- **FPS-счётчик** — настраиваемый цвет, размер (50–200%, шаг 25), тень текста, полупрозрачный фон, подпись «FPS:» и перетаскивание мышью прямо на экране настроек.
- **Счётчики предметов** — стрелы (все виды), тотемы бессмертия, золотые и зачарованные золотые яблоки: иконка 16×16 + количество под ней, скрытие при нуле, общий стиль и отдельные перетаскиваемые позиции.
- **Прочность в описании предмета** — строка «Прочность: осталось / максимум (%)» с цветом по остатку: больше 50% — зелёный, больше 25% — жёлтый, иначе красный; отключается в настройках.
- **Пять пресетов графики Minecraft** — от абсолютного минимума до максимума: «Минимум» (дальность 2, симуляция 5, FAST, без AO, теней, сглаживания биомов и mipmap), «Низкие» (дальность 6, симуляция 5, FAST, сглаживание биомов 3×3, mipmap 1), «Средние» (дальность 12, симуляция 8, FANCY, сглаживание биомов 5×5, mipmap 2), «Высокие» (дальность 16, симуляция 10, FANCY, сглаживание биомов 9×9, mipmap 3) и «Максимум» (дальность 24, симуляция 16, FABULOUS, сглаживание биомов 15×15, mipmap 4). Во всех пресетах облака строго выключены (`cloudStatus = OFF`), V-Sync выключен, лимит 260 FPS; меняются только стандартные настройки Minecraft (`options.txt`), совместимость с Sodium сохранена.
- **Переключатель языка RU / EN** — быстрая смена языка игры между русским (`ru_ru`) и английским (`en_us`) на вкладке «Графика» и на странице Sodium «ShOverlay: Графика». Используется штатный механизм Minecraft (`options.languageCode`, `options.save()`, `languageManager.setSelected(...)`, `reloadResourcePacks()`), безопасный для FerriteCore и ImmediatelyFast.
- **Экран настроек в игре** — клавиша **H** (переназначается в «Управлении» → ShOverlay) открывает вкладки «FPS», «Счётчики», «Подсказки», «Графика» и «О моде»; конфиг хранится в `config/shoverlay.json`, старые настройки из `config/fpsmod.json` переносятся автоматически.
- **Интеграции** — полноценный экран настроек в Mod Menu, четыре страницы настроек через официальный Sodium Config API и статус совместимости всего стека на вкладке «О моде».

### Совместимость со стеком оптимизации

- **Sodium** `0.8.15+` — встроенные страницы настроек и переключатель языка на странице «ShOverlay: Графика».
- **Lithium** `0.21.4+` — полная совместимость с оптимизациями игровой логики.
- **FerriteCore** `8.2.0+` — совместимость с кэшированием памяти, переключение языка без ручной очистки кэшей.
- **EntityCulling** `1.12.3+` — HUD не вмешивается в рендер сущностей.
- **ZakoOpt** `2.0.4+` — совместимость с кэшированием HUD и авто-скрытие FPS-счётчика при оверлее мониторинга (`F6`), включено по умолчанию (`autoHideFpsOnZakoOpt`).
- **ImmediatelyFast** `1.14.5+` — совместимость с батчингом текста и иконок HUD.
- **Mod Menu** `17.1.0+` — кнопка настроек мода в списке модов.
- **Placeholder API** `2.8.2+` — полная совместимость в клиентских сборках.

Все интеграции опциональны и указаны в `fabric.mod.json` строго в `suggests`. В `depends` только `fabricloader >=0.17.3`, `minecraft ~1.21.11`, `java >=21` и `fabric-api >=0.135.1+1.21.11`.

### Технические детали

- Клиентский мод для Fabric, байткод Java 21; локализации `en_us.json` и `ru_ru.json` синхронны.
- Чистая логика HUD, прочности, пресетов графики, переключения языка и совместимости покрыта JUnit 5-тестами (31 тест).
- В проекте 6 наборов тестов: `ShOverlayLayoutTest`, `ShOverlayDurabilityMathTest`, `ShOverlayGraphicsPresetTest`, `ShOverlayLanguageTest`, `ZakoOptCompatTest`, `OptimizationStackCompatTest`.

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

[Unreleased]: https://github.com/shadowis47/shoverlay/compare/v0.1.1-pre3...HEAD
[0.1.1-pre3]: https://github.com/shadowis47/shoverlay/releases/tag/v0.1.1-pre3
[0.1.1-pre2]: https://github.com/shadowis47/shoverlay/releases/tag/v0.1.1-pre2
[0.1.1-pre1]: https://github.com/shadowis47/shoverlay/releases/tag/v0.1.1-pre1
[0.1.0-pre3]: https://github.com/shadowis47/shoverlay/releases/tag/v0.1.0-pre3
[0.1.0-pre2]: https://github.com/shadowis47/shoverlay/releases/tag/v0.1.0-pre2
[0.1.0-pre1]: https://github.com/shadowis47/shoverlay/releases/tag/v0.1.0-pre1
[0.0.8]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.8
[0.0.7]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.7
[0.0.6]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.6
[0.0.5]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.5
[0.0.4]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.4
[0.0.3]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.3
[0.0.2]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.2
[0.0.2-pre2.4]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.2-pre2.4
[0.0.2-pre2.3]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.2-pre2.3
[0.0.2-pre2.2]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.2-pre2.2
[0.0.2-pre2.1]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.2-pre2.1
[0.0.2-pre01]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.2-pre01
[0.0.1]: https://github.com/shadowis47/shoverlay/releases/tag/v0.0.1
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
