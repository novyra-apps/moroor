import app.novyra.moroor.*;
import java.util.*;
import java.io.*;

public class Solve {
    static final int G=100;
    static final float CELL=10f;

    public static void main(String[] args) throws Exception {
        Level[] levels=Levels.build();
        Game probe=new Game(levels);
        PrintWriter sol=new PrintWriter(new FileWriter("/downloads/moroor/solutions.txt"));
        PrintWriter rep=new PrintWriter(new FileWriter("/downloads/moroor/solve-report.txt"));
        boolean allOk=true;
        for(int li=0; li<levels.length; li++){
            probe.loadLevel(li);
            Level lv=levels[li];
            int n=lv.cars.length;
            List<List<Route>> cands=new ArrayList<>();
            for(int i=0;i<n;i++) cands.add(candidates(probe,lv,i));
            Plan plan=search(lv,cands);
            StringBuilder line=new StringBuilder("L"+(li+1)+" ["+lv.name+"] cars="+n);
            for(int i=0;i<n;i++) line.append(" c").append(i).append("=").append(cands.get(i).size());
            if(plan==null){
                line.append("  --> NO SOLUTION");
                allOk=false;
                System.out.println(line);
            } else {
                StringBuilder sb=new StringBuilder();
                for(int i=0;i<n;i++){
                    Route r=cands.get(i).get(plan.idx[i]);
                    sb.append("L"+(li+1)+" car"+i+":");
                    for(int k=0;k<r.n;k++) sb.append(String.format("%.1f,%.1f;",r.xs[k],r.ys[k]));
                    sb.append("\n");
                }
                sol.print(sb);
                float suggest=Math.max(4f,Math.round(plan.dur*1.18f*2f)/2f);
                line.append(String.format("  --> ok dur=%.2fs par=%.1f par~%.1f shards=%d/%d margin=%.0f",plan.dur,lv.par,suggest,plan.shards,lv.shards.length,plan.margin));
                if(plan.dur>lv.par) line.append("  ** PAR TOO TIGHT");
                if(plan.shards<lv.shards.length) line.append("  ** SHARDS UNREACHABLE");
                System.out.println(line);
                if(plan.dur>lv.par||plan.shards<lv.shards.length) allOk=false;
            }
            rep.println(line);
        }
        for(int li=0; li<levels.length; li++){
            Level lv=levels[li];
            for(int i=0;i<lv.cars.length;i++){
                Level.Car c=lv.cars[i];
                for(Level.Building b: lv.buildings)
                    if(Geo.rectContains(b.x-6,b.y-6,b.w+12,b.h+12,c.x,c.y))
                        System.out.println("WARN L"+(li+1)+" car"+i+" starts inside building");
                for(Level.Island is: lv.islands)
                    if(Geo.dist(c.x,c.y,is.x,is.y)<is.r+8)
                        System.out.println("WARN L"+(li+1)+" car"+i+" starts inside island");
                for(int j=0;j<lv.cars.length;j++){
                    if(j==i) continue;
                    if(Geo.dist(c.x,c.y,lv.cars[j].ex,lv.cars[j].ey)<95)
                        System.out.println("WARN L"+(li+1)+" car"+i+" starts on car"+j+" exit");
                    if(Geo.dist(c.x,c.y,lv.cars[j].x,lv.cars[j].y)<lv.cars[i].radius()+lv.cars[j].radius()+14)
                        System.out.println("WARN L"+(li+1)+" car"+i+" starts too close to car"+j);
                }
                for(Level.Building b: lv.buildings)
                    if(Geo.rectContains(b.x,b.y,b.w,b.h,c.ex,c.ey))
                        System.out.println("WARN L"+(li+1)+" car"+i+" exit inside building");
            }
            for(Level.Shard sh: lv.shards){
                boolean blocked=false;
                for(Level.Building b: lv.buildings) if(Geo.rectContains(b.x-10,b.y-10,b.w+20,b.h+20,sh.x,sh.y)) blocked=true;
                for(Level.Island is: lv.islands) if(Geo.dist(sh.x,sh.y,is.x,is.y)<is.r+14) blocked=true;
                if(blocked) System.out.println("WARN L"+(li+1)+" shard "+sh.x+","+sh.y+" sits in an obstacle");
            }
        }
        // per-shard reachability: is any candidate route of any car within 30 units of it?
        for(int li=0; li<levels.length; li++){
            Level lv=levels[li];
            for(int s=0;s<lv.shards.length;s++){
                Level.Shard sh=lv.shards[s];
                boolean reach=false;
                Game gp=new Game(levels); gp.loadLevel(li);
                for(int ci=0;ci<lv.cars.length && !reach;ci++){
                    for(Route r: candidates(gp,lv,ci)){
                        for(int k=0;k<r.n-1 && !reach;k++){
                            if(Geo.segPointDist(r.xs[k],r.ys[k],r.xs[k+1],r.ys[k+1],sh.x,sh.y)<42f) reach=true;
                        }
                    }
                }
                if(!reach) System.out.println("SHARD L"+(li+1)+" #"+s+" ("+sh.x+","+sh.y+") no candidate route passes it");
            }
        }
        sol.close(); rep.close();
        System.out.println(allOk?"ALL LEVELS OK":"SOME LEVELS NEED WORK");
    }

