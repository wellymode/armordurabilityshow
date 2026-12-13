# Armor Durability Show

Клиентский Fabric-мод для Minecraft **1.21.4 / 1.21.8 / 1.21.11 / 26.2 / 26.3**, отображающий прочность брони и количество золотых яблок противника над его головой, а также отдельный HUD сравнения для последнего ударенного игрока (last-hit).

Client-side Fabric mod for Minecraft **1.21.4 / 1.21.8 / 1.21.11 / 26.2 / 26.3** that renders opponent armor durability and golden apple counts overhead, alongside a customizable last-hit comparison HUD.

---

## Возможности (RU)

- **Над головой всех видимых противников**: прочность надетой брони (в единицах или `%`) и количество отслеживаемых золотых яблок (геплы запоминаются, когда противник берёт их в основную или вторую руку) — рендер в 3D без непрозрачного фона.
- **Last-hit HUD сравнения**: появляется только для последнего игрока, которого вы ударили. Показывает прочность противника и разницу с вашей экипировкой/геплами (`+N` зелёным, `-N` красным). Строки прижаты к нижнему краю блока, чтобы геплы не «висели в воздухе».
- **Редактор HUD с сеткой и настройки**: открывается по клавише **`K`** (переназначается в настройках управления Minecraft). Поддерживает перетаскивание группой или по отдельности, привязку к сетке (`4 / 8 / 10 / 16 px`), масштаб HUD и текста над головой.
- **Anti-ban / Fair-play**: мод **не** отображает информацию сквозь стены (`hasLineOfSight` + `DisplayMode.NORMAL`), **не** работает на невидимых игроках (`isInvisible` / `isInvisibleTo`), не читает чужой инвентарь и не даёт запрещённого преимущества.
- **Локализация**: полная поддержка русского (`ru_ru`) и английского (`en_us`) языков.

## Features (EN)

- **3D Overhead Display**: shows armor durability (numbers or `%`) and tracked golden apple counts (counted when held in mainhand or offhand) above visible players with a transparent background.
- **Last-Hit Comparison HUD**: targets strictly the last player you hit, displaying opponent values and your durability/gapple advantage (`+N` green, `-N` red). Rows anchor to the bottom so gapples never float above empty armor slots.
- **Grid-Snapping HUD Editor & Settings**: press **`K`** (configurable in Minecraft Controls) to drag elements as a group or individually with an alignment grid (`4 / 8 / 10 / 16 px`), center guides, and scale controls.
- **Fair-Play / Anti-Ban Safe**: never renders through walls (`hasLineOfSight` + `DisplayMode.NORMAL`) and hides on invisible players (`isInvisible` / `isInvisibleTo`).
- **Localization**: includes English (`en_us`) and Russian (`ru_ru`).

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
