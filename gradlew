#!/bin/sh
# Gradle wrapper script
SCRIPT_DIR=$(dirname "$0")
exec "$SCRIPT_DIR/gradle/wrapper/gradle-wrapper.jar" "$@"