    static class Plan { int[] idx; float dur; int shards; float margin; }

    static List<Route> candidates(Game probe,Level lv,int ci){
        ArrayList<Route> all=new ArrayList<>();
        Set<String> seen=new HashSet<>();
        Level.Car car=lv.cars[ci];
        addPoly(all,seen,probe,lv,ci,new float[]{car.x,car.ex},new float[]{car.y,car.ey});
        for(int wx=40; wx<=960; wx+=70){
            for(int wy=40; wy<=960; wy+=70){
                addPoly(all,seen,probe,lv,ci,new float[]{car.x,wx,car.ex},new float[]{car.y,wy,car.ey});
            }
        }
        Route direct=astarPts(lv,car.x,car.y,car.ex,car.ey);
        if(direct!=null) addRoute(all,seen,probe,lv,ci,stringPull(lv,direct));
        for(int wx=140; wx<=860; wx+=240){
            for(int wy=140; wy<=860; wy+=240){
                if(blockedAt(lv,wx,wy)) continue;
                Route a=astarPts(lv,car.x,car.y,wx,wy);
                Route b=astarPts(lv,wx,wy,car.ex,car.ey);
                if(a==null||b==null) continue;
                addRoute(all,seen,probe,lv,ci,stringPull(lv,join(a,b)));
            }
        }
        all.sort((x,y)->Float.compare(x.length,y.length));
        if(all.size()>18) all=new ArrayList<>(all.subList(0,18));
        // routes that detour through each shard are always kept
        for(Level.Shard sh: lv.shards){
            Route a=astarPts(lv,car.x,car.y,sh.x,sh.y);
            Route b=astarPts(lv,sh.x,sh.y,car.ex,car.ey);
            if(a==null||b==null) continue;
            addRoute(all,seen,probe,lv,ci,join(stringPull(lv,a),stringPull(lv,b)));
        }
        return all;
    }

    static void addPoly(ArrayList<Route> out,Set<String> seen,Game probe,Level lv,int ci,float[] xs,float[] ys){
        addRoute(out,seen,probe,lv,ci,RouteUtil.fromTouch(xs,ys,xs.length));
    }

    static void addRoute(ArrayList<Route> out,Set<String> seen,Game probe,Level lv,int ci,Route r){
        if(r==null) return;
        if(!probe.validate(r,ci)) return;
        String key=Math.round(r.length/12f)+"|"+(int)(r.xAt(r.length*0.5f)/25)+"|"+(int)(r.yAt(r.length*0.5f)/25);
        if(seen.add(key)) out.add(r);
    }

    static Route join(Route a,Route b){
        int n=a.n+b.n-1;
        float[] xs=new float[n], ys=new float[n];
        System.arraycopy(a.xs,0,xs,0,a.n); System.arraycopy(a.ys,0,ys,0,a.n);
        System.arraycopy(b.xs,1,xs,a.n,b.n-1); System.arraycopy(b.ys,1,ys,a.n,b.n-1);
        return new Route(xs,ys,n);
    }

