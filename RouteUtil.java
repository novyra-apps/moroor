package app.novyra.moroor;

public final class RouteUtil {
    private RouteUtil(){}

    /** Build a drivable route from raw finger points (board units). */
    public static Route fromTouch(float[] px,float[] py,int count){ return fromTouch(px,py,count,2); }

    public static Route fromTouch(float[] px,float[] py,int count,int passes){
        if(count<2) return null;
        // 1. drop jitter
        float[] ax=new float[count], ay=new float[count]; int an=0;
        ax[an]=px[0]; ay[an]=py[0]; an++;
        for(int i=1;i<count;i++){
            if(Geo.dist(ax[an-1],ay[an-1],px[i],py[i])>=9f){ ax[an]=px[i]; ay[an]=py[i]; an++; }
        }
        if(an<2) return null;
        // 2. chaikin smoothing
        float[] bx=ax, by=ay; int bn=an;
        for(int pass=0;pass<passes;pass++){
            float[] nx=new float[bn*2+2], ny=new float[bn*2+2]; int nn=0;
            nx[nn]=bx[0]; ny[nn]=by[0]; nn++;
            for(int i=0;i<bn-1;i++){
                float x1=bx[i],y1=by[i],x2=bx[i+1],y2=by[i+1];
                nx[nn]=x1+(x2-x1)*0.25f; ny[nn]=y1+(y2-y1)*0.25f; nn++;
                nx[nn]=x1+(x2-x1)*0.75f; ny[nn]=y1+(y2-y1)*0.75f; nn++;
            }
            nx[nn]=bx[bn-1]; ny[nn]=by[bn-1]; nn++;
            bx=nx; by=ny; bn=nn;
        }
        // 3. resample so consecutive points are not too far apart
        int total=1;
        for(int i=1;i<bn;i++){
            float d=Geo.dist(bx[i-1],by[i-1],bx[i],by[i]);
            total+=Math.max(1,(int)(d/14f));
        }
        float[] fx=new float[total], fy=new float[total];
        int rn=0;
        fx[rn]=bx[0]; fy[rn]=by[0]; rn++;
        for(int i=1;i<bn;i++){
            float d=Geo.dist(bx[i-1],by[i-1],bx[i],by[i]);
            int steps=Math.max(1,(int)(d/14f));
            for(int s=1;s<=steps;s++){
                float f=(float)s/steps;
                fx[rn]=bx[i-1]+(bx[i]-bx[i-1])*f; fy[rn]=by[i-1]+(by[i]-by[i-1])*f; rn++;
            }
        }
        if(rn<2) return null;
        if(rn<fx.length){ float[] tx=new float[rn], ty=new float[rn];
            System.arraycopy(fx,0,tx,0,rn); System.arraycopy(fy,0,ty,0,rn); fx=tx; fy=ty; }
        return new Route(fx,fy,rn);
    }

    /** Straight line helper (used by the solver and tests). */
    public static Route line(float x1,float y1,float x2,float y2){
        int steps=Math.max(1,(int)(Geo.dist(x1,y1,x2,y2)/20f));
        float[] xs=new float[steps+1], ys=new float[steps+1];
        for(int i=0;i<=steps;i++){ float f=(float)i/steps; xs[i]=x1+(x2-x1)*f; ys[i]=y1+(y2-y1)*f; }
        return new Route(xs,ys,steps+1);
    }

    /** Append a short run-off outside the exit so the car leaves the board. */
    public static Route withRunOff(Route r,int edge,float ex,float ey){
        float nx=0,ny=0;
        if(edge==0) ny=-1; else if(edge==1) nx=1; else if(edge==2) ny=1; else nx=-1;
        float[] xs=new float[r.n+2], ys=new float[r.n+2];
        System.arraycopy(r.xs,0,xs,0,r.n); System.arraycopy(r.ys,0,ys,0,r.n);
        xs[r.n]=ex+nx*70f; ys[r.n]=ey+ny*70f;
        return new Route(xs,ys,r.n+1);
    }

    /** Straight-line assist: lock a run to horizontal or vertical when the finger is close. */
    static Route assist(Route r){
        if(r==null||r.n<2) return r;
        float[] xs=new float[r.n], ys=new float[r.n];
        int n=0;
        xs[n]=r.xs[0]; ys[n]=r.ys[0]; n++;
        for(int i=1;i<r.n;i++){
            float lx=xs[n-1], ly=ys[n-1];
            float x=r.xs[i], y=r.ys[i];
            float dx=Math.abs(x-lx), dy=Math.abs(y-ly);
            if(dx>1e-3f && dy<dx*0.20f) y=ly;
            else if(dy>1e-3f && dx<dy*0.20f) x=lx;
            xs[n]=x; ys[n]=y; n++;
        }
        return new Route(xs,ys,n);
    }

