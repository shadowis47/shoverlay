# Разработка ShOverlay

Правила и практические шаги для тех, кто продолжает разработку мода.

## Паспорт проекта

| Параметр | Значение |
|----------|----------|
| Название | **ShOverlay** (автор **shadowis47**) |
| Mod ID | `shoverlay` |
| Java-пакет | `com.shadowis.shoverlay` |
| Группа Maven | `com.shadowis` |
| Имя jar | `shoverlay-<mod_version>+1.21.11-fabric.jar` + `shoverlay-<mod_version>+1.21.11-fabric-sources.jar` (стандарт Modrinth; например, для 0.1.1-pre4 — `shoverlay-0.1.1-pre4+1.21.11-fabric.jar`) |
| Minecraft | 1.21.11 |
| Fabric Loader | минимум `0.17.3+` (`fabric.mod.json`), версия сборки `0.20.1` (`gradle.properties`) |
| Fabric API | минимум `0.135.1+1.21.11` (`fabric.mod.json`), версия сборки `0.141.7+1.21.11` (`gradle.properties`) |
| Mod Menu | 17.0.1 компиляция (`modCompileOnly`), проверено `17.1.0+` (в `suggests`) |
| Sodium | 0.8.12+mc1.21.11 компиляция (`modCompileOnly`), проверено `0.8.15+` (в `suggests`) |
| Lithium | 0.21.4+, опционально через `FabricLoader` (в `suggests`) |
| FerriteCore | 8.2.0+, опционально через `FabricLoader` (в `suggests`) |
| EntityCulling | 1.12.3+, опционально через `FabricLoader` (в `suggests`) |
| ZakoOpt | 2.1.12+, опционально через `FabricLoader` и безопасную рефлексию (в `suggests`) |
| ImmediatelyFast | 1.14.5+, опционально через `FabricLoader` (в `suggests`) |
| Placeholder API | 2.8.2+, опционально через `FabricLoader` (в `suggests`) |
| Ok Zoomer | 16.0.0+ (10.x также поддерживается), опционально через `FabricLoader` и безопасную рефлексию (в `suggests`) |
| Zoomify | 2.15.2+, опционально через `FabricLoader` и безопасную рефлексию (в `suggests`) |
| AppleSkin | 3.0.8+, опционально через `FabricLoader` и определение строки FoodOverlay по имени класса (в `suggests`) |
| Iris Shaders | 1.10.8+, опционально через `FabricLoader` и безопасную кэшированную рефлексию (`IrisShadersCompat`, в `suggests`) |
| Xaero's Minimap | 26.6.2+, опционально через `FabricLoader` и Fabric API `HudElementRegistry` (`XaeroMinimapZoomCompat`, в `suggests`) |
| Resourcify | любая версия (`resourcify: "*"`), опционально через `FabricLoader` (в `suggests`) |
| Just Enough Items (JEI) | 27.55.0.122+, опционально через `FabricLoader` (`jei: "*"` в `suggests`) |
| MezzConfig | любая версия (`mezzconfig: "*"`), опционально через `FabricLoader` (в `suggests`) |
| Fabric Language Kotlin | любая версия (`fabric-language-kotlin: "*"`), опционально через `FabricLoader` (в `suggests`) |
| Сборка | Gradle Wrapper 9.9.4 + Fabric Loom 1.20.2, JDK 25 |
| Байткод мода | Java 21 (`options.release = 21`, major 65) |
| Маппинги | official Mojang (`loom.officialMojangMappings()`) |

Старые имена `fpsmod` / `Fps Mod` и пакет `com.example.fpsmod` не использовать.

## Структура репозитория

```
src/main/java/com/shadowis/shoverlay/   код мода
  compat/                               интеграции Mod Menu, Sodium, ZakoOpt, ImmediatelyFast, Ok Zoomer, Zoomify, AppleSkin, Iris Shaders, Xaero's Minimap, Resourcify, JEI, MezzConfig, Fabric Language Kotlin и стек оптимизаций
  mixin/                                клиентские mixin'ы: MouseHandler (CPS), MusicManager (автопауза музыки при видео), TitleScreen/Screen/LogoRenderer/SplashRenderer (главное меню), LivingEntity/GameRenderer (клиентское ночное зрение), OptionsScreen/OptionsSubScreen/WorldOpenFlows/PackSelectionModel/TransferableSelectionListPackEntry (interfaceTweaks), GameNarrator/AccessibilityOptionsScreen/ChatOptionsScreen/AccessibilityOnboardingScreen (отключение диктора)
src/main/resources/                     fabric.mod.json, shoverlay.mixins.json, иконка, локализации
src/test/java/com/shadowis/shoverlay/   JUnit 5-тесты чистой логики
docs/                                   документация для разработчиков и пользователей
.github/                                шаблоны Issue/PR и GitHub Actions
build.gradle                            сборка Fabric Loom
gradle.properties                       версии зависимостей и mod_version
build.bat                               быстрая сборка с автопоиском JDK 25
```

