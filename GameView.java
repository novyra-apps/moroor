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
    private int sCrash, sClear, sSet, sSelect, sPlay;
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
        loadStars();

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
        }catch(Exception e){ sCrash = sClear = sSet = sSelect = sPlay = 0; }
        vib = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
    }

    private void loadStars(){
        String s = prefs.getString("stars","");
        String[] parts = s.isEmpty()? new String[0] : s.split(",");
        for(int i=0;i<parts.length && i<game.stars.length;i++){
            try{ game.stars[i]=Integer.parseInt(parts[i].trim()); }catch(Exception ignored){}
        }
    }
    private void saveStars(){
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<game.stars.length;i++){ if(i>0) sb.append(','); sb.append(game.stars[i]); }
        prefs.edit().putString("stars",sb.toString()).apply();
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

    private void drawFrame(){
        Canvas c = null;
        try{
            try{ c = getHolder().lockHardwareCanvas(); }
            catch(Exception noHw){ c = getHolder().lockCanvas(); }
            if(c != null){
                int key = game.state*1000 + game.levelIndex;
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
        if(game.evClear){ game.evClear=false; play(sClear,0.9f); buzz(20,170); saveStars(); }
        if(game.evInvalid){ game.evInvalid=false; buzz(24,110); }
        if(game.evNeedRoutes){ game.evNeedRoutes=false; buzz(16,90); }
    }

    private void play(int id,float vol){ if(pool != null && id != 0) pool.play(id,vol,vol,1,0,1f); }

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
                if(game.state == Game.ST_MENU){
                    int tile = painter.menuTileAt(x,y);
                    if(tile >= 0){
                        if(game.isUnlocked(tile)){ game.loadLevel(tile); play(sSelect,0.7f); buzz(10,110); }
                        else { buzz(26,120); }
                    }
                    return true;
                }
                if(painter.onBack(x,y) && game.state == Game.ST_PLAN){ game.openMenu(); return true; }
                if(painter.onPlay(x,y)){
                    if(game.state == Game.ST_PLAN) game.startPlay();
                    else if(game.state == Game.ST_DONE) game.openMenu();
                    else game.abortToPlan();
                    return true;
                }
                if(painter.onUndo(x,y) && game.canUndo()){ game.undo(); play(sSet,0.6f); return true; }
                if(painter.onClear(x,y) && game.canClear()){ game.clearRoutes(); buzz(14,110); return true; }
                if(painter.inBoard(x,y)){
                    game.touchDown(painter.boardX(x), painter.boardY(y));
                    return true;
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if(game.state == Game.ST_MENU) return true;
                if(painter.inBoard(x,y)) game.touchMove(painter.boardX(x), painter.boardY(y));
                else game.touchMove(painter.boardX(Math.max(painter.boardLeft,Math.min(painter.boardLeft+painter.boardSize,x))),
                                    painter.boardY(Math.max(painter.boardTop, Math.min(painter.boardTop+painter.boardSize,y))));
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if(game.state == Game.ST_MENU) return true;
                game.touchUp(painter.boardX(x), painter.boardY(y));
                return true;
        }
        return super.onTouchEvent(e);
    }
}
