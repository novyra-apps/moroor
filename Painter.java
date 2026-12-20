package app.novyra.moroor;

public class Painter {
    public int w,h;
    public float boardLeft,boardTop,boardSize,scale;
    public float playCx,playCy,playR;
    public float topBarH;

    private float[] sxa=new float[2048], sya=new float[2048];

    public void layout(int w,int h){
        this.w=w; this.h=h;
        topBarH=h*0.10f;
        float bottomArea=h*0.155f;
        float availH=h-topBarH-bottomArea;
        float maxW=w*0.97f;
        boardSize=Math.min(maxW,availH*0.99f);
        scale=boardSize/1000f;
        boardLeft=(w-boardSize)*0.5f;
        boardTop=topBarH+Math.max(0f,(availH-boardSize)*0.5f);
        playR=Math.min(w*0.080f,h*0.047f);
        playCx=w*0.5f;
        playCy=boardTop+boardSize+(h-(boardTop+boardSize))*0.42f;
    }

    public float sx(float bx){ return boardLeft+bx*scale; }
    public float sy(float by){ return boardTop+by*scale; }
    public boolean inBoard(float x,float y){ return x>=boardLeft&&x<=boardLeft+boardSize&&y>=boardTop&&y<=boardTop+boardSize; }
    public boolean onPlay(float x,float y){ return Geo.dist(x,y,playCx,playCy)<playR*1.25f; }
    public float boardX(float screenX){ return (screenX-boardLeft)/scale; }
    public float boardY(float screenY){ return (screenY-boardTop)/scale; }

    public void paint(Canvas2D c,Game g){
        c.fillRect(0,0,w,h,Palette.BG_OUT);
        float shakeX=0,shakeY=0;
        if(g.state==Game.ST_CRASH){
            float k=Math.max(0f,1f-g.crashTimer/0.32f);
            shakeX=(float)Math.sin(g.crashTimer*95f)*7f*k;
            shakeY=(float)Math.cos(g.crashTimer*81f)*7f*k;
        }
        c.save();
        c.translate(shakeX,shakeY);
        c.fillRoundRect(boardLeft,boardTop,boardSize,boardSize,boardSize*0.035f,Palette.BG_BOARD);
        c.save();
        c.clipRect(boardLeft,boardTop,boardSize,boardSize);
        drawGrid(c);
        drawBuildings(c,g);
        drawOneWays(c,g);
        drawIslands(c,g);
        drawExits(c,g);
        drawRoutes(c,g);
        drawCars(c,g);
        c.restore();
        c.strokeRoundRect(boardLeft,boardTop,boardSize,boardSize,boardSize*0.035f,2f,Palette.BOARD_EDGE);
        c.restore();
        drawTop(c,g);
        drawPlay(c,g);
        drawOverlays(c,g);
    }

    private void drawGrid(Canvas2D c){
        int step=50;
        for(int x=step;x<1000;x+=step){
            for(int y=step;y<1000;y+=step){
                c.fillCircle(sx(x),sy(y),Math.max(1f,0.9f*scale),0x0F000000);
            }
        }
    }

    private void drawBuildings(Canvas2D c,Game g){
        for(Level.Building b: g.level.buildings){
            float x=sx(b.x), y=sy(b.y), ww=b.w*scale, hh=b.h*scale;
            float r=Math.min(ww,hh)*0.10f;
            c.fillRoundRect(x+3*scale,y+4*scale,ww,hh,r,0x14000000);
            c.fillRoundRect(x,y,ww,hh,r,Palette.BUILDING);
            c.strokeRoundRect(x,y,ww,hh,r,1.5f,Palette.BUILDING_EDGE);
            int cols=Math.max(1,(int)(ww/(26*scale)));
            int rows=Math.max(1,(int)(hh/(26*scale)));
            float pad=Math.min(ww,hh)*0.14f;
            float cw=(ww-pad*2)/cols, ch=(hh-pad*2)/rows;
            for(int ix=0;ix<cols;ix++) for(int iy=0;iy<rows;iy++)
                c.fillRoundRect(x+pad+ix*cw+cw*0.18f,y+pad+iy*ch+ch*0.18f,cw*0.64f,ch*0.64f,Math.min(cw,ch)*0.18f,0x0E000000);
        }
    }

    private void drawIslands(Canvas2D c,Game g){
        for(Level.Island is: g.level.islands){
            float cx=sx(is.x), cy=sy(is.y), rr=is.r*scale;
            c.fillCircle(cx+3*scale,cy+4*scale,rr,0x12000000);
            c.fillCircle(cx,cy,rr,Palette.ISLAND);
            c.strokeCircle(cx,cy,rr,2.5f,Palette.ISLAND_EDGE);
            c.strokeCircle(cx,cy,rr*0.62f,1.5f,Palette.alpha(Palette.ISLAND_EDGE,0.8f));
            c.fillCircle(cx-rr*0.18f,cy-rr*0.10f,rr*0.055f,Palette.alpha(0xFF8FB47A,0.9f));
            c.fillCircle(cx+rr*0.12f,cy+rr*0.16f,rr*0.048f,Palette.alpha(0xFF8FB47A,0.9f));
        }
    }

