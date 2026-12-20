package app.novyra.moroor;

public final class Geo {
    private Geo(){}
    public static float dist(float ax,float ay,float bx,float by){ float dx=ax-bx, dy=ay-by; return (float)Math.sqrt(dx*dx+dy*dy); }
    public static float distSq(float ax,float ay,float bx,float by){ float dx=ax-bx, dy=ay-by; return dx*dx+dy*dy; }
    public static float clamp(float v,float a,float b){ return v<a?a:(v>b?b:v); }
    public static float segPointDist(float x1,float y1,float x2,float y2,float px,float py){
        float vx=x2-x1, vy=y2-y1, wx=px-x1, wy=py-y1;
        float L2=vx*vx+vy*vy;
        float t = L2<=1e-6f?0f:(wx*vx+wy*vy)/L2;
        t=clamp(t,0f,1f);
        float dx=x1+t*vx-px, dy=y1+t*vy-py;
        return (float)Math.sqrt(dx*dx+dy*dy);
    }
    public static boolean rectContains(float rx,float ry,float rw,float rh,float px,float py){
        return px>=rx&&px<=rx+rw&&py>=ry&&py<=ry+rh;
    }
    public static boolean segHitsCircle(float x1,float y1,float x2,float y2,float cx,float cy,float r){
        return segPointDist(x1,y1,x2,y2,cx,cy) < r;
    }
    public static boolean segHitsRect(float x1,float y1,float x2,float y2,float rx,float ry,float rw,float rh,float pad){
        rx-=pad; ry-=pad; rw+=2*pad; rh+=2*pad;
        if(Math.max(x1,x2)<rx||Math.min(x1,x2)>rx+rw||Math.max(y1,y2)<ry||Math.min(y1,y2)>ry+rh) return false;
        float len=dist(x1,y1,x2,y2); int steps=Math.max(2,(int)(len/6f));
        for(int i=0;i<=steps;i++){ float t=(float)i/steps; float px=x1+(x2-x1)*t, py=y1+(y2-y1)*t;
            if(rectContains(rx,ry,rw,rh,px,py)) return true; }
        return false;
    }
}
