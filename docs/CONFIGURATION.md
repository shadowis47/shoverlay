# Конфигурация ShOverlay

Настройки хранятся в файле `config/shoverlay.json` в папке игры (рядом с `mods`).
Файл создаётся автоматически при первом запуске; менять его можно как через экран настроек в игре, так и вручную.

- Запись атомарная: сначала временный файл, затем переименование.
- Файл содержит поле `configVersion` (текущая версия — `1`). Если версия отсутствует, не совпадает с текущей или файл повреждён/не является JSON-объектом, конфиг сохраняется как `shoverlay.json.broken-<время>` и автоматически сбрасывается к значениям по умолчанию; если резервную копию создать не удалось, запись блокируется и используется сброс в памяти.
- Поддержки старых конфигов нет: `config/fpsmod.json` и старые версии `shoverlay.json` не мигрируются.
- Неизвестные поля игнорируются, отсутствующие заполняются значениями по умолчанию. Исключение — поля новых счётчиков (`enderPearls*`, `fireworks*`, `goldenCarrots*`): если в конфиге `0.1.0` их нет, соответствующие счётчики выключаются в текущих настройках и во всех профилях, чтобы HUD не изменился после обновления; `configVersion` при этом остаётся `1`. Отсутствующий блок `referenceOverlay` заполняется значениями по умолчанию (`enabled: false`, пустой источник), поэтому обновление не включает оверлей референсов само по себе.
- Пресеты графики не хранятся в `shoverlay.json`: они применяются к стандартным настройкам Minecraft и сохраняются в `options.txt`.

## Пример файла

```json
{
  "configVersion": 1,
  "enabled": true,
  "posX": 0.5,
  "posY": 0.0,
  "shadow": true,
  "background": false,
  "showLabel": true,
  "compactLabels": true,
  "durabilityTooltip": true,
  "autoHideFpsOnZakoOpt": true,
  "hideHudOnOkZoomer": true,
  "hideHudOnZoomify": true,
  "nightVision": false,
  "color": "WHITE",
  "scalePercent": 100,
  "itemCounters": {
    "color": "WHITE",
    "scalePercent": 100,
    "shadow": true,
    "background": false,
    "arrowsEnabled": true,
    "arrowsPosX": 0.03,
    "arrowsPosY": 0.5,
    "totemsEnabled": true,
    "totemsPosX": 0.03,
    "totemsPosY": 0.62,
    "goldenApplesEnabled": true,
    "goldenApplesPosX": 0.03,
    "goldenApplesPosY": 0.75,
    "enchantedGoldenApplesEnabled": true,
    "enchantedGoldenApplesPosX": 0.03,
    "enchantedGoldenApplesPosY": 0.87,
    "enderPearlsEnabled": true,
    "enderPearlsPosX": 0.03,
    "enderPearlsPosY": 0.12,
    "fireworksEnabled": true,
    "fireworksPosX": 0.03,
    "fireworksPosY": 0.24,
    "goldenCarrotsEnabled": true,
    "goldenCarrotsPosX": 0.03,
    "goldenCarrotsPosY": 0.37
  },
  "cps": {
    "enabled": true,
    "posX": 0.08,
    "posY": 0.04,
    "showRightButton": true
  },
  "coordinates": {
    "enabled": false,
    "posX": 0.14,
    "posY": 0.86,
    "showFacing": true,
    "eightDirections": true,
    "twoLines": false
  },
  "hudStyle": {
    "color": "WHITE",
    "scalePercent": 100,
    "shadow": true,
    "background": false
  },
  "gridSnap": true,
  "gridStep": 8,
  "mainMenu": {
    "enabled": false,
    "leftAlignButtons": true,
    "hideLogo": true,
    "hideSplash": true,
    "hideVersion": true,
    "hideCopyright": true,
    "hideRealms": true,
    "blockBackground": "RANDOM"
  },
  "irisShaders": {
    "autoApply": false,
    "shadersEnabled": true,
    "shaderPack": ""
  },
  "interfaceTweaks": {
    "hideOptionsExtraButtons": false,
    "skipWorldBackupPrompt": false,
    "hideBuiltInResourcePacks": false,
    "hideIncompatiblePackHighlight": false,
    "removeNarrator": false
  },
  "referenceOverlay": {
    "enabled": false,
    "source": "",
    "posX": 0.5,
    "posY": 0.25,
    "scalePercent": 100,
    "opacityPercent": 100,
    "mirror": false,
    "videoPaused": false,
    "videoLoop": true,
    "videoPositionMs": 0
  },
  "activeProfile": "pvp",
  "profiles": {
    "pvp": { "...": "полный снимок HUD-настроек профиля PvP" },
    "building": { "...": "полный снимок HUD-настроек профиля Строительство" },
    "minimal": { "...": "полный снимок HUD-настроек профиля Минимализм" }
  }
}
```

Поля верхнего уровня `enabled` … `hudStyle` всегда отражают активный профиль: при сохранении они копируются в `profiles.<activeProfile>`, а при переключении профиля загружаются из него. Каждый объект профиля имеет ту же структуру: `enabled`, `posX`, `posY`, `shadow`, `background`, `showLabel`, `compactLabels`, `color`, `scalePercent`, `itemCounters`, `cps`, `coordinates`, `hudStyle`.

## Поля верхнего уровня

