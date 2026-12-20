package app.novyra.moroor;

public final class Route {
    public final float[] xs, ys;
    public final int n;
    public final float[] cum;
    public final float length;

    public Route(float[] xs,float[] ys,int n){
        this.xs=xs; this.ys=ys; this.n=n;
        this.cum=new float[Math.max(n,1)];
        float acc=0f;
        for(int i=1;i<n;i++){ acc+=Geo.dist(xs[i-1],ys[i-1],xs[i],ys[i]); cum[i]=acc; }
        this.length=acc;
    }

    public int segAt(float t){
        if(n<2) return 0;
        if(t<=0) return 0;
        if(t>=length) return n-2;
        int lo=0, hi=n-1;
        while(lo<hi-1){ int mid=(lo+hi)>>>1; if(cum[mid]<=t) lo=mid; else hi=mid; }
        return lo;
    }
    public float xAt(float t){ if(n==0) return 0; if(n==1) return xs[0]; int i=segAt(t);
        float seg=cum[i+1]-cum[i]; float f=seg<=1e-6f?0f:Geo.clamp((t-cum[i])/seg,0f,1f);
        return xs[i]+(xs[i+1]-xs[i])*f; }
    public float yAt(float t){ if(n==0) return 0; if(n==1) return ys[0]; int i=segAt(t);
        float seg=cum[i+1]-cum[i]; float f=seg<=1e-6f?0f:Geo.clamp((t-cum[i])/seg,0f,1f);
        return ys[i]+(ys[i+1]-ys[i])*f; }
    public float headingAt(float t){ if(n<2) return 0; int i=segAt(t);
        float dx=xs[i+1]-xs[i], dy=ys[i+1]-ys[i];
        return (float)Math.toDegrees(Math.atan2(dy,dx)); }
    public float startX(){ return xs[0]; } public float startY(){ return ys[0]; }
    public float endX(){ return xs[n-1]; } public float endY(){ return ys[n-1]; }
}