    static boolean blockedAt(Level lv,float x,float y){
        if(x<10||x>990||y<10||y>990) return true;
        for(Level.Building b: lv.buildings) if(Geo.rectContains(b.x-20,b.y-20,b.w+40,b.h+40,x,y)) return true;
        for(Level.Island is: lv.islands) if(Geo.dist(x,y,is.x,is.y)<is.r+30) return true;
        return false;
    }

    static boolean oneWayOk(Level lv,float x1,float y1,float x2,float y2){
        float dx=x2-x1, dy=y2-y1; float L=(float)Math.sqrt(dx*dx+dy*dy);
        if(L<1e-5f) return true;
        dx/=L; dy/=L;
        for(Level.OneWay ow: lv.oneWays){
            if(dx*ow.dx+dy*ow.dy > -0.5f) continue;
            if(Geo.segHitsRect(x1,y1,x2,y2,ow.x,ow.y,ow.w,ow.h,0f)) return false;
        }
        return true;
    }

    static class PQItem { float f; int idx; PQItem(float f,int i){this.f=f;this.idx=i;} }

    static Route astarPts(Level lv,float fx,float fy,float tx,float ty){
        int sx=clampI((int)(fx/CELL)), sy=clampI((int)(fy/CELL));
        int gx=clampI((int)(tx/CELL)), gy=clampI((int)(ty/CELL));
        float[] dist=new float[G*G];
        int[] prev=new int[G*G];
        Arrays.fill(dist,Float.MAX_VALUE); Arrays.fill(prev,-1);
        PriorityQueue<PQItem> pq=new PriorityQueue<>((a,b)->Float.compare(a.f,b.f));
        int s=sy*G+sx, goal=gy*G+gx;
        dist[s]=0; pq.add(new PQItem((float)Math.hypot(gx-sx,gy-sy),s));
        int[] dxs={1,-1,0,0,1,1,-1,-1}, dys={0,0,1,-1,1,-1,1,-1};
        boolean found=false; int guard=0;
        while(!pq.isEmpty()&&guard++<400000){
            int cur=pq.poll().idx;
            if(cur==goal){ found=true; break; }
            int cx=cur%G, cy=cur/G;
            for(int k=0;k<8;k++){
                int nx=cx+dxs[k], ny=cy+dys[k];
                if(nx<0||nx>=G||ny<0||ny>=G) continue;
                float px=(nx+0.5f)*CELL, py=(ny+0.5f)*CELL;
                boolean isGoal=(nx==gx&&ny==gy);
                if(!isGoal && blockedAt(lv,px,py)) continue;
                if(!oneWayOk(lv,(cx+0.5f)*CELL,(cy+0.5f)*CELL,px,py)) continue;
                if(k>=4){
                    if(blockedAt(lv,(cx+dxs[k]+0.5f)*CELL,(cy+0.5f)*CELL)) continue;
                    if(blockedAt(lv,(cx+0.5f)*CELL,(cy+dys[k]+0.5f)*CELL)) continue;
                }
                float step=(k>=4)?1.4142f:1f;
                int ni=ny*G+nx;
                float nd=dist[cur]+step;
                if(nd<dist[ni]){
                    dist[ni]=nd; prev[ni]=cur;
                    pq.add(new PQItem(nd+(float)Math.hypot(gx-nx,gy-ny),ni));
                }
            }
        }
        if(!found) return null;
        ArrayList<float[]> pts=new ArrayList<>();
        int cur=goal;
        while(cur!=-1){ pts.add(new float[]{(cur%G+0.5f)*CELL,(cur/G+0.5f)*CELL}); cur=prev[cur]; }
        Collections.reverse(pts);
        pts.set(0,new float[]{fx,fy});
        pts.set(pts.size()-1,new float[]{tx,ty});
        float[] xs=new float[pts.size()], ys=new float[pts.size()];
        for(int i=0;i<pts.size();i++){ xs[i]=pts.get(i)[0]; ys[i]=pts.get(i)[1]; }
        return new Route(xs,ys,pts.size());
    }