| Поле | Тип | По умолчанию | Описание |
|------|-----|--------------|----------|
| `configVersion` | int | `1` | Версия формата файла; при несовпадении с текущей весь конфиг сбрасывается к значениям по умолчанию. |
| `enabled` | boolean | `true` | Показывать FPS-счётчик. |
| `posX` | double 0..1 | `0.5` | Горизонтальная позиция центра счётчика FPS (доля ширины экрана). |
| `posY` | double 0..1 | `0.0` | Вертикальная позиция верхнего края счётчика FPS (0 — верх экрана). |
| `shadow` | boolean | `true` | Тень текста FPS. |
| `background` | boolean | `false` | Полупрозрачная тёмная подложка под FPS-счётчиком. |
| `showLabel` | boolean | `true` | Показывать подпись `FPS` перед числом. |
| `compactLabels` | boolean | `true` | Компактные подписи без двоеточия: `FPS 120`, `CPS 12 | 8`, `XYZ 120, 64, -340`, `Facing N`. Если `false` — классический формат `FPS: 120`. Метки рисуются приглушённым серым (`#A0A0A0`), значения — выбранным цветом. |
| `durabilityTooltip` | boolean | `true` | Добавлять строку прочности в описание предмета. С установленным AppleSkin строка вставляется перед специальной строкой FoodOverlay AppleSkin (`FoodOverlayTextComponent`), иначе добавляется в конец. |
| `autoHideFpsOnZakoOpt` | boolean | `true` | Временно скрывать FPS-счётчик ShOverlay, пока включён оверлей мониторинга ZakoOpt (`F6`). Счётчики предметов продолжают работать. |
| `hideHudOnOkZoomer` | boolean | `true` | Скрывать весь оверлей ShOverlay (FPS, счётчики, CPS, координаты) и HUD Xaero's Minimap, пока активен зум Ok Zoomer. Состояние зума читается кэшированной рефлексией `page.langeweile.ok_zoomer.zoom.Zoom#isZooming()`; без Ok Zoomer опция ничего не делает для ShOverlay, а HUD Xaero's Minimap скрывается только при установленном Xaero's Minimap. |
| `hideHudOnZoomify` | boolean | `true` | Скрывать весь оверлей ShOverlay и HUD Xaero's Minimap, пока активен основной (`getZooming()`) или дополнительный (`getSecondaryZooming()`) зум Zoomify. Состояние читается кэшированной рефлексией `dev.isxander.zoomify.Zoomify` с fallback-поиском класса `Zoomify`; без Zoomify опция ничего не делает для ShOverlay, а HUD Xaero's Minimap скрывается только при установленном Xaero's Minimap. |
| `nightVision` | boolean | `false` | Клиентское ночное зрение (эффект Night Vision, не гамма): включает яркость ночного зрения только на этом клиенте без зелья и без изменения `options.txt`. Глобальная опция, не входит в профили HUD. |
| `color` | string | `"WHITE"` | Цвет текста FPS: `WHITE`, `YELLOW`, `GREEN`, `CYAN`, `ORANGE`, `RED`, `PINK`. |
| `scalePercent` | int | `100` | Размер текста FPS в процентах: 50–200 с шагом 25. |
| `itemCounters` | object | — | Настройки счётчиков предметов (см. ниже). |
| `cps` | object | — | Настройки счётчика CPS (см. ниже). |
| `coordinates` | object | — | Настройки виджета координат (см. ниже). |
| `hudStyle` | object | — | Общий стиль CPS и Координат (см. ниже). |
| `gridSnap` | boolean | `true` | Магнитная привязка к сетке и направляющим при перетаскивании в редакторе HUD; **Shift** временно отключает привязку. |
| `gridStep` | int | `8` | Шаг сетки в GUI-пикселях: `4`, `8` или `16`. |
| `mainMenu` | object | — | Настройки оформления главного меню (`TitleScreen`) — см. ниже. |
| `irisShaders` | object | — | Настройки интеграции с Iris Shaders (`config/iris.properties`) — см. ниже. |
| `interfaceTweaks` | object | — | Настройки скрытия элементов ванильного интерфейса и отключения диктора (все поля по умолчанию `false`) — см. ниже. |
| `referenceOverlay` | object | — | Настройки оверлея референсов (изображения PNG/JPG/GIF и локальные видео MP4 H.264) — см. ниже. |
| `activeProfile` | string | `"pvp"` | Активный профиль раскладки: `pvp`, `building` или `minimal`. |
| `profiles` | object | — | Сохранённые снимки HUD-настроек трёх профилей: `pvp`, `building`, `minimal`. |

## Блок `itemCounters`

Общий стиль счётчиков:

| Поле | Тип | По умолчанию | Описание |
|------|-----|--------------|----------|
| `color` | string | `"WHITE"` | Цвет чисел под иконками (те же значения, что у `color`). |
| `scalePercent` | int | `100` | Размер иконок и чисел: 50–200 с шагом 25. |
| `shadow` | boolean | `true` | Тень чисел счётчиков. |
| `background` | boolean | `false` | Полупрозрачная подложка под иконкой и числом. |

Для каждого счётчика задаются включение и позиция:

