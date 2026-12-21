import app.novyra.moroor.*;
import java.io.*;
import java.util.*;

public class PlayTest {
    static int pass=0, fail=0;
    static void check(boolean ok,String what){ if(ok) pass++; else { fail++; System.out.println("FAIL  "+what); } }

    public static void main(String[] a) throws Exception {
        Level[] levels=Levels.build();
        check(levels.length==22,"22 levels ("+levels.length+")");
        int d1=0,d2=0,d3=0,ch=0;
        for(Level l: levels){ if(l.challenge) ch++; else if(l.district==1) d1++; else if(l.district==2) d2++; else if(l.district==3) d3++; }
        check(d1==6&&d2==6&&d3==6&&ch==4,"districts 6/6/6 + 4 challenges ("+d1+"/"+d2+"/"+d3+"/"+ch+")");
        int trucks=0,couriers=0,gates=0;
        for(int li=0;li<levels.length;li++){
            Level l=levels[li];
            for(Level.Car c: l.cars){ if(c.type==Level.T_TRUCK) trucks++; if(c.type==Level.T_COURIER) couriers++; }
            gates+=l.gates.length;
            check(l.shards.length>=2,"L"+(li+1)+" has at least 2 shards");
            check(l.par>0,"L"+(li+1)+" has a par time");
        }
        check(trucks>=4,"trucks used ("+trucks+")");
        check(couriers>=4,"couriers used ("+couriers+")");
        check(gates>=5,"gates used ("+gates+")");

        Map<Integer,List<Route>> sol=loadSolutions();
        for(int li=0; li<levels.length; li++){
            Game g=new Game(levels);
            g.attach(new Store.Memory());
            g.loadLevel(li);
            Level lv=levels[li];
            List<Route> rs=sol.get(li+1);
            check(rs!=null,"L"+(li+1)+" has a solution");
            if(rs==null) continue;
            boolean drawn=true;
            for(int i=0;i<lv.cars.length;i++){
                Route target=rs.get(i);
                Level.Car car=lv.cars[i];
                g.touchDown(car.x,car.y);
                for(int k=1;k<target.n;k++) g.touchMove(target.xs[k],target.ys[k]);
                g.touchUp(target.endX(),target.endY());
                if(g.routes[i]==null) drawn=false;
            }
            check(drawn,"L"+(li+1)+" every drawn route accepted");
            if(!drawn) continue;
            g.startPlay();
            check(g.state==Game.ST_PLAY,"L"+(li+1)+" play starts");
            float t=0;
            while(t<45f && g.state!=Game.ST_CLEAR && g.state!=Game.ST_CRASH){ g.update(1f/60f); t+=1f/60f; }
            check(g.state==Game.ST_CLEAR,"L"+(li+1)+" cleared in "+String.format("%.2f",t)+"s");
            if(g.state==Game.ST_CLEAR){
                check(g.lastNoCrash,"L"+(li+1)+" mission no-crash");
                check(g.lastAllShards,"L"+(li+1)+" mission all shards ("+g.shardsGot()+"/"+lv.shards.length+")");
                if(!g.lastAllShards){
                    for(int si=0;si<lv.shards.length;si++){
                        if(g.shardGot[si]) continue;
                        float best=1e9f;
                        for(Route rr: g.routes){ if(rr==null) continue;
                            for(int k=0;k<rr.n-1;k++) best=Math.min(best,Geo.segPointDist(rr.xs[k],rr.ys[k],rr.xs[k+1],rr.ys[k+1],lv.shards[si].x,lv.shards[si].y));
                        }
                        System.out.println("   shard "+si+" at "+lv.shards[si].x+","+lv.shards[si].y+" closest driven point "+String.format("%.1f",best));
                    }
                }
                check(g.lastUnderPar,"L"+(li+1)+" mission under par ("+String.format("%.2f",g.playTime)+" <= "+lv.par+")");
                check(g.lastStars==3,"L"+(li+1)+" 3 stars");
                check(g.stars[li]==3,"L"+(li+1)+" star saved");
                g.advance();
                if(li<levels.length-1) check(g.levelIndex==li+1&&g.state==Game.ST_PLAN,"L"+(li+1)+" advances");
                else check(g.state==Game.ST_FINISH,"last level opens the finish screen");
            }
        }

        // crash + retry keeps routes, slow-mo fires
        Game g=new Game(levels); g.attach(new Store.Memory()); g.loadLevel(1);
        Level lv=levels[1];
        for(int i=0;i<lv.cars.length;i++){
            Level.Car c=lv.cars[i];
            Route r=RouteUtil.line(c.x,c.y,c.ex,c.ey);
            g.setRoute(i,RouteUtil.withRunOff(r,c.edge,c.ex,c.ey));
        }
        g.startPlay();
        float t=0; boolean slow=false;
        while(t<20f && g.state==Game.ST_PLAY){ g.update(1f/60f); t+=1f/60f; if(g.slowMo) slow=true; }
        check(g.state==Game.ST_CRASH,"straight routes crash on the crossing level");
        check(slow,"slow motion engaged before the crash");
        float ct=0; while(g.state==Game.ST_CRASH){ g.update(1f/60f); ct+=1f/60f; }
        check(ct<0.55f,"retry in "+String.format("%.2f",ct)+"s (<0.55s)");
        check(g.state==Game.ST_PLAN,"back to planning after the crash");
        boolean kept=true;
        for(int i=0;i<lv.cars.length;i++) if(g.routes[i]==null) kept=false;
        check(kept,"routes kept after a crash");
        check(g.retries==1,"crash counted as a retry");

        // gates
        Level gateLevel=null; int gateIdx=-1;
        for(int i=0;i<levels.length;i++) if(levels[i].gates.length>0&&levels[i].cars.length<=3){ gateLevel=levels[i]; gateIdx=i; break; }
        check(gateLevel!=null,"a gate level exists");
        if(gateLevel!=null){
            Level.Gate gate=gateLevel.gates[0];
            Game gg=new Game(levels); gg.attach(new Store.Memory()); gg.loadLevel(gateIdx);
            int ci=-1;
            for(int i=0;i<gateLevel.cars.length;i++){
                Level.Car c=gateLevel.cars[i];
                if(Geo.segHitsRect(c.x,c.y,c.ex,c.ey,gate.x,gate.y,gate.w,gate.h,0f)){ ci=i; break; }
            }
            check(ci>=0,"a car route crosses the gate");
            if(ci>=0){
                Level.Car c=gateLevel.cars[ci];
                Route r=RouteUtil.line(c.x,c.y,c.ex,c.ey);
                gg.setRoute(ci,RouteUtil.withRunOff(r,c.edge,c.ex,c.ey));
                for(int i=0;i<gateLevel.cars.length;i++){
                    if(i==ci) continue;
                    Level.Car o=gateLevel.cars[i];
                    Route ro=RouteUtil.line(o.x,o.y,o.ex,o.ey);
                    if(gg.validate(ro,i)) gg.setRoute(i,RouteUtil.withRunOff(ro,o.edge,o.ex,o.ey));
                }
                gg.state=Game.ST_PLAY;
                gg.playTime=0f;
                for(float s=0;s<gate.period;s+=0.01f){ if(gate.closedAt(s)){ gg.playTime=s; break; } }
                float px=gate.cx(), py=gate.cy();
                float bestT=0, bestD=1e9f;
                for(float s=0;s<=r.length;s+=1f){
                    float d=Geo.dist(r.xAt(s),r.yAt(s),px,py);
                    if(d<bestD){ bestD=d; bestT=s; }
                }
                gg.t[ci]=bestT;
                gg.update(1f/60f);
                check(gg.state==Game.ST_CRASH&&gg.crashB==-1,"a car inside a closed gate crashes");
                check(gg.state==Game.ST_CRASH&&Math.abs(gg.crashX-px)<60f,"the crash is reported at the gate");
            }
            float minO=1,maxO=0;
            for(float s=0;s<gate.period;s+=0.02f){ float o=gate.openness(s); minO=Math.min(minO,o); maxO=Math.max(maxO,o); }
            check(minO==0f&&maxO>0.9f,"gate opens and closes over its cycle");
        }

        check(new Level.Car(0,Level.T_TRUCK,0,0,0,100,0,0,0,0).radius()>new Level.Car(0,Level.T_SEDAN,0,0,0,100,0,0,0,0).radius(),
              "truck footprint is bigger than a sedan");
        check(new Level.Car(0,Level.T_COURIER,0,0,0,100,0,0,0,0).radius()<new Level.Car(0,Level.T_SEDAN,0,0,0,100,0,0,0,0).radius(),
              "courier footprint is smaller than a sedan");

        // star rules
        Game s3=new Game(levels); s3.attach(new Store.Memory()); s3.loadLevel(0);
        playSolved(s3, sol.get(1));
        check(s3.state==Game.ST_CLEAR&&s3.lastStars==3,"clean, all shards, under par = 3 stars");

        Game s2=new Game(levels); s2.attach(new Store.Memory()); s2.loadLevel(0);
        drawRoutes(s2,s2.level,sol.get(1));
        s2.retries=1;
        runToClear(s2);
        check(s2.state==Game.ST_CLEAR,"clear after one crash");
        check(!s2.lastNoCrash&&s2.lastStars==2,"one crash with shards and par = 2 stars ("+s2.lastStars+")");

        Game s1=new Game(levels); s1.attach(new Store.Memory()); s1.loadLevel(0);
        drawRoutes(s1,s1.level,sol.get(1));
        s1.startPlay();
        s1.playTime=s1.level.par+2f;
        float tt=0; while(tt<45f && s1.state!=Game.ST_CLEAR && s1.state!=Game.ST_CRASH){ s1.update(1f/60f); tt+=1f/60f; }
        check(s1.state==Game.ST_CLEAR,"clear over par");
        check(s1.lastStars>=1&&s1.lastStars<=2,"over par costs a star ("+s1.lastStars+")");

        // screens, unlock ladder, save/resume
        Store.Memory mem=new Store.Memory();
        Game g5=new Game(levels); g5.attach(mem);
        check(g5.state==Game.ST_TITLE,"starts on the title screen");
        g5.openMap();
        check(g5.state==Game.ST_MAP,"title -> map");
        check(g5.mapPage==0,"map opens on the first district");
        check(g5.isUnlocked(0)&&!g5.isUnlocked(1),"only level 1 unlocked at the start");
        check(g5.pageCount(0)==6&&g5.pageCount(1)==6&&g5.pageCount(2)==6&&g5.pageCount(3)==4,"page sizes 6/6/6/4");
        check(g5.levelOnPage(3,0)==18,"challenge page starts at level 19");
        g5.nextPage(); check(g5.mapPage==1,"next page");
        g5.prevPage(); check(g5.mapPage==0,"previous page");
        g5.openSettings(Game.ST_MAP);
        check(g5.state==Game.ST_SETTINGS,"settings opens");
        g5.toggleSound(); check(!g5.soundOn&&"0".equals(mem.get("sound","1")),"sound toggle persists");
        g5.toggleHaptics(); check(!g5.hapticsOn&&"0".equals(mem.get("haptics","1")),"haptics toggle persists");
        g5.closeSettings(); check(g5.state==Game.ST_MAP,"settings returns to the map");

        g5.loadLevel(0);
        playSolved(g5, sol.get(1));
        check(g5.state==Game.ST_CLEAR,"level 1 cleared");
        check(g5.isUnlocked(1),"clearing level 1 unlocks level 2");
        g5.backToMap(); check(g5.state==Game.ST_MAP,"back to the map");
        g5.loadLevel(1);
        g5.pause(); check(g5.state==Game.ST_PAUSED,"pause works while planning");
        g5.resume(); check(g5.state==Game.ST_PLAN,"resume returns to planning");
        drawRoutes(g5,g5.level,sol.get(2));
        g5.startPlay(); g5.update(1f/60f);
        g5.pause(); check(g5.state==Game.ST_PAUSED,"pause works while driving");
        float frozen=g5.playTime; g5.update(1f/60f);
        check(g5.playTime==frozen,"the world is frozen while paused");
        g5.resume(); g5.update(1f/60f);
        check(g5.playTime>frozen,"resume continues the run");
        g5.backToMap();

        Game g6=new Game(levels); g6.attach(mem);
        check(g6.stars[0]==3,"stars survive a restart");
        check(g6.isUnlocked(1),"unlock survives a restart");
        check(!g6.soundOn&&!g6.hapticsOn,"settings survive a restart");

        g6.resetProgress();
        check(g6.totalStars()==0&&g6.state==Game.ST_MAP,"reset clears progress");
        check("0".equals(allZero(mem.get("stars",""))),"reset saved to the store");

        Game g7=new Game(levels); g7.attach(new Store.Memory());
        g7.openMap();
        int li=g7.levelOnPage(0,3);
        check(li==3&&!g7.isUnlocked(li),"slot 4 is locked");

        // rules
        Game g8=new Game(levels); g8.attach(new Store.Memory()); g8.loadLevel(0);
        g8.startPlay();
        check(g8.state==Game.ST_PLAN&&g8.needRoutesFlash>0,"play blocked while a car has no route");
        g8.loadLevel(3);
        Level.Car c0=levels[3].cars[1];
        g8.touchDown(c0.x,c0.y);
        for(int k=1;k<=30;k++) g8.touchMove(c0.x-8*k, c0.y);
        g8.touchUp(c0.x-240,c0.y);
        check(g8.routes[1]==null,"a route against a one-way street is rejected");
        check(g8.invalidFlash>0,"rejection flashes");

        Game g9=new Game(levels); g9.attach(new Store.Memory()); g9.loadLevel(0);
        Level.Car cc=levels[0].cars[0];
        Route rr=RouteUtil.line(cc.x,cc.y,cc.ex,cc.ey);
        g9.touchDown(cc.x,cc.y);
        for(int k=1;k<rr.n;k++) g9.touchMove(rr.xs[k],rr.ys[k]);
        g9.touchUp(cc.ex,cc.ey);
        check(g9.routes[0]!=null&&g9.canUndo(),"route drawn, undo available");
        g9.undo();
        check(g9.routes[0]==null&&!g9.canUndo(),"undo removes the route");
        g9.setRoute(0,rr); g9.clearRoutes();
        check(g9.routes[0]==null,"clear removes every route");

        // painter hit tests
        Painter p=new Painter();
        p.layout(1080,1920);
        check(p.onTitlePlay(540,p.titleBtnY+p.titleBtnH*0.5f),"title play button hit");
        check(p.onTitleSettings(540,p.titleSetY+p.titleSetH*0.5f),"title settings button hit");
        check(!p.onTitlePlay(540,p.titleSetY),"buttons do not overlap");
        check(p.menuTileAt(p.tileX[0]+p.tileW*0.5f,p.tileY[0]+p.tileH*0.5f)==0,"map tile 0 hit");
        check(p.menuTileAt(p.tileX[8]+p.tileW*0.5f,p.tileY[8]+p.tileH*0.5f)==8,"map tile 8 hit");
        check(p.menuTileAt(5,5)==-1,"empty space is not a tile");
        check(p.onNextPage(p.nextCx,p.nextCy)&&p.onPrevPage(p.prevCx,p.prevCy),"page arrows hit");
        check(p.settingsRowAt(540,p.rowY[0])==0&&p.settingsRowAt(540,p.rowY[3])==3,"settings rows hit");
        check(p.pauseButtonAt(540,p.pauseBtnY[0]+p.pauseBtnH*0.5f)==0,"pause resume hit");
        check(p.pauseButtonAt(540,p.pauseBtnY[2]+p.pauseBtnH*0.5f)==2,"pause map hit");
        check(p.onPlay(p.playCx,p.playCy)&&p.onUndo(p.undoCx,p.undoCy)&&p.onClear(p.clearCx,p.clearCy),"game buttons hit");
        check(p.onPause(p.pauseCx,p.pauseCy)&&p.onBack(p.backCx,p.backCy),"top chips hit");
        check(p.onNext(p.cardX+p.cardW*0.5f+p.nextBtnW*0.10f,p.nextBtnY+p.nextBtnH*0.5f),"clear card next hit");
        check(p.onCardMap(p.cardX+p.cardW*0.10f+p.mapBtnW*0.5f,p.mapBtnY+p.mapBtnH*0.5f),"clear card map hit");
        check(p.inBoard(p.boardLeft+10,p.boardTop+10)&&!p.inBoard(2,2),"board bounds");
        check(Math.abs(p.boardX(p.sx(500))-500f)<0.5f,"screen/board x round trip");
        check(Math.abs(p.boardY(p.sy(500))-500f)<0.5f,"screen/board y round trip");

        System.out.println(pass+" passed, "+fail+" failed");
        System.exit(fail==0?0:1);
    }

