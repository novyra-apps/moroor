package app.novyra.moroor;

public class Game {
    public static final int ST_PLAN=0, ST_PLAY=1, ST_CRASH=2, ST_CLEAR=3, ST_DONE=4, ST_MENU=5;
    public static final float CAR_R=23f;
    public static final float CRASH_HOLD=0.42f;
    public static final float CLEAR_HOLD=0.85f;
    public static final float SLOW_SCALE=0.22f;

    public final Level[] levels;
    public int levelIndex;
    public Level level;
    public Route[] routes;
    public float[] t;
    public boolean[] arrived;

    public int state=ST_PLAN;
    public float playTime, crashTimer, clearTimer, time;
    public boolean slowMo;
    public int slowA=-1, slowB=-1;
    public int crashA=-1, crashB=-1;
    public float crashX, crashY;
    public int selected=-1;
    public boolean drawing;
    public float[] draftX=new float[2048], draftY=new float[2048];
    public int draftN;
    public Route draftRoute;
    public Route invalidRoute;
    public float invalidFlash;
    public float needRoutesFlash;
    public float hintTimer;

    public boolean evCrash, evClear, evSet, evInvalid, evNeedRoutes;
    public int maxLevelReached;
    public int[] drawOrder=new int[8];
    public int drawCount=0;
    public int[] stars;
    public int lastStars;
    public int retries;
    private int tick;
    public boolean evSelect, evPlay;

    public Game(Level[] levels){
        this.levels=levels;
        this.stars=new int[levels.length];
        loadLevel(0);
        state=ST_MENU;
    }

    public void openMenu(){ state=ST_MENU; }
    public boolean isUnlocked(int i){ return i<=0 || (i<stars.length && stars[i-1]>0); }
    public int totalStars(){ int s=0; for(int v: stars) s+=v; return s; }
    public float par(){ return 8f + levelIndex*0.4f; }

    public void loadLevel(int idx){
        levelIndex=idx;
        if(idx>maxLevelReached) maxLevelReached=idx;
        level=levels[idx];
        int n=level.cars.length;
        routes=new Route[n]; t=new float[n]; arrived=new boolean[n];
        state=ST_PLAN; playTime=0; crashTimer=0; clearTimer=0; slowMo=false;
        slowA=-1; slowB=-1; crashA=-1; crashB=-1;
        selected=-1; drawing=false; draftN=0; draftRoute=null; invalidRoute=null; invalidFlash=0; hintTimer=0; drawCount=0;
        retries=0; lastStars=0;
    }

    public void restartAll(){
        loadLevel(0);
    }

    public boolean allHaveRoutes(){
        for(int i=0;i<routes.length;i++) if(routes[i]==null) return false;
        return true;
    }

    public int missingRoutes(){
        int m=0; for(int i=0;i<routes.length;i++) if(routes[i]==null) m++;
        return m;
    }

    public void abortToPlan(){
        if(state==ST_PLAN||state==ST_DONE) return;
        resetCars(); crashA=-1; crashB=-1; state=ST_PLAN;
    }

    public void startPlay(){
        if(state!=ST_PLAN) return;
        if(!allHaveRoutes()){ needRoutesFlash=1.1f; evNeedRoutes=true; return; }
        for(int i=0;i<t.length;i++){ t[i]=0; arrived[i]=false; }
        playTime=0; slowMo=false; slowA=-1; slowB=-1; state=ST_PLAY; evPlay=true;
    }

    private void resetCars(){
        for(int i=0;i<t.length;i++){ t[i]=0; arrived[i]=false; }
        playTime=0; slowMo=false; slowA=-1; slowB=-1;
    }

    public void update(float dt){
        if(dt>0.06f) dt=0.06f;
        time+=dt;
        if(state==ST_MENU){ return; }
        if(invalidFlash>0) invalidFlash=Math.max(0,invalidFlash-dt*1.6f);
        if(needRoutesFlash>0) needRoutesFlash=Math.max(0,needRoutesFlash-dt);
        if(state==ST_PLAN) hintTimer+=dt;

        if(state==ST_PLAY){
            float scale=slowMo?SLOW_SCALE:1f;
            playTime+=dt*scale;
            int n=level.cars.length;
            for(int i=0;i<n;i++){
                Level.Car c=level.cars[i];
                if(routes[i]==null) continue;
                if(playTime>=c.delay){
                    t[i]=Math.min(t[i]+c.speed*dt*scale, routes[i].length);
                    if(t[i]>=routes[i].length-0.001f) arrived[i]=true;
                }
            }
            boolean moving=false;
            for(int i=0;i<level.cars.length;i++) if(!arrived[i]) { moving=true; break; }
            tick++;
            if(!slowMo && moving && (tick&1)==0){
                int[] p=predict(1.25f);
                if(p!=null){ slowMo=true; slowA=p[0]; slowB=p[1]; }
            }
            int[] col=findCollision();
            if(col!=null){
                crashA=col[0]; crashB=col[1];
                crashX=(routes[col[0]].xAt(t[col[0]])+routes[col[1]].xAt(t[col[1]]))*0.5f;
                crashY=(routes[col[0]].yAt(t[col[0]])+routes[col[1]].yAt(t[col[1]]))*0.5f;
                state=ST_CRASH; crashTimer=0; slowMo=false; retries++; evCrash=true;
            } else if(allArrived()){
                float par=par();
                int st=(retries==0 && playTime<=par)?3:((retries==0||playTime<=par)?2:1);
                lastStars=st;
                if(st>stars[levelIndex]) stars[levelIndex]=st;
                state=ST_CLEAR; clearTimer=0; evClear=true;
            }
        } else if(state==ST_CRASH){
            crashTimer+=dt;
            if(crashTimer>=CRASH_HOLD){ resetCars(); state=ST_PLAN; crashA=-1; crashB=-1; }
        } else if(state==ST_CLEAR){
            clearTimer+=dt;
            if(clearTimer>=CLEAR_HOLD){
                if(levelIndex+1<levels.length) loadLevel(levelIndex+1);
                else { state=ST_DONE; }
            }
        }
    }