| Счётчик | Включение | Позиция X | Позиция Y |
|---------|-----------|-----------|-----------|
| Стрелы (все виды) | `arrowsEnabled` (`true`) | `arrowsPosX` (`0.03`) | `arrowsPosY` (`0.50`) |
| Тотемы бессмертия | `totemsEnabled` (`true`) | `totemsPosX` (`0.03`) | `totemsPosY` (`0.62`) |
| Золотые яблоки | `goldenApplesEnabled` (`true`) | `goldenApplesPosX` (`0.03`) | `goldenApplesPosY` (`0.75`) |
| Зачарованные золотые яблоки | `enchantedGoldenApplesEnabled` (`true`) | `enchantedGoldenApplesPosX` (`0.03`) | `enchantedGoldenApplesPosY` (`0.87`) |
| Эндер-жемчуг | `enderPearlsEnabled` (`true`) | `enderPearlsPosX` (`0.03`) | `enderPearlsPosY` (`0.12`) |
| Фейерверки | `fireworksEnabled` (`true`) | `fireworksPosX` (`0.03`) | `fireworksPosY` (`0.24`) |
| Золотые морковки | `goldenCarrotsEnabled` (`true`) | `goldenCarrotsPosX` (`0.03`) | `goldenCarrotsPosY` (`0.37`) |

- `posX` счётчика — доля ширины экрана для центра счётчика, `posY` — доля высоты для верхнего края.
- Значения ограничиваются диапазоном 0..1 и краями экрана при отрисовке.
- Счётчик скрывается, если предметов 0 или счётчик выключен.

## Блок `cps`

| Поле | Тип | По умолчанию | Описание |
|------|-----|--------------|----------|
| `enabled` | boolean | `true` | Показывать CPS на HUD. |
| `posX` | double 0..1 | `0.08` | Горизонтальная позиция центра виджета (доля ширины экрана). |
| `posY` | double 0..1 | `0.04` | Вертикальная позиция верхнего края (доля высоты экрана). |
| `showRightButton` | boolean | `true` | Показывать ПКМ: `CPS 12 | 8` (или `CPS: 12 | 8` без компактных подписей). Если `false` — только ЛКМ: `CPS 12`. |

Клики считаются в скользящем окне 1000 мс; учитываются только нажатия кнопок мыши в игровом режиме (без открытых экранов и оверлеев).

## Блок `coordinates`

| Поле | Тип | По умолчанию | Описание |
|------|-----|--------------|----------|
| `enabled` | boolean | `false` | Показывать координаты на HUD (в профиле PvP по умолчанию выключены, в профиле «Строительство» включены). |
| `posX` | double 0..1 | `0.14` | Горизонтальная позиция центра виджета. |
| `posY` | double 0..1 | `0.86` | Вертикальная позиция верхнего края. |
| `showFacing` | boolean | `true` | Показывать направление взгляда рядом с XYZ. |
| `eightDirections` | boolean | `true` | 8 сторон (`N/NE/E/SE/S/SW/W/NW`) вместо 4 (`N/E/S/W`). |
| `twoLines` | boolean | `false` | Показывать XYZ и направление на отдельных строках. |

Формат: `XYZ 120, 64, -340 | Facing N` (или две строки). При `compactLabels: false` — `XYZ: 120, 64, -340 | Facing: N`. Направление вычисляется по yaw Minecraft: `0` — юг, `90` — запад, `180` — север, `270` — восток.

## Блок `hudStyle`

Общий стиль отрисовки CPS и Координат:

| Поле | Тип | По умолчанию | Описание |
|------|-----|--------------|----------|
| `color` | string | `"WHITE"` | Цвет текста (те же значения, что у `color` FPS). |
| `scalePercent` | int | `100` | Размер текста: 50–200 с шагом 25. |
| `shadow` | boolean | `true` | Тень текста. |
| `background` | boolean | `false` | Полупрозрачная тёмная подложка. |

Фон рисуется в отдельной страте (`GuiGraphics.nextStratum()`) перед текстом — это безопасно для кэширования HUD в ZakoOpt и батчинга ImmediatelyFast. Подложка строится функцией `ShOverlayLayout.paddedBounds`: одинаковый отступ со всех сторон (`paddingX` = `max(2, round(3 × scale))`, `paddingY` = `max(1, round(2 × scale))`) у FPS, счётчиков предметов, CPS и координат.

## Блок `mainMenu`

Настройки главного меню Minecraft (`TitleScreen`). По умолчанию `enabled: false`, поэтому ShOverlay не вмешивается в главное меню: остаются ванильная панорама, логотип, сплэш, строка версии и загрузчика, уведомление об авторских правах и стандартное расположение кнопок.

| Поле | Тип | По умолчанию | Описание |
|------|-----|--------------|----------|
| `enabled` | boolean | `false` | Включить оформление главного меню. По умолчанию выключено; при `false` главное меню полностью ванильное. |
| `leftAlignButtons` | boolean | `true` | Сдвигать все основные кнопки главного меню (Singleplayer, Multiplayer, Mods, Options, Quit, язык, специальные возможности и др.) влево с отступом 28 px (в пределах 24–32 px) и центрировать блок кнопок по вертикали. |
| `hideLogo` | boolean | `true` | Полностью скрывать логотип MINECRAFT и подзаголовок Edition. |
| `hideSplash` | boolean | `true` | Скрывать только жёлтый текст сплэша на главном меню; работает независимо от `hideLogo` (можно оставить логотип, но убрать сплэш). |
| `hideVersion` | boolean | `true` | Скрывать строку версии игры и загрузчика в левом нижнем углу (`Minecraft 1.21.11 / Fabric (N модов)`). Работает только при `enabled: true`. |
| `hideCopyright` | boolean | `true` | Скрывать уведомление об авторских правах в правом нижнем углу (`© Mojang AB. Распространение запрещено!`) вместе с кнопкой `title.credits`. Работает только при `enabled: true`. |
| `hideRealms` | boolean | `true` | Скрывать кнопку Realms (`menu.online`) в главном меню, отключать уведомления Realms и компактно сдвигать нижние ряды кнопок без пустого места. Кнопка Mods от Mod Menu (режимы REPLACE_REALMS/SHRINK/ICON) сохраняется; если ряд Realms занят кнопкой Mods, сдвиг не выполняется. Работает только при `enabled: true`. |
| `blockBackground` | string | `"RANDOM"` | Фон главного меню: `RANDOM`, `DIRT`, `COBBLESTONE`, `END_STONE`, `NETHERRACK` или `VANILLA`. |