    static int clampI(int v){ return v<0?0:(v>=G?G-1:v); }

    static boolean clearLine(Level lv,float x1,float y1,float x2,float y2){
        float len=Geo.dist(x1,y1,x2,y2); int steps=Math.max(2,(int)(len/6f));
        for(int i=0;i<=steps;i++){
            float f=(float)i/steps;
            float px=x1+(x2-x1)*f, py=y1+(y2-y1)*f;
            for(Level.Building b: lv.buildings) if(Geo.rectContains(b.x-17,b.y-17,b.w+34,b.h+34,px,py)) return false;
            for(Level.Island is: lv.islands) if(Geo.dist(px,py,is.x,is.y)<is.r+26) return false;
            if(px<6||px>994||py<6||py>994) return false;
        }
        for(int i=0;i<steps;i++){
            float f1=(float)i/steps, f2=(float)(i+1)/steps;
            if(!oneWayOk(lv,x1+(x2-x1)*f1,y1+(y2-y1)*f1,x1+(x2-x1)*f2,y1+(y2-y1)*f2)) return false;
        }
        return true;
    }

    static Route stringPull(Level lv,Route r){
        ArrayList<float[]> pts=new ArrayList<>();
        int i=0;
        while(i<r.n-1){
            int j=r.n-1;
            for(; j>i+1; j--) if(clearLine(lv,r.xs[i],r.ys[i],r.xs[j],r.ys[j])) break;
            pts.add(new float[]{r.xs[i],r.ys[i]});
            i=j;
        }
        pts.add(new float[]{r.xs[r.n-1],r.ys[r.n-1]});
        float[] xs=new float[pts.size()], ys=new float[pts.size()];
        for(int k=0;k<pts.size();k++){ xs[k]=pts.get(k)[0]; ys[k]=pts.get(k)[1]; }
        return new Route(xs,ys,pts.size());
    }

    static boolean passes(Route r,Level.Shard sh){
        for(int k=0;k<r.n-1;k++) if(Geo.segPointDist(r.xs[k],r.ys[k],r.xs[k+1],r.ys[k+1],sh.x,sh.y)<42f) return true;
        return false;
    }

    /** Force one car through a shard route, then randomise the rest. */
    static Plan targeted(Level lv,List<List<Route>> cands,float margin){
        int n=lv.cars.length;
        Plan best=null;
        for(int s=0;s<lv.shards.length;s++){
            Level.Shard sh=lv.shards[s];
            for(int ci=0;ci<n;ci++){
                for(int k=0;k<cands.get(ci).size();k++){
                    Route fixed=cands.get(ci).get(k);
                    if(!passes(fixed,sh)) continue;
                    int[] idx=new int[n];
                    idx[ci]=k;
                    Random rnd=new Random(1000+s*37+ci*11+k);
                    for(int trial=0;trial<300;trial++){
                        for(int i=0;i<n;i++){
                            if(i==ci) continue;
                            int m=cands.get(i).size();
                            idx[i]=(int)(Math.pow(rnd.nextFloat(),1.7f)*m);
                            if(idx[i]>=m) idx[i]=m-1;
                        }
                        Res r=simulate(lv,cands,idx,margin);
                        if(!r.ok) continue;
                        if(best==null || r.shards>best.shards || (r.shards==best.shards&&r.dur<best.dur)){
                            best=new Plan(); best.idx=idx.clone(); best.dur=r.dur; best.shards=r.shards; best.margin=margin;
                            if(best.shards==lv.shards.length) return best;
                        }
                    }
                }
            }
        }
        return best;
    }

