import app.novyra.moroor.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

public class Preview {
    public static void main(String[] args) throws Exception {
        int li=Integer.parseInt(args[0])-1;
        String mode=args[1];
        float target=Float.parseFloat(args[2]);
        String out=args[3];
        int W=Integer.getInteger("w",1080), H=Integer.getInteger("h",1920);

        Level[] levels=Levels.build();
        Game g=new Game(levels);
        g.loadLevel(li);

        if(mode.equals("menu")){
            g.openMenu();
            g.stars[0]=3; g.stars[1]=2; g.stars[2]=3; g.stars[3]=1; g.stars[4]=2; g.stars[5]=3; g.stars[6]=2;
            g.levelIndex=6;
            Painter pm=new Painter(); pm.layout(W,H);
            BufferedImage im0=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
            Graphics2D gr0=im0.createGraphics();
            gr0.setColor(new Color(0xFFFBFAF7)); gr0.fillRect(0,0,W,H);
            pm.paintStatic(new Java2DCanvas(gr0),g);
            pm.paintDynamic(new Java2DCanvas(gr0),g);
            pm.paintUI(new Java2DCanvas(gr0),g);
            gr0.dispose();
            ImageIO.write(im0,"png",new File(out));
            System.out.println("wrote "+out+" (menu)");
            return;
        }
        boolean useSolution = !(mode.equals("naive")||mode.equals("crash")||mode.equals("slow"));
        if(useSolution) loadSolution(g,li);
        else {
            for(int i=0;i<g.level.cars.length;i++){
                Level.Car c=g.level.cars[i];
                Route r=RouteUtil.line(c.x,c.y,c.ex,c.ey);
                g.setRoute(i,RouteUtil.withRunOff(r,c.edge,c.ex,c.ey));
            }
        }

        Painter p=new Painter();
        p.layout(W,H);

        if(mode.equals("draw")){
            // pretend a thumb is mid-drag on car 0
            Level.Car c=g.level.cars[0];
            Route sol=g.routes[0];
            g.routes[0]=null;
            g.touchDown(c.x,c.y);
            for(int k=1;k<sol.n*3/4;k++){
                g.touchMove(sol.xAt(sol.length*k/(sol.n*3/4f)),sol.yAt(sol.length*k/(sol.n*3/4f)));
            }
        } else if(mode.equals("invalid")){
            Level.Car c=g.level.cars[0];
            g.routes[0]=null;
            g.touchDown(c.x,c.y);
            // drag straight through the middle of the board (hits whatever is there)
            for(int k=1;k<=20;k++){
                float f=k/20f;
                g.touchMove(c.x+(500-c.x)*f, c.y+(500-c.y)*f);
            }
            g.touchUp(500,500);
        } else if(!mode.equals("plan")){
            g.startPlay();
            float dt=1f/60f; float t=0;
            while(t<40f){
                g.update(dt); t+=dt;
                if(mode.equals("crash")&&g.state==Game.ST_CRASH&&g.crashTimer>0.10f) break;
                if(mode.equals("slow")&&g.slowMo&&g.state==Game.ST_PLAY&&t>target) break;
                if(mode.equals("play")&&t>=target) break;
                if(mode.equals("clear")&&g.state==Game.ST_CLEAR){ for(int q=0;q<12;q++) g.update(1f/60f); break; }
            }
        }

        BufferedImage img=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
        Graphics2D gr=img.createGraphics();
        gr.setColor(new Color(0xFFFBFAF7));
        gr.fillRect(0,0,W,H);
        p.paint(new Java2DCanvas(gr),g);
        gr.dispose();
        ImageIO.write(img,"png",new File(out));
        System.out.println("wrote "+out+"  state="+g.state+" level="+(g.levelIndex+1)+" slowMo="+g.slowMo);
    }

    static void loadSolution(Game g,int li){
        try{
            BufferedReader br=new BufferedReader(new FileReader("/downloads/moroor/solutions.txt"));
            String line;
            while((line=br.readLine())!=null){
                if(!line.startsWith("L"+(li+1)+" car")) continue;
                int colon=line.indexOf(':');
                int carIdx=Integer.parseInt(line.substring(("L"+(li+1)+" car").length(),colon));
                String[] pts=line.substring(colon+1).split(";");
                float[] xs=new float[pts.length], ys=new float[pts.length];
                int n=0;
                for(String pt: pts){
                    if(pt.trim().isEmpty()) continue;
                    String[] xy=pt.split(",");
                    xs[n]=Float.parseFloat(xy[0]); ys[n]=Float.parseFloat(xy[1]); n++;
                }
                Route r=new Route(xs,ys,n);
                Level.Car c=g.level.cars[carIdx];
                g.setRoute(carIdx,RouteUtil.withRunOff(r,c.edge,c.ex,c.ey));
            }
            br.close();
        }catch(Exception e){ System.out.println("solution load failed: "+e); }
    }
}