Режимы `blockBackground`:

| Значение | Поведение |
|----------|-----------|
| `RANDOM` | При открытии/инициализации `TitleScreen` случайно выбирается один из блоков `DIRT`, `COBBLESTONE`, `END_STONE`, `NETHERRACK` и остаётся неизменным до следующего открытия экрана (без мерцания по кадрам). |
| `DIRT` | Тайловая текстура `minecraft:textures/block/dirt.png`. |
| `COBBLESTONE` | Тайловая текстура `minecraft:textures/block/cobblestone.png`. |
| `END_STONE` | Тайловая текстура `minecraft:textures/block/end_stone.png`. |
| `NETHERRACK` | Тайловая текстура `minecraft:textures/block/netherrack.png`. |
| `VANILLA` | Ванильная панорама без замены фона и без затемнения. |

- Текстура блока рисуется тайлами 32×32 пикселя; поверх неё накладывается полупрозрачное чёрное затемнение 50% (`0x80000000`).
- Кнопка Mod Menu (во всех вариантах — CLASSIC, SHRINK, ICON, REPLACE_REALMS) выравнивается вместе с остальными без наложений; квадратные кнопки языка и специальных возможностей сохраняют боковые крылья, а кнопка авторских прав внизу не сдвигается и может быть скрыта опцией `hideCopyright`. Строка версии и загрузчика скрывается опцией `hideVersion` и не рисуется пустой строкой.
- Кнопка Realms с ключом `menu.online` удаляется опцией `hideRealms` на первом `render`/`mouseClicked` (после событий `AFTER_INIT`, включая замену кнопки Mod Menu в режиме REPLACE_REALMS), уведомления Realms при этом не рисуются. Если ряд Realms опустел, ряды ниже сдвигаются вверх на 24 px без пустого места; если на этой высоте осталась кнопка Mods (SHRINK/ICON) или рядов ниже нет, координаты не меняются.
- Совместимость с ImmediatelyFast, Resourcify и Mod Menu сохраняется; все изменения выполняются через клиентские mixin'ы и штатные методы `TitleScreen`/`Screen`.

## Блок `irisShaders`

Настройки интеграции с Iris Shaders (мод `iris`, опционально). По умолчанию `autoApply: false`: при запуске игры ShOverlay ничего не меняет в Iris.

| Поле | Тип | По умолчанию | Описание |
|------|-----|--------------|----------|
| `autoApply` | boolean | `false` | При запуске игры записывать `enableShaders`/`shaderPack` в `config/iris.properties` и один раз применять их в Iris на первом экране. Без Iris ничего не делает. |
| `shadersEnabled` | boolean | `true` | Значение ключа `enableShaders` в `iris.properties`: включать или выключать шейдеры. |
| `shaderPack` | string | `""` | Имя шейдерпака из папки `shaderpacks` (zip-архив или папка). Пустая строка означает «Не менять»: текущее значение `shaderPack` в `iris.properties` сохраняется. |

- Правка `config/iris.properties` выполняется чистой логикой `ShOverlayIrisProperties`: обновляются или добавляются только ключи `enableShaders` и `shaderPack`, комментарии, порядок и переводы строк (LF/CRLF) сохраняются, запись атомарная (временный файл + переименование).
- Кнопка «Применить настройки Iris» в разделе «Интеграции» и авто-применение при запуске применяют настройки в уже загруженном Iris через безопасную кэшированную рефлексию `IrisShadersCompat` (`net.irisshaders.iris.Iris#getIrisConfig()`, `IrisConfig#setShadersEnabled(boolean)`, `setShaderPackName(String)`, `save()`, затем `Iris#reload()`) с полной обёрткой `try-catch`; если рефлексия недоступна, настройки применятся после перезапуска игры.
- Без установленного Iris опции раздела «Интеграции» ничего не меняют и сообщают, что Iris не установлен.

## Блок `interfaceTweaks`

Настройки скрытия лишних элементов ванильного интерфейса и отключения диктора. Все пять полей по умолчанию `false`, поэтому без явного включения поведение игры полностью ванильное. Переключатели находятся в разделе «Главное меню» экрана настроек ShOverlay (ниже разделителя, под настройками `mainMenu`) и на странице Sodium «ShOverlay: Главное меню».

