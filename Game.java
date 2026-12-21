package app.novyra.moroor;

public class Game {
    public static final int ST_TITLE=0, ST_MAP=1, ST_PLAN=2, ST_PLAY=3, ST_CRASH=4, ST_CLEAR=5, ST_FINISH=6, ST_SETTINGS=7, ST_PAUSED=8;
    public static final float CRASH_HOLD=0.45f;
    public static final float SLOW_SCALE=0.22f;
    public static final int PAGES=4;

    public final Level[] levels;
    public int levelIndex;
    public Level level;
    public Route[] routes;
    public float[] t;
    public boolean[] arrived;
    public boolean[] shardGot;

    public int state=ST_TITLE;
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

    public boolean evCrash, evClear, evSet, evInvalid, evNeedRoutes, evSelect, evPlay, evStar, evLocked;

    public int[] stars;
    public int lastStars;
    public boolean lastNoCrash, lastAllShards, lastUnderPar;
    public int retries;
    private int tick;
    public int[] drawOrder=new int[10];
    public int drawCount=0;

    public int mapPage=0;
    public int settingsReturn=ST_TITLE;
    public int pauseReturn=ST_PLAN;
    public int dirty=0;

    public boolean soundOn=true, hapticsOn=true;
    public Store store=new Store.Memory();
    public int lastLevel=0;

    public Game(Level[] levels){
        this.levels=levels;
        this.stars=new int[levels.length];
        loadLevel(0);
        state=ST_TITLE;
    }

    public void attach(Store s){
        this.store=s;
        load();
    }

    // ---------------- persistence ----------------

