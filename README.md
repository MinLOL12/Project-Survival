# Project Survival

A Fabric 1.20.1 realism-survival mod prototype. Hunger is reinterpreted as calories, temperature and hydration matter, fires need dry fuel, pots purify water, blinking darkens the screen, wounds and four manageable illnesses can develop over time.

## Build

Requires Java 17. The Gradle project uses Fabric Loom, Fabric API, and GeckoLib from the real public Maven repositories.

```bash
./gradlew build
```

If this checkout does not include `gradle/wrapper/gradle-wrapper.jar`, generate it once with a local Gradle install:

```bash
gradle wrapper --gradle-version 8.8
```