| Поле | Тип | По умолчанию | Описание |
|------|-----|--------------|----------|
| `hideOptionsExtraButtons` | boolean | `false` | Скрывать кнопки «Собираемые данные...» (`options.telemetry`) и «Титры и атрибуции...» (`options.credits_and_attribution`) на экране настроек Minecraft. Остальные восемь кнопок занимают ровно четыре полных ряда. |
| `skipWorldBackupPrompt` | boolean | `false` | Пропускать ванильное меню бэкапа (`BackupConfirmScreen`) при входе в мир: при несовпадении версии мира и при экспериментальных или изменённых настройках генерации (датапаки, моды). Мир загружается сразу, резервная копия не создаётся. |
| `hideBuiltInResourcePacks` | boolean | `false` | Скрывать встроенные ресурспаки High Contrast (`high_contrast`, «Контрастный») и Programmer Art (`programmer_art`, «Классический») только из списка «Доступные». Уже выбранные паки остаются в списке «Выбранные», чтобы их можно было отключить. |
| `hideIncompatiblePackHighlight` | boolean | `false` | Убирать красную заливку (`-8978432`) строк несовместимых ресурспаков в списке выбора и пропускать `ConfirmScreen` при их выборе — несовместимый пак выбирается сразу. Предупреждение «Несовместимо» при наведении остаётся. |
| `removeNarrator` | boolean | `false` | Полностью отключать функцию диктора (Narrator): не запускает библиотеку TTS, принудительно выставляет статус `OFF` и `isActive() == false`, отключает обновление статуса, проверку и очистку очереди, убирает переключатели диктора и его горячей клавиши из «Специальных возможностей», чата и экрана первого запуска, а также отключает Ctrl+B и озвучивание интерфейса/чата. Для полного отключения TTS после включения опции может потребоваться перезапуск игры. |

- `OptionsScreenMixin` удаляет две лишние кнопки после `OptionsScreen.init()` через `ShOverlayScreenAccess.shoverlay$removeWidget(...)`; остальные кнопки сохраняют свои позиции.
- `WorldOpenFlowsMixin` пропускает `BackupConfirmScreen` в `openWorldCheckVersionCompatibility` (только для совместимого мира) и в `askForBackup`, сразу вызывая загрузку мира без создания бэкапа. Несовместимый мир по-прежнему показывает `AlertScreen` и не загружается, а подтверждение бэкапа в `EditWorldScreen` (Optimize World) не затрагивается.
- `PackSelectionModelMixin` фильтрует `high_contrast` и `programmer_art` только в `PackSelectionModel.getUnselected()`; `getSelected()` и остальные паки (включая `vanilla` и пак Fabric API) не фильтруются.
- `TransferableSelectionListPackEntryMixin` через `@ModifyConstant` отключает заливку `-8978432` в `TransferableSelectionList.PackEntry.renderContent`, а в `handlePackSelection` при включённой опции сразу выбирает несовместимый пак (`pack.select()`) вместо открытия `ConfirmScreen`; предупреждение «Несовместимо» при наведении и остальная отрисовка не меняются.
- `GameNarratorMixin` подменяет библиотеку TTS на `Narrator.EMPTY` в конструкторе `GameNarrator`, принудительно возвращает `NarratorStatus.OFF` из `getStatus()` и `false` из `isActive()`, отменяет `updateNarratorStatus`, `checkStatus` и `clear`. Благодаря этому `Narrator.getNarrator()` не запускает TTS, Ctrl+B не срабатывает (`isActive() == false`), а озвучивание чата и интерфейса отключено.
- `AccessibilityOptionsScreenMixin` перестраивает `addOptions()` без `options.narrator()` и `options.narratorHotkey()`, сохраняя кнопку «Управление...» в сетке без пустого места; `OptionsSubScreenMixin` (интерфейсный mixin с `@Accessor`) открывает поля `options` и `list` суперкласса `OptionsSubScreen` через `ShOverlayOptionsSubScreenAccess`; `ChatOptionsScreenMixin` исключает `options.narrator()` из массива опций чата; `AccessibilityOnboardingScreenMixin` не добавляет кнопку диктора на экран первого запуска и не обращается к `Narrator.getNarrator()` при закрытии экрана.
- Чистая логика вынесена в `ShOverlayInterfaceTweaks` и покрыта `ShOverlayInterfaceTweaksTest`. Все девять mixin'ов раздела зарегистрированы в `shoverlay.mixins.json`.

### Скрытие Xaero's Minimap при зуме

При включённых опциях `hideHudOnOkZoomer` / `hideHudOnZoomify` HUD Xaero's Minimap скрывается на время зума Ok Zoomer или Zoomify (`compat/XaeroMinimapZoomCompat`):

- Xaero's Minimap 26.x рисует свой HUD через элемент Fabric API `xaerohud:hud`; ShOverlay заменяет его обёрткой через `HudElementRegistry.replaceElement` и не вызывает оригинал, пока активен зум и включён соответствующий переключатель;
- классы Xaero's Minimap не используются, без установленного мода интеграция ничего не делает;
- если элемент Xaero регистрируется позже ShOverlay, установка повторяется на клиентских тиках (до 100 попыток); при неудаче в лог пишется предупреждение;
- чистая логика выбора — `ShOverlayXaeroZoom.shouldHideMinimap(...)` (JUnit 5-тест `ShOverlayXaeroZoomTest`); настройки Xaero при этом не изменяются.

## Блок `referenceOverlay`

Оверлей одного активного референса поверх экрана игры (скриншоты построек, схемы, референсы). По умолчанию выключен (`enabled: false`). Не входит в профили HUD: переключение профиля его не меняет, но кнопка сброса позиций («Выровнять / сбросить позиции» и «Сбросить позиции» в редакторе HUD) возвращает `posX`/`posY` к значениям по умолчанию.

