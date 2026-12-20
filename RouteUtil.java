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
}