    public void load(){
        String s=store.get("stars","");
        if(!s.isEmpty()){
            String[] parts=s.split(",");
            for(int i=0;i<parts.length&&i<stars.length;i++){
                try{ stars[i]=Integer.parseInt(parts[i].trim()); }catch(Exception ignored){}
            }
        }
        soundOn=!"0".equals(store.get("sound","1"));
        hapticsOn=!"0".equals(store.get("haptics","1"));
        try{ lastLevel=Integer.parseInt(store.get("lastLevel","0")); }catch(Exception ignored){ lastLevel=0; }
        if(lastLevel<0||lastLevel>=levels.length) lastLevel=0;
        mapPage=Math.max(0,Math.min(PAGES-1,pageOf(lastLevel)));
        dirty++;
    }
    public void save(){
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<stars.length;i++){ if(i>0) sb.append(','); sb.append(stars[i]); }
        store.put("stars",sb.toString());
        store.put("sound",soundOn?"1":"0");
        store.put("haptics",hapticsOn?"1":"0");
        store.put("lastLevel",String.valueOf(lastLevel));
    }
    public void resetProgress(){
        for(int i=0;i<stars.length;i++) stars[i]=0;
        lastLevel=0; mapPage=0;
        save(); dirty++;
        loadLevel(0);
        state=ST_MAP;
    }
    public void toggleSound(){ soundOn=!soundOn; save(); dirty++; }
    public void toggleHaptics(){ hapticsOn=!hapticsOn; save(); dirty++; }

    // ---------------- screens ----------------

    public int pageOf(int idx){
        if(idx<0||idx>=levels.length) return 0;
        return levels[idx].challenge? 3 : Math.max(0,Math.min(2,levels[idx].district-1));
    }
    public int pageCount(int page){
        int n=0;
        for(int i=0;i<levels.length;i++){
            int p=levels[i].challenge?3:levels[i].district-1;
            if(p==page) n++;
        }
        return n;
    }
    public int levelOnPage(int page,int slot){
        int n=0;
        for(int i=0;i<levels.length;i++){
            int p=levels[i].challenge?3:levels[i].district-1;
            if(p!=page) continue;
            if(n==slot) return i;
            n++;
        }
        return -1;
    }
    public void openTitle(){ state=ST_TITLE; dirty++; }
    public void openMap(){ state=ST_MAP; mapPage=Math.max(0,Math.min(PAGES-1,pageOf(lastLevel))); dirty++; }
    public void openSettings(int from){ settingsReturn=from; state=ST_SETTINGS; dirty++; }
    public void closeSettings(){ state=settingsReturn; dirty++; }
    public void nextPage(){ if(mapPage<PAGES-1){ mapPage++; dirty++; } }
    public void prevPage(){ if(mapPage>0){ mapPage--; dirty++; } }
    public void pause(){
        if(state==ST_PLAY||state==ST_PLAN){ pauseReturn=state; state=ST_PAUSED; dirty++; }
    }
    public void resume(){ if(state==ST_PAUSED){ state=pauseReturn; dirty++; } }

    public boolean isUnlocked(int i){ return i<=0 || (i<stars.length && stars[i-1]>0); }
    public int totalStars(){ int s=0; for(int v: stars) s+=v; return s; }
    public int maxStars(){ return levels.length*3; }
    public float par(){ return level.par; }

    public void loadLevel(int idx){
        levelIndex=idx;
        if(idx>lastLevel){ lastLevel=idx; save(); }
        level=levels[idx];
        int n=level.cars.length;
        routes=new Route[n]; t=new float[n]; arrived=new boolean[n];
        shardGot=new boolean[level.shards.length];
        state=ST_PLAN; playTime=0; crashTimer=0; clearTimer=0; slowMo=false;
        slowA=-1; slowB=-1; crashA=-1; crashB=-1;
        selected=-1; drawing=false; draftN=0; draftRoute=null; invalidRoute=null; invalidFlash=0; hintTimer=0; drawCount=0;
        retries=0; lastStars=0; lastNoCrash=false; lastAllShards=false; lastUnderPar=false;
        dirty++;
    }

    public void restartLevel(){ loadLevel(levelIndex); }

    public boolean allHaveRoutes(){
        for(int i=0;i<routes.length;i++) if(routes[i]==null) return false;
        return true;
    }
    public int missingRoutes(){
        int m=0; for(int i=0;i<routes.length;i++) if(routes[i]==null) m++;
        return m;
    }

    public void abortToPlan(){
        if(state==ST_PLAN||state==ST_FINISH) return;
        resetCars(); crashA=-1; crashB=-1; state=ST_PLAN; dirty++;
    }

    public void startPlay(){
        if(state!=ST_PLAN) return;
        if(!allHaveRoutes()){ needRoutesFlash=1.1f; evNeedRoutes=true; return; }
        resetCars();
        state=ST_PLAY; evPlay=true; dirty++;
    }

    private void resetCars(){
        for(int i=0;i<t.length;i++){ t[i]=0; arrived[i]=false; }
        for(int i=0;i<shardGot.length;i++) shardGot[i]=false;
        playTime=0; slowMo=false; slowA=-1; slowB=-1;
    }

    public void advance(){
        if(state!=ST_CLEAR) return;
        if(levelIndex+1<levels.length) loadLevel(levelIndex+1);
        else { state=ST_FINISH; dirty++; }
    }
    public void backToMap(){ state=ST_MAP; mapPage=Math.max(0,Math.min(PAGES-1,pageOf(levelIndex))); dirty++; }

    public void update(float dt){
        if(dt>0.06f) dt=0.06f;
        time+=dt;
        if(state==ST_PAUSED) return;
        if(state==ST_TITLE||state==ST_MAP||state==ST_SETTINGS||state==ST_FINISH) return;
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
            collectShards();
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
                if(col[1]>=0){
                    crashX=(routes[col[0]].xAt(t[col[0]])+routes[col[1]].xAt(t[col[1]]))*0.5f;
                    crashY=(routes[col[0]].yAt(t[col[0]])+routes[col[1]].yAt(t[col[1]]))*0.5f;
                } else {
                    crashX=routes[col[0]].xAt(t[col[0]]);
                    crashY=routes[col[0]].yAt(t[col[0]]);
                }
                state=ST_CRASH; crashTimer=0; slowMo=false; retries++; evCrash=true; dirty++;
            } else if(allArrived()){
                finishClear();
            }
        } else if(state==ST_CRASH){
            crashTimer+=dt;
            if(crashTimer>=CRASH_HOLD){ resetCars(); state=ST_PLAN; crashA=-1; crashB=-1; dirty++; }
        }
    }

    private void finishClear(){
        lastNoCrash = retries==0;
        lastAllShards = allShardsGot();
        lastUnderPar = playTime<=level.par;
        int met=(lastNoCrash?1:0)+(lastAllShards?1:0)+(lastUnderPar?1:0);
        int st=Math.max(1,met);
        lastStars=st;
        if(st>stars[levelIndex]){ stars[levelIndex]=st; save(); }
        state=ST_CLEAR; clearTimer=0; evClear=true; evStar=true; dirty++;
    }

    public boolean allShardsGot(){
        for(int i=0;i<shardGot.length;i++) if(!shardGot[i]) return false;
        return true;
    }
    public int shardsGot(){
        int n=0; for(boolean b: shardGot) if(b) n++;
        return n;
    }

    private void collectShards(){
        for(int s=0;s<level.shards.length;s++){
            if(shardGot[s]) continue;
            Level.Shard sh=level.shards[s];
            for(int i=0;i<level.cars.length;i++){
                if(routes[i]==null) continue;
                float px=routes[i].xAt(t[i]), py=routes[i].yAt(t[i]);
                if(Geo.dist(px,py,sh.x,sh.y)<42f){ shardGot[s]=true; break; }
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
            float xi=routes[i].xAt(t[i]), yi=routes[i].yAt(t[i]);
            for(int g=0;g<level.gates.length;g++){
                Level.Gate gate=level.gates[g];
                if(gate.closedAt(playTime) && insideGate(gate,xi,yi,level.cars[i].radius()*0.7f)) return new int[]{i,-1};
            }
            for(int j=i+1;j<n;j++){
                if(routes[j]==null||arrived[j]) continue;
                float d=Geo.dist(xi,yi,routes[j].xAt(t[j]),routes[j].yAt(t[j]));
                if(d<level.cars[i].radius()+level.cars[j].radius()) return new int[]{i,j};
            }
        }
        return null;
    }

    private boolean insideGate(Level.Gate g,float x,float y,float pad){
        return x>=g.x-pad && x<=g.x+g.w+pad && y>=g.y-pad && y<=g.y+g.h+pad;
    }

    /** Look ahead at normal speed and report the first pair that would collide ({car,-1} = a closed gate). */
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
                float xi=routes[i].xAt(pt[i]), yi=routes[i].yAt(pt[i]);
                for(int g=0;g<level.gates.length;g++){
                    Level.Gate gate=level.gates[g];
                    if(gate.closedAt(simTime) && insideGate(gate,xi,yi,level.cars[i].radius()*0.7f)) return new int[]{i,-1};
                }
                for(int j=i+1;j<n;j++){
                    if(routes[j]==null||pt[j]>=routes[j].length-0.001f) continue;
                    float d=Geo.dist(xi,yi,routes[j].xAt(pt[j]),routes[j].yAt(pt[j]));
                    if(d<level.cars[i].radius()+level.cars[j].radius()) return new int[]{i,j};
                }
            }
        }
        return null;
    }

    // ---------------- input ----------------

    public void touchDown(float bx,float by){
        if(state!=ST_PLAN) return;
        int best=-1; float bd=1e9f;
        for(int i=0;i<level.cars.length;i++){
            Level.Car car=level.cars[i];
            float d=Geo.dist(bx,by,car.x,car.y);
            float reach=car.type==Level.T_TRUCK?215f:195f;
            if(d<reach && d<bd){ bd=d; best=i; }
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
