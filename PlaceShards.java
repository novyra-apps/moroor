import app.novyra.moroor.*;
import java.io.*;
import java.util.*;

/** Nudges every shard onto the path the player actually drives for the solved plan. */
public class PlaceShards {
    public static void main(String[] a) throws Exception {
        Level[] levels=Levels.build();
        Map<Integer,List<Route>> sol=load();
        for(int li=0; li<levels.length; li++){
            Game g=new Game(levels); g.attach(new Store.Memory()); g.loadLevel(li);
            Level lv=levels[li];
            List<Route> rs=sol.get(li+1);
            if(rs==null){ System.out.println("L"+(li+1)+" no solution"); continue; }
            for(int i=0;i<lv.cars.length;i++){
                Route target=rs.get(i);
                Level.Car car=lv.cars[i];
                g.touchDown(car.x,car.y);
                for(int k=1;k<target.n;k++) g.touchMove(target.xs[k],target.ys[k]);
                g.touchUp(target.endX(),target.endY());
            }
            StringBuilder sb=new StringBuilder("L"+(li+1));
            for(int s=0;s<lv.shards.length;s++){
                Level.Shard sh=lv.shards[s];
                float best=1e9f, bx=0, by=0;
                for(Route r: g.routes){
                    if(r==null) continue;
                    for(int k=0;k<r.n-1;k++){
                        float d=Geo.segPointDist(r.xs[k],r.ys[k],r.xs[k+1],r.ys[k+1],sh.x,sh.y);
                        if(d<best){
                            best=d;
                            float vx=r.xs[k+1]-r.xs[k], vy=r.ys[k+1]-r.ys[k];
                            float L2=vx*vx+vy*vy;
                            float t=L2<=1e-6f?0f:Geo.clamp(((sh.x-r.xs[k])*vx+(sh.y-r.ys[k])*vy)/L2,0f,1f);
                            bx=r.xs[k]+vx*t; by=r.ys[k]+vy*t;
                        }
                    }
                }
                sb.append(String.format(" s%d=(%d,%d) d=%.0f",s,Math.round(bx),Math.round(by),best));
            }
            System.out.println(sb);
        }
    }

    static Map<Integer,List<Route>> load() throws Exception {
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
