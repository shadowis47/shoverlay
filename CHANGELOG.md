# История изменений

Формат основан на [Keep a Changelog](https://keepachangelog.com/ru/1.1.0/).
Нумерация: пре-релизы `0.0.1-preN`, первый стабильный релиз — `0.0.1`, далее `0.0.2` / `0.0.3` / `0.0.4` / `0.0.5` / `0.1.0` / `1.0.0`.

## [Unreleased]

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

[Unreleased]: https://github.com/shadowis47/shoverlay/compare/v0.0.6...HEAD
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
