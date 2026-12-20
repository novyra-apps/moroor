package app.novyra.moroor;

public final class Levels {
    private Levels(){}
    static Level.Car c(int color,float x,float y,float heading,float speed,float delay,int edge,float ex,float ey){
        return new Level.Car(color,x,y,heading,speed,delay,edge,ex,ey);
    }
    static Level.Island isl(float x,float y,float r){ return new Level.Island(x,y,r); }
    static Level.Building bld(float x,float y,float w,float h){ return new Level.Building(x,y,w,h); }
    static Level.OneWay ow(float x,float y,float w,float h,float dx,float dy){ return new Level.OneWay(x,y,w,h,dx,dy); }

    public static Level[] build(){
        Level[] L=new Level[12];

        // 1 - two cars, no crossing
        L[0]=new Level(new Level.Car[]{
            c(0,250,930,-90,210,0,0,250,0),
            c(1,750,110, 90,210,0,2,750,1000)
        }).with(new Level.Island[0],new Level.Building[0],new Level.OneWay[0],
                "اسحب من السيارة لعند مخرجها");

        // 2 - two cars that cross in the middle
        L[1]=new Level(new Level.Car[]{
            c(0,110,500,  0,220,0,1,1000,500),
            c(1,500,110, 90,220,0,2,500,1000)
        }).with(new Level.Island[0],
                new Level.Building[]{ bld(150,650,220,220), bld(630,150,220,220) },
                new Level.OneWay[0],
                "إذا صار تصادم، طوّل طريق وحدة منهن");

        // 3 - the roundabout
        L[2]=new Level(new Level.Car[]{
            c(0,500,930,-90,200,0,0,200,0),
            c(1, 60,500,  0,210,0,1,1000,700),
            c(2,500,110, 90,190,0,2,800,1000)
        }).with(new Level.Island[]{ isl(500,500,180) },
                new Level.Building[0], new Level.OneWay[0],
                "الدوّار: ممنوع تقطع الجزيرة");

        // 4 - one-way street
        L[3]=new Level(new Level.Car[]{
            c(0,150,930,-90,220,0,0,150,0),
            c(1,930,510,180,200,0,3,0,510),
            c(2,900,110, 90,230,0,2,900,1000)
        }).with(new Level.Island[0], new Level.Building[0],
                new Level.OneWay[]{ ow(40,400,920,220,1,0) },
                "شارع باتجاه واحد: ممنوع تعكس السهم");

        // 5 - roundabout + one-way
        L[4]=new Level(new Level.Car[]{
            c(0,500,930,-90,200,0,0,250,0),
            c(1, 60,400,  0,215,0,1,1000,400),
            c(2,500,110, 90,205,0,2,660,1000),
            c(3,930,560,180,195,0,3,0,560)
        }).with(new Level.Island[]{ isl(500,480,165) },
                new Level.Building[0],
                new Level.OneWay[]{ ow(40,790,920,150,1,0) },
                "");

        // 6 - one street, four cars, two directions
        L[5]=new Level(new Level.Car[]{
            c(0, 60,360,  0,225,0,1,1000,360),
            c(1, 60,580,  0,215,0,1,1000,580),
            c(2,940,470,180,220,0,3,0,470),
            c(3,940,660,180,205,0,3,0,660)
        }).with(new Level.Island[0],
                new Level.Building[]{ bld(0,0,1000,300), bld(0,700,1000,300) },
                new Level.OneWay[0],
                "أربع سيارات بشارع واحد");

        // 7 - five cars around the roundabout
        L[6]=new Level(new Level.Car[]{
            c(0,500,930,-90,200,0,0,180,0),
            c(1, 60,500,  0,210,0,1,1000,820),
            c(2,500,110, 90,205,0,2,820,1000),
            c(3,940,500,180,195,0,3,0,180),
            c(4,140,140, 45,185,0.0f,2,220,1000)
        }).with(new Level.Island[]{ isl(500,500,150) },
                new Level.Building[]{ bld(700,700,240,240) },
                new Level.OneWay[0],
                "");

        // 8 - a car that arrives late
        L[7]=new Level(new Level.Car[]{
            c(0,250,930,-90,205,0,0,250,0),
            c(1,750,110, 90,215,0,2,750,1000),
            c(2, 60,500,  0,200,0,1,1000,500),
            c(3,940,300,180,210,0,3,0,300),
            c(4,500,880,-90,220,2.4f,0,700,0)
        }).with(new Level.Island[0],
                new Level.Building[]{ bld(360,380,280,240) },
                new Level.OneWay[0],
                "سيارة بتوصل متأخرة");

        // 9 - two one-way streets
        L[8]=new Level(new Level.Car[]{
            c(0, 60,370,  0,220,0,1,1000,370),
            c(1,940,630,180,215,0,3,0,630),
            c(2,500,110, 90,205,0,2,640,1000),
            c(3,500,890,-90,200,0,0,500,0),
            c(4, 60,120,  0,210,0,1,1000,120),
            c(5,940,860,180,195,0,3,0,860)
        }).with(new Level.Island[0],
                new Level.Building[]{ bld(300,180,400,140), bld(300,680,400,140) },
                new Level.OneWay[]{ ow(40,340,920,120,1,0), ow(40,540,920,120,-1,0) },
                "شارعين باتجاه واحد");

        // 10 - roundabout + junction
        L[9]=new Level(new Level.Car[]{
            c(0,500,930,-90,200,0,0,200,0),
            c(1, 60,500,  0,215,0,1,1000,800),
            c(2,500,110, 90,205,0,2,800,1000),
            c(3,940,500,180,195,0,3,0,200),
            c(4,150,940,-90,210,0,0,500,0),
            c(5,850,110, 90,200,0,2,660,1000)
        }).with(new Level.Island[]{ isl(500,500,140) },
                new Level.Building[]{ bld(120,120,200,200), bld(680,680,200,200) },
                new Level.OneWay[0],
                "");

        // 11 - two late cars
        L[10]=new Level(new Level.Car[]{
            c(0,200,940,-90,210,0,0,200,0),
            c(1,800,940,-90,205,1.8f,0,800,0),
            c(2, 60,300,  0,215,0,1,1000,300),
            c(3,940,700,180,200,0,3,0,700),
            c(4,200,110, 90,220,2.6f,2,340,1000),
            c(5,800,110, 90,195,0,2,900,1000)
        }).with(new Level.Island[]{ isl(500,500,120) },
                new Level.Building[]{ bld(330,330,140,140), bld(560,560,140,140) },
                new Level.OneWay[0],
                "");

        // 12 - everything at once
        L[11]=new Level(new Level.Car[]{
            c(0,150,940,-90,205,0,0,150,0),
            c(1,500,940,-90,215,1.6f,0,850,0),
            c(2, 60,250,  0,210,0,1,1000,250),
            c(3,940,760,180,200,0,3,0,760),
            c(4,450,110, 90,220,0,2,330,1000),
            c(5,850,110, 90,195,2.2f,2,850,1000)
        }).with(new Level.Island[]{ isl(500,500,150) },
                new Level.Building[]{ bld(700,700,200,200) },
                new Level.OneWay[]{ ow(40,430,420,140,1,0) },
                "");

        return L;
    }
}
