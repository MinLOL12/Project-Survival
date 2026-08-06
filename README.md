# Project Survival

A Fabric 1.20.1 realism-survival mod. Hunger is reinterpreted as calories, you
must manage **thirst** and the three **macronutrients** (protein, carbohydrates,
fat), body temperature matters, illnesses can develop, and wounds need care.

Cooking, pots, stoves, skillets and the food/crop content are provided by
[**Farmer's Delight Refabricated**](https://github.com/MehVahdJukaar/FarmersDelightRefabricated)
(declared as a required dependency). Project Survival no longer ships its own
campfire or cooking-pot block/models.

## Survival systems

- **Calories** replace vanilla hunger; the hunger bar still mirrors your reserve.
- **Thirst** bar on the HUD. Drink from water sources at risk of waterborne
  illness; purify dirty water bottles by boiling them in a Farmer's Delight
  **Cooking Pot** over a heat source (campfire, stove, fire/lava) to get clean
  water bottles.
- **Macronutrients** — protein, carbs and fat each drain over time and are
  refilled by different foods. Running low on a macro causes penalties
  (weakness for protein, slowness for carbs, mining fatigue for fat); running
  critically low on two at once can starve you. Every food (vanilla + Farmer's
  Delight, with an automatic estimate for anything unrecognised) has an entry in
  the in-code **food dictionary**.
- **Body temperature**, **four illnesses**, **wounds/bandages** and the
  involuntary-blinking effect remain from earlier versions.

## Requirements

- **Java 17 JDK** (not just the JRE). Install e.g. Eclipse Temurin 17 or
  Microsoft OpenJDK 17 and set `JAVA_HOME`.
- **Fabric API** for 1.20.1.
- **Farmer's Delight Refabricated** for 1.20.1 (`1.20.1-2.0.17+refabricated` or
  newer), plus its dependencies (Porting Lib, etc.), which Fabric will pull in
  at build time via Cassian's Maven (`https://maven.cassian.cc`).

## Build / Run

From a terminal:

```bash
./gradlew build
./gradlew runClient
./gradlew runServer
```

On Windows use `gradlew.bat` (or the provided `run-*.bat` helpers) — do not
double-click the extensionless `gradlew`.

If `gradle/wrapper/gradle-wrapper.jar` is missing, regenerate it with a local
Gradle install:

```bash
gradle wrapper --gradle-version 8.8
```