    static Plan search(Level lv,List<List<Route>> cands){
        float[] margins={2f,6f,10f};
        Plan best=null;
        for(float margin: margins){
            Plan p=searchOne(lv,cands,margin);
            if(p!=null){
                p.margin=margin;
                if(best==null) best=p;
                else if(p.shards>best.shards || (p.shards==best.shards&&p.dur<best.dur)) best=p;
                if(best.shards==lv.shards.length) return best;
            }
        }
        if(best==null||best.shards<lv.shards.length){
            Plan p=targeted(lv,cands,2f);
            if(p!=null && (best==null || p.shards>best.shards)) best=p;
        }
        return best;
    }

    static Plan searchOne(Level lv,List<List<Route>> cands,float margin){
        int n=lv.cars.length;
        for(List<Route> c: cands) if(c.isEmpty()) return null;
        int[] idx=new int[n];
        Plan best=null;
        Res r=simulate(lv,cands,idx,margin);
        if(r.ok){ best=new Plan(); best.idx=idx.clone(); best.dur=r.dur; best.shards=r.shards; }
        if(best!=null&&best.shards==lv.shards.length) return best;
        Random rnd=new Random(4242);
        for(int trial=0;trial<2500;trial++){
            for(int i=0;i<n;i++){
                int m=cands.get(i).size();
                int k=(int)(Math.pow(rnd.nextFloat(),1.7f)*m);
                if(k>=m) k=m-1;
                idx[i]=k;
            }
            r=simulate(lv,cands,idx,margin);
            if(!r.ok) continue;
            if(best==null || r.shards>best.shards || (r.shards==best.shards && r.dur<best.dur)){
                best=new Plan(); best.idx=idx.clone(); best.dur=r.dur; best.shards=r.shards;
                if(best.shards==lv.shards.length && trial>300) return best;
            }
        }
        return best;
    }

    static class Res { boolean ok; float dur; int shards; }

    static Res simulate(Level lv,List<List<Route>> cands,int[] idx,float margin){
        Res res=new Res();
        int n=lv.cars.length;
        Route[] rs=new Route[n];
        for(int i=0;i<n;i++) rs[i]=cands.get(i).get(idx[i]);
        float[] t=new float[n]; boolean[] arrived=new boolean[n];
        boolean[] got=new boolean[lv.shards.length];
        float dt=1f/60f, play=0f;
        float limit=0f;
        for(int i=0;i<n;i++){
            float tt=lv.cars[i].delay+rs[i].length/lv.cars[i].speed;
            if(tt>limit) limit=tt;
        }
        limit+=0.5f;
        while(play<limit){
            play+=dt;
            for(int i=0;i<n;i++){
                Level.Car c=lv.cars[i];
                if(play>=c.delay && !arrived[i]){
                    t[i]=Math.min(t[i]+c.speed*dt, rs[i].length);
                    if(t[i]>=rs[i].length-0.001f) arrived[i]=true;
                }
            }
            for(int s=0;s<lv.shards.length;s++){
                if(got[s]) continue;
                Level.Shard sh=lv.shards[s];
                for(int i=0;i<n;i++){
                    if(Geo.dist(rs[i].xAt(t[i]),rs[i].yAt(t[i]),sh.x,sh.y)<42f){ got[s]=true; break; }
                }
            }
            for(int i=0;i<n;i++){
                if(arrived[i]) continue;
                float xi=rs[i].xAt(t[i]), yi=rs[i].yAt(t[i]);
                for(Level.Gate g: lv.gates){
                    if(g.closedAt(play) && xi>=g.x-lv.cars[i].radius()*0.7f && xi<=g.x+g.w+lv.cars[i].radius()*0.7f
                        && yi>=g.y-lv.cars[i].radius()*0.7f && yi<=g.y+g.h+lv.cars[i].radius()*0.7f) return res;
                }
                for(int j=i+1;j<n;j++){
                    if(arrived[j]) continue;
                    if(Geo.dist(xi,yi,rs[j].xAt(t[j]),rs[j].yAt(t[j]))<lv.cars[i].radius()+lv.cars[j].radius()+margin) return res;
                }
            }
            boolean all=true;
            for(int i=0;i<n;i++) if(!arrived[i]){ all=false; break; }
            if(all){ res.ok=true; res.dur=play; for(boolean b: got) if(b) res.shards++; return res; }
        }
        return res;
    }
}