    static String allZero(String csv){
        for(String s: csv.split(",")) if(!"0".equals(s.trim())) return s;
        return "0";
    }

    static void drawRoutes(Game g,Level lv,List<Route> rs){
        for(int i=0;i<lv.cars.length;i++){
            Route target=rs.get(i);
            Level.Car car=lv.cars[i];
            g.touchDown(car.x,car.y);
            for(int k=1;k<target.n;k++) g.touchMove(target.xs[k],target.ys[k]);
            g.touchUp(target.endX(),target.endY());
        }
    }

    static void runToClear(Game g){
        g.startPlay();
        float t=0;
        while(t<45f && g.state!=Game.ST_CLEAR && g.state!=Game.ST_CRASH){ g.update(1f/60f); t+=1f/60f; }
    }

    static void playSolved(Game g,List<Route> rs){ drawRoutes(g,g.level,rs); runToClear(g); }

    static Map<Integer,List<Route>> loadSolutions() throws Exception {
        Map<Integer,List<Route>> map=new HashMap<>();
        BufferedReader br=new BufferedReader(new FileReader("/downloads/moroor/solutions.txt"));
        String line;
        while((line=br.readLine())!=null){
            if(!line.startsWith("L")) continue;
            int sp=line.indexOf(' ');
            int li=Integer.parseInt(line.substring(1,sp));
            int cpos=line.indexOf(" car");
            int colon=line.indexOf(':');
            int ci=Integer.parseInt(line.substring(cpos+4,colon));
            String[] pts=line.substring(colon+1).split(";");
            float[] xs=new float[pts.length], ys=new float[pts.length]; int n=0;
            for(String pt:pts){ if(pt.trim().isEmpty()) continue; String[] xy=pt.split(","); xs[n]=Float.parseFloat(xy[0]); ys[n]=Float.parseFloat(xy[1]); n++; }
            map.computeIfAbsent(li,k->new ArrayList<>());
            List<Route> list=map.get(li);
            while(list.size()<=ci) list.add(null);
            list.set(ci,new Route(xs,ys,n));
        }
        br.close();
        return map;
    }
}
