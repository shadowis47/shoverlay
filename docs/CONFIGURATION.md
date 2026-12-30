# Конфигурация ShOverlay

Настройки хранятся в файле `config/shoverlay.json` в папке игры (рядом с `mods`).
Файл создаётся автоматически при первом запуске; менять его можно как через экран настроек в игре, так и вручную.

- Запись атомарная: сначала временный файл, затем переименование.
- Если файл повреждён или пуст, он сохраняется как `shoverlay.json.broken-<время>`, а вместо него создаётся новый с настройками по умолчанию.
- При первом запуске, если `shoverlay.json` ещё нет, значения FPS переносятся из старого `config/fpsmod.json`.
- Неизвестные поля игнорируются, отсутствующие заполняются значениями по умолчанию.
- Пресеты графики не хранятся в `shoverlay.json`: они применяются к стандартным настройкам Minecraft и сохраняются в `options.txt`.

## Пример файла

```json
{
  "enabled": true,
  "posX": 0.5,
  "posY": 0.0,
  "shadow": true,
  "background": false,
  "showLabel": true,
  "durabilityTooltip": true,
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
    "enchantedGoldenApplesPosY": 0.87
  }
}
```

## Поля верхнего уровня

| Поле | Тип | По умолчанию | Описание |
|------|-----|--------------|----------|
| `enabled` | boolean | `true` | Показывать FPS-счётчик. |
| `posX` | double 0..1 | `0.5` | Горизонтальная позиция центра счётчика FPS (доля ширины экрана). |
| `posY` | double 0..1 | `0.0` | Вертикальная позиция верхнего края счётчика FPS (0 — верх экрана). |
| `shadow` | boolean | `true` | Тень текста FPS. |
| `background` | boolean | `false` | Полупрозрачная тёмная подложка под FPS-счётчиком. |
| `showLabel` | boolean | `true` | Показывать подпись `FPS: ` перед числом. |
| `durabilityTooltip` | boolean | `true` | Добавлять строку прочности в описание предмета. |
| `color` | string | `"WHITE"` | Цвет текста FPS: `WHITE`, `YELLOW`, `GREEN`, `CYAN`, `ORANGE`, `RED`, `PINK`. |
| `scalePercent` | int | `100` | Размер текста FPS в процентах: 50–200 с шагом 25. |
| `itemCounters` | object | — | Настройки счётчиков предметов (см. ниже). |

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

- `posX` счётчика — доля ширины экрана для центра счётчика, `posY` — доля высоты для верхнего края.
- Значения ограничиваются диапазоном 0..1 и краями экрана при отрисовке.
- Счётчик скрывается, если предметов 0 или счётчик выключен.

## Пресеты графики

На вкладке **«Графика»** экрана ShOverlay и на странице **«ShOverlay: Графика»** в Sodium доступны три пресета.
Они меняют только стандартные настройки клиента Minecraft (`options.txt`) и не используют внутренние классы Sodium.
После применения настройки сохраняются, а чанки перестраиваются (`levelRenderer.allChanged()`).

| Параметр | Максимальный FPS | Среднее | Ультраграфика |
|----------|------------------|---------|---------------|
| `renderDistance` | 6 | 12 | 20 |
| `simulationDistance` | 5 | 8 | 12 |
| Режим графики | FAST | FANCY | FABULOUS |
| `ambientOcclusion` | выкл. | вкл. | вкл. |
| `cloudStatus` | **OFF** | **OFF** | **OFF** |
| `particles` | MINIMAL | DECREASED | ALL |
| `entityShadows` | выкл. | вкл. | вкл. |
| `biomeBlendRadius` | 0 (1×1) | 2 (5×5) | 7 (15×15) |
| `enableVsync` | выкл. | не меняется | не меняется |
| `framerateLimit` | 260 (без ограничения) | не меняется | не меняется |
| `mipmapLevels` | 0 | 2 | 4 |

- Облака принудительно отключены во всех пресетах.
- В Minecraft 1.21.11 режим графики хранится как `graphicsPreset`; из-за принудительно выключенных облак в файле настроек он может отображаться как `CUSTOM`, при этом все параметры выше выставлены точно.
- Если в настройках уже выбраны значения одного из пресетов, экран Sodium показывает соответствующий пресет; иначе — ближайший по дальности прорисовки.
- После применения пресета дальнейшая ручная правка параметров в стандартных настройках Minecraft не блокируется.

## Где менять настройки

- **В игре:** клавиша **H** (по умолчанию) или кнопка настроек ShOverlay в Mod Menu.
- **Через Sodium:** четыре страницы «ShOverlay», «ShOverlay: Счётчики», «ShOverlay: Подсказки» и «ShOverlay: Графика» (если установлен Sodium 0.8.12+).
- **Кнопка «Сбросить»** на экране настроек возвращает все поля `shoverlay.json` к значениям по умолчанию и не меняет пресеты графики Minecraft.
