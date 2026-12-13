# Armor Durability Show

Клиентский Fabric-мод для Minecraft **1.21.4 / 1.21.8 / 1.21.11 / 26.2 / 26.3**, отображающий прочность брони и количество золотых яблок противника над его головой, а также отдельный HUD сравнения для последнего ударенного игрока (last-hit).

Client-side Fabric mod for Minecraft **1.21.4 / 1.21.8 / 1.21.11 / 26.2 / 26.3** that renders opponent armor durability and golden apple counts overhead, alongside a customizable last-hit comparison HUD.

---

## Возможности (RU)

- **Над головой противников**: прочность надетой брони (в единицах или `%`) и количество отслеживаемых золотых яблок (геплы запоминаются, когда противник берёт их в основную или вторую руку) — рендер в 3D без непрозрачного фона, с настройкой масштаба и высоты над головой (`Высота над`).
- **Last-hit HUD сравнения**: появляется только для последнего игрока, которого вы ударили. Показывает прочность противника и разницу с вашей экипировкой/геплами (`+N` зелёным, `-N` красным). Строки прижаты к нижнему краю блока, чтобы геплы не «висели в воздухе».
- **Редактор HUD с сеткой и настройки**: открывается по клавише **`K`** (переназначается в настройках управления Minecraft). Поддерживает перетаскивание группой или по отдельности, привязку к сетке (`4 / 8 / 10 / 16 px`), масштаб HUD, масштаб и высоту текста над головой.
- **Локализация**: полная поддержка русского (`ru_ru`) и английского (`en_us`) языков.

> **⚠️ Предупреждение:** Мод отображает надетую броню и отслеживаемые геплы **даже на невидимых игроках** (если на них что-то надето или взято в руки). В PvP-тирлистах и на некоторых соревновательных серверах за этот мод **могут забанить** — используйте на свой страх и риск.

## Features (EN)

- **3D Overhead Display**: shows armor durability (numbers or `%`) and tracked golden apple counts (counted when held in mainhand or offhand) above players with a transparent background and adjustable scale & vertical height (`Head Height`).
- **Last-Hit Comparison HUD**: targets strictly the last player you hit, displaying opponent values and your durability/gapple advantage (`+N` green, `-N` red). Rows anchor to the bottom so gapples never float above empty armor slots.
- **Grid-Snapping HUD Editor & Settings**: press **`K`** (configurable in Minecraft Controls) to drag elements as a group or individually with an alignment grid (`4 / 8 / 10 / 16 px`), center guides, HUD scale, and overhead scale/height controls.
- **Localization**: includes English (`en_us`) and Russian (`ru_ru`).

> **⚠️ Warning:** The mod renders equipped armor and tracked gapples **even on invisible players** if they have gear or items equipped. This mod **may get you banned on PvP tierlists and competitive servers** — use at your own risk.

---

## Сборка / Building

Требуется Java 25 (для 26.2/26.3) и Gradle (проект использует Stonecutter + Fabric Loom):

```bash
gradle collectJars
```

Готовые JAR-файлы появятся в `build/releases/`:
- `armordurabilityshow-1.0.0+mc1.21.4.jar`
- `armordurabilityshow-1.0.0+mc1.21.8.jar`
- `armordurabilityshow-1.0.0+mc1.21.11.jar`
- `armordurabilityshow-1.0.0+mc26.2.jar`
- `armordurabilityshow-1.0.0+mc26.3.jar`