    private boolean allArrived(){
        for(int i=0;i<level.cars.length;i++) if(!arrived[i]) return false;
        return true;
    }

    private int[] findCollision(){
        int n=level.cars.length;
        for(int i=0;i<n;i++){
            if(routes[i]==null||arrived[i]) continue;
            for(int j=i+1;j<n;j++){
                if(routes[j]==null||arrived[j]) continue;
                float d=Geo.dist(routes[i].xAt(t[i]),routes[i].yAt(t[i]),routes[j].xAt(t[j]),routes[j].yAt(t[j]));
                if(d<CAR_R*2f) return new int[]{i,j};
            }
        }
        return null;
    }

    /** Look ahead at normal speed and report the first pair that would collide. */
    public int[] predict(float horizon){
        int n=level.cars.length;
        float[] pt=new float[n];
        System.arraycopy(t,0,pt,0,n);
        float simTime=playTime;
        float step=1f/60f;
        for(float e=0;e<horizon;e+=step){
            simTime+=step;
            for(int i=0;i<n;i++){
                Level.Car c=level.cars[i];
                if(routes[i]==null||pt[i]>=routes[i].length-0.001f) continue;
                if(simTime>=c.delay) pt[i]=Math.min(pt[i]+c.speed*step, routes[i].length);
            }
            for(int i=0;i<n;i++){
                if(routes[i]==null||pt[i]>=routes[i].length-0.001f) continue;
                for(int j=i+1;j<n;j++){
                    if(routes[j]==null||pt[j]>=routes[j].length-0.001f) continue;
                    float d=Geo.dist(routes[i].xAt(pt[i]),routes[i].yAt(pt[i]),routes[j].xAt(pt[j]),routes[j].yAt(pt[j]));
                    if(d<CAR_R*2f) return new int[]{i,j};
                }
            }
        }
        return null;
    }

    // ---------------- input ----------------

    public void touchDown(float bx,float by){
        if(state==ST_DONE){ state=ST_MENU; return; }
        if(state!=ST_PLAN) return;
        int best=-1; float bd=1e9f;
        for(int i=0;i<level.cars.length;i++){
            Level.Car car=level.cars[i];
            float px=car.x, py=car.y;
            float d=Geo.dist(bx,by,px,py);
            if(d<195f && d<bd){ bd=d; best=i; }
        }
        if(best>=0){
            selected=best; drawing=true; draftN=0; invalidRoute=null; invalidFlash=0; evSelect=true;
            addDraft(bx,by);
        } else {
            selected=-1;
        }
    }

    public void touchMove(float bx,float by){
        if(!drawing||state!=ST_PLAN) return;
        addDraft(bx,by);
    }

    public void touchUp(float bx,float by){
        if(!drawing||state!=ST_PLAN){ drawing=false; return; }
        addDraft(bx,by);
        drawing=false;
        draftRoute=null;
        int ci=selected;
        if(ci<0||draftN<1){ draftN=0; return; }
        Level.Car car=level.cars[ci];
        // forgiveness: if the finger ends near the exit, run the last stretch for him
        float lx=draftX[draftN-1], ly=draftY[draftN-1];
        boolean endsAtExit=Geo.dist(lx,ly,car.ex,car.ey)<6f;
        if(!endsAtExit && Geo.dist(lx,ly,car.ex,car.ey)<270f && clearLine(lx,ly,car.ex,car.ey)){
            if(draftN<draftX.length){ draftX[draftN]=car.ex; draftY[draftN]=car.ey; draftN++; }
        }
        Route chosen=null, rejected=null;
        for(int variant=0; variant<4 && chosen==null; variant++){
            boolean assistOn = variant<2;
            int passes = (variant==0||variant==2)?2:0;
            Route r=RouteUtil.build(draftX,draftY,draftN,car.x,car.y,level,assistOn,passes);
            if(r==null) continue;
            Route full=r;
            if(Geo.dist(r.endX(),r.endY(),car.ex,car.ey)>3f){
                float[] xs=new float[r.n+1], ys=new float[r.n+1];
                System.arraycopy(r.xs,0,xs,0,r.n); System.arraycopy(r.ys,0,ys,0,r.n);
                xs[r.n]=car.ex; ys[r.n]=car.ey;
                full=new Route(xs,ys,r.n+1);
            }
            if(validate(full,ci)) chosen=full;
            else if(rejected==null) rejected=full;
        }
        if(chosen!=null){
            routes[ci]=RouteUtil.withRunOff(chosen,car.edge,car.ex,car.ey);
            noteDrawn(ci);
            evSet=true;
        } else if(rejected!=null) {
            invalidRoute=rejected;
        }
        boolean ok = chosen!=null;
        if(!ok){ invalidFlash=1f; evInvalid=true; }
        draftN=0;
    }

