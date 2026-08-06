# Project Survival

A Fabric 1.20.1 realism-survival mod prototype. Hunger is reinterpreted as calories, temperature and hydration matter, fires need dry fuel, pots purify water, blinking darkens the screen, wounds and four manageable illnesses can develop over time.

## Requirements

- **Java 17 JDK** (not just the JRE). Install e.g. Eclipse Temurin 17 or Microsoft OpenJDK 17 and set the `JAVA_HOME` environment variable to its install folder (example: `C:\Program Files\Eclipse Adoptium\jdk-17...`).

## Build / Run

> **Windows users:** do **NOT** double-click `gradlew` directly — that file has no extension and Windows will pop up "How do you want to open this file?" because it doesn't know what to do with an extensionless shell script. Use one of the helpers below, or open `cmd`/PowerShell first.

From a terminal (Command Prompt / PowerShell / Terminal on Windows, any shell on Linux/macOS):

```bat
gradlew.bat build
gradlew.bat runClient
gradlew.bat runServer
```

```bash
./gradlew build
./gradlew runClient
./gradlew runServer
```

### Double-click helpers (Windows)

- `run-build.bat`  — runs `gradlew.bat build` in a console window and pauses when done.
- `run-client.bat` — launches the Minecraft test client (`gradlew.bat runClient`) in a console window.
- `run-server.bat` — launches the dedicated test server (`gradlew.bat runServer`) in a console window.

If `gradle/wrapper/gradle-wrapper.jar` is missing, generate it once with a local Gradle install:

```bash
gradle wrapper --gradle-version 8.8
```
