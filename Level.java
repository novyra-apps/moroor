package app.novyra.moroor;

public class Level {
    public static class Car {
        public final int color;
        public final float x,y,heading,speed,delay;
        public final int edge;         // 0 top, 1 right, 2 bottom, 3 left
        public final float ex,ey;      // exit point on the border
        public Car(int color,float x,float y,float heading,float speed,float delay,int edge,float ex,float ey){
            this.color=color; this.x=x; this.y=y; this.heading=heading; this.speed=speed; this.delay=delay;
            this.edge=edge; this.ex=ex; this.ey=ey;
        }
    }
    public static class Island { public final float x,y,r; public Island(float x,float y,float r){this.x=x;this.y=y;this.r=r;} }
    public static class Building { public final float x,y,w,h; public Building(float x,float y,float w,float h){this.x=x;this.y=y;this.w=w;this.h=h;} }
    public static class OneWay { public final float x,y,w,h,dx,dy; public OneWay(float x,float y,float w,float h,float dx,float dy){this.x=x;this.y=y;this.w=w;this.h=h;this.dx=dx;this.dy=dy;} }

    public final Car[] cars;
    public Island[] islands = new Island[0];
    public Building[] buildings = new Building[0];
    public OneWay[] oneWays = new OneWay[0];
    public String hint = "";

    public Level(Car[] cars){ this.cars=cars; }

    public static float[] exitRect(int edge,float ex,float ey){
        final float D=46f, W=152f;
        if(edge==0) return new float[]{ex-W/2f,0,W,D};
        if(edge==1) return new float[]{1000f-D,ey-W/2f,D,W};
        if(edge==2) return new float[]{ex-W/2f,1000f-D,W,D};
        return new float[]{0,ey-W/2f,D,W};
    }
    public Level with(Island[] is, Building[] bs, OneWay[] ow, String hint){
        this.islands=is; this.buildings=bs; this.oneWays=ow; this.hint=hint; return this;
    }
}
