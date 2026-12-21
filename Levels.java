package app.novyra.moroor;

public final class Levels {
    private Levels(){}
    static Level.Car c(int color,int type,float x,float y,float heading,float speed,float delay,int edge,float ex,float ey){
        return new Level.Car(color,type,x,y,heading,speed,delay,edge,ex,ey);
    }
    static Level.Car car(int color,float x,float y,float heading,float speed,float delay,int edge,float ex,float ey){
        return new Level.Car(color,Level.T_SEDAN,x,y,heading,speed,delay,edge,ex,ey);
    }
    static Level.Car truck(int color,float x,float y,float heading,float speed,float delay,int edge,float ex,float ey){
        return new Level.Car(color,Level.T_TRUCK,x,y,heading,speed,delay,edge,ex,ey);
    }
    static Level.Car courier(int color,float x,float y,float heading,float speed,float delay,int edge,float ex,float ey){
        return new Level.Car(color,Level.T_COURIER,x,y,heading,speed,delay,edge,ex,ey);
    }
    static Level.Island isl(float x,float y,float r){ return new Level.Island(x,y,r); }
    static Level.Building bld(float x,float y,float w,float h){ return new Level.Building(x,y,w,h); }
    static Level.OneWay ow(float x,float y,float w,float h,float dx,float dy){ return new Level.OneWay(x,y,w,h,dx,dy); }
    static Level.Gate gt(float x,float y,float w,float h,float period,float closed,float phase,boolean vertical){
        return new Level.Gate(x,y,w,h,period,closed,phase,vertical);
    }
    static Level.Shard sh(float x,float y){ return new Level.Shard(x,y); }
    static Level.Shard[] shards(float... xy){
        Level.Shard[] s=new Level.Shard[xy.length/2];
        for(int i=0;i<s.length;i++) s[i]=sh(xy[i*2],xy[i*2+1]);
        return s;
    }

