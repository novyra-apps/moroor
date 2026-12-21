#!/bin/bash
# Desktop checks for Moroor: solves every level, then replays every level through the
# real touch API. Needs JDK 17 only - no Android SDK, no device.
set -e
if [ -n "$JAVA_HOME" ]; then export PATH="$JAVA_HOME/bin:$PATH"; fi
cd "$(dirname "$0")"
APPSRC="Canvas2D.java AndroidCanvas.java Game.java GameView.java Geo.java Level.java Levels.java MainActivity.java Painter.java Palette.java Route.java RouteUtil.java Sfx.java Store.java"
rm -rf out && mkdir -p out
# AndroidCanvas and the rest of the android.* code are skipped here: the desktop build uses Java2DCanvas
CORE="Canvas2D.java Game.java Geo.java Level.java Levels.java Painter.java Palette.java Route.java RouteUtil.java Store.java"
javac -encoding UTF-8 -d out $CORE
javac -encoding UTF-8 -d out -cp out Java2DCanvas.java Solve.java PlayTest.java Preview.java
java -Djava.awt.headless=true -cp out Solve | tail -3
java -Djava.awt.headless=true -cp out PlayTest | tail -3
