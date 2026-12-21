import app.novyra.moroor.*;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

public class Preview {
    static final int W=1080, H=1920;
    static String dir="shots";
    static Map<Integer,List<Route>> sol=new HashMap<>();

    public static void main(String[] args) throws Exception {
        new File(dir).mkdirs();
        loadSolutions();
        Level[] levels=Levels.build();

        Game t=new Game(levels); t.attach(new Store.Memory());
        for(int i=0;i<6;i++) t.stars[i]=3;
        t.stars[6]=2; t.stars[7]=1;
        shot(t,"title");

        Game m=new Game(levels); m.attach(new Store.Memory());
        for(int i=0;i<8;i++) m.stars[i]= (i%3==0)?3:((i%3==1)?2:1);
        m.stars[8]=1; m.stars[9]=3;
        m.mapPage=0; m.state=Game.ST_MAP; shot(m,"map_district1");
        for(int i=0;i<15;i++) m.stars[i]=Math.max(m.stars[i],(i%3==0)?3:((i%3==1)?2:1));
        m.mapPage=2; m.state=Game.ST_MAP; shot(m,"map_district3");
        for(int i=0;i<18;i++) m.stars[i]=Math.max(m.stars[i],1);
        m.stars[18]=3; m.stars[19]=2;
        m.mapPage=3; m.state=Game.ST_MAP; shot(m,"map_challenges");

        Game s=new Game(levels); s.attach(new Store.Memory());
        s.state=Game.ST_SETTINGS; shot(s,"settings");

        Game g=plan(levels,12,"l13_plan");
        shot(g,"l13_plan");
        playTo(g,0.9f);
        shot(g,"l13_play");

        Game g2=plan(levels,17,"l18_plan");
        shot(g2,"l18_plan");
        playTo(g2,1.4f);
        shot(g2,"l18_play");

        Game g3=plan(levels,4,"l5_plan");
        shot(g3,"l5_plan");

        Game c=plan(levels,12,"clear");
        c.startPlay();
        float tt=0;
        while(tt<40 && c.state!=Game.ST_CLEAR && c.state!=Game.ST_CRASH){ c.update(1f/60f); tt+=1f/60f; }
        c.clearTimer=0.6f; c.lastStars=3; c.lastNoCrash=true; c.lastAllShards=true; c.lastUnderPar=true;
        c.state=Game.ST_CLEAR;
        shot(c,"clear");

        Game p=plan(levels,12,"pause");
        p.state=Game.ST_PAUSED;
        shot(p,"pause");

        Game f=new Game(levels); f.attach(new Store.Memory());
        for(int i=0;i<levels.length;i++) f.stars[i]= (i%4==0)?2:3;
        f.state=Game.ST_FINISH; shot(f,"finish");
    }

    static Game plan(Level[] levels,int li,String tag){
        Game g=new Game(levels); g.attach(new Store.Memory()); g.loadLevel(li);
        List<Route> rs=sol.get(li+1);
        if(rs!=null){
            for(int i=0;i<g.level.cars.length;i++){
                Route r=rs.get(i);
                if(r==null) continue;
                Level.Car car=g.level.cars[i];
                g.setRoute(i,RouteUtil.withRunOff(r,car.edge,car.ex,car.ey));
            }
        }
        return g;
    }

    static void playTo(Game g,float t){
        g.startPlay();
        float x=0;
        while(x<t && g.state==Game.ST_PLAY){ g.update(1f/60f); x+=1f/60f; }
    }

    static void shot(Game g,String name) throws Exception {
        Painter p=new Painter();
        p.layout(W,H);
        BufferedImage img=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
        Graphics2D gr=img.createGraphics();
        gr.setColor(new Color(0xFFFBFAF7));
        gr.fillRect(0,0,W,H);
        p.paint(new Java2DCanvas(gr),g);
        gr.dispose();
        ImageIO.write(img,"png",new File(dir+"/"+name+".png"));
        System.out.println("wrote "+name+".png");
    }

    static void loadSolutions() throws Exception {
        BufferedReader br=new BufferedReader(new FileReader("solutions.txt"));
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
            sol.computeIfAbsent(li,k->new ArrayList<>());
            List<Route> list=sol.get(li);
            while(list.size()<=ci) list.add(null);
            list.set(ci,new Route(xs,ys,n));
        }
        br.close();
    }
}