| Поле | Тип | По умолчанию | Описание |
|------|-----|--------------|----------|
| `enabled` | boolean | `false` | Показывать оверлей референсов. Переключается также отдельной клавишей (по умолчанию **Right Alt**, переназначается в «Управлении» → ShOverlay) с сохранением конфига. |
| `source` | string | `""` | Источник: локальный путь к файлу (PNG/JPG/GIF/MP4/MOV), прямая HTTP(S)-ссылка на изображение/GIF или ссылка на страницу (Pinterest разбирается best-effort через `og:image`). Обрамляющие кавычки и `file://` нормализуются. |
| `posX` | double 0..1 | `0.5` | Горизонтальная позиция центра референса (доля ширины GUI). |
| `posY` | double 0..1 | `0.25` | Вертикальная позиция верхнего края (доля высоты GUI). |
| `scalePercent` | int | `100` | Масштаб 10–200% с шагом 5%. При 100% изображение вписывается в половину ширины и половину высоты GUI с сохранением пропорций, затем умножается на `scalePercent`. |
| `opacityPercent` | int | `100` | Прозрачность 10–100% с шагом 5% (100 — полностью непрозрачный). |
| `mirror` | boolean | `false` | Зеркально отражать референс по горизонтали. |
| `videoPaused` | boolean | `false` | Пауза видео. Для изображений и GIF не действует. |
| `videoLoop` | boolean | `true` | Зацикливать видео после окончания. При `false` воспроизведение останавливается на последнем кадре. |
| `videoPositionMs` | long | `0` | Позиция перемотки видео в миллисекундах (не меньше 0). Ползунок «Перемотка» в разделе «Референс» обновляет её во время воспроизведения. |

- **Форматы:** изображения PNG, JPG/JPEG и GIF (включая анимированный GIF; первый кадр и все кадры собираются с учётом смещений и способа очистки), локальные видео MP4/M4V/MOV с кодеком H.264. WebP и видео по URL не поддерживаются и показывают понятную ошибку в статусе.
- **Источники:** локальный файл, прямая ссылка на изображение/GIF, ссылка на страницу (Pinterest — best-effort извлечение `og:image` / `og:image:secure_url` / `twitter:image`), а также drag-and-drop файла в окно игры или на экран настроек. Если в списке перетащенных файлов несколько, берётся первый поддерживаемый.
- **Видео:** воспроизводится без звука, с паузой, циклом и перемоткой. Декодирование выполняет встроенный в jar JCodec 0.2.5; ffmpeg, VLC и внешние кодеки не требуются. Кадры ограничиваются размером до 1280 px по большей стороне с сохранением пропорций.
- **Кэш:** изображения, загруженные по URL, сохраняются в `config/shoverlay-references/<sha256 источника>.cache` (атомарная запись); повторный показ не требует сети. Локальные файлы читаются напрямую и не копируются.
- **Ограничения:** скачиваемый файл до 25 МБ, HTML-страница до 2 МБ, изображение до 64 млн пикселей (декодируется с уменьшением до 2048 px по большей стороне), GIF до 300 кадров и 24 млн суммарных пикселей кадров после уменьшения до 1024 px, видео до 1280 px по большей стороне.
- **Редактор HUD:** референс можно перетаскивать мышью с магнитной сеткой и направляющими; при выключенном показе он рисуется полупрозрачным превью, а без загруженного файла показывается placeholder со статусом.
- **Клавиша:** по умолчанию **Right Alt** (`key.shoverlay.toggle_reference`) переключает `referenceOverlay.enabled` вне открытых экранов и сохраняет конфиг; клавиша переназначается в «Управлении» → ShOverlay.

## Профили HUD и сетка

- **PvP** (`pvp`) — включены FPS, CPS и все счётчики предметов (стрелы, тотемы, золотые и зачарованные яблоки, эндер-жемчуг, фейерверки и золотые морковки); координаты выключены.
- **Строительство** (`building`) — включены FPS и координаты (XYZ + направление); CPS и все счётчики предметов выключены.
- **Минимализм** (`minimal`) — только компактный FPS в левом верхнем углу (размер 75%, без подписи `FPS`, без фона); остальные виджеты скрыты.
- Переключение профиля выполняется строкой «Профиль раскладки HUD» в разделе «Виджеты» (и на странице Sodium «ShOverlay: HUD»): сохраняет текущие HUD-настройки в старый профиль, загружает новый и записывает конфиг; кнопка «Сбросить профиль» возвращает текущему профилю стандартную раскладку.
- Магнитная сетка (`gridSnap`, `gridStep`) и направляющие работают для FPS, всех счётчиков, CPS и координат в отдельном редакторе HUD (кнопка «Редактировать HUD»). При перетаскивании виджет привязывается к ближайшему узлу сетки и выравнивается по центру экрана или краям/центрам других виджетов; удержание **Shift** отключает привязку.

## Пресеты графики

В разделе **«Графика»** экрана ShOverlay и на странице **«ShOverlay: Графика»** в Sodium доступны пять пресетов от абсолютного минимума до максимума.
Они меняют только стандартные настройки клиента Minecraft (`options.txt`) и не используют внутренние классы Sodium.
После применения настройки сохраняются (`options.save()`), а чанки перестраиваются (`levelRenderer.allChanged()`).

