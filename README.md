# مرور · Moroor

لعبة ألغاز مرور على أندرويد: ترسم طريق كل سيارة إلى مخرجها بلونها، وبعدها تضغط تشغيل فتمشي كل السيارات مع بعض.
أي تصادم يوقف الجولة، ويوريك السيارتين الغلطانتين، ويرجّعك للتخطيط مع طرقك محفوظة.

A draw-the-route traffic puzzle for Android. Drag a route from each car to the exit that matches its
colour, then press play and every car drives at once. A crash stops the run, shows the two guilty cars,
and drops you back into planning with your routes kept.

- **الإصدار / Version:** 1.0.0
- **versionCode:** 5
- **الحزمة / Package:** `app.novyra.moroor`
- **minSdk 24 · targetSdk 34 · portrait · Arabic UI (RTL)**
- بلا إعلانات، بلا مشتريات، بلا إنترنت، بلا مكتبات خارجية.
  No ads, no purchases, no network, no third-party libraries.

---

## العربية

### المحتوى
- ٢٢ مرحلة في أربع صفحات: الحي الأول (١-٦)، الحي الثاني (٧-١٢)، الحي الثالث (١٣-١٨)، وتحديات (١٩-٢٢).
- ثلاثة أنواع مركبات: سيارة عادية، شاحنة (أطول وأبطأ ومساحتها أكبر)، وسريع (أصغر وأسرع).
- عناصر الطريق: مبانٍ، جزيرة دوّار، شارع باتجاه واحد، بوابات تفتح وتقفل بمؤقت، وجواهر تُجمع بالمرور عليها.
- ثلاث مهمات لكل مرحلة: بدون تصادم، كل الجواهر، وأسرع من الوقت المطلوب. النجوم: نجمة للإنهاء،
  نجمتان لمهمتين، ثلاث لثلاث مهمات.
- شاشات: البداية، خريطة المراحل بالنجوم، الإعدادات (الصوت، الاهتزاز، تصفير التقدّم)، الإيقاف المؤقت،
  بطاقة إنهاء المرحلة بالمهمات، وشاشة النهاية. التقدّم والنجوم والإعدادات محفوظة.

### البناء
1. جهّز JDK 17 و Android SDK فيه `build-tools;34.0.0` و `platforms;android-34`.
2. الأيقونات محفوظة في جذر المستودع باسم `ic_launcher_<density>.png`؛ السكربت `prepare-res.sh` ينسخها
   إلى `res/mipmap-*` (لأن رفع ملفات الويب على GitHub لا ينشئ مجلدات).
3. شغّل:

       ANDROID_HOME=/path/to/android-sdk ./build.sh

   الناتج: `build/moroor-1.0.0.apk`.

- السكربت بياخد الـSDK من `ANDROID_HOME` (أو `ANDROID_SDK_ROOT`، أو `~/Android/Sdk`)، وبيختار أحدث
  `platforms/*/android.jar` وأحدث `build-tools/*/` لحاله. للتحكم اليدوي: `ANDROID_JAR` و`ANDROID_BUILD_TOOLS`.
- بدون مفتاح توقيع بيبني APK غير موقّع وبيحذّر، بدل ما يوقف. للتوقيع:

       KEYSTORE=/path/to/release.jks KS_PASS=<password> ./build.sh

- رقم النسخة مكتوب بمكان واحد: `AndroidManifest.xml` (`versionCode 5` / `versionName 1.0.0`)،
  والسكربت يقرأه من هناك ويسمّي الملف عليه، فما بيصير ملف اسمه غير رقمه.

مفتاح التوقيع **غير موجود** في هذا المستودع، ولا ملف APK.

### الاختبار بدون جهاز
    ./test.sh

- `Solve.java` يبحث عن حل لكل مرحلة ويكتب `solutions.txt`: يثبت أن كل لوحة قابلة للحل، وكل جوهرة يمكن
  الوصول إليها، وأن الوقت المطلوب يمكن التغلب عليه.
- `PlayTest.java` يعيد لعب كل مرحلة عبر كود اللمس الحقيقي (touchDown/touchMove/touchUp) ثم يفحص
  المهمات والنجوم والبوابات وأنواع المركبات والتصادم والإيقاف والحفظ وكل أزرار الشاشات.
- `Preview.java` يرسم كل الشاشات إلى `shots/*.png` بنفس واجهة الرسم `Canvas2D` المستخدمة على الهاتف.

---

## English

### What is in it
- 22 levels on four map pages: district 1 (1-6), district 2 (7-12), district 3 (13-18, trucks, couriers
  and boom gates) and 4 challenges (19-22) that twist earlier boards.
- Three car types: sedan, truck (long, slow, bigger footprint) and courier (small, fast).
- Road elements: buildings, roundabout islands, one-way streets, boom gates on a timer, and shards.
- Three missions per level: no crash, all shards, under par. Stars: 1 for a clear, 2 for two missions,
  3 for all three.
- Screens: title, paged level map with stars and district progress, settings (sound, haptics, reset),
  pause, clear card with the missions, end-of-game summary. Progress, stars and settings persist.

### Build
1. Install JDK 17 and an Android SDK with `build-tools;34.0.0` and `platforms;android-34`.
2. The launcher icons live at the repository root as `ic_launcher_<density>.png`; `prepare-res.sh`
   copies them into `res/mipmap-*` (the GitHub web upload cannot create folders).
3. Build:

       ANDROID_HOME=/path/to/android-sdk ./build.sh

   Output: `build/moroor-1.0.0.apk`.

- `build.sh` reads the SDK from `ANDROID_HOME` (or `ANDROID_SDK_ROOT`, or `~/Android/Sdk`) and picks the
  newest `platforms/*/android.jar` and `build-tools/*/` itself. Override with `ANDROID_JAR` and
  `ANDROID_BUILD_TOOLS` if you keep them elsewhere.
- Without a signing key it still builds, unsigned, and says so. To sign:

       KEYSTORE=/path/to/release.jks KS_PASS=<password> ./build.sh

- The version lives in one place, `AndroidManifest.xml` (`versionCode 5` / `versionName 1.0.0`); the script
  reads it from there and names the APK after it, so a file name and its manifest cannot disagree.

No signing key and no APK are committed to this repository; the release key stays with the project owner.

### Test without a device
    ./test.sh

- `Solve.java` searches a plan for every level and writes `solutions.txt`: it proves each board is
  solvable, every shard is reachable and every par time can be beaten.
- `PlayTest.java` replays every level through the real touch API, then checks missions, stars, gates,
  car types, crash/retry, pause, save/resume and the hit box of every button.
- `Preview.java` renders every screen to `shots/*.png` through the same `Canvas2D` interface the phone
  uses, so layout can be checked without a device.

### Layout note
The repository is flat (sources at the root, package `app.novyra.moroor`) because it is maintained
through the GitHub web upload page, which cannot create directories. `build.sh` lists the app sources
explicitly; the desktop harness files in the same folder are not part of the APK.
