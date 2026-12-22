# Хоррор-мод «Свеченосец» (The Lamplighter) — Forge 1.20.1

Готовая структура проекта для **Minecraft Forge 1.20.1 (47.2.0)** с поддержкой **GeckoLib 4.4.4**.

## Что внутри проекта
- **Сущность `LamplighterEntity`** (`com.lamplighter.entity`): 4 фазы ИИ (*Обход*, *Гашение факелов*, *Приманка*, *Охота*), замирание при прямом взгляде с дистанции, ускорение от украденного света, избегание соляных факелов и оглушение от звонка шахтёра.
- **Блоки:**
  - `extinguished_torch` — потухший факел (перезажигается огнивом или кремнёвым огарком).
  - `false_lantern` — ложный фонарь, который гаснет с щелчком при приближении и зовёт Свеченосца.
  - `salt_torch` — защитный соляной факел (отпугивает монстра).
- **Предметы:** `miners_bell` (звонок шахтёра), `flint_wick` (кремнёвый огарок), `diary_page_1..3` (страницы лора) и яйцо призыва.
- **3D-модель и анимации:** `geo/lamplighter.geo.json`, `animations/lamplighter.animation.json`, процедурные текстуры и светящаяся маска (`lamplighter_glowmask.png` через `AutoGlowingGeoLayer`).
- **Конфиг:** `lamplighter-common.toml` (радиус гашения факелов, шанс ложных фонарей, длительность стана, радиус соляного факела).

## Как запустить и собрать `.jar`
1. Распакуй архив в любую папку (например, `C:\Mods\lamplighter`).
2. Открой папку в **IntelliJ IDEA** (выбери `build.gradle` → *Open as Project*, нужен **JDK 17**).
3. Дождись загрузки Gradle-зависимостей (Forge + GeckoLib).
4. Для теста в игре запусти задачу:
   ```
   ./gradlew runClient
   ```
   *(на Windows: `gradlew.bat runClient`)*
5. Для сборки готового мода:
   ```
   ./gradlew build
   ```
   Готовый файл появится в `build/libs/lamplighter-1.0.0.jar`.

## Замена модели/текстуры в Blockbench
Файл `src/main/resources/assets/lamplighter/geo/lamplighter.geo.json` уже готов к открытию в **Blockbench** (плагин *GeckoLib Animation Utils*). После доработки модели и текстур просто перезапиши файлы:
- `src/main/resources/assets/lamplighter/geo/lamplighter.geo.json`
- `src/main/resources/assets/lamplighter/animations/lamplighter.animation.json`
- `src/main/resources/assets/lamplighter/textures/entity/lamplighter.png`
- `src/main/resources/assets/lamplighter/textures/entity/lamplighter_glowmask.png`