Локальная папка `forAI/` и папка `versions/` в репозиторий не входят (см. `.gitignore`).

## Сборка и тесты

Требуется **JDK 25** (Gradle/Loom не запустятся на Java 17 из PATH).

```bat
build.bat
```

Скрипт читает `mod_version` и `minecraft_version` из `gradle.properties`, ищет JDK 25 (`JAVA_HOME`, стандартные папки установки, `PATH`), запускает `gradlew.bat build` и печатает пути к jar. Собранные архивы именуются по стандарту Modrinth: `shoverlay-<mod_version>+1.21.11-fabric.jar` и `shoverlay-<mod_version>+1.21.11-fabric-sources.jar`.

Вручную:

```bat
gradlew.bat clean build
gradlew.bat test
```

- `build` запускает компиляцию, ремап, тесты и задачу `archiveVersion` (копирует jar в `versions/<версия>/` с именами `shoverlay-<версия>+1.21.11-fabric.jar` и `shoverlay-<версия>+1.21.11-fabric-sources.jar`).
- Тесты — JUnit 5 (`testImplementation`, в jar мода не попадают).
- Mod Menu и Sodium подключаются только через `modCompileOnly` и не вшиваются в jar.
- JCodec 0.2.5 подключается через `implementation include("org.jcodec:jcodec:0.2.5")` и вшивается внутрь jar (используется для декодирования локальных MP4 H.264 и звука AAC через встроенный декодер JAAD в оверлее референсов; вывод звука — Java Sound; громкость следует ползунку «Мастер» Minecraft, музыка Minecraft временно отключается через `MusicManagerMixin`; ffmpeg/VLC не нужны).

## Версионирование

- Номер версии живёт в одном месте — `mod_version` в `gradle.properties`.
- Пре-релизы: `0.0.1-pre1`, `0.0.1-pre2`, …; стабильный релиз: `0.0.1`; ветки `0.0.2`, `0.0.3`, `0.0.4`, `0.0.5`, `0.0.6`, `0.0.7` и `0.0.8` — соответствующие пре-релизы (`0.0.2-pre01`, …) и стабильные `0.0.2`, `0.0.3`, `0.0.4`, `0.0.5`, `0.0.6`, `0.0.7`, `0.0.8`; ветка `0.1.0` — пре-релизы `0.1.0-pre1`, `0.1.0-pre2`, … и стабильный `0.1.0`; далее `1.0.0` (ломающее изменение).
- Один номер версии нельзя выпускать дважды с разным содержимым: изменился код после сборки — поднимите версию.
- Каждой версии соответствует тег `v<версия>` (например, `v0.0.1`) и запись в [`CHANGELOG.md`](../CHANGELOG.md).

## Правила кода

- Новые классы — в `com.shadowis.shoverlay`; совместимость — в `com.shadowis.shoverlay.compat`.
- Локализация: ключи с префиксом `shoverlay.`, файлы `en_us.json` и `ru_ru.json` обновляются синхронно, валидный UTF-8.
- Конфиг `config/shoverlay.json`:
  - содержит поле `configVersion` (`1`); при несовпадении версии или повреждённом файле конфиг сохраняется как `shoverlay.json.broken-<время>` и сбрасывается к значениям по умолчанию (старые конфиги и `config/fpsmod.json` не мигрируются);
  - совместимость `0.1.0` → `0.1.1`: если в блоке `itemCounters` (текущем или в профилях) отсутствуют поля новых счётчиков `enderPearls*`, `fireworks*`, `goldenCarrots*`, эти счётчики выключаются; в новых конфигах они включены по умолчанию (кроме профилей «Строительство» и «Минимализм»); отсутствующий блок `referenceOverlay` заполняется значениями по умолчанию (`enabled: false`, пустой источник);
  - блок `referenceOverlay` (`enabled = false`, `source = ""`, `posX = 0.5`, `posY = 0.25`, `scalePercent = 100`, `opacityPercent = 100`, `mirror = false`, `videoPaused = false`, `videoLoop = true`, `videoPositionMs = 0`) не входит в профили HUD, сбрасывает только позицию в `resetHudPositions()`, `configVersion` остаётся `1`;
  - запись атомарная (временный файл + переименование); если резервную копию создать не удалось, запись блокируется (`saveDisabled`) и исходный файл не перезаписывается.
