# مرور — Moroor

Draw each car's route before it moves, then watch all of them drive at once. Cars must reach their colour-matched exits without touching.

Android prototype (portrait, one thumb). Java only, no libraries, no network, no ads, no analytics.

## Play

1. Tap a car, drag a route to its coloured exit, lift to commit.
2. Draw a route for every car.
3. Press تشغيل (play). All cars drive their own routes at their own speed.
4. A crash slows down the last moment so you can see which two cars met, then puts you back in planning with your routes kept — redraw the one car that was wrong and press play again.

Rules the board enforces while you draw:

- Routes cannot cross a building or the roundabout island.
- A one-way street cannot be driven against its arrows (crossing it is fine).
- A route must start at its car and end inside that car's exit.

## Levels

12 hand-built levels: 2 cars with no crossing (1), a forced crossing (2), a roundabout (3), a one-way street (4), roundabout + one-way (5), four cars in one street (6), five cars around a roundabout (7), a car that arrives late (8), two one-way streets (9), roundabout + junction (10), two late cars (11), everything at once (12).

## Build

The repo is the flat source layout: every `.java` file sits at the root because it was uploaded through the GitHub web UI. Nothing depends on the directory layout.

```bash
export ANDROID_SDK=$HOME/Android/Sdk      # build-tools 34.0.0 + platform android-34
export KEYSTORE=/path/to/moroor.jks KS_PASS=...   # your own signing key
./build.sh
```

`build.sh` runs aapt2 → javac → d8 → zipalign → apksigner and writes `build/moroor-0.1.0.apk`.

## How it is put together

- `Levels.java` — the 12 boards: cars (start, heading, speed, delay, exit), buildings, islands, one-way streets.
- `Game.java` — state machine (plan → play → crash → plan, clear → next level), route validation, collision detection, the look-ahead that triggers slow motion before an impact, instant retry.
- `RouteUtil.java` — turns raw finger points into a drivable route (jitter filter, Chaikin smoothing, resampling). If a smoothed route would clip an obstacle, `Game` retries with less smoothing before rejecting it.
- `Painter.java` — everything drawn, through the tiny `Canvas2D` interface.
- `AndroidCanvas.java` — `Canvas2D` on Android `Canvas`.
- `GameView.java` — SurfaceView render loop, touch handling, haptics, synthesised impact sounds (`Sfx.java`), saved progress.
- Desktop harness (no Android needed): `Java2DCanvas.java` + `Preview.java` render any level to a PNG, `Solve.java` proves every level is solvable (A* routes + a randomised search for a collision-free combination), `PlayTest.java` plays all 12 levels through the real touch and rule code.

## Verification done

`./test.sh` plays all 12 levels through the real input path (touch down / move / up), and checks: every drawn route is accepted, every level clears, the crash path detects a collision, slow motion engages before it, retry takes 0.43 s, routes survive a crash, a route against a one-way is rejected, play is blocked until every car has a route, and stop returns to planning with routes kept.
