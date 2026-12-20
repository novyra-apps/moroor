package app.novyra.moroor;

public class Painter {
    public int w,h;
    public float boardLeft,boardTop,boardSize,scale;
    public float playCx,playCy,playR;
    public float undoCx,undoCy,clearCx,clearCy,btnR;
    public float topBarH;
    public final float[] tileX=new float[12], tileY=new float[12];
    public float tileW,tileH;
    public float backCx,backCy,backR;

    private float[] sxa=new float[4096], sya=new float[4096];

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
        btnR=playR*0.60f;
        undoCx=playCx-playR*2.35f; undoCy=playCy;
        clearCx=playCx+playR*2.35f; clearCy=playCy;
        backCx=w*0.11f; backCy=topBarH*0.56f; backR=h*0.024f;

        float gap=w*0.035f;
        tileW=(w*0.86f-gap*2f)/3f;
        tileH=tileW*0.95f;
        float gridLeft=(w-(tileW*3f+gap*2f))*0.5f;
        float menuTop=h*0.235f;
        float rowGap=h*0.020f;
        for(int i=0;i<12;i++){
            int row=i/3, col=i%3;
            tileX[i]=gridLeft+col*(tileW+gap);
            tileY[i]=menuTop+row*(tileH+rowGap)+(row>=2?h*0.055f:0f);
        }
    }

    public int menuTileAt(float x,float y){
        for(int i=0;i<12;i++)
            if(x>=tileX[i]&&x<=tileX[i]+tileW&&y>=tileY[i]&&y<=tileY[i]+tileH) return i;
        return -1;
    }
    public boolean onBack(float x,float y){ return Geo.dist(x,y,backCx,backCy)<backR*1.5f; }

    public float sx(float bx){ return boardLeft+bx*scale; }
    public float sy(float by){ return boardTop+by*scale; }
    public boolean inBoard(float x,float y){ return x>=boardLeft&&x<=boardLeft+boardSize&&y>=boardTop&&y<=boardTop+boardSize; }
    public boolean onPlay(float x,float y){ return Geo.dist(x,y,playCx,playCy)<playR*1.22f; }
    public boolean onUndo(float x,float y){ return Geo.dist(x,y,undoCx,undoCy)<btnR*1.45f; }
    public boolean onClear(float x,float y){ return Geo.dist(x,y,clearCx,clearCy)<btnR*1.45f; }
    public float boardX(float screenX){ return (screenX-boardLeft)/scale; }
    public float boardY(float screenY){ return (screenY-boardTop)/scale; }

    public float shakeX(Game g){
        if(g.state!=Game.ST_CRASH) return 0;
        float k=Math.max(0f,1f-g.crashTimer/0.32f);
        return (float)Math.sin(g.crashTimer*95f)*7f*k;
    }
    public float shakeY(Game g){
        if(g.state!=Game.ST_CRASH) return 0;
        float k=Math.max(0f,1f-g.crashTimer/0.32f);
        return (float)Math.cos(g.crashTimer*81f)*7f*k;
    }

    public void paintStatic(Canvas2D c,Game g){
        if(g.state==Game.ST_MENU){ drawMenu(c,g); return; }
        c.fillRect(0,0,w,h,Palette.BG_OUT);
        c.fillRoundRect(boardLeft,boardTop,boardSize,boardSize,boardSize*0.035f,Palette.BG_BOARD);
        c.save();
        c.clipRect(boardLeft,boardTop,boardSize,boardSize);
        drawGrid(c);
        drawBuildings(c,g);
        drawOneWays(c,g);
        drawIslands(c,g);
        drawExits(c,g);
        c.restore();
        c.strokeRoundRect(boardLeft,boardTop,boardSize,boardSize,boardSize*0.035f,2f,Palette.BOARD_EDGE);
    }

    public void paintDynamic(Canvas2D c,Game g){
        if(g.state==Game.ST_MENU) return;
        c.save();
        c.clipRect(boardLeft,boardTop,boardSize,boardSize);
        drawRoutes(c,g);
        drawDraft(c,g);
        drawCars(c,g);
        c.restore();
        drawCrash(c,g);
    }

    public void paintUI(Canvas2D c,Game g){
        if(g.state==Game.ST_MENU) return;
        drawTop(c,g);
        drawPlay(c,g);
        drawSmallButtons(c,g);
        drawDone(c,g);
    }

    public void paint(Canvas2D c,Game g){
        c.save();
        c.translate(shakeX(g),shakeY(g));
        paintStatic(c,g);
        paintDynamic(c,g);
        c.restore();
        paintUI(c,g);
    }

    private void drawGrid(Canvas2D c){
        int step=50;
        for(int x=step;x<1000;x+=step)
            for(int y=step;y<1000;y+=step)
                c.fillCircle(sx(x),sy(y),Math.max(1f,0.9f*scale),0x0F000000);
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
            boolean horiz=Math.abs(ow.dx)>Math.abs(ow.dy);
            int count=horiz?4:3;
            for(int i=0;i<count;i++){
                float f=(i+0.5f)/count;
                float cx=x+ww*f, cy=y+hh*0.5f;
                float s=Math.min(ww,hh)*0.16f;
                if(horiz) c.fillTriangle(cx-ow.dx*s,cy-s,cx-ow.dx*s,cy+s,cx+ow.dx*s,cy,Palette.ONEWAY_MARK);
                else      c.fillTriangle(cx-s,cy-ow.dy*s,cx+s,cy-ow.dy*s,cx,cy+ow.dy*s,Palette.ONEWAY_MARK);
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
        if(sxa.length<n){ sxa=new float[n+128]; sya=new float[n+128]; }
        for(int i=0;i<n;i++){ sxa[i]=sx(r.xs[i]); sya[i]=sy(r.ys[i]); }
    }

    private void drawRoutes(Canvas2D c,Game g){
        for(int i=0;i<g.routes.length;i++){
            Route r=g.routes[i];
            if(r==null) continue;
            int col=Palette.car(g.level.cars[i].color);
            float a=0.46f;
            if(g.state==Game.ST_PLAN&&g.selected==i) a=0.66f;
            if(g.state!=Game.ST_PLAN) a=0.30f;
            polyScreen(r,r.n);
            c.strokePolyline(sxa,sya,r.n,17f*scale,Palette.alpha(col,a));
        }
        if(g.invalidRoute!=null&&g.invalidFlash>0){
            Route r=g.invalidRoute;
            polyScreen(r,r.n);
            c.strokePolyline(sxa,sya,r.n,17f*scale,Palette.alpha(Palette.CRASH,g.invalidFlash));
        }
    }

    private void drawDraft(Canvas2D c,Game g){
        if(!g.drawing||g.selected<0||g.draftN<1) return;
        int col=Palette.car(g.level.cars[g.selected].color);
        if(sxa.length<g.draftN+2){ sxa=new float[g.draftN+128]; sya=new float[g.draftN+128]; }
        for(int i=0;i<g.draftN;i++){ sxa[i]=sx(g.draftX[i]); sya[i]=sy(g.draftY[i]); }
        c.strokePolyline(sxa,sya,g.draftN,18f*scale,Palette.alpha(col,0.92f));
        float fx=sx(g.draftX[g.draftN-1]), fy=sy(g.draftY[g.draftN-1]);
        c.fillCircle(fx,fy,15f*scale,Palette.alpha(col,0.35f));
        c.fillCircle(fx,fy,9f*scale,Palette.alpha(col,1f));
        Level.Car car=g.level.cars[g.selected];
        float[] er=Level.exitRect(car.edge,car.ex,car.ey);
        float ex=sx(er[0]), ey=sy(er[1]), ew=er[2]*scale, eh=er[3]*scale;
        float pad=8f*scale+(float)(3f*scale*Math.sin(g.time*6f));
        c.strokeRoundRect(ex-pad,ey-pad,ew+pad*2,eh+pad*2,Math.min(ew,eh)*0.5f,3f*scale,Palette.alpha(col,0.85f));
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
            boolean warn=(g.slowMo&&(i==g.slowA||i==g.slowB));
            c.save();
            c.translate(sx(bx),sy(by));
            c.rotateDeg(hd);
            if(g.state==Game.ST_PLAN&&g.selected==i)
                c.fillRoundRect(-L*0.5f-7*scale,-W*0.5f-7*scale,L+14*scale,W+14*scale,(W*0.5f+7*scale),Palette.alpha(col,0.20f));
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

    private void drawCrash(Canvas2D c,Game g){
        if(g.state!=Game.ST_CRASH) return;
        float k=Math.min(1f,g.crashTimer/0.30f);
        float cx=sx(g.crashX), cy=sy(g.crashY);
        c.strokeCircle(cx,cy,boardSize*0.10f*(0.35f+k*0.9f),boardSize*0.012f,Palette.alpha(Palette.CRASH,0.85f*(1f-k*0.5f)));
        c.fillCircle(cx,cy,boardSize*0.035f*(0.6f+k*0.6f),Palette.alpha(Palette.CRASH,0.55f*(1f-k)));
    }

    private void star(Canvas2D c,float cx,float cy,float r,int color){
        for(int i=0;i<10;i++){
            double a1=Math.toRadians(-90+i*36), a2=Math.toRadians(-90+(i+1)*36);
            float r1=(i%2==0)?r:r*0.44f;
            float r2=((i+1)%2==0)?r:r*0.44f;
            c.fillTriangle(cx,cy,
                cx+(float)Math.cos(a1)*r1, cy+(float)Math.sin(a1)*r1,
                cx+(float)Math.cos(a2)*r2, cy+(float)Math.sin(a2)*r2, color);
        }
    }

    private void drawMenu(Canvas2D c,Game g){
        c.fillRect(0,0,w,h,Palette.BG_OUT);
        c.drawText("مرور",w*0.5f,h*0.095f,h*0.055f,Palette.TEXT,1,true);
        c.drawText("ارسم طريق كل سيارة قبل ما تتحرك",w*0.5f,h*0.145f,h*0.023f,Palette.TEXT_DIM,1,false);
        c.drawText("الحي الأول",w*0.5f,tileY[0]-h*0.022f,h*0.022f,Palette.TEXT_DIM,1,false);
        c.drawText("الحي الثاني",w*0.5f,tileY[6]-h*0.022f,h*0.022f,Palette.TEXT_DIM,1,false);
        for(int i=0;i<12;i++){
            boolean unlocked=g.isUnlocked(i);
            int s=g.stars[i];
            int bg = unlocked ? 0xFFFFFFFF : 0xFFE9E5DB;
            c.fillRoundRect(tileX[i]+2*scale,tileY[i]+4*scale,tileW,tileH,tileW*0.14f,0x12000000);
            c.fillRoundRect(tileX[i],tileY[i],tileW,tileH,tileW*0.14f,bg);
            c.strokeRoundRect(tileX[i],tileY[i],tileW,tileH,tileW*0.14f,2f,Palette.BUILDING_EDGE);
            float cx=tileX[i]+tileW*0.5f, cy=tileY[i]+tileH*0.40f;
            if(unlocked){
                c.drawText(String.valueOf(i+1),cx,cy+tileH*0.13f,tileH*0.34f,Palette.TEXT,1,true);
                for(int k=0;k<3;k++){
                    float sx0=cx+(k-1)*tileW*0.20f;
                    int col=(k<s)?0xFFE8A33D:0xFFDAD5C7;
                    star(c,sx0,tileY[i]+tileH*0.76f,tileW*0.085f,col);
                }
            } else {
                float lw=tileW*0.16f, lh=tileH*0.20f;
                c.fillRoundRect(cx-lw*0.5f,cy-lh*0.1f,lw,lh*0.9f,lw*0.25f,0xFFBFB9AA);
                c.strokeCircle(cx,cy-lh*0.15f,lw*0.42f,3f*scale,0xFFBFB9AA);
            }
        }
        c.drawText("نجومك: "+g.totalStars()+" من 36",w*0.5f,h*0.955f,h*0.021f,Palette.TEXT_DIM,1,false);
    }

    private void drawTop(Canvas2D c,Game g){
        String label="المستوى "+(g.levelIndex+1)+" / "+g.levels.length;
        c.drawText(label,w*0.5f,topBarH*0.56f,h*0.026f,Palette.TEXT,1,true);
        c.fillCircle(backCx,backCy,backR,0xFFE7E3D9);
        float ba=backR*0.42f;
        c.fillTriangle(backCx-ba*0.7f,backCy,backCx+ba*0.25f,backCy-ba,backCx+ba*0.25f,backCy+ba,Palette.TEXT);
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
            float b=playR*0.20f;
            c.fillRoundRect(playCx-b*1.25f,playCy-b, b*0.9f,b*2f, b*0.25f, fg);
            c.fillRoundRect(playCx+b*0.35f,playCy-b, b*0.9f,b*2f, b*0.25f, fg);
        } else {
            float tr=playR*0.40f;
            c.fillTriangle(playCx-tr*0.62f,playCy-tr,playCx-tr*0.62f,playCy+tr,playCx+tr*1.05f,playCy,fg);
        }
        String t=g.state==Game.ST_DONE?"من جديد":(playing?"إيقاف":"تشغيل");
        c.drawText(t,playCx,playCy+playR+h*0.034f,h*0.021f,Palette.TEXT_DIM,1,false);
    }

    private void drawSmallButtons(Canvas2D c,Game g){
        if(g.state!=Game.ST_PLAN) return;
        if(g.canUndo()){
            c.fillCircle(undoCx,undoCy,btnR,0xFFE7E3D9);
            float a=btnR*0.42f;
            c.strokeLine(undoCx-a*0.7f,undoCy+a*0.25f,undoCx+a*0.75f,undoCy+a*0.25f,3.2f*scale,Palette.TEXT);
            c.fillTriangle(undoCx-a*0.7f,undoCy+a*0.25f,undoCx-a*0.05f,undoCy-a*0.45f,undoCx-a*0.05f,undoCy+a*0.95f,Palette.TEXT);
            c.drawText("تراجع",undoCx,undoCy+btnR+h*0.030f,h*0.018f,Palette.TEXT_DIM,1,false);
        }
        if(g.canClear()){
            c.fillCircle(clearCx,clearCy,btnR,0xFFE7E3D9);
            float a=btnR*0.36f;
            c.strokeLine(clearCx-a,clearCy-a,clearCx+a,clearCy+a,3.2f*scale,Palette.TEXT);
            c.strokeLine(clearCx-a,clearCy+a,clearCx+a,clearCy-a,3.2f*scale,Palette.TEXT);
            c.drawText("مسح",clearCx,clearCy+btnR+h*0.030f,h*0.018f,Palette.TEXT_DIM,1,false);
        }
    }

    private void drawDone(Canvas2D c,Game g){
        if(g.state==Game.ST_CLEAR){
            float a=Math.min(1f,g.clearTimer/0.16f);
            float by=boardTop+boardSize*0.36f;
            c.fillRoundRect(boardLeft+boardSize*0.16f,by,boardSize*0.68f,boardSize*0.28f,boardSize*0.05f,Palette.alpha(0xFF2FA05A,0.94f*a));
            c.drawText("تم",boardLeft+boardSize*0.5f,by+boardSize*0.115f,boardSize*0.095f,Palette.alpha(0xFFFFFFFF,a),1,true);
            for(int k=0;k<3;k++){
                int col=(k<g.lastStars)?0xFFFFD36A:Palette.alpha(0xFFFFFFFF,0.35f);
                star(c,boardLeft+boardSize*0.5f+(k-1)*boardSize*0.11f,by+boardSize*0.205f,boardSize*0.045f,Palette.alpha(col,a));
            }
        }
        if(g.state==Game.ST_DONE){
            c.fillRect(0,0,w,h,0xF2FBFAF7);
            c.drawText("خلصت الـ 12 مستوى",w*0.5f,h*0.46f,h*0.040f,Palette.TEXT,1,true);
            c.drawText("اضغط لتعيد من الأول",w*0.5f,h*0.46f+h*0.055f,h*0.024f,Palette.TEXT_DIM,1,false);
        }
    }
}
