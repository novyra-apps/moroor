package app.novyra.moroor;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

public class GameView extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    private static final double STEP = 1.0/60.0;

    private final Game game;
    private final Painter painter = new Painter();
    private Thread thread;
    private volatile boolean running;
    private SoundPool pool;
    private int sCrash, sClear, sSet, sSelect, sPlay, sStar;
    private Vibrator vib;
    private final SharedPreferences prefs;
    private Bitmap staticCache;
    private int cacheKey = -1, cacheW = -1, cacheH = -1;

    public GameView(Context ctx){
        super(ctx);
        getHolder().addCallback(this);
        setFocusable(true);
        setKeepScreenOn(true);
        prefs = ctx.getSharedPreferences("moroor", Context.MODE_PRIVATE);
        game = new Game(Levels.build());
        game.attach(new Store(){
            public String get(String k,String d){ return prefs.getString(k,d); }
            public void put(String k,String v){ prefs.edit().putString(k,v).apply(); }
        });

        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        pool = new SoundPool.Builder().setMaxStreams(6).setAudioAttributes(attrs).build();
        try{
            sCrash  = pool.load(Sfx.ensure(ctx,"crash").getAbsolutePath(),1);
            sClear  = pool.load(Sfx.ensure(ctx,"clear").getAbsolutePath(),1);
            sSet    = pool.load(Sfx.ensure(ctx,"set").getAbsolutePath(),1);
            sSelect = pool.load(Sfx.ensure(ctx,"select").getAbsolutePath(),1);
            sPlay   = pool.load(Sfx.ensure(ctx,"play").getAbsolutePath(),1);
            sStar   = pool.load(Sfx.ensure(ctx,"star").getAbsolutePath(),1);
        }catch(Exception e){ sCrash = sClear = sSet = sSelect = sPlay = sStar = 0; }
        vib = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
    }

    public void surfaceCreated(SurfaceHolder h){
        running = true;
        thread = new Thread(this, "moroor-render");
        thread.start();
    }

    public void surfaceChanged(SurfaceHolder h,int format,int w,int hgt){
        painter.layout(w,hgt);
        cacheKey = -1;
    }

    public void surfaceDestroyed(SurfaceHolder h){
        running = false;
        try{ if(thread != null) thread.join(600); }catch(Exception ignored){}
    }

    public void onHostPause(){
        if(game.state==Game.ST_PLAY||game.state==Game.ST_PLAN) game.pause();
    }

    public void run(){
        long last = System.nanoTime();
        double acc = 0;
        while(running){
            long now = System.nanoTime();
            double frame = (now-last)/1e9;
            last = now;
            if(frame > 0.25) frame = 0.25;
            acc += frame;
            int steps = 0;
            while(acc >= STEP && steps < 4){
                step((float)STEP);
                acc -= STEP;
                steps++;
            }
            if(steps == 0){
                try{ Thread.sleep(2); }catch(Exception ignored){}
                continue;
            }
            drawFrame();
        }
    }

    private int currentKey(){
        return game.state*100000 + game.levelIndex*1000 + game.mapPage*10 + (game.dirty%7);
    }

    private void drawFrame(){
        Canvas c = null;
        try{
            try{ c = getHolder().lockHardwareCanvas(); }
            catch(Exception noHw){ c = getHolder().lockCanvas(); }
            if(c != null){
                int key = currentKey();
                if(staticCache == null || cacheKey != key || cacheW != getWidth() || cacheH != getHeight()) buildCache(key);
                float shx = painter.shakeX(game), shy = painter.shakeY(game);
                c.drawColor(0xFFFBFAF7);
                c.save();
                c.translate(shx,shy);
                if(staticCache != null) c.drawBitmap(staticCache,0,0,null);
                painter.paintDynamic(new AndroidCanvas(c), game);
                c.restore();
                painter.paintUI(new AndroidCanvas(c), game);
            }
        }catch(Exception ignored){
        }finally{
            if(c != null){
                try{ getHolder().unlockCanvasAndPost(c); }catch(Exception ignored){}
            }
        }
    }

    private void buildCache(int key){
        int w = getWidth(), h = getHeight();
        if(w <= 0 || h <= 0) return;
        if(staticCache != null) staticCache.recycle();
        staticCache = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas bc = new Canvas(staticCache);
        painter.layout(w,h);
        painter.paintStatic(new AndroidCanvas(bc), game);
        cacheKey = key; cacheW = w; cacheH = h;
    }

    private void step(float dt){
        game.update(dt);
        if(game.evSelect){ game.evSelect=false; play(sSelect,0.6f); buzz(8,90); }
        if(game.evSet){ game.evSet=false; play(sSet,0.85f); buzz(12,120); }
        if(game.evPlay){ game.evPlay=false; play(sPlay,0.9f); buzz(16,150); }
        if(game.evCrash){ game.evCrash=false; play(sCrash,1f); buzz(38,220); }
        if(game.evClear){ game.evClear=false; play(sClear,0.9f); buzz(20,170); }
        if(game.evStar){ game.evStar=false; play(sStar,0.8f); }
        if(game.evInvalid){ game.evInvalid=false; buzz(24,110); }
        if(game.evNeedRoutes){ game.evNeedRoutes=false; buzz(16,90); }
        if(game.evLocked){ game.evLocked=false; buzz(26,120); }
    }

    private void play(int id,float vol){ if(game.soundOn && pool != null && id != 0) pool.play(id,vol,vol,1,0,1f); }

    private void buzz(int ms,int amp){
        if(!game.hapticsOn || vib == null || !vib.hasVibrator()) return;
        try{
            if(Build.VERSION.SDK_INT >= 26) vib.vibrate(VibrationEffect.createOneShot(ms,amp));
            else vib.vibrate(ms);
        }catch(Exception ignored){}
    }

    public boolean onTouchEvent(MotionEvent e){
        float x = e.getX(), y = e.getY();
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                return tap(x,y);
            case MotionEvent.ACTION_MOVE:
                if(game.state == Game.ST_PLAN){
                    if(painter.inBoard(x,y)) game.touchMove(painter.boardX(x), painter.boardY(y));
                    else game.touchMove(painter.boardX(Math.max(painter.boardLeft,Math.min(painter.boardLeft+painter.boardSize,x))),
                                        painter.boardY(Math.max(painter.boardTop, Math.min(painter.boardTop+painter.boardSize,y))));
                }
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if(game.state == Game.ST_PLAN) game.touchUp(painter.boardX(x), painter.boardY(y));
                return true;
        }
        return super.onTouchEvent(e);
    }

    private boolean tap(float x,float y){
        switch(game.state){
            case Game.ST_TITLE:
                if(painter.onTitlePlay(x,y)){ game.openMap(); play(sSelect,0.8f); buzz(10,110); }
                else if(painter.onTitleSettings(x,y)){ game.openSettings(Game.ST_TITLE); }
                return true;
            case Game.ST_MAP:
                if(painter.onBack(x,y)){ game.openTitle(); return true; }
                if(painter.onNextPage(x,y)){ game.nextPage(); return true; }
                if(painter.onPrevPage(x,y)){ game.prevPage(); return true; }
                int slot=painter.menuTileAt(x,y);
                if(slot>=0){
                    int li=game.levelOnPage(game.mapPage,slot);
                    if(li>=0){
                        if(game.isUnlocked(li)){ game.loadLevel(li); play(sSelect,0.75f); buzz(10,110); }
                        else { game.evLocked=true; }
                    }
                }
                return true;
            case Game.ST_SETTINGS:
                if(painter.onBack(x,y)){ game.closeSettings(); return true; }
                int row=painter.settingsRowAt(x,y);
                if(row==0){ game.toggleSound(); play(sSelect,0.7f); }
                else if(row==1){ game.toggleHaptics(); buzz(14,120); }
                else if(row==2){ game.resetProgress(); }
                return true;
            case Game.ST_FINISH:
                if(painter.onFinishBack(x,y)) game.openMap();
                return true;
            case Game.ST_PAUSED:
                int b=painter.pauseButtonAt(x,y);
                if(b==0){ game.resume(); }
                else if(b==1){ game.restartLevel(); }
                else if(b==2){ game.backToMap(); }
                return true;
            case Game.ST_CLEAR:
                if(painter.onNext(x,y)||painter.inCard(x,y)){ game.advance(); play(sSelect,0.8f); }
                else if(painter.onCardMap(x,y)){ game.backToMap(); }
                return true;
            default:
                if(painter.onBack(x,y)&&game.state==Game.ST_PLAN){ game.backToMap(); return true; }
                if(painter.onPause(x,y)){ game.pause(); return true; }
                if(painter.onPlay(x,y)){
                    if(game.state==Game.ST_PLAN) game.startPlay();
                    else game.abortToPlan();
                    return true;
                }
                if(painter.onUndo(x,y)&&game.canUndo()){ game.undo(); play(sSet,0.6f); return true; }
                if(painter.onClear(x,y)&&game.canClear()){ game.clearRoutes(); buzz(14,110); return true; }
                if(game.state==Game.ST_PLAN&&painter.inBoard(x,y)){
                    game.touchDown(painter.boardX(x), painter.boardY(y));
                    return true;
                }
                return true;
        }
    }
}
