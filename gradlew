#!/bin/sh

#
# Gradle start up script for POSIX.
#
# This script expects gradle/wrapper/gradle-wrapper.jar to exist. If that jar
# is missing, the script prints a helpful error instead of silently failing.
#

app_path=$0
while [ -h "$app_path" ]; do
    ls=$( ls -ld -- "$app_path" )
    link=${ls#*' -> '}
    case $link in
      /*) app_path=$link ;;
      *)  app_path=${app_path%"${app_path##*/}"}$link ;;
    esac
done

APP_HOME=${app_path%"${app_path##*/}"}
APP_HOME=$( cd "${APP_HOME:-./}" > /dev/null && pwd -P ) || exit
APP_BASE_NAME=${0##*/}

CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

# Resolve java
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        JAVACMD=$JAVA_HOME/jre/sh/java
    else
        JAVACMD=$JAVA_HOME/bin/java
    fi
    if [ ! -x "$JAVACMD" ] ; then
        echo "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME" >&2
        echo "Please set the JAVA_HOME variable in your environment to match the" >&2
        echo "location of your Java installation." >&2
        exit 1
    fi
else
    JAVACMD=java
    if ! command -v java >/dev/null 2>&1 ; then
        echo "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH." >&2
        echo "Install a JDK (Java 17) and set JAVA_HOME, or add java to your PATH." >&2
        exit 1
    fi
fi

if [ ! -f "$CLASSPATH" ] ; then
    echo "ERROR: Gradle wrapper JAR is missing at:" >&2
    echo "    $CLASSPATH" >&2
    echo >&2
    echo "The Gradle wrapper bootstrap jar (gradle-wrapper.jar) is not checked into" >&2
    echo "this repository. Generate it once by running (from this directory):" >&2
    echo >&2
    echo "    gradle wrapper --gradle-version 8.8" >&2
    echo >&2
    echo "Or download the official Gradle 8.8 wrapper jar and place it at the path above." >&2
    exit 1
fi

DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

# Collect all arguments for the java command, following shell quoting rules.
# Use "set --" and eval so JVM opts with spaces are preserved.
eval set -- $DEFAULT_JVM_OPTS ${JAVA_OPTS:-} ${GRADLE_OPTS:-} \
    "\"-Dorg.gradle.appname=$APP_BASE_NAME\"" \
    -classpath "\"$CLASSPATH\"" \
    org.gradle.wrapper.GradleWrapperMain \
    "$@"

exec "$JAVACMD" "$@"
