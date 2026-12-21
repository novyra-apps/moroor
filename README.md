# مرور (Moroor) 1.0.0

Draw-the-route traffic puzzle for Android. Tap a car, drag its route to the colour-matched exit,
lift your finger to commit; press play and every car drives at once. One crash stops the run,
shows the two guilty cars, and drops you back into planning with the routes kept.

Package `app.novyra.moroor`, minSdk 24, targetSdk 34, portrait, Arabic UI (RTL), no ads, no
purchases, no network, no analytics, no third-party libraries.

## Content

- **22 levels in four pages of the map**: الحي الأول (1-6), الحي الثاني (7-12),
  الحي الثالث (13-18, trucks, couriers and boom gates), تحديات (19-22, the same boards twisted).
- **Three car types**: sedan, truck (long, slow, bigger footprint) and courier (small, fast).
- **Road elements**: buildings, roundabout islands, one-way streets, boom gates that open and
  close on a timer, and shards to collect on the way.
- **Three missions per level**: finish without a crash, collect every shard, beat the par time.
  Stars are 1 for a clear, 2 for two missions, 3 for all three.
- **Screens**: title, paged level map with district progress, settings (sound, haptics, reset),
  pause (resume / restart / map), clear card with the three missions, end-of-game summary.
- Progress, stars and settings persist across restarts.

## Build

    ANDROID_SDK=/path/to/android-sdk JAVA_HOME=/path/to/jdk17 \
    KS_PASS=<keystore password> ./build.sh

`build.sh` compiles with `aapt2`, `javac`, `d8`, `zipalign` and `apksigner`; it needs
`build-tools;34.0.0` and `platforms;android-34`. The release keystore is **not** in this
repository; pass its path with `KEYSTORE=/path/to/moroor.jks`.

## Test (desktop JVM, no device needed)

    ./test.sh        # compiles the core + desktop harness and runs every check

- `desktop/Solve.java` searches a plan for every level (car routes + timing) and writes
  `solutions.txt`; it proves each board is solvable, that every shard is reachable and that the
  par time can be beaten.
- `desktop/PlayTest.java` replays every level through the real touch API (`touchDown/Move/Up`),
  then checks missions, stars, gates, car types, crash/retry, screens, save/resume and the
  hit boxes of every button.
- `desktop/Preview.java` renders every screen to `shots/*.png` with a Java2D implementation of
  the same `Canvas2D` interface the phone uses, so layout can be inspected without a device.

## Verified / not verified

Verified on the JVM harness (336 checks): every level is solvable with a drawn route, all
missions and star rules behave, gates block a car while closed, trucks and couriers differ in
footprint, pause freezes the simulation, progress survives a restart, and every on-screen
button's hit box is where it is drawn.

Not verified: nothing has run on a physical Android device or emulator in this environment.
The Android drawing path (`AndroidCanvas`), the sound synthesis (`Sfx`) and the surface loop
(`GameView`) compile against android.jar and mirror the desktop renderer, but real-device
timing, haptics and audio still need one run on a phone.