    private void drawOneWays(Canvas2D c,Game g){
        for(Level.OneWay ow: g.level.oneWays){
            float x=sx(ow.x), y=sy(ow.y), ww=ow.w*scale, hh=ow.h*scale;
            float r=Math.min(ww,hh)*0.35f;
            c.fillRoundRect(x,y,ww,hh,r,Palette.ONEWAY);
            // chevrons along the direction
            boolean horiz=Math.abs(ow.dx)>Math.abs(ow.dy);
            int count=horiz?4:3;
            for(int i=0;i<count;i++){
                float f=(i+0.5f)/count;
                float cx=x+ww*f, cy=y+hh*0.5f;
                float s=Math.min(ww,hh)*0.16f;
                float dirx=ow.dx, diry=ow.dy;
                if(horiz){
                    c.fillTriangle(cx-dirx*s,cy-s,cx-dirx*s,cy+s,cx+dirx*s,cy,Palette.ONEWAY_MARK);
                } else {
                    c.fillTriangle(cx-s,cy-diry*s,cx+s,cy-diry*s,cx,cy+diry*s,Palette.ONEWAY_MARK);
                }
            }
        }
    }

    private void drawExits(Canvas2D c,Game g){
        for(int i=0;i<g.level.cars.length;i++){
            Level.Car car=g.level.cars[i];
            float[] r=Level.exitRect(car.edge,car.ex,car.ey);
            float x=sx(r[0]), y=sy(r[1]), ww=r[2]*scale, hh=r[3]*scale;
            int col=Palette.car(car.color);
            c.fillRoundRect(x,y,ww,hh,Math.min(ww,hh)*0.42f,Palette.alpha(col,0.94f));
            float cx=x+ww*0.5f, cy=y+hh*0.5f;
            float s=Math.min(ww,hh)*0.26f;
            int white=0xFFFFFFFF;
            if(car.edge==0)      c.fillTriangle(cx-s,cy+s*0.5f,cx+s,cy+s*0.5f,cx,cy-s*0.7f,white);
            else if(car.edge==2) c.fillTriangle(cx-s,cy-s*0.5f,cx+s,cy-s*0.5f,cx,cy+s*0.7f,white);
            else if(car.edge==1) c.fillTriangle(cx-s*0.5f,cy-s,cx-s*0.5f,cy+s,cx+s*0.7f,cy,white);
            else                 c.fillTriangle(cx+s*0.5f,cy-s,cx+s*0.5f,cy+s,cx-s*0.7f,cy,white);
        }
    }

    private void polyScreen(Route r,int n){
        if(sxa.length<n){ sxa=new float[n+64]; sya=new float[n+64]; }
        for(int i=0;i<n;i++){ sxa[i]=sx(r.xs[i]); sya[i]=sy(r.ys[i]); }
    }

    private void drawRoutes(Canvas2D c,Game g){
        for(int i=0;i<g.routes.length;i++){
            Route r=g.routes[i];
            if(r==null) continue;
            int col=Palette.car(g.level.cars[i].color);
            float a=0.42f;
            if(g.state==Game.ST_PLAN&&g.selected==i) a=0.62f;
            if(g.state!=Game.ST_PLAN) a=0.30f;
            polyScreen(r,r.n);
            c.strokePolyline(sxa,sya,r.n,17f*scale,Palette.alpha(col,a));
        }
        if(g.invalidRoute!=null&&g.invalidFlash>0){
            Route r=g.invalidRoute;
            polyScreen(r,r.n);
            c.strokePolyline(sxa,sya,r.n,17f*scale,Palette.alpha(Palette.CRASH,g.invalidFlash));
        }
        if(g.drawing&&g.draftRoute!=null&&g.selected>=0){
            Route r=g.draftRoute;
            int col=Palette.car(g.level.cars[g.selected].color);
            polyScreen(r,r.n);
            c.strokePolyline(sxa,sya,r.n,17f*scale,Palette.alpha(col,0.9f));
        }
    }