| Параметр | Минимум (`MINIMAL`) | Низкие (`LOW`) | Средние (`MEDIUM`) | Высокие (`HIGH`) | Максимум (`MAX`) |
|----------|---------------------|----------------|--------------------|------------------|------------------|
| `renderDistance` | 2 | 6 | 12 | 16 | 24 |
| `simulationDistance` | 5 | 5 | 8 | 10 | 16 |
| Режим графики | FAST | FAST | FANCY | FANCY | FABULOUS |
| `ambientOcclusion` | выкл. | выкл. | вкл. | вкл. | вкл. |
| `cloudStatus` | **OFF** | **OFF** | **OFF** | **OFF** | **OFF** |
| `particles` | MINIMAL | MINIMAL | DECREASED | ALL | ALL |
| `entityShadows` | выкл. | выкл. | вкл. | вкл. | вкл. |
| `biomeBlendRadius` | 0 (1×1) | 1 (3×3) | 2 (5×5) | 4 (9×9) | 7 (15×15) |
| `enableVsync` | выкл. | выкл. | выкл. | выкл. | выкл. |
| `framerateLimit` | 260 (без ограничения) | 260 (без ограничения) | 260 (без ограничения) | 260 (без ограничения) | 260 (без ограничения) |
| `mipmapLevels` | 0 | 1 | 2 | 3 | 4 |

- Облака принудительно отключены во всех пяти пресетах.
- В Minecraft 1.21.11 режим графики хранится как `graphicsPreset`; из-за принудительно выключенных облак в файле настроек он может отображаться как `CUSTOM`, при этом все параметры выше выставлены точно.
- Если в настройках уже выбраны значения одного из пресетов, экран Sodium показывает соответствующий пресет; иначе — ближайший по дальности прорисовки.
- После применения пресета дальнейшая ручная правка параметров в стандартных настройках Minecraft не блокируется.

## Клиентское ночное зрение (Night Vision, не гамма)

В разделе **«Графика»** экрана ShOverlay и на странице **«ShOverlay: Графика»** в Sodium есть переключатель **«Ночное зрение (клиентское)»** (`nightVision`, по умолчанию `false`).

- Включает настоящий эффект ночного зрения Minecraft только на вашем клиенте: `LivingEntityMixin` возвращает `hasEffect(NIGHT_VISION) == true` для локального игрока, а `GameRendererMixin` отдаёт полную шкалу `getNightVisionScale` (`1.0`) без мигания в конце эффекта.
- Гамма (`options.txt`) и стандартные настройки игры не изменяются; сервер и другие игроки ничего не замечают.
- Работает без зелья и не добавляет эффект в инвентарь/HUD как настоящий `MobEffectInstance`; при выключенном переключателе поведение полностью ванильное.
- Опция глобальная и не входит в профили HUD.

## Переключатель языка RU / EN

В разделе **«Графика»** экрана ShOverlay и на странице **«ShOverlay: Графика»** в Sodium есть переключатель языка игры между русским (`ru_ru`) и английским (`en_us`).

- Язык не хранится в `shoverlay.json`: меняются стандартные настройки Minecraft (`options.languageCode` в `options.txt`).
- Используется штатный механизм ванильного `LanguageSelectScreen`: `languageManager.setSelected(...)`, `options.languageCode`, `options.save()` и `minecraft.reloadResourcePacks()`.
- ShOverlay не чистит и не подменяет кэши других модов: FerriteCore и ImmediatelyFast обновляют свои данные через стандартные хуки перезагрузки ресурсов, а Resourcify перехватывает ту же штатную перезагрузку ресурсов Minecraft, поэтому переключение языка не вызывает фризов, утечек и конфликтов и корректно работает вместе с Resourcify.

## Где менять настройки

