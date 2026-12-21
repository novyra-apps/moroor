#!/bin/bash
set -e
export JAVA_HOME=${JAVA_HOME:-/downloads/build/jdk-17.0.21.1+2}
export PATH=$JAVA_HOME/bin:$PATH
cd "$(dirname "$0")"
rm -rf out && mkdir -p out
CORE="src/app/novyra/moroor/Canvas2D.java src/app/novyra/moroor/Game.java src/app/novyra/moroor/Geo.java src/app/novyra/moroor/Level.java src/app/novyra/moroor/Levels.java src/app/novyra/moroor/Palette.java src/app/novyra/moroor/Painter.java src/app/novyra/moroor/Route.java src/app/novyra/moroor/RouteUtil.java src/app/novyra/moroor/Store.java"
javac -encoding UTF-8 -d out $CORE desktop/Java2DCanvas.java desktop/PlayTest.java desktop/Solve.java desktop/Preview.java
java -Djava.awt.headless=true -cp out Solve | tail -3
java -Djava.awt.headless=true -cp out PlayTest | tail -3