- Клавиша настроек — `H` по умолчанию, регистрация через Fabric API `KeyBindingHelper` и переназначение в «Управлении».
- Клавиша временного скрытия/показа HUD — `F8` по умолчанию, регистрация через Fabric API `KeyBindingHelper` и переназначение в «Управлении»; состояние хранит `ShOverlayHudVisibility`, сброс выполняется при выходе из мира.
- Клавиша показа/скрытия оверлея референсов — `Right Alt` по умолчанию (`key.shoverlay.toggle_reference`), регистрация через Fabric API `KeyBindingHelper`; переключает `referenceOverlay.enabled` и сохраняет конфиг.
- Sodium — только официальный Config API (`sodium:config_api_user`); внутренние классы `net.caffeinemc.mods.sodium.client.*` не использовать. Без Sodium мод работает как обычно.
- HUD-элементы рисуются через Fabric API, без внутренностей рендера Sodium.
- Чистая математика (`ShOverlayLayout`, `ShOverlayHudEditorLayout`, `ShOverlayConfigLayout`, `ShOverlayDurabilityMath`, `ShOverlayCpsWindow`, `ShOverlayDirection`, `ShOverlayGridSnap`, `ShOverlayProfile`, `ShOverlayHudVisibility`, `ShOverlayMainMenu`, `ShOverlayMainMenuBackground`), логика оверлея референсов (`ShOverlayReference`), логика ночного зрения (`ShOverlayNightVision`), скрытие Xaero's Minimap при зуме (`ShOverlayXaeroZoom`), таблица пресетов графики (`ShOverlayGraphicsPreset`) и правка `iris.properties` (`ShOverlayIrisProperties`) не зависят от Minecraft/Fabric и покрыты тестами. `ShOverlayCpsWindow` хранит метки кликов в скользящем окне 1000 мс; `ShOverlayDirection` переводит yaw Minecraft в 4/8 сторон света; `ShOverlayGridSnap` считает привязку к сетке, выравнивание по центру экрана/краям других виджетов и список направляющих; `ShOverlayProfile` — id и ключи трёх профилей; `ShOverlayMainMenuBackground` — режимы фона главного меню и пути текстур блоков; `ShOverlayMainMenu` — выбор случайного блока, идемпотентную геометрию левого выравнивания кнопок с вертикальным центрированием, условия независимого скрытия логотипа (`shouldHideLogo`), сплэша (`shouldHideSplash`), строки версии и загрузчика (`shouldHideVersion`), уведомления об авторских правах (`shouldHideCopyright`) и кнопки Realms (`shouldHideRealms`), а также компактный сдвиг рядов после удаления кнопки (`compactRowsAfterRemoval`); `ShOverlayHudEditorLayout` и `ShOverlayConfigLayout` — геометрию нижних панелей, кнопок, сетки, боковой панели, строк и прокрутки; `ShOverlayText` — форматирование и сегменты подписей/значений HUD; `ShOverlayNightVision` — условие подмены эффекта и полную шкалу ночного зрения `1.0` для локального игрока; `ShOverlayXaeroZoom` — условие скрытия Xaero's Minimap при активном зуме Ok Zoomer или Zoomify; `ShOverlayIrisProperties` — обновление/добавление `enableShaders` и `shaderPack` в `iris.properties` с сохранением комментариев, остальных ключей и переводов строк; `ShOverlayInterfaceTweaks` — чистые правила скрытия кнопок `options.telemetry`/`options.credits_and_attribution`, встроенных паков `high_contrast`/`programmer_art`, распознавания цвета красной подсветки `-8978432` и пропуска подтверждения несовместимого пака (`shouldSkipIncompatiblePackConfirmation`).
- ZakoOpt 2.1.12+ и ImmediatelyFast — строго опциональны: в `fabric.mod.json` только `suggests`, наличие через `FabricLoader.isModLoaded`, никаких прямых ссылок на классы ZakoOpt/ImmediatelyFast. Активность оверлея мониторинга ZakoOpt (`F6`) проверяется в `compat/ZakoOptCompat` рефлексией по `zako.opt.bench.MonitorScreen#shown()` (резервно — поле `shown`) с кэшированием `Class`/`Field`/`Method` при старте и полной обёрткой `try-catch`; при сбое авто-скрытие отключается без падений. Код ZakoOpt не копируется (LGPL-3.0).
- Фон FPS, счётчиков предметов, CPS и Координат отделяется от текста/иконок через `GuiGraphics.nextStratum()` для корректной работы с кэшированием HUD ZakoOpt и батчингом ImmediatelyFast; динамические значения (FPS, предметы, CPS, координаты/направление) вычисляются каждый кадр. Геометрия подложек общая: `ShOverlayLayout.paddingX/paddingY/paddedBounds` (одинаковый отступ со всех сторон, масштабируется вместе с виджетом) и `ShOverlay.backgroundBounds`.
- Текст HUD форматируется чистой логикой `ShOverlayText` (JUnit 5-тесты `ShOverlayHudTextTest`): строки состоят из сегментов `LABEL`/`VALUE`, метки `FPS`, `CPS`, `XYZ`, `Facing` и разделитель ` | ` рисуются приглушённым серым `#A0A0A0` с альфой выбранного цвета, значения — выбранным цветом виджета. Флаг `compactLabels` (по умолчанию `true`, хранится в каждом профиле) выбирает формат без двоеточия (`FPS 120`, `CPS 12 | 8`, `XYZ 120, 64, -340`, `Facing N`); при `false` используется классический формат с `: `. Отрисовка сегментов — `ShOverlay.drawStyledLine` / `drawStyledLines` / `drawCounter`.
- CPS: чистый `ShOverlayCpsWindow` + рантайм `ShOverlayCpsTracker`; клики передаёт клиентский mixin `mixin/MouseHandlerMixin` (`MouseHandler#onButton`, действие `1` — нажатие) только при `screen == null` и `getOverlay() == null`; при выходе из мира (`player == null || level == null`) окна сбрасываются. Mixin подключается через `shoverlay.mixins.json` и `mixins` в `fabric.mod.json` (`environment: client`), новых обязательных зависимостей не требует.
- Профили HUD: `activeProfile` + `profiles.{pvp,building,minimal}` хранят полный снимок HUD-настроек; поля верхнего уровня — живое состояние активного профиля. `ShOverlayConfig` при сохранении копирует живое состояние в активный профиль, при переключении — сохраняет старый, применяет новый и пишет конфиг. Конфиг имеет поле `configVersion = 1`; при несовпадении версии или повреждённом файле он резервируется как `shoverlay.json.broken-<время>` и сбрасывается к значениям по умолчанию.
- Магнитная сетка в отдельном редакторе HUD (`ShOverlayHudEditorScreen`): перетаскивание любого виджета (FPS, счётчики, CPS, координаты) -> пиксельный прямоугольник -> `ShOverlayGridSnap.snap(...)` -> обратно в доли; `Shift` отключает привязку и направляющие; сетка (`gridSnap`, `gridStep` 4/8/16) переключается в разделе «Виджеты» настроек, на нижней панели редактора HUD и на странице Sodium.
- Экран настроек (`ShOverlayConfigScreen`) — минималистичный двухколоночный: слева разделы «Виджеты», «Внешний вид», «Графика», «Главное меню», «Интеграции» и «О моде» (ширина боковой панели 140 px); справа прокручиваемые строки высотой 24 px (переключатели, выбор значения, ползунки) с визуальными разделителями групп и обрезкой через scissor; внизу — «Редактировать HUD» и «Готово». Выбор профиля HUD, сброс профиля и сброс позиций — в разделе «Виджеты»; опции `mainMenu` и пять переключателей `interfaceTweaks` (после разделителя) — в «Главном меню»; скрытие HUD при зуме Ok Zoomer/Zoomify и Iris — в «Интеграциях». Sodium показывает семь страниц, включая «ShOverlay: Главное меню» (с `interfaceTweaks`) и «ShOverlay: Интеграции» (со скрытием HUD при зуме и Iris). Раздел «О моде» показывает только версию, автора и кнопку сброса всех настроек; список поддерживаемых модов находится в `README.md` / `README.en.md`. Отдельный `ShOverlayHudEditorScreen` содержит только превью виджетов, сетку, направляющие и нижнюю панель из трёх кнопок.
- Чистая логика авто-скрытия FPS и проверки минимальных версий (`ZakoOptCompat.shouldHideFps`, `shouldRenderFps`, `satisfiesMinimumVersion`) покрыта `ZakoOptCompatTest`.
- Ok Zoomer (`ok_zoomer`) — строго опционален: в `fabric.mod.json` только `suggests` (`>=16.0.0`), наличие через `FabricLoader.isModLoaded("ok_zoomer")`, без прямых ссылок на классы. `compat/OkZoomerCompat` кэширует рефлексию по `page.langeweile.ok_zoomer.zoom.Zoom#isZooming()` (резервно — статическое поле `zooming`) с полной обёрткой `try-catch` и безопасным fallback-поиском класса `Zoom.class` в файлах мода при смене пакета в ветке 16.x; поддерживаются Ok Zoomer 10.x и 16.x. При сбое/отсутствии API скрытие HUD отключается без падений. Чистая функция `shouldHideHud`, минимальная версия и fallback-поиск покрыты `OkZoomerCompatTest`. В `ShOverlay.renderHud` при `hideHudOnOkZoomer` и активном зуме весь оверлей ShOverlay не рисуется; при установленном Xaero's Minimap тот же переключатель скрывает и его HUD через `XaeroMinimapZoomCompat`.
- Zoomify (`zoomify`) — строго опционален: в `fabric.mod.json` только `suggests` (`>=2.15.2`), наличие через `FabricLoader.isModLoaded("zoomify")`, без прямых ссылок на классы. `compat/ZoomifyCompat` кэширует рефлексию по `dev.isxander.zoomify.Zoomify` (Kotlin-объект `INSTANCE`, методы `getZooming()`/`getSecondaryZooming()`, резервные поля `zooming`/`secondaryZooming`) с полной обёрткой `try-catch` и безопасным fallback-поиском класса `Zoomify.class` в файлах мода; состояние зума — основной или дополнительный зум (`primary || secondary`). При сбое рефлексия отключается с записью в лог и без падений. Чистая функция `shouldHideHud`, минимальная версия, `probeBinding`/`readZooming` и fallback-поиск покрыты `ZoomifyCompatTest` (фикстура `compat/fixture/FakeZoomify`). В `ShOverlay.renderHud` при `hideHudOnZoomify` и активном зуме Zoomify весь оверлей ShOverlay не рисуется (наряду с `hideHudOnOkZoomer`); при установленном Xaero's Minimap тот же переключатель скрывает и его HUD через `XaeroMinimapZoomCompat`.
- Xaero's Minimap (`xaerominimap`) — строго опционален: в `fabric.mod.json` только `suggests` (`>=26.6.2`), наличие через `FabricLoader.isModLoaded("xaerominimap")`, без прямых ссылок на классы (только публичный Fabric API). Для скрытия HUD при зуме `compat/XaeroMinimapZoomCompat` заменяет элемент `xaerohud:hud` через `HudElementRegistry.replaceElement` обёрткой, которая не вызывает оригинал при активном зуме и включённом `hideHudOnOkZoomer` / `hideHudOnZoomify` (условие — чистая `ShOverlayXaeroZoom.shouldHideMinimap`, тест `ShOverlayXaeroZoomTest`). Установка повторяется на клиентских тиках до 100 попыток, если Xaero зарегистрировал элемент позже ShOverlay; при неудаче пишется предупреждение в лог. Настройки Xaero не изменяются.
- Iris Shaders (`iris`) — строго опционален: в `fabric.mod.json` только `suggests` (`>=1.10.8`), наличие через `FabricLoader.isModLoaded("iris")`, без прямых ссылок на классы. Конфиг `irisShaders` (`autoApply = false`, `shadersEnabled = true`, `shaderPack = ""`) входит в текущую версию конфига (`configVersion = 1`). `compat/IrisShadersCompat` сканирует папку `shaderpacks` (zip-архивы и папки, кроме `*.disabled`), пишет `config/iris.properties` чистой `ShOverlayIrisProperties.withSettings(...)` атомарно (временный файл + переименование) и применяет настройки через безопасную кэшированную рефлексию `net.irisshaders.iris.Iris` (`getIrisConfig()`, `reload()`) и `IrisConfig` (`setShadersEnabled(boolean)`, `setShaderPackName(String)`, `save()`) с полной обёрткой `try-catch`; методы подтверждены через `javap`. При `autoApply` `ShOverlay.onInitializeClient` пишет `iris.properties` при старте и один раз применяет настройки в Iris на первом клиентском тике, когда появился экран; при недоступности рефлексии настройки применяются после перезапуска. Правка `iris.properties` покрыта `ShOverlayIrisPropertiesTest`.
- AppleSkin (`appleskin`) — строго опционален: в `fabric.mod.json` только `suggests` (`>=3.0.8`), наличие через `FabricLoader.isModLoaded("appleskin")`, без жёстких ссылок на классы AppleSkin. `compat/AppleSkinCompat` определяет специальную строку FoodOverlay AppleSkin по маркеру имени класса `FoodOverlayTextComponent`; чистая функция `insertionIndex(List<T>, Predicate<T>)` возвращает индекс первой такой строки, иначе размер списка (в конец), а `insertionIndexForLines(List<?>)` применяет её к реальному списку подсказки. `ShOverlayDurability.appendTooltip` при установленном AppleSkin вставляет строку прочности перед FoodOverlay-строкой, иначе добавляет в конец (как раньше). Логика и вставка покрыты `AppleSkinCompatTest`.
- Переключатель языка RU / EN: чистая логика `ru_ru` ↔ `en_us` вынесена в `ShOverlayLanguage` и покрыта `ShOverlayLanguageTest`; применение — только в `ShOverlayLanguageSwitcher` штатным механизмом Minecraft 1.21.11 (`languageManager.setSelected(...)`, `options.languageCode`, `options.save()`, `minecraft.reloadResourcePacks()`), как в ванильном `LanguageSelectScreen`. Никаких самописных сбросов кэшей FerriteCore/ImmediatelyFast/Resourcify и прямых ссылок на их классы нет: Resourcify перехватывает штатную перезагрузку ресурсов Minecraft, поэтому переключатель корректно работает вместе с ним. Переключатель есть в разделе «Графика» и на странице Sodium «ShOverlay: Графика».
- Клиентское ночное зрение (`nightVision`, по умолчанию `false`): эффект Night Vision, не гамма и не изменение `options.txt`. Чистая логика — `ShOverlayNightVision` (`shouldOverride`, `overridesHasEffect`, `nightVisionScale`, `FULL_SCALE = 1.0F`, JUnit 5-тесты `ShOverlayNightVisionTest`). `LivingEntityMixin` при включённой опции возвращает `true` из `hasEffect(NIGHT_VISION)` только для локального игрока (`(Object) this == Minecraft.getInstance().player`), `GameRendererMixin` в статическом `getNightVisionScale` возвращает полную шкалу `1.0` для локального игрока без мигания в конце эффекта. Оба mixin'а клиентские, зарегистрированы в `shoverlay.mixins.json` (`client`), сервер и другие игроки не затрагиваются. Переключатель — в разделе «Графика» и на странице Sodium «ShOverlay: Графика», опция глобальная (не входит в профили HUD).
- Главное меню (`mainMenu`, по умолчанию выключено: `enabled = false`): чистая логика фона и раскладки — в `ShOverlayMainMenuBackground` и `ShOverlayMainMenu` (JUnit 5-тесты `ShOverlayMainMenuTest`), покрытие — `ShOverlayMainMenuTest` и `ShOverlayLangSyncTest`. `TitleScreenMixin` выбирает случайный блок один раз при `init()`, применяет левое выравнивание кнопок (отступ 28 px, вертикальное центрирование, идемпотентно, с учётом кнопок Mod Menu во всех режимах) в `render` и `mouseClicked`, исключая `PlainTextButton`; при `hideRealms` на первом `render`/`mouseClicked` (после событий `AFTER_INIT`, чтобы не задеть кнопку Mods от Mod Menu в режиме REPLACE_REALMS) находит кнопку с ключом `menu.online`, удаляет её через `ShOverlayScreenAccess.shoverlay$removeWidget(...)`, обнуляет `@Shadow realmsNotificationsScreen` и при опустевшем ряде Realms компактно сдвигает нижние ряды через `ShOverlayMainMenu.compactRowsAfterRemoval(...)` (если на высоте Realms осталась кнопка Mods в режимах SHRINK/ICON, сдвиг не выполняется); `ScreenMixin` подменяет `renderPanorama` только для `TitleScreen` при включённой опции и режиме, отличном от `VANILLA`, рисуя тайловую текстуру через штатный `Screen.renderMenuBackgroundTexture` и затемнение `0x80000000`; `LogoRendererMixin` скрывает логотип с подзаголовком Edition при `hideLogo`, `SplashRendererMixin` скрывает жёлтый сплэш при `hideSplash` независимо от логотипа. При `hideVersion` `TitleScreenMixin` через `@ModifyArg` подменяет аргумент `GuiGraphics.drawString(...)` в `render` пустой строкой (условие `shouldHideVersion`), сохраняя совместимость с `@ModifyArg` Mod Menu; при `hideCopyright` он после `init()` находит `PlainTextButton` с ключом `title.credits` и удаляет его через `ShOverlayScreenAccess.shoverlay$removeWidget(...)`, реализованный `ScreenMixin` поверх `Screen.removeWidget` (условие `shouldHideCopyright`). Все условия проверяют `mainMenu.enabled`, поэтому при `enabled == false` ни один из этих mixin-хуков не меняет ванильное главное меню. Опции находятся в разделе «Главное меню» и на странице Sodium «ShOverlay: Главное меню».
- Настройки интерфейса (`interfaceTweaks`, все пять полей по умолчанию `false`): чистая логика — `ShOverlayInterfaceTweaks` (JUnit 5-тест `ShOverlayInterfaceTweaksTest`), переключатели — в разделе «Главное меню» и на странице Sodium «ShOverlay: Главное меню». `OptionsScreenMixin` после `OptionsScreen.init()` удаляет кнопки с ключами `options.telemetry` и `options.credits_and_attribution` через `ShOverlayScreenAccess.shoverlay$removeWidget(...)` (остальные восемь кнопок занимают четыре полных ряда). `WorldOpenFlowsMixin` в `openWorldCheckVersionCompatibility` (только при `levelSummary.isCompatible()`) сразу вызывает `openWorldLoadLevelStem(levelStorageAccess, dynamic, false, runnable)`, а в `askForBackup` — переданный `proceed`-`Runnable`, пропуская `BackupConfirmScreen` без создания бэкапа; несовместимый мир по-прежнему показывает `AlertScreen`, `EditWorldScreen` (Optimize World) не затрагивается. `PackSelectionModelMixin` фильтрует `high_contrast`/`programmer_art` только в `getUnselected()` (список «Доступные»), `getSelected()` не меняется. `TransferableSelectionListPackEntryMixin` через `@ModifyConstant` заменяет цвет `-8978432` в `TransferableSelectionList.PackEntry.renderContent` на `0`, а в `handlePackSelection` при включённой опции сразу вызывает `pack.select()` для несовместимого пака (условие `ShOverlayInterfaceTweaks.shouldSkipIncompatiblePackConfirmation`) вместо `ConfirmScreen`; предупреждение «Несовместимо» при наведении остаётся. Для полного отключения диктора (`removeNarrator`): `GameNarratorMixin` подменяет `Narrator.getNarrator()` на `Narrator.EMPTY` в конструкторе (метод `getStatus()` возвращает `NarratorStatus.OFF`, `isActive()` — `false`, отменяются `updateNarratorStatus`, `checkStatus` и `clear`); `AccessibilityOptionsScreenMixin` перестраивает `addOptions()` без `options.narrator()` и `options.narratorHotkey()`, сохраняя кнопку Controls; `OptionsSubScreenMixin` (интерфейсный mixin с `@Accessor`) открывает защищённые поля `options` и `list` суперкласса `OptionsSubScreen` через `ShOverlayOptionsSubScreenAccess`, потому что `@Shadow` унаследованных полей в дочернем mixin'е не применяется; `ChatOptionsScreenMixin` исключает `options.narrator()` из `options(Options)`; `AccessibilityOnboardingScreenMixin` не создаёт кнопку диктора в `init()` и не вызывает `Narrator.getNarrator()` в `close()`. Все девять mixin'ов зарегистрированы в `shoverlay.mixins.json`. `ShOverlayConfigResetTest` и `ShOverlayLangSyncTest` покрывают автосброс конфига и локализации.
- Полный стек интеграций (`OptimizationStackCompat`) — только `FabricLoader` по id модов: `sodium`, `lithium`, `ferritecore`, `entityculling`, `zakoopt`, `immediatelyfast`, `modmenu`, `placeholder-api`, `ok_zoomer`, `zoomify`, `appleskin`, `iris`, `xaerominimap`, `resourcify`, `jei`, `mezzconfig`, `fabric-language-kotlin` (версия `*` — любая). Все они указаны строго в `suggests`; статус всех семнадцати интеграций «Подключён (версия)» / «Не установлен» пишется в лог при запуске, список и минимальные версии покрыты `OptimizationStackCompatTest`, а перечень поддерживаемых модов для пользователей находится в `README.md` / `README.en.md` (раздел «О моде» его больше не выводит).
- Just Enough Items (`jei`) — строго опционален: `"jei": "*"` в `suggests`, определяется только через `FabricLoader` по id, без жёстких ссылок на классы JEI. `ShOverlay.renderHud` не рисует HUD при открытом экране (`client.screen != null`), поэтому ShOverlay не конфликтует с рецептами и оверлеями JEI.
- MezzConfig (`mezzconfig`) и Fabric Language Kotlin (`fabric-language-kotlin`) — строго опциональны: `"*"` в `suggests`, определяются только через `FabricLoader` по id, статус и версии логируются при запуске.
- ZakoOpt 2.1.12+ — рефлексия по `zako.opt.bench.MonitorScreen#shown()` (резервное поле `shown`) подтверждена на 2.1.12; авто-скрытие FPS работает при активном оверлее мониторинга F6. Рендер HUD ShOverlay использует `GuiGraphics.nextStratum()` между фоном и текстом для совместимости с кэшированием HUD ZakoOpt 2.1.x.
- Пресеты графики (`ShOverlayGraphics`, 5 ступеней `MINIMAL`/`LOW`/`MEDIUM`/`HIGH`/`MAX`) меняют только стандартные настройки `Minecraft.getInstance().options` (через публичные `OptionInstance`), сохраняют их (`options.save()`) и перестраивают чанки (`levelRenderer.allChanged()`). Внутренние классы Sodium и закрытые поля Minecraft не используются; облака выключены, V-Sync выключен и лимит 260 FPS во всех пресетах. Табличные значения и JUnit 5-тесты — в `ShOverlayGraphicsPreset` и `ShOverlayGraphicsPresetTest`.
- Оверлей референсов: чистая логика — `ShOverlayReference` (классификация источника `LOCAL_IMAGE`/`LOCAL_VIDEO`/`REMOTE_IMAGE`/`REMOTE_PAGE`/`UNSUPPORTED`, нормализация пути и `file://`, определение формата по сигнатуре PNG/JPEG/GIF/WebP, SHA-256 и имя кэша `<hash>.cache`, `containSize`/`shrinkToFit`/`displaySize` — при 100% вписывание в половину ширины и высоты GUI, затем масштаб, `snapScalePercent` 10–200 с шагом 5, `snapOpacityPercent` 10–100 с шагом 5, `seekMs`, `firstSupportedFile`, `hasWebpExtension`, `clampGain`, `applyPcmGain`, `shouldMuteMusicForVideo`, извлечение `og:image` для Pinterest, лимиты `MAX_IMAGE_DIMENSION = 2048`, `MAX_SOURCE_PIXELS = 64_000_000`, `MAX_ANIMATED_DIMENSION = 1024`, `MAX_VIDEO_DIMENSION = 1280`, `MAX_GIF_FRAMES = 300`, `MAX_GIF_TOTAL_PIXELS = 24_000_000`, `MAX_REMOTE_BYTES = 25 МБ`, `MAX_HTML_BYTES = 2 МБ`). Рантайм — `ShOverlayReferenceManager`: фоновая загрузка и декодирование в демон-потоках, `ImageIO` для PNG/JPEG/GIF (GIF собирается с учётом смещений кадров и disposal), JCodec для локальных MP4/MOV H.264 (проверка кодека H.264, пауза, цикл, перемотка, ограничение 1280 px) и звука AAC (JAAD-декодер, вывод PCM целыми AAC-пакетами через Java Sound `SourceDataLine` в демон-потоке с буфером ~250 мс, синхронизация по `videoClockMs`/`videoSeekSerial` и PTS первого пакета, редкая пересинхронизация при дрейфе >~500 мс, пауза/скрытие/цикл/конец останавливают или перезапускают звук, `cancel()` сразу закрывает линию; громкость масштабируется `applyPcmGain` по `SoundSource.MASTER` из главного потока; при отсутствии дорожки или устройства видео играет без звука), клиентский `MusicManagerMixin` временно останавливает музыку Minecraft (`SoundSource.MUSIC`) и отменяет `MusicManager.tick()`, пока видео показано (включая паузу и превью в редакторе HUD), не меняя `options.txt` и ползунки игры, кэш изображений по URL в `config/shoverlay-references/`, рендер через `DynamicTexture`/`GuiGraphics.blit` с прозрачностью и зеркалом, понятные статусы и ошибки через ключи локализации. Источники: локальный файл, URL (включая Pinterest best-effort `og:image`), drag-and-drop (`Screen.onFilesDrop`); WebP и видео по URL отклоняются. UI: раздел «Референс» в `ShOverlayConfigScreen`, экран ввода источника `ShOverlayReferenceSourceScreen`, перетаскивание/превью в `ShOverlayHudEditorScreen`. Референс не привязан к `LayoutProfile`, но сбрасывается в `resetHudPositions()`. Код Xaero/модов зума не копируется и не линкуется.
- Не добавлять новых зависимостей и не менять версии Minecraft/Fabric/Loom/Mod Menu/Sodium без согласования. Исключение — уже согласованная зависимость `org.jcodec:jcodec:0.2.5` (вшивается в jar).
- Форматирование: UTF-8 без BOM, отступ 4 пробела; `build.bat` — CRLF (см. `.gitattributes`).

