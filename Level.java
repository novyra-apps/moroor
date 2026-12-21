package app.novyra.moroor;

public class Level {
    public static final int T_SEDAN=0, T_TRUCK=1, T_COURIER=2;

    public static class Car {
        public final int color, type;
        public final float x,y,heading,speed,delay;
        public final int edge;         // 0 top, 1 right, 2 bottom, 3 left
        public final float ex,ey;      // exit point on the border
        public Car(int color,int type,float x,float y,float heading,float speed,float delay,int edge,float ex,float ey){
            this.color=color; this.type=type; this.x=x; this.y=y; this.heading=heading; this.speed=speed; this.delay=delay;
            this.edge=edge; this.ex=ex; this.ey=ey;
        }
        public float radius(){
            if(type==T_TRUCK) return 30f;
            if(type==T_COURIER) return 18f;
            return 23f;
        }
        public float length(){
            if(type==T_TRUCK) return 104f;
            if(type==T_COURIER) return 52f;
            return 70f;
        }
        public float width(){
            if(type==T_TRUCK) return 46f;
            if(type==T_COURIER) return 32f;
            return 40f;
        }
    }
    public static class Island { public final float x,y,r; public Island(float x,float y,float r){this.x=x;this.y=y;this.r=r;} }
    public static class Building { public final float x,y,w,h; public Building(float x,float y,float w,float h){this.x=x;this.y=y;this.w=w;this.h=h;} }
    public static class OneWay { public final float x,y,w,h,dx,dy; public OneWay(float x,float y,float w,float h,float dx,float dy){this.x=x;this.y=y;this.w=w;this.h=h;this.dx=dx;this.dy=dy;} }
    /** A boom barrier across a lane. It is down (blocking) for closedFrac of every period. */
    public static class Gate {
        public final float x,y,w,h,period,closedFrac,phase;
        public final boolean vertical; // true: the bar stands across a horizontal lane
        public Gate(float x,float y,float w,float h,float period,float closedFrac,float phase,boolean vertical){
            this.x=x; this.y=y; this.w=w; this.h=h; this.period=period; this.closedFrac=closedFrac; this.phase=phase; this.vertical=vertical;
        }
        public float cycle(float t){
            float p=(t+phase)%period; if(p<0) p+=period;
            return p/period;
        }
        public boolean closedAt(float t){ return cycle(t)<closedFrac; }
        /** 0 = fully down, 1 = fully up. */
        public float openness(float t){
            float p=cycle(t);
            if(p<closedFrac) return 0f;
            float up=Math.min(1f,(p-closedFrac)/0.09f);
            float down=Math.min(1f,(1f-p)/0.09f);
            return Math.min(up,down);
        }
        public float cx(){ return x+w*0.5f; }
        public float cy(){ return y+h*0.5f; }
    }
    public static class Shard { public final float x,y; public Shard(float x,float y){this.x=x;this.y=y;} }

    public final Car[] cars;
    public Island[] islands = new Island[0];
    public Building[] buildings = new Building[0];
    public OneWay[] oneWays = new OneWay[0];
    public Gate[] gates = new Gate[0];
    public Shard[] shards = new Shard[0];
    public String hint = "";
    public float par = 10f;
    public int district = 1;
    public boolean challenge = false;
    public String name = "";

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
    public Level gates(Gate[] g){ this.gates=g; return this; }
    public Level shards(Shard[] s){ this.shards=s; return this; }
    public Level par(float p){ this.par=p; return this; }
    public Level meta(int district,boolean challenge,String name){ this.district=district; this.challenge=challenge; this.name=name; return this; }
}