- **В игре:** клавиша **H** (по умолчанию) или кнопка настроек ShOverlay в Mod Menu. Экран настроек двухколоночный: слева разделы «Виджеты», «Референс», «Внешний вид», «Графика», «Главное меню», «Интеграции» и «О моде», справа — прокручиваемые строки настроек с разделителями групп, внизу — «Редактировать HUD» и «Готово». Переключатель профиля раскладки находится в разделе «Виджеты», оверлей референсов — в разделе «Референс» (источник открывает экран ввода пути/URL; файл можно перетащить в окно), все опции `mainMenu` и пять переключателей `interfaceTweaks` — в разделе «Главное меню», переключатель ночного зрения — в разделе «Графика», а скрытие HUD при зуме Ok Zoomer/Zoomify (вместе с HUD Xaero's Minimap) и настройки Iris Shaders — в разделе «Интеграции».
- **Редактор HUD:** кнопка «Редактировать HUD» на нижней панели открывает отдельный чистый экран, где видны только игровой мир, живые виджеты, сетка и направляющие; внизу — «Сетка: ВКЛ/ВЫКЛ», «Сбросить позиции» и «Назад».
- **Через Sodium:** семь страниц «ShOverlay», «ShOverlay: HUD», «ShOverlay: Счётчики», «ShOverlay: Подсказки», «ShOverlay: Графика», «ShOverlay: Главное меню» и «ShOverlay: Интеграции» (если установлен Sodium 0.8.15+). На странице «ShOverlay: Главное меню» доступны опции `mainMenu` и пять переключателей `interfaceTweaks`, а на странице «ShOverlay: Интеграции» — переключатели скрытия HUD при зуме, тумблеры Iris и кнопка открытия экрана ShOverlay.
- **Кнопка «Сбросить все настройки»** в разделе «О моде» (там же показаны версия и автор) возвращает все поля `shoverlay.json` (включая профили и `referenceOverlay`) к значениям по умолчанию и не меняет пресеты графики Minecraft; «Сбросить профиль» в разделе «Виджеты» сбрасывает только текущий профиль, а «Выровнять / сбросить позиции» — только позиции виджетов (включая позицию референса). Перечисление поддерживаемых модов находится в `README.md` / `README.en.md`, а не в разделе «О моде».
- **Клавиши ShOverlay:** **H** — настройки, **F8** — временно скрыть/показать весь HUD, **Right Alt** — показать/скрыть оверлей референсов (все переназначаются в «Управлении» → ShOverlay). Загруженные по URL изображения кэшируются в `config/shoverlay-references/`.

## Совместимость и интеграции

- **Sodium 0.8.15+** — семь страниц настроек через официальный Config API, включая страницы «ShOverlay: HUD» (профили, сетка, CPS, координаты, стиль), «ShOverlay: Главное меню» (`mainMenu` и `interfaceTweaks`), «ShOverlay: Интеграции» (скрытие HUD при зуме и Iris Shaders), переключатель ночного зрения (`nightVision`) и переключатель языка RU / EN.
- **Lithium 0.21.4+** — полная совместимость с оптимизациями игровой логики.
- **FerriteCore 8.2.0+** — совместимость с кэшированием памяти; язык переключается штатной перезагрузкой ресурсов.
- **EntityCulling 1.12.3+** — полная совместимость с отсечением сущностей.
- **ZakoOpt 2.1.12+** — совместимость с кэшированием HUD и авто-скрытие FPS при оверлее мониторинга (`F6`, поле `autoHideFpsOnZakoOpt`).
- **ImmediatelyFast 1.14.5+** — совместимость с батчингом текста и иконок HUD, а также с отрисовкой фона и кнопок главного меню.
- **Mod Menu 17.1.0+** — кнопка открытия экрана настроек из списка модов; кнопка Mods на главном экране корректно выравнивается ShOverlay во всех режимах (CLASSIC, SHRINK, ICON, REPLACE_REALMS) без наложений.
- **Placeholder API 2.8.2+** — полная совместимость в клиентских сборках.
- **Ok Zoomer 16.0.0+** (10.x также поддерживается) — опциональное скрытие всего HUD ShOverlay и HUD Xaero's Minimap на время зума (`hideHudOnOkZoomer`); наличие проверяется через `FabricLoader.isModLoaded("ok_zoomer")`, состояние зума — безопасной кэшированной рефлексией с полной обёрткой `try-catch` и fallback-поиском класса `Zoom` в файлах мода при смене пакета в ветке 16.x.
- **Zoomify 2.15.2+** — опциональное скрытие всего HUD ShOverlay и HUD Xaero's Minimap на время основного или дополнительного зума (`hideHudOnZoomify`); наличие проверяется через `FabricLoader.isModLoaded("zoomify")`, состояние — безопасной кэшированной рефлексией `dev.isxander.zoomify.Zoomify` (`getZooming`/`getSecondaryZooming`, резервные поля `zooming`/`secondaryZooming`) с fallback-поиском класса `Zoomify` и полной обёрткой `try-catch`.
- **AppleSkin 3.0.8+** — совместимость подсказки прочности: строка ShOverlay вставляется перед строкой FoodOverlay AppleSkin (`FoodOverlayTextComponent`), определяемой по имени класса без жёстких ссылок; наличие проверяется через `FabricLoader.isModLoaded("appleskin")`.
- **Iris Shaders 1.10.8+** — опциональное управление шейдерами из раздела «Интеграции»: `enableShaders`, `shaderPack`, авто-применение при запуске и кнопка «Применить настройки Iris». Запись `config/iris.properties` — чистая логика `ShOverlayIrisProperties` (атомарная запись); живое применение — безопасная кэшированная рефлексия `IrisShadersCompat` (`Iris#getIrisConfig()`, `IrisConfig#setShadersEnabled`, `setShaderPackName`, `save`, `Iris#reload()`) в полной обёртке `try-catch`. Прямых ссылок на классы Iris нет; без Iris опции отключаются без ошибок.
- **Xaero's Minimap 26.6.2+** — при включённых `hideHudOnOkZoomer` / `hideHudOnZoomify` HUD Xaero's Minimap скрывается во время зума через официальный Fabric API `HudElementRegistry.replaceElement` для элемента `xaerohud:hud`; без мода интеграция ничего не делает. Прямых ссылок на классы Xaero в ShOverlay нет.
- **Resourcify** (любая версия, `resourcify: "*"`) — полная совместимость с управлением ресурспаками без перезапуска игры; переключатель языка RU / EN использует штатный `reloadResourcePacks()` и корректно работает вместе с Resourcify. Определяется через `FabricLoader`, версия пишется в лог при запуске.
- **Just Enough Items 27.55.0.122+** (`jei: "*"`) — HUD ShOverlay не рисуется при открытых экранах, включая рецепты и оверлеи JEI, поэтому не конфликтует с ними; определяется только через `FabricLoader` по id, без жёстких ссылок на классы JEI.
- **MezzConfig** (любая версия, `mezzconfig: "*"`) — полная совместимость, статус и версия пишутся в лог запуска.
- **Fabric Language Kotlin** (любая версия, `fabric-language-kotlin: "*"`) — совместимость с Kotlin-модами, статус и версия пишутся в лог запуска.

В `fabric.mod.json` все перечисленные интеграции (кроме обязательных Fabric Loader, Minecraft, Java и Fabric API) указаны только в `suggests`. Статус совместимости всех семнадцати интеграций («Подключён (версия)» / «Не установлен») пишется в лог при запуске; перечень поддерживаемых модов с минимальными версиями остаётся в `README.md` и `README.en.md`, а раздел «О моде» показывает только версию, автора и сброс настроек.