## Проверка перед релизом

1. Перед сборкой новой версии убедиться, что предыдущая версия сохранена в `versions/<версия>/` (оба jar) и запушена на GitHub; затем очистить `build/libs` (`Remove-Item build/libs -Recurse -Force` или `gradlew clean`).
2. `gradlew.bat clean build` завершается с `BUILD SUCCESSFUL`, тесты проходят.
3. `build.bat` завершается с кодом 0.
4. Jar в `build/libs` (`shoverlay-<версия>+1.21.11-fabric.jar` и `-sources.jar`) совпадает по SHA256 с копией в `versions/<версия>/`.
5. Внутри jar: актуальный `fabric.mod.json`, классы, ресурсы, иконка, валидные UTF-8 JSON; тестовых классов нет; JCodec (`org/jcodec/...`) и `META-INF/jars/jcodec-0.2.5.jar` присутствуют.
6. Байткод Java 21 (major 65), Mod Menu и Sodium не вшиты.
7. В `src` нет остатков `fpsmod` и пакета `com.example`.
8. Обновлены `CHANGELOG.md`, при необходимости `README.md`, `docs/` и `IDEAS.md`.

## Процесс релиза

1. Поднять `mod_version` в `gradle.properties`.
2. Дополнить `CHANGELOG.md` разделом новой версии.
3. Собрать и проверить jar локально (см. выше).
4. Закоммитить изменения и поставить аннотированный тег (здесь `<версия>` — значение `mod_version`, для 0.1.0 это `0.1.0`):
   ```bat
   git tag -a v<версия> -m "ShOverlay <версия>"
   git push origin master
   git push origin v<версия>
   ```
