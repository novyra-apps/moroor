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
    private final Game game;
    private final Painter painter = new Painter();
    private Thread thread;
    private volatile boolean running;
    private SoundPool pool;
    private int sCrash, sClear, sSet;
    private Vibrator vib;
    private final SharedPreferences prefs;
    private Bitmap staticCache;
    private int cacheLevel=-1, cacheW=-1, cacheH=-1;

    public GameView(Context ctx){
        super(ctx);
        getHolder().addCallback(this);
        setFocusable(true);
        setKeepScreenOn(true);
        prefs = ctx.getSharedPreferences("moroor", Context.MODE_PRIVATE);
        game = new Game(Levels.build());
        int saved = prefs.getInt("level", 0);
        if(saved > 0 && saved < game.levels.length) game.loadLevel(saved);

        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        pool = new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(attrs).build();
        try{
            sCrash = pool.load(Sfx.ensure(ctx,"crash").getAbsolutePath(),1);
            sClear = pool.load(Sfx.ensure(ctx,"clear").getAbsolutePath(),1);
            sSet   = pool.load(Sfx.ensure(ctx,"set").getAbsolutePath(),1);
        }catch(Exception e){ sCrash = sClear = sSet = 0; }
        vib = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
    }

    // ---------------- surface ----------------

    public void surfaceCreated(SurfaceHolder h){
        running = true;
        thread = new Thread(this, "moroor-render");
        thread.start();
    }

    public void surfaceChanged(SurfaceHolder h,int format,int w,int hgt){
        painter.layout(w,hgt);
    }

    public void surfaceDestroyed(SurfaceHolder h){
        running = false;
        try{ if(thread != null) thread.join(600); }catch(Exception ignored){}
    }

    public void run(){
        long last = System.nanoTime();
        while(running){
            long now = System.nanoTime();
            float dt = (now-last)/1e9f;
            last = now;
            step(dt);
            Canvas c = null;
            try{
                try{ c = getHolder().lockHardwareCanvas(); }
                catch(Exception noHw){ c = getHolder().lockCanvas(); }
                if(c != null){
                    if(staticCache == null || cacheLevel != game.levelIndex || cacheW != getWidth() || cacheH != getHeight()){
                        buildCache();
                    }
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
    }

    private void buildCache(){
        int w = getWidth(), h = getHeight();
        if(w <= 0 || h <= 0) return;
        if(staticCache != null) staticCache.recycle();
        staticCache = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas bc = new Canvas(staticCache);
        painter.layout(w,h);
        painter.paintStatic(new AndroidCanvas(bc), game);
        cacheLevel = game.levelIndex;
        cacheW = w; cacheH = h;
    }

    private void step(float dt){
        game.update(dt);
        if(game.evCrash){ game.evCrash=false; play(sCrash); buzz(38,210); }
        if(game.evClear){
            game.evClear=false; play(sClear); buzz(18,160);
            prefs.edit().putInt("level", Math.min(game.levelIndex+1, game.levels.length-1)).apply();
        }
        if(game.evSet){ game.evSet=false; play(sSet); }
        if(game.evInvalid){ game.evInvalid=false; buzz(24,120); }
        if(game.evNeedRoutes){ game.evNeedRoutes=false; buzz(16,90); }
    }

    private void play(int id){ if(pool != null && id != 0) pool.play(id,0.9f,0.9f,1,0,1f); }

    private void buzz(int ms,int amp){
        if(vib == null || !vib.hasVibrator()) return;
        try{
            if(Build.VERSION.SDK_INT >= 26) vib.vibrate(VibrationEffect.createOneShot(ms,amp));
            else vib.vibrate(ms);
        }catch(Exception ignored){}
    }

    // ---------------- input ----------------

    public boolean onTouchEvent(MotionEvent e){
        float x = e.getX(), y = e.getY();
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                if(painter.onPlay(x,y)){
                    if(game.state == Game.ST_PLAN) game.startPlay();
                    else if(game.state == Game.ST_DONE) game.restartAll();
                    else game.abortToPlan();
                    return true;
                }
                if(painter.onUndo(x,y) && game.canUndo()){ game.undo(); return true; }
                if(painter.onClear(x,y) && game.canClear()){ game.clearRoutes(); return true; }
                if(painter.inBoard(x,y)){
                    game.touchDown(painter.boardX(x), painter.boardY(y));
                    return true;
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if(painter.inBoard(x,y)) game.touchMove(painter.boardX(x), painter.boardY(y));
                else game.touchMove(painter.boardX(Math.max(painter.boardLeft,Math.min(painter.boardLeft+painter.boardSize,x))),
                                    painter.boardY(Math.max(painter.boardTop, Math.min(painter.boardTop+painter.boardSize,y))));
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                game.touchUp(painter.boardX(x), painter.boardY(y));
                return true;
        }
        return super.onTouchEvent(e);
    }
}
