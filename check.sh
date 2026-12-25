#!/bin/sh
# คำสั่งตรวจเดียวของโปรเจกต์: build + เทสต์ (รวมกฎโครงสร้าง) + Android Lint
cd "$(dirname "$0")" || exit 1
if [ -z "$JAVA_HOME" ] && [ -d "/Applications/Android Studio.app/Contents/jbr/Contents/Home" ]; then
  export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
fi
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --console=plain "$@"