5. GitHub Actions `release.yml` сам соберёт проект, проверит совпадение версии с тегом и создаст Release с `shoverlay-<версия>+1.21.11-fabric.jar` и `shoverlay-<версия>+1.21.11-fabric-sources.jar`. Теги с `-pre` помечаются как pre-release, стабильный тег (например, `v0.1.0`) — как обычный релиз и Latest. Если релиз с этим тегом уже существует (например, создан вручную), workflow не падает: он обновляет ассеты через `gh release upload --clobber`, заголовок и описание, сохраняя pre-release/latest-статус.

Правило имён архивов закреплено в `build.gradle` (через `AbstractArchiveTask.archiveVersion`) и `forAI/RULES.md`: `shoverlay-<mod_version>+<minecraft_version>-fabric.jar` и `shoverlay-<mod_version>+<minecraft_version>-fabric-sources.jar`.

## CI

- `.github/workflows/build.yml` — сборка и тесты на каждый push в `master` и Pull Request.
- `.github/workflows/release.yml` — релиз по тегу `v*`.

## Архив версий (локально)

Правило: **никогда не удалять и не перезаписывать старую рабочую версию, пока она не сохранена в `versions/<версия>/`.**

- `versions/<версия>/` хранит `shoverlay-<версия>+1.21.11-fabric.jar` и `shoverlay-<версия>+1.21.11-fabric-sources.jar`.
- `build/libs` — временная папка; перед сборкой новой версии её нужно очистить (`Remove-Item build/libs -Recurse -Force` или `gradlew clean`), но только если предыдущая версия уже сохранена в `versions/<версия>/` и запушена на GitHub.
- После сборки сверяйте SHA256 между `build/libs` и `versions/<версия>/`.
- Старые архивы в `versions/old/` не трогать.