    private void drawCars(Canvas2D c,Game g){
        for(int i=0;i<g.level.cars.length;i++){
            Level.Car car=g.level.cars[i];
            Route r=g.routes[i];
            float bx,by,hd;
            if(r!=null&&(g.state==Game.ST_PLAY||g.state==Game.ST_CRASH||g.state==Game.ST_CLEAR)){
                bx=r.xAt(g.t[i]); by=r.yAt(g.t[i]); hd=r.headingAt(g.t[i]);
            } else { bx=car.x; by=car.y; hd=car.heading; }
            if(bx<-30||bx>1030||by<-30||by>1030) continue;
            int col=Palette.car(car.color);
            float L=70f*scale, W=40f*scale;
            float cx=sx(bx), cy=sy(by);
            boolean warn=(g.slowMo&&(i==g.slowA||i==g.slowB));
            c.save();
            c.translate(cx,cy);
            c.rotateDeg(hd);
            if(g.state==Game.ST_PLAN&&g.selected==i){
                c.fillRoundRect(-L*0.5f-7*scale,-W*0.5f-7*scale,L+14*scale,W+14*scale,(W*0.5f+7*scale),Palette.alpha(col,0.20f));
            }
            if(warn){
                float pulse=0.45f+0.35f*(float)Math.sin(g.time*14f);
                c.fillRoundRect(-L*0.5f-8*scale,-W*0.5f-8*scale,L+16*scale,W+16*scale,(W*0.5f+8*scale),Palette.alpha(Palette.CRASH,pulse*0.45f));
            }
            c.fillRoundRect(-L*0.5f,-W*0.5f,L,W,W*0.34f,col);
            c.strokeRoundRect(-L*0.5f,-W*0.5f,L,W,W*0.34f,1.5f,Palette.alpha(0xFF000000,0.16f));
            c.fillRoundRect(L*0.02f,-W*0.26f,L*0.22f,W*0.52f,W*0.16f,Palette.alpha(0xFFFFFFFF,0.62f));
            c.fillCircle(L*0.38f,-W*0.24f,W*0.085f,Palette.alpha(0xFFFFFFFF,0.9f));
            c.fillCircle(L*0.38f, W*0.24f,W*0.085f,Palette.alpha(0xFFFFFFFF,0.9f));
            c.restore();
        }
    }

    private void drawTop(Canvas2D c,Game g){
        String label="المستوى "+(g.levelIndex+1)+" / "+g.levels.length;
        c.drawText(label,w*0.5f,topBarH*0.56f,h*0.026f,Palette.TEXT,1,true);
        String hint=null;
        if(g.needRoutesFlash>0) hint="كل سيارة بدها طريق";
        else if(g.state==Game.ST_PLAN&&!g.level.hint.isEmpty()) hint=g.level.hint;
        if(hint!=null){
            int col=g.needRoutesFlash>0?Palette.CRASH:Palette.TEXT_DIM;
            c.drawText(hint,w*0.5f,boardTop-h*0.016f,h*0.021f,col,1,false);
        }
    }

    private void drawPlay(Canvas2D c,Game g){
        boolean playing=g.state==Game.ST_PLAY||g.state==Game.ST_CRASH||g.state==Game.ST_CLEAR;
        boolean ready=g.allHaveRoutes()&&g.state==Game.ST_PLAN;
        int bg=(playing||ready||g.state==Game.ST_DONE)?Palette.INK:0xFFDCD8CF;
        c.fillCircle(playCx,playCy,playR,bg);
        int fg=0xFFFFFFFF;
        if(playing){
            // stop glyph: two bars
            float b=playR*0.22f;
            c.fillRoundRect(playCx-b*1.1f,playCy-b, b*0.8f,b*2f, b*0.25f, fg);
            c.fillRoundRect(playCx+b*0.3f,playCy-b, b*0.8f,b*2f, b*0.25f, fg);
        } else {
            float tr=playR*0.40f;
            c.fillTriangle(playCx-tr*0.62f,playCy-tr,playCx-tr*0.62f,playCy+tr,playCx+tr*1.05f,playCy,fg);
        }
        String t=g.state==Game.ST_DONE?"من جديد":(playing?"إيقاف":"تشغيل");
        c.drawText(t,playCx,playCy+playR+h*0.034f,h*0.021f,Palette.TEXT_DIM,1,false);
    }

    private void drawOverlays(Canvas2D c,Game g){
        if(g.state==Game.ST_CRASH){
            float k=Math.min(1f,g.crashTimer/0.30f);
            float cx=sx(g.crashX), cy=sy(g.crashY);
            c.strokeCircle(cx,cy,boardSize*0.10f*(0.35f+k*0.9f),boardSize*0.012f,Palette.alpha(Palette.CRASH,0.85f*(1f-k*0.5f)));
            c.fillCircle(cx,cy,boardSize*0.035f*(0.6f+k*0.6f),Palette.alpha(Palette.CRASH,0.55f*(1f-k)));
        }
        if(g.state==Game.ST_CLEAR){
            float a=Math.min(1f,g.clearTimer/0.16f);
            c.fillRoundRect(boardLeft+boardSize*0.22f,boardTop+boardSize*0.40f,boardSize*0.56f,boardSize*0.20f,boardSize*0.05f,Palette.alpha(0xFF2FA05A,0.92f*a));
            c.drawText("تم",boardLeft+boardSize*0.5f,boardTop+boardSize*0.40f+boardSize*0.145f,boardSize*0.105f,Palette.alpha(0xFFFFFFFF,a),1,true);
        }
        if(g.state==Game.ST_DONE){
            c.fillRect(0,0,w,h,0xF2FBFAF7);
            c.drawText("خلصت الـ 12 مستوى",w*0.5f,h*0.46f,h*0.040f,Palette.TEXT,1,true);
            c.drawText("اضغط لتعيد من الأول",w*0.5f,h*0.46f+h*0.055f,h*0.024f,Palette.TEXT_DIM,1,false);
        }
    }
}