    public static Level[] build(){
        Level[] L=new Level[22];

        // ---------------- district 1 ----------------

        L[0]=new Level(new Level.Car[]{
            car(0,250,930,-90,210,0,0,250,0),
            car(1,750,110, 90,210,0,2,750,1000)
        }).with(new Level.Island[0],new Level.Building[0],new Level.OneWay[0],
                "اسحب من السيارة لعند مخرجها")
          .shards(shards(250,600,750,420)).par(5.5f).meta(1,false,"أول طريق");

        L[1]=new Level(new Level.Car[]{
            car(0,110,500,  0,220,0,1,1000,500),
            car(1,500,110, 90,220,0,2,500,1000)
        }).with(new Level.Island[0],
                new Level.Building[]{ bld(150,650,220,220), bld(630,150,220,220) },
                new Level.OneWay[0],
                "إذا صار تصادم، طوّل طريق وحدة منهن")
          .shards(shards(510,760,300,250)).par(6f).meta(1,false,"تقاطع");

        L[2]=new Level(new Level.Car[]{
            car(0,500,930,-90,200,0,0,200,0),
            car(1, 60,500,  0,210,0,1,1000,700),
            car(2,500,110, 90,190,0,2,800,1000)
        }).with(new Level.Island[]{ isl(500,500,180) },
                new Level.Building[0], new Level.OneWay[0],
                "الدوّار: ممنوع تقطع الجزيرة")
          .shards(shards(486,910,113,200)).par(9f).meta(1,false,"الدوّار");

        L[3]=new Level(new Level.Car[]{
            car(0,150,930,-90,220,0,0,150,0),
            car(1,930,510,180,200,0,3,0,510),
            car(2,900,110, 90,230,0,2,900,1000)
        }).with(new Level.Island[0], new Level.Building[0],
                new Level.OneWay[]{ ow(40,400,920,220,1,0) },
                "شارع باتجاه واحد: ممنوع تعكس السهم")
          .shards(shards(176,705,728,510)).par(7f).meta(1,false,"شارع واحد");

        L[4]=new Level(new Level.Car[]{
            car(0,500,930,-90,200,0,0,250,0),
            car(1, 60,400,  0,215,0,1,1000,400),
            car(2,500,110, 90,205,0,2,660,1000),
            car(3,930,560,180,195,0,3,0,560)
        }).with(new Level.Island[]{ isl(500,480,165) },
                new Level.Building[0],
                new Level.OneWay[]{ ow(40,790,920,150,1,0) },
                "")
          .shards(shards(479,891,113,380,902,568)).par(6.5f).meta(1,false,"دوّار وشارع");

        L[5]=new Level(new Level.Car[]{
            car(0, 60,360,  0,225,0,1,1000,360),
            car(1, 60,580,  0,215,0,1,1000,580),
            car(2,940,470,180,220,0,3,0,470),
            car(3,940,660,180,205,0,3,0,660)
        }).with(new Level.Island[0],
                new Level.Building[]{ bld(0,0,1000,300), bld(0,700,1000,300) },
                new Level.OneWay[0],
                "أربع سيارات بشارع واحد")
          .shards(shards(500,360,500,660)).par(6f).meta(1,false,"زحمة الشارع");

        // ---------------- district 2 ----------------

        L[6]=new Level(new Level.Car[]{
            car(0,500,930,-90,200,0,0,180,0),
            car(1, 60,500,  0,210,0,1,1000,820),
            car(2,500,110, 90,205,0,2,820,1000),
            car(3,940,500,180,195,0,3,0,180),
            car(4,140,140, 45,185,0f,2,220,1000)
        }).with(new Level.Island[]{ isl(500,500,150) },
                new Level.Building[]{ bld(700,700,240,240) },
                new Level.OneWay[0],
                "")
          .shards(shards(524,897,140,140,811,575)).par(9f).meta(2,false,"خمس سيارات");

        L[7]=new Level(new Level.Car[]{
            car(0,250,930,-90,205,0,0,250,0),
            car(1,750,110, 90,215,0,2,750,1000),
            car(2, 60,500,  0,200,0,1,1000,500),
            car(3,940,300,180,210,0,3,0,300),
            car(4,500,880,-90,220,2.4f,0,700,0)
        }).with(new Level.Island[0],
                new Level.Building[]{ bld(360,380,280,240) },
                new Level.OneWay[0],
                "سيارة بتوصل متأخرة")
          .shards(shards(250,600,750,420)).par(8.5f).meta(2,false,"السيارة المتأخرة");

        L[8]=new Level(new Level.Car[]{
            car(0, 60,370,  0,220,0,1,1000,370),
            car(1,940,630,180,215,0,3,0,630),
            car(2,500,110, 90,205,0,2,640,1000),
            car(3,500,890,-90,200,0,0,500,0),
            car(4, 60,120,  0,210,0,1,1000,120),
            car(5,940,860,180,195,0,3,0,860)
        }).with(new Level.Island[0],
                new Level.Building[]{ bld(300,180,400,140), bld(300,680,400,140) },
                new Level.OneWay[]{ ow(40,340,920,120,1,0), ow(40,540,920,120,-1,0) },
                "شارعين باتجاه واحد")
          .shards(shards(200,383,801,636)).par(7.5f).meta(2,false,"شارعين");

        L[9]=new Level(new Level.Car[]{
            car(0,500,930,-90,200,0,0,200,0),
            car(1, 60,500,  0,215,0,1,1000,800),
            car(2,500,110, 90,205,0,2,800,1000),
            car(3,940,500,180,195,0,3,0,200),
            car(4,150,940,-90,210,0,0,500,0),
            car(5,850,110, 90,200,0,2,660,1000)
        }).with(new Level.Island[]{ isl(500,500,140) },
                new Level.Building[]{ bld(120,120,200,200), bld(680,680,200,200) },
                new Level.OneWay[0],
                "")
          .shards(shards(477,895,131,877,850,110)).par(9.5f).meta(2,false,"ست سيارات");

        L[10]=new Level(new Level.Car[]{
            car(0,200,940,-90,210,0,0,200,0),
            car(1,800,940,-90,205,1.8f,0,800,0),
            car(2, 60,300,  0,215,0,1,1000,300),
            car(3,940,700,180,200,0,3,0,700),
            car(4,200,110, 90,220,2.6f,2,340,1000),
            car(5,800,110, 90,195,0,2,900,1000)
        }).with(new Level.Island[]{ isl(500,500,120) },
                new Level.Building[]{ bld(330,330,140,140), bld(560,560,140,140) },
                new Level.OneWay[0],
                "")
          .shards(shards(200,781,800,180,300,313)).par(8.5f).meta(2,false,"موعدان");

        L[11]=new Level(new Level.Car[]{
            car(0,150,940,-90,205,0,0,150,0),
            car(1,500,940,-90,215,1.6f,0,850,0),
            car(2, 60,250,  0,210,0,1,1000,250),
            car(3,940,760,180,200,0,3,0,760),
            car(4,450,110, 90,220,0,2,330,1000),
            car(5,850,110, 90,195,2.2f,2,850,1000)
        }).with(new Level.Island[]{ isl(500,500,150) },
                new Level.Building[]{ bld(700,700,200,200) },
                new Level.OneWay[]{ ow(40,430,420,140,1,0) },
                "")
          .shards(shards(177,707,850,620,500,880)).par(9f).meta(2,false,"كل شي مرة وحدة");

        // ---------------- district 3: trucks, couriers, gates ----------------

        L[12]=new Level(new Level.Car[]{
            truck(0,110,500,0,150,0,1,1000,500),
            courier(1,800,940,-90,250,0,0,800,0)
        }).with(new Level.Island[0],
                new Level.Building[]{ bld(120,120,660,240), bld(120,640,560,240) },
                new Level.OneWay[0],
                "بوابة تفتح وتقفل: خلّي الشاحنة توصل وهي مفتوحة")
          .gates(new Level.Gate[]{ gt(470,380,26,240,3.2f,0.40f,0f,true) })
          .shards(shards(300,500,800,300)).par(7.5f).meta(3,false,"البوابة");

        L[13]=new Level(new Level.Car[]{
            truck(0,110,420,0,145,0,1,1000,420),
            car(1,110,580,0,205,0,1,1000,580),
            car(3,900,500,180,200,0,3,0,500)
        }).with(new Level.Island[0],
                new Level.Building[]{ bld(0,0,1000,330), bld(0,670,1000,330) },
                new Level.OneWay[0],
                "ثلاث مركبات على نفس البوابة: كل واحد بدوره")
          .gates(new Level.Gate[]{ gt(500,340,26,320,4.0f,0.38f,0f,true) })
          .shards(shards(300,420,700,580)).par(8f).meta(3,false,"موعد البوابة");

        L[14]=new Level(new Level.Car[]{
            truck(0,110,500,0,150,1.5f,1,1000,500),
            courier(1,500,940,-90,240,0,0,500,0),
            car(2,940,120,180,200,0,3,0,120)
        }).with(new Level.Island[]{ isl(500,500,170) },
                new Level.Building[0], new Level.OneWay[0],
                "الممر ضيّق: الشاحنة بدها مساحة")
          .gates(new Level.Gate[]{ gt(180,380,26,240,3.6f,0.42f,0.6f,true) })
          .shards(shards(334,807,732,687)).par(11f).meta(3,false,"الممر الضيق");

        L[15]=new Level(new Level.Car[]{
            car(0,110,365,0,210,0,1,1000,365),
            truck(1,110,600,0,150,0,1,1000,600),
            courier(2,940,700,180,240,0,3,0,700)
        }).with(new Level.Island[0],
                new Level.Building[]{ bld(0,0,1000,260), bld(0,740,1000,260) },
                new Level.OneWay[]{ ow(40,300,920,130,1,0) },
                "شارع معاكس وبوابة")
          .gates(new Level.Gate[]{ gt(500,280,26,440,3.6f,0.38f,0f,true) })
          .shards(shards(300,365,760,700)).par(7.5f).meta(3,false,"شارع معاكس");

        L[16]=new Level(new Level.Car[]{
            truck(0,110,400,0,150,1.2f,1,1000,400),
            car(1,110,600,0,200,1.6f,1,1000,600),
            courier(2,940,500,180,230,0,3,0,500)
        }).with(new Level.Island[0],
                new Level.Building[]{ bld(0,0,1000,300), bld(0,700,1000,300) },
                new Level.OneWay[0],
                "بوابتان بعكس بعض")
          .gates(new Level.Gate[]{
              gt(300,320,26,360,3.6f,0.40f,0f,true),
              gt(700,320,26,360,4.2f,0.35f,1.8f,true) })
          .shards(shards(200,500,860,400)).par(9f).meta(3,false,"بوابتان");

        L[17]=new Level(new Level.Car[]{
            truck(0,90,450,0,150,1.4f,1,1000,450),
            truck(1,90,760,0,145,0,1,1000,760),
            car(2,500,90,90,205,0,2,760,1000),
            courier(3,940,560,180,240,1.6f,3,0,560),
            courier(4,300,940,-90,230,0,0,200,0)
        }).with(new Level.Island[]{ isl(500,500,140) },
                new Level.Building[]{ bld(160,120,200,200), bld(660,660,220,220) },
                new Level.OneWay[0],
                "الذروة: كل شي مع بعض")
          .gates(new Level.Gate[]{ gt(140,360,26,280,3.4f,0.38f,0f,true) })
          .shards(shards(232,758,751,326,500,880)).par(10f).meta(3,false,"الذروة");

        // ---------------- challenges ----------------

        L[18]=copyOf(L[5],new Level.Car[]{
            car(0, 60,360,  0,225,0,1,1000,360),
            car(1, 60,580,  0,215,0,1,1000,580),
            car(2,940,470,180,220,0,3,0,470),
            car(3,940,660,180,205,0,3,0,660)
        },"زحمة: بوابة على الشارع").par(6f);
        L[18].gates=new Level.Gate[]{ gt(500,300,26,400,3.6f,0.39f,0f,true) };

        L[19]=copyOf(L[11],new Level.Car[]{
            car(0,150,940,-90,205,0,0,150,0),
            car(1,500,940,-90,215,1.6f,0,850,0),
            car(2, 60,250,  0,210,0,1,1000,250),
            car(3,940,760,180,200,0,3,0,760),
            car(4,450,110, 90,220,0,2,330,1000),
            car(5,850,110, 90,195,2.2f,2,850,1000)
        },"بوابة الميدان").par(9f);
        L[19].gates=new Level.Gate[]{ gt(200,180,26,240,3.4f,0.40f,0f,true) };
        L[19].shards=shards(150,700,850,620,521,889);

        L[20]=copyOf(L[8],new Level.Car[]{
            truck(0, 60,370,  0,190,0,1,1000,370),
            truck(1,940,630,180,185,0,3,0,630),
            truck(2,500,110, 90,180,0,2,640,1000),
            truck(3,500,890,-90,175,0,0,500,0),
            truck(4, 60,120,  0,188,0,1,1000,120),
            truck(5,940,860,180,182,0,3,0,860)
        },"ليل الشاحنات").par(8.5f);

        L[21]=copyOf(L[2],new Level.Car[]{
            courier(0,500,930,-90,300,0,0,200,0),
            courier(1, 60,500,  0,310,0,1,1000,700),
            courier(2,500,110, 90,295,0,2,800,1000)
        },"سرعة قصوى").par(6f);

        return L;
    }

    static Level copyOf(Level base,Level.Car[] cars,String name){
        Level l=new Level(cars);
        l.islands=base.islands; l.buildings=base.buildings; l.oneWays=base.oneWays;
        l.gates=base.gates; l.shards=base.shards; l.hint=base.hint;
        l.district=4; l.challenge=true; l.name=name;
        return l;
    }
}