    private void noteDrawn(int ci){
        for(int i=0;i<drawCount;i++) if(drawOrder[i]==ci){ System.arraycopy(drawOrder,i+1,drawOrder,i,drawCount-i-1); drawCount--; break; }
        if(drawCount<drawOrder.length) drawOrder[drawCount++]=ci;
    }

    public boolean canUndo(){ return state==ST_PLAN&&drawCount>0; }
    public void undo(){
        if(state!=ST_PLAN||drawCount<=0) return;
        int i=drawOrder[--drawCount];
        routes[i]=null;
        selected=-1;
    }
    public boolean canClear(){ return state==ST_PLAN&&drawCount>0; }
    public void clearRoutes(){
        if(state!=ST_PLAN) return;
        for(int i=0;i<routes.length;i++) routes[i]=null;
        drawCount=0; selected=-1;
    }

    /** True when a straight run between two points stays clear of obstacles. */
    public boolean clearLine(float x1,float y1,float x2,float y2){
        float len=Geo.dist(x1,y1,x2,y2);
        int steps=Math.max(2,(int)(len/8f));
        for(int i=0;i<=steps;i++){
            float f=(float)i/steps;
            float x=x1+(x2-x1)*f, y=y1+(y2-y1)*f;
            for(Level.Building b: level.buildings)
                if(Geo.rectContains(b.x-15,b.y-15,b.w+30,b.h+30,x,y)) return false;
            for(Level.Island is: level.islands)
                if(Geo.dist(x,y,is.x,is.y)<is.r+9f) return false;
        }
        return true;
    }

    private void addDraft(float bx,float by){
        if(draftN>0 && Geo.dist(draftX[draftN-1],draftY[draftN-1],bx,by)<6f) return;
        if(draftN>=draftX.length) return;
        draftX[draftN]=bx; draftY[draftN]=by; draftN++;
        draftRoute=RouteUtil.fromTouch(draftX,draftY,draftN);
    }

    // ---------------- rules ----------------

    public boolean validate(Route r,int ci){
        if(r==null||r.length<70f) return false;
        Level.Car car=level.cars[ci];
        if(Geo.dist(r.startX(),r.startY(),car.x,car.y)>130f) return false;
        float[] er=Level.exitRect(car.edge,car.ex,car.ey);
        if(!Geo.rectContains(er[0]-48,er[1]-48,er[2]+96,er[3]+96,r.endX(),r.endY())) return false;
        for(int i=0;i<r.n;i++){
            if(r.xs[i]<-6||r.xs[i]>1006||r.ys[i]<-6||r.ys[i]>1006) return false;
        }
        for(Level.Island is: level.islands){
            for(int i=0;i<r.n-1;i++) if(Geo.segHitsCircle(r.xs[i],r.ys[i],r.xs[i+1],r.ys[i+1],is.x,is.y,is.r+9f)) return false;
        }
        for(Level.Building b: level.buildings){
            for(int i=0;i<r.n-1;i++) if(Geo.segHitsRect(r.xs[i],r.ys[i],r.xs[i+1],r.ys[i+1],b.x,b.y,b.w,b.h,15f)) return false;
        }
        for(Level.OneWay ow: level.oneWays){
            for(int i=0;i<r.n-1;i++){
                float x1=r.xs[i],y1=r.ys[i],x2=r.xs[i+1],y2=r.ys[i+1];
                float dx=x2-x1, dy=y2-y1; float len=(float)Math.sqrt(dx*dx+dy*dy);
                if(len<1e-4f) continue;
                dx/=len; dy/=len;
                if(dx*ow.dx+dy*ow.dy > -0.5f) continue;
                if(Geo.segHitsRect(x1,y1,x2,y2,ow.x,ow.y,ow.w,ow.h,0f)) return false;
            }
        }
        return true;
    }

    public void setRoute(int i,Route r){ routes[i]=r; if(r!=null) noteDrawn(i); }
}