    private static float[] pushOut(float px,float py,Level lv){
        float x=px, y=py;
        for(int pass=0;pass<2;pass++){
            for(Level.Building b: lv.buildings){
                float pad=17f;
                float x0=b.x-pad, y0=b.y-pad, x1=b.x+b.w+pad, y1=b.y+b.h+pad;
                if(x>x0&&x<x1&&y>y0&&y<y1){
                    float dl=x-x0, dr=x1-x, dt=y-y0, db=y1-y;
                    float m=Math.min(Math.min(dl,dr),Math.min(dt,db));
                    if(m==dl) x=x0; else if(m==dr) x=x1; else if(m==dt) y=y0; else y=y1;
                }
            }
            for(Level.Island is: lv.islands){
                float rr=is.r+11f;
                float dx=x-is.x, dy=y-is.y;
                float d=(float)Math.sqrt(dx*dx+dy*dy);
                if(d<rr){
                    if(d<0.01f){ x=is.x+rr; y=is.y; }
                    else { x=is.x+dx/d*rr; y=is.y+dy/d*rr; }
                }
            }
        }
        return new float[]{x,y};
    }

    private static boolean insideObstacle(float x,float y,Level lv){
        for(Level.Building b: lv.buildings)
            if(Geo.rectContains(b.x-15,b.y-15,b.w+30,b.h+30,x,y)) return true;
        for(Level.Island is: lv.islands)
            if(Geo.dist(x,y,is.x,is.y)<is.r+9f) return true;
        return false;
    }

    /** Nudge a route out of buildings and islands instead of rejecting it. */
    public static Route repair(Route r,Level lv){
        if(r==null) return null;
        java.util.ArrayList<float[]> pts=new java.util.ArrayList<>();
        for(int i=0;i<r.n;i++){
            float[] q=pushOut(r.xs[i],r.ys[i],lv);
            pts.add(q);
        }
        for(int pass=0;pass<3;pass++){
            java.util.ArrayList<float[]> out=new java.util.ArrayList<>();
            out.add(pts.get(0));
            boolean changed=false;
            for(int i=1;i<pts.size();i++){
                float[] a=pts.get(i-1), b=pts.get(i);
                float len=Geo.dist(a[0],a[1],b[0],b[1]);
                int steps=Math.max(1,(int)(len/10f));
                float[] hit=null;
                for(int k=1;k<=steps;k++){
                    float f=(float)k/steps;
                    float x=a[0]+(b[0]-a[0])*f, y=a[1]+(b[1]-a[1])*f;
                    if(insideObstacle(x,y,lv)){ hit=new float[]{x,y}; break; }
                }
                if(hit!=null){
                    float[] p=pushOut(hit[0],hit[1],lv);
                    if(Geo.dist(p[0],p[1],a[0],a[1])>4f && Geo.dist(p[0],p[1],b[0],b[1])>4f){
                        out.add(p); changed=true;
                    }
                }
                out.add(b);
            }
            pts=out;
            if(!changed) break;
        }
        float[] xs=new float[pts.size()], ys=new float[pts.size()];
        for(int i=0;i<pts.size();i++){ xs[i]=pts.get(i)[0]; ys[i]=pts.get(i)[1]; }
        return new Route(xs,ys,pts.size());
    }

    /** Build a drivable route from a finger drag: start at the car, assist, smooth, repair. */
    public static Route build(float[] px,float[] py,int count,float sx,float sy,Level lv){
        return build(px,py,count,sx,sy,lv,true,2);
    }

    public static Route build(float[] px,float[] py,int count,float sx,float sy,Level lv,boolean assistOn,int passes){
        if(count<1) return null;
        float[] tx=new float[count+1], ty=new float[count+1];
        tx[0]=sx; ty[0]=sy;
        int tn=1;
        for(int i=0;i<count;i++){
            if(Geo.dist(tx[tn-1],ty[tn-1],px[i],py[i])<10f) continue;
            tx[tn]=px[i]; ty[tn]=py[i]; tn++;
        }
        if(tn<2) return null;
        float[] fx=new float[tn], fy=new float[tn];
        System.arraycopy(tx,0,fx,0,tn); System.arraycopy(ty,0,fy,0,tn);
        Route r=new Route(fx,fy,tn);
        if(assistOn) r=assist(r);
        for(int p=passes; p>=0; p--){
            Route s=fromTouch(r.xs,r.ys,r.n,p);
            if(s==null) continue;
            Route fixed=repair(s,lv);
            if(fixed!=null) return fixed;
        }
        return r;
    }
}
