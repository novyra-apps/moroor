import app.novyra.moroor.*;
import java.io.*;
import java.util.*;

public class PlayTest {
    static int fails=0;
    static void check(boolean ok,String what){ System.out.println((ok?"PASS  ":"FAIL  ")+what); if(!ok) fails++; }

    public static void main(String[] a) throws Exception {
        Level[] levels=Levels.build();
        check(levels.length==12,"12 levels");
        Map<Integer,List<Route>> sol=loadSolutions();
        for(int li=0; li<levels.length; li++){
            Game g=new Game(levels); g.loadLevel(li);
            Level lv=levels[li];
            check(lv.cars.length>=(li<5?2:4),"L"+(li+1)+" car count "+lv.cars.length);
            // draw every route with a simulated thumb drag
            List<Route> rs=sol.get(li+1);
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
            check(g.allHaveRoutes(),"L"+(li+1)+" all routes set");
            g.startPlay();
            check(g.state==Game.ST_PLAY,"L"+(li+1)+" play starts");
            float t=0; boolean slowSeen=false;
            while(t<45f && g.state!=Game.ST_CLEAR && g.state!=Game.ST_CRASH){ g.update(1f/60f); t+=1f/60f; if(g.slowMo) slowSeen=true; }
            check(g.state==Game.ST_CLEAR,"L"+(li+1)+" cleared in "+Math.round(t)+"s"+(slowSeen?" (slow-mo seen)":""));
            if(g.state==Game.ST_CLEAR){
                float ct=0; while(g.state==Game.ST_CLEAR && ct<2f){ g.update(1f/60f); ct+=1f/60f; }
                check(li==levels.length-1 ? g.state==Game.ST_DONE : g.levelIndex==li+1,"L"+(li+1)+" advances");
            }
        }

        // crash + instant retry
        Game g=new Game(levels); g.loadLevel(1);
        Level lv=levels[1];
        for(int i=0;i<lv.cars.length;i++){
            Level.Car c=lv.cars[i];
            g.touchDown(c.x,c.y);
            Route r=RouteUtil.line(c.x,c.y,c.ex,c.ey);
            for(int k=1;k<r.n;k++) g.touchMove(r.xs[k],r.ys[k]);
            g.touchUp(c.ex,c.ey);
        }
        g.startPlay();
        float t=0; boolean slow=false;
        while(t<20f && g.state==Game.ST_PLAY){ g.update(1f/60f); t+=1f/60f; if(g.slowMo) slow=true; }
        check(g.state==Game.ST_CRASH,"crash detected");
        check(slow,"slow motion engaged before the crash");
        float ct=0; while(g.state==Game.ST_CRASH){ g.update(1f/60f); ct+=1f/60f; }
        check(ct<0.5f,"retry in "+String.format("%.2f",ct)+"s (<0.5s)");
        check(g.state==Game.ST_PLAN,"back to planning");
        boolean kept=true;
        for(int i=0;i<lv.cars.length;i++) if(g.routes[i]==null) kept=false;
        check(kept,"routes kept after a crash");

        // invalid path rejected
        Game g2=new Game(levels); g2.loadLevel(3); // one-way level
        Level.Car c0=levels[3].cars[1];
        g2.touchDown(c0.x,c0.y);
        for(int k=1;k<=30;k++) g2.touchMove(c0.x-8*k, c0.y);
        g2.touchUp(c0.x-240,c0.y);
        check(g2.routes[1]==null,"route against the one-way is rejected");
        check(g2.invalidFlash>0,"rejection flashes");

        // play blocked until every car has a route
        Game g3=new Game(levels); g3.loadLevel(0);
        g3.startPlay();
        check(g3.state==Game.ST_PLAN && g3.needRoutesFlash>0,"play blocked with missing routes");

        // abort during play keeps routes
        Game g4=new Game(levels); g4.loadLevel(0);
        for(int i=0;i<2;i++){
            Level.Car c=levels[0].cars[i];
            g4.touchDown(c.x,c.y);
            Route r=RouteUtil.line(c.x,c.y,c.ex,c.ey);
            for(int k=1;k<r.n;k++) g4.touchMove(r.xs[k],r.ys[k]);
            g4.touchUp(c.ex,c.ey);
        }
        g4.startPlay(); g4.update(0.5f); g4.abortToPlan();
        check(g4.state==Game.ST_PLAN && g4.routes[0]!=null,"stop returns to planning, routes kept");

        System.out.println(fails==0?"ALL PASS":(fails+" FAILURES"));
        System.exit(fails==0?0:1);
    }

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
