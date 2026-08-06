#!/bin/sh
APP_HOME=$(cd "${0%/*}" && pwd -P)
JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
if [ -f "$JAR" ]; then
  exec java -jar "$JAR" "$@"
fi
if command -v gradle >/dev/null 2>&1; then
  echo "gradle-wrapper.jar is not present; falling back to the installed Gradle." >&2
  exec gradle "$@"
fi
echo "Gradle wrapper bootstrap jar is missing and no system Gradle was found." >&2
echo "Install Java 17 plus Gradle, then run: gradle wrapper --gradle-version 8.8" >&2
echo "After that, ./gradlew build will use the real Gradle 8.8 distribution from services.gradle.org." >&2
exit 1
