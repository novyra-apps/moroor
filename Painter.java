package app.novyra.moroor;

public class Painter {
    public int w,h;
    public float boardLeft,boardTop,boardSize,scale;
    public float playCx,playCy,playR;
    public float undoCx,undoCy,clearCx,clearCy,btnR;
    public float topBarH;
    public float backCx,backCy,backR;
    public float pauseCx,pauseCy,pauseR;

    // map
    public final float[] tileX=new float[9], tileY=new float[9];
    public float tileW,tileH;
    public float nextCx,nextCy,prevCx,prevCy,pageR;
    public float dotsY;

    // title
    public float titleBtnY,titleBtnW,titleBtnH,titleSetY,titleSetW,titleSetH;

    // settings
    public float setCardX,setCardY,setCardW,setRowH;
    public final float[] rowY=new float[4];
    public float setToggleX,setToggleW,setToggleH;
    public float resetConfirmY;

    // overlays
    public float cardX,cardY,cardW,cardH;
    public float nextBtnY,nextBtnW,nextBtnH,mapBtnY,mapBtnW,mapBtnH;
    public final float[] pauseBtnY=new float[3];
    public float pauseBtnX,pauseBtnW,pauseBtnH;

    private float[] sxa=new float[4096], sya=new float[4096];

    public void layout(int w,int h){
        this.w=w; this.h=h;
        topBarH=h*0.115f;
        float bottomArea=h*0.155f;
        float availH=h-topBarH-bottomArea;
        float maxW=w*0.96f;
        boardSize=Math.min(maxW,availH*0.995f);
        scale=boardSize/1000f;
        boardLeft=(w-boardSize)*0.5f;
        boardTop=topBarH+Math.max(0f,(availH-boardSize)*0.5f);
        playR=Math.min(w*0.083f,h*0.048f);
        playCx=w*0.5f;
        playCy=boardTop+boardSize+(h-(boardTop+boardSize))*0.40f;
        btnR=playR*0.60f;
        undoCx=playCx+playR*2.45f; undoCy=playCy;
        clearCx=playCx-playR*2.45f; clearCy=playCy;
        backCx=w*0.90f; backCy=topBarH*0.50f; backR=h*0.026f;
        pauseCx=w*0.10f; pauseCy=backCy; pauseR=backR;

        float gap=w*0.032f;
        tileW=(w*0.84f-gap*2f)/3f;
        tileH=tileW*1.02f;
        float gridLeft=(w-(tileW*3f+gap*2f))*0.5f;
        float menuTop=h*0.225f;
        float rowGap=h*0.022f;
        for(int i=0;i<9;i++){
            int row=i/3, col=i%3;
            tileX[i]=gridLeft+col*(tileW+gap);
            tileY[i]=menuTop+row*(tileH+rowGap);
        }
        pageR=h*0.027f;
        dotsY=h*0.745f;
        nextCx=w*0.5f-w*0.175f; nextCy=dotsY;
        prevCx=w*0.5f+w*0.175f; prevCy=dotsY;

        titleBtnW=w*0.66f; titleBtnH=h*0.078f; titleBtnY=h*0.615f;
        titleSetW=w*0.50f; titleSetH=h*0.062f; titleSetY=h*0.715f;

        setCardX=w*0.07f; setCardW=w*0.86f; setCardY=h*0.205f; setRowH=h*0.098f;
        for(int i=0;i<4;i++) rowY[i]=setCardY+setRowH*(i+0.5f);
        setToggleW=w*0.135f; setToggleH=h*0.040f;
        setToggleX=setCardX+w*0.065f;
        resetConfirmY=setCardY+setRowH*4+h*0.035f;

        cardW=boardSize*0.86f; cardH=boardSize*0.78f;
        cardX=boardLeft+(boardSize-cardW)*0.5f;
        cardY=boardTop+(boardSize-cardH)*0.5f;
        nextBtnW=cardW*0.42f; nextBtnH=cardH*0.135f;
        nextBtnY=cardY+cardH*0.845f-nextBtnH*0.5f;
        mapBtnW=cardW*0.34f; mapBtnH=nextBtnH;
        mapBtnY=nextBtnY;

        pauseBtnX=w*0.16f; pauseBtnW=w*0.68f; pauseBtnH=h*0.072f;
        for(int i=0;i<3;i++) pauseBtnY[i]=h*0.40f+i*(pauseBtnH+h*0.026f);
    }

    // ------------- hit tests -------------

    public int menuTileAt(float x,float y){
        for(int i=0;i<9;i++)
            if(x>=tileX[i]&&x<=tileX[i]+tileW&&y>=tileY[i]&&y<=tileY[i]+tileH) return i;
        return -1;
    }
    public boolean onBack(float x,float y){ return Geo.dist(x,y,backCx,backCy)<backR*1.6f; }
    public boolean onPause(float x,float y){ return Geo.dist(x,y,pauseCx,pauseCy)<pauseR*1.6f; }
    public boolean onNextPage(float x,float y){ return Geo.dist(x,y,nextCx,nextCy)<pageR*1.9f; }
    public boolean onPrevPage(float x,float y){ return Geo.dist(x,y,prevCx,prevCy)<pageR*1.9f; }
    public boolean onTitlePlay(float x,float y){ return Math.abs(y-titleBtnY-titleBtnH*0.5f)<titleBtnH*0.62f; }
    public boolean onTitleSettings(float x,float y){ return Math.abs(y-titleSetY-titleSetH*0.5f)<titleSetH*0.65f; }
    public int settingsRowAt(float x,float y){
        for(int i=0;i<4;i++) if(y>=rowY[i]-setRowH*0.5f&&y<=rowY[i]+setRowH*0.5f) return i;
        return -1;
    }
    public boolean onResetConfirm(float x,float y){ return Math.abs(y-resetConfirmY)<setRowH*0.55f; }
    public int pauseButtonAt(float x,float y){
        for(int i=0;i<3;i++)
            if(Math.abs(y-pauseBtnY[i]-pauseBtnH*0.5f)<pauseBtnH*0.6f&&x>pauseBtnX&&x<pauseBtnX+pauseBtnW) return i;
        return -1;
    }
    public float nextBtnCx(){ return cardX+cardW*0.68f; }
    public float mapBtnCx(){ return cardX+cardW*0.26f; }
    public boolean onNext(float x,float y){
        return x>nextBtnCx()-nextBtnW*0.5f&&x<nextBtnCx()+nextBtnW*0.5f
            &&y>nextBtnY&&y<nextBtnY+nextBtnH;
    }
    public boolean onCardMap(float x,float y){
        return x>mapBtnCx()-mapBtnW*0.5f&&x<mapBtnCx()+mapBtnW*0.5f&&y>mapBtnY&&y<mapBtnY+mapBtnH;
    }
    public boolean inCard(float x,float y){ return x>cardX&&x<cardX+cardW&&y>cardY&&y<cardY+cardH; }
    public boolean onFinishBack(float x,float y){
        return Math.abs(y-h*0.80f-h*0.039f)<h*0.062f;
    }

    public float sx(float bx){ return boardLeft+bx*scale; }
    public float sy(float by){ return boardTop+by*scale; }
    public boolean inBoard(float x,float y){ return x>=boardLeft&&x<=boardLeft+boardSize&&y>=boardTop&&y<=boardTop+boardSize; }
    public boolean onPlay(float x,float y){ return Geo.dist(x,y,playCx,playCy)<playR*1.22f; }
    public boolean onUndo(float x,float y){ return Geo.dist(x,y,undoCx,undoCy)<btnR*1.5f; }
    public boolean onClear(float x,float y){ return Geo.dist(x,y,clearCx,clearCy)<btnR*1.5f; }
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

    // ------------- primitives -------------

    private void shadow(Canvas2D c,float x,float y,float ww,float hh,float r){
        c.fillRoundRect(x+2f*scale,y+5f*scale,ww,hh,r,0x12000000);
    }
    private void card(Canvas2D c,float x,float y,float ww,float hh,float r){
        shadow(c,x,y,ww,hh,r);
        c.fillRoundRect(x,y,ww,hh,r,Palette.CARD);
        c.strokeRoundRect(x,y,ww,hh,r,1.6f,Palette.CARD_EDGE);
    }
    private void pill(Canvas2D c,float cx,float cy,float ww,float hh,int fill,int textCol,String label,float textSize){
        c.fillRoundRect(cx-ww*0.5f,cy-hh*0.5f+4f*scale,ww,hh,hh*0.5f,0x12000000);
        c.fillRoundRect(cx-ww*0.5f,cy-hh*0.5f,ww,hh,hh*0.5f,fill);
        c.drawText(label,cx,cy+textSize*0.34f,textSize,textCol,1,true);
    }
    private float[] starX=new float[10], starY=new float[10];
    private void star(Canvas2D c,float cx,float cy,float r,int color){
        for(int i=0;i<10;i++){
            double a=Math.toRadians(-90+i*36);
            float rr=(i%2==0)?r:r*0.44f;
            starX[i]=cx+(float)Math.cos(a)*rr;
            starY[i]=cy+(float)Math.sin(a)*rr;
        }
        c.fillPolygon(starX,starY,10,color);
    }
    private float[] diaX=new float[4], diaY=new float[4];
    private void diamond(Canvas2D c,float cx,float cy,float r,int fill,int edge){
        diaX[0]=cx; diaY[0]=cy-r;
        diaX[1]=cx+r*0.76f; diaY[1]=cy;
        diaX[2]=cx; diaY[2]=cy+r;
        diaX[3]=cx-r*0.76f; diaY[3]=cy;
        c.fillPolygon(diaX,diaY,4,fill);
        c.strokePolyline(new float[]{cx-r*0.24f,cx+r*0.24f},new float[]{cy-r*0.24f,cy+r*0.24f},2,Math.max(1.4f,r*0.14f),edge);
    }
    private void lock(Canvas2D c,float cx,float cy,float s,int color){
        c.strokeCircle(cx,cy-s*0.22f,s*0.34f,Math.max(2f,s*0.13f),color);
        c.fillRoundRect(cx-s*0.52f,cy-s*0.10f,s*1.04f,s*0.78f,s*0.20f,color);
    }
    private void check(Canvas2D c,float cx,float cy,float s,int color){
        c.strokeLine(cx-s*0.5f,cy,cx-s*0.1f,cy+s*0.42f,Math.max(2.5f,s*0.20f),color);
        c.strokeLine(cx-s*0.1f,cy+s*0.42f,cx+s*0.55f,cy-s*0.42f,Math.max(2.5f,s*0.20f),color);
    }
    private void cross(Canvas2D c,float cx,float cy,float s,int color){
        c.strokeLine(cx-s*0.4f,cy-s*0.4f,cx+s*0.4f,cy+s*0.4f,Math.max(2.5f,s*0.18f),color);
        c.strokeLine(cx-s*0.4f,cy+s*0.4f,cx+s*0.4f,cy-s*0.4f,Math.max(2.5f,s*0.18f),color);
    }

    // ------------- screens -------------

    public void paintStatic(Canvas2D c,Game g){
        if(g.state==Game.ST_TITLE){ drawTitle(c,g); return; }
        if(g.state==Game.ST_MAP){ drawMap(c,g); return; }
        if(g.state==Game.ST_SETTINGS){ drawSettings(c,g); return; }
        if(g.state==Game.ST_FINISH){ drawFinish(c,g); return; }
        drawGameStatic(c,g);
    }

    private float approxW(String t,float size){ return t.length()*size*0.48f; }
    private void starsLine(Canvas2D c,float cy,int got,int max){
        String t=got+" من "+max;
        float size=h*0.024f;
        float tw=approxW(t,size);
        float sr=h*0.017f;
        float total=tw+sr*2.6f;
        float x0=w*0.5f-total*0.5f;
        star(c,x0+sr,cy,sr,Palette.GOLD);
        c.drawText(t,x0+sr*2.4f,cy+size*0.34f,size,Palette.TEXT_DIM,0,false);
    }
    private void drawTitle(Canvas2D c,Game g){
        c.fillRect(0,0,w,h,Palette.BG_OUT);
        c.drawText("مرور",w*0.5f,h*0.20f,h*0.115f,Palette.INK,1,true);
        c.drawText("ارسم طريق كل سيارة قبل ما يبدأ المرور",w*0.5f,h*0.262f,h*0.026f,Palette.TEXT_DIM,1,false);

        float stripY=h*0.335f, stripH=h*0.20f;
        c.fillRoundRect(w*0.07f,stripY,w*0.86f,stripH,h*0.022f,Palette.BG_BOARD);
        c.strokeRoundRect(w*0.07f,stripY,w*0.86f,stripH,h*0.022f,1.6f,Palette.BOARD_EDGE);
        float bh=stripH*0.42f;
        c.fillRoundRect(w*0.13f,stripY+stripH*0.10f,w*0.15f,bh,bh*0.22f,Palette.BUILDING);
        c.fillRoundRect(w*0.35f,stripY+stripH*0.06f,w*0.19f,bh*1.15f,bh*0.22f,Palette.BUILDING);
        c.fillRoundRect(w*0.62f,stripY+stripH*0.12f,w*0.14f,bh*0.9f,bh*0.22f,Palette.BUILDING);
        c.fillRoundRect(w*0.80f,stripY+stripH*0.08f,w*0.08f,bh*1.05f,bh*0.22f,Palette.BUILDING);
        int[] cols={Palette.CARS[0],Palette.CARS[1],Palette.CARS[2]};
        float[][] pts={
            {w*0.09f,stripY+stripH*0.80f, w*0.38f,stripY+stripH*0.80f, w*0.60f,stripY+stripH*0.60f, w*0.93f,stripY+stripH*0.60f},
            {w*0.09f,stripY+stripH*0.62f, w*0.32f,stripY+stripH*0.62f, w*0.54f,stripY+stripH*0.86f, w*0.93f,stripY+stripH*0.86f},
            {w*0.09f,stripY+stripH*0.94f, w*0.46f,stripY+stripH*0.94f, w*0.66f,stripY+stripH*0.74f, w*0.93f,stripY+stripH*0.74f}
        };
        for(int i=0;i<3;i++){
            float[] xs=new float[4], ys=new float[4];
            for(int k=0;k<4;k++){ xs[k]=pts[i][k*2]; ys[k]=pts[i][k*2+1]; }
            c.strokePolyline(xs,ys,4,h*0.012f,Palette.alpha(cols[i],0.55f));
        }
        c.drawText("22 مرحلة، 3 أحياء، 4 تحديات",w*0.5f,stripY-h*0.030f,h*0.023f,Palette.TEXT_DIM,1,false);

        pill(c,w*0.5f,titleBtnY+titleBtnH*0.5f,titleBtnW,titleBtnH,Palette.INK,0xFFFFFFFF,"ابدأ اللعب",h*0.030f);
        pill(c,w*0.5f,titleSetY+titleSetH*0.5f,titleSetW,titleSetH,0xFFEDE9DF,Palette.TEXT,"الإعدادات",h*0.025f);
        starsLine(c,h*0.845f,g.totalStars(),g.maxStars());
    }
    private void drawMap(Canvas2D c,Game g){
        c.fillRect(0,0,w,h,Palette.BG_OUT);
        int page=g.mapPage;
        String[] names={"الحي الأول","الحي الثاني","الحي الثالث","تحديات"};
        String[] subs={"طرق أولى وتقاطعات","دوّارات وشوارع باتجاه واحد","شاحنات وسريع وبوابات","نفس الشوارع بقواعد أصعب"};
        int accent=page<3?Palette.district(page+1):Palette.AMBER;

        c.drawText(names[page],w*0.5f,h*0.135f,h*0.044f,Palette.TEXT,1,true);
        c.drawText(subs[page],w*0.5f,h*0.175f,h*0.021f,Palette.TEXT_DIM,1,false);
        c.fillRoundRect(w*0.5f-w*0.06f,h*0.192f,w*0.12f,h*0.006f,w*0.003f,accent);

        int n=g.pageCount(page);
        for(int i=0;i<9&&i<n;i++){
            int li=g.levelOnPage(page,i);
            if(li<0) continue;
            boolean unlocked=g.isUnlocked(li);
            int stars=g.stars[li];
            int bg=unlocked?0xFFFFFFFF:0xFFECE8DE;
            shadow(c,tileX[i],tileY[i],tileW,tileH,tileW*0.14f);
            c.fillRoundRect(tileX[i],tileY[i],tileW,tileH,tileW*0.14f,bg);
            c.strokeRoundRect(tileX[i],tileY[i],tileW,tileH,tileW*0.14f,1.8f,unlocked?Palette.CARD_EDGE:0xFFDCD6C8);
            float cx=tileX[i]+tileW*0.5f, cy=tileY[i]+tileH*0.40f;
            if(unlocked){
                c.drawText(String.valueOf(li+1),cx,cy+tileH*0.13f,tileH*0.33f,Palette.TEXT,1,true);
                if(g.levels[li].challenge){
                    float pw=tileW*0.46f, ph=tileH*0.14f;
                    c.fillRoundRect(cx-pw*0.5f,cy+tileH*0.20f,pw,ph,ph*0.5f,Palette.alpha(Palette.AMBER,0.16f));
                    c.drawText("تحدي",cx,cy+tileH*0.315f,tileH*0.10f,Palette.AMBER,1,true);
                }
                for(int k=0;k<3;k++){
                    float sxc=cx+(k-1)*tileW*0.21f;
                    int col=(k<stars)?Palette.GOLD:Palette.STAR_OFF;
                    star(c,sxc,tileY[i]+tileH*0.755f,tileW*0.082f,col);
                }
            } else {
                lock(c,cx,cy+tileH*0.02f,tileH*0.26f,0xFFBDB6A6);
            }
        }
        int got=0,tot=0;
        for(int i=0;i<levelsOfPage(g,page);i++){
            int li=g.levelOnPage(page,i);
            if(li>=0){ got+=g.stars[li]; tot+=3; }
        }
        float pcy=h*0.635f, pcw=w*0.72f, pch=h*0.072f;
        card(c,w*0.5f-pcw*0.5f,pcy,pcw,pch,pch*0.32f);
        c.drawText("نجوم "+(page<3?names[page]:"التحديات"),w*0.5f+pcw*0.44f,pcy+pch*0.40f,h*0.021f,Palette.TEXT,2,true);
        c.drawText(got+" من "+tot,w*0.5f-pcw*0.44f,pcy+pch*0.40f,h*0.021f,Palette.TEXT_DIM,0,false);
        float barX=w*0.5f-pcw*0.44f, barY=pcy+pch*0.62f, barW=pcw*0.88f, barH=h*0.010f;
        c.fillRoundRect(barX,barY,barW,barH,barH*0.5f,0xFFEDE8DD);
        float frac=tot==0?0f:(float)got/tot;
        if(frac>0.01f) c.fillRoundRect(barX,barY,barW*frac,barH,barH*0.5f,accent);
        if(page>0) arrow(c,prevCx,prevCy,pageR,true,Palette.TEXT_DIM);
        if(page<Game.PAGES-1) arrow(c,nextCx,nextCy,pageR,false,Palette.TEXT_DIM);
        for(int i=0;i<Game.PAGES;i++){
            float dx=w*0.5f+(i-(Game.PAGES-1)*0.5f)*w*0.052f;
            if(i==page) c.fillRoundRect(dx-w*0.020f,dotsY-w*0.007f,w*0.040f,w*0.014f,w*0.007f,accent);
            else c.fillCircle(dx,dotsY,w*0.008f,0xFFD5CFC2);
        }
        backChip(c);
        starsLine(c,h*0.862f,g.totalStars(),g.maxStars());
    }
    private int levelsOfPage(Game g,int page){
        int n=0;
        for(int i=0;i<g.levels.length;i++){
            int p=g.levels[i].challenge?3:g.levels[i].district-1;
            if(p==page) n++;
        }
        return n;
    }
    private void arrow(Canvas2D c,float cx,float cy,float r,boolean right,int color){
        float d=right?1f:-1f;
        c.fillCircle(cx,cy,r,0xFFEDE9DF);
        c.fillTriangle(cx+d*r*0.22f,cy-r*0.42f,cx+d*r*0.22f,cy+r*0.42f,cx+d*r*0.52f,cy,color);
    }

    private void backChip(Canvas2D c){
        c.fillCircle(backCx,backCy,backR,0xFFEDE9DF);
        float a=backR*0.44f;
        c.fillTriangle(backCx+a*0.5f,backCy,backCx-a*0.35f,backCy-a,backCx-a*0.35f,backCy+a,Palette.TEXT);
    }

    private void drawSettings(Canvas2D c,Game g){
        c.fillRect(0,0,w,h,Palette.BG_OUT);
        c.drawText("الإعدادات",w*0.5f,h*0.135f,h*0.044f,Palette.TEXT,1,true);
        float cardH=setRowH*4+h*0.03f;
        card(c,setCardX,setCardY,setCardW,cardH,w*0.05f);
        String[] labels={"الصوت","الاهتزاز","إعادة التصفير","عن اللعبة"};
        String[] hints={"مؤثرات عند الرسم والحركة","اهتزاز خفيف مع كل خطوة","تصفير النجوم والمراحل","مرور 1.0 بدون إنترنت"};
        float labelX=setCardX+setCardW-w*0.055f;
        for(int i=0;i<4;i++){
            float cy=rowY[i];
            if(i>0) c.fillRect(setCardX+setCardW*0.05f,cy-setRowH*0.5f,setCardW*0.90f,1.4f,0xFFEFEAE0);
            c.drawText(labels[i],labelX,cy-setRowH*0.03f,h*0.026f,Palette.TEXT,2,true);
            c.drawText(hints[i],labelX,cy+setRowH*0.27f,h*0.019f,Palette.TEXT_DIM,2,false);
            if(i==0) toggle(c,setToggleX,cy,setToggleW,setToggleH,g.soundOn);
            if(i==1) toggle(c,setToggleX,cy,setToggleW,setToggleH,g.hapticsOn);
            if(i==2) pill(c,setToggleX+setToggleW*0.5f,cy,setToggleW*1.12f,setToggleH,0xFFF6E4E0,Palette.CRASH,"تصفير",h*0.018f);
            if(i==3) c.drawText("1.0",setToggleX+setToggleW*0.5f,cy+h*0.010f,h*0.024f,Palette.TEXT_DIM,1,false);
        }
        backChip(c);
    }
    private void toggle(Canvas2D c,float x,float cy,float ww,float hh,boolean on){
        float y=cy-hh*0.5f;
        c.fillRoundRect(x,y,ww,hh,hh*0.5f,on?Palette.OK:0xFFD8D2C5);
        float kx=on? x+ww-hh*0.5f : x+hh*0.5f;
        c.fillCircle(kx,cy,hh*0.40f,0xFFFFFFFF);
    }

    private void drawFinish(Canvas2D c,Game g){
        c.fillRect(0,0,w,h,Palette.BG_OUT);
        c.drawText("خلصت كل المراحل",w*0.5f,h*0.24f,h*0.050f,Palette.TEXT,1,true);
        c.drawText("صار عندك مدينة كاملة تمشي بلا تصادم",w*0.5f,h*0.295f,h*0.024f,Palette.TEXT_DIM,1,false);
        float cy=h*0.42f;
        star(c,w*0.5f,cy,h*0.075f,Palette.GOLD);
        c.drawText(g.totalStars()+" من "+g.maxStars()+" نجمة",w*0.5f,cy+h*0.115f,h*0.034f,Palette.TEXT,1,true);
        int perfect=0;
        for(int s: g.stars) if(s==3) perfect++;
        c.drawText(perfect+" مرحلة بثلاث نجوم",w*0.5f,cy+h*0.165f,h*0.022f,Palette.TEXT_DIM,1,false);
        String[] names={"الحي الأول","الحي الثاني","الحي الثالث","التحديات"};
        int[] from={0,6,12,18}, to={6,12,18,22};
        for(int i=0;i<4;i++){
            float ry=h*0.545f+i*h*0.040f;
            int got=0,tot=0;
            for(int k=from[i];k<to[i];k++){ got+=g.stars[k]; tot+=3; }
            c.drawText(names[i],w*0.5f+w*0.15f,ry,h*0.021f,Palette.TEXT_DIM,2,false);
            c.drawText(got+" من "+tot,w*0.5f-w*0.15f,ry,h*0.021f,Palette.TEXT_DIM,0,false);
        }
        pill(c,w*0.5f,h*0.80f+h*0.039f,w*0.62f,h*0.078f,Palette.INK,0xFFFFFFFF,"رجوع للخريطة",h*0.030f);
    }

    // ------------- game -------------

    public void paintDynamic(Canvas2D c,Game g){
        if(g.state==Game.ST_TITLE||g.state==Game.ST_MAP||g.state==Game.ST_SETTINGS||g.state==Game.ST_FINISH) return;
        c.save();
        c.clipRect(boardLeft,boardTop,boardSize,boardSize);
        drawRoutes(c,g);
        drawShards(c,g);
        drawDraft(c,g);
        drawCars(c,g);
        c.restore();
        drawCrash(c,g);
    }

    public void paintUI(Canvas2D c,Game g){
        if(g.state==Game.ST_TITLE||g.state==Game.ST_MAP||g.state==Game.ST_SETTINGS||g.state==Game.ST_FINISH) return;
        drawTop(c,g);
        drawBottom(c,g);
        if(g.state==Game.ST_CLEAR) drawClearCard(c,g);
        if(g.state==Game.ST_PAUSED) drawPause(c,g);
    }

    public void paint(Canvas2D c,Game g){
        c.save();
        c.translate(shakeX(g),shakeY(g));
        paintStatic(c,g);
        paintDynamic(c,g);
        c.restore();
        paintUI(c,g);
    }

    private void drawGameStatic(Canvas2D c,Game g){
        c.fillRect(0,0,w,h,Palette.BG_OUT);
        shadow(c,boardLeft,boardTop,boardSize,boardSize,boardSize*0.035f);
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
            if(g.state==Game.ST_PLAN&&g.selected==i) a=0.68f;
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

    private void drawShards(Canvas2D c,Game g){
        for(int i=0;i<g.level.shards.length;i++){
            Level.Shard sh=g.level.shards[i];
            boolean got=g.shardGot!=null&&i<g.shardGot.length&&g.shardGot[i];
            float cx=sx(sh.x), cy=sy(sh.y);
            float pulse=1f+0.06f*(float)Math.sin(g.time*4f+i);
            float r=26f*scale*pulse;
            if(got){
                c.fillCircle(cx,cy,r*1.25f,Palette.alpha(Palette.SHARD,0.12f));
                diamond(c,cx,cy,r*0.7f,Palette.alpha(Palette.SHARD,0.45f),Palette.alpha(Palette.SHARD_EDGE,0.5f));
            } else {
                c.fillCircle(cx,cy,r*1.35f,Palette.alpha(Palette.SHARD,0.14f));
                diamond(c,cx,cy,r,Palette.SHARD,Palette.SHARD_EDGE);
                c.fillCircle(cx-r*0.18f,cy-r*0.20f,r*0.16f,0xAAFFFFFF);
            }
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
            if(bx<-40||bx>1040||by<-40||by>1040) continue;
            int col=Palette.car(car.color);
            float L=car.length()*scale, W=car.width()*scale;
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
            int wheel=0xFF3B4046;
            c.fillRoundRect(-L*0.36f,-W*0.5f-2f*scale,L*0.20f,4f*scale,2f*scale,wheel);
            c.fillRoundRect(-L*0.36f,W*0.5f-2f*scale,L*0.20f,4f*scale,2f*scale,wheel);
            c.fillRoundRect(L*0.18f,-W*0.5f-2f*scale,L*0.18f,4f*scale,2f*scale,wheel);
            c.fillRoundRect(L*0.18f,W*0.5f-2f*scale,L*0.18f,4f*scale,2f*scale,wheel);
            if(car.type==Level.T_TRUCK){
                c.fillRoundRect(-L*0.5f,-W*0.5f,L*0.62f,W,W*0.18f,col);
                c.strokeRoundRect(-L*0.5f,-W*0.5f,L*0.62f,W,W*0.18f,1.5f,Palette.alpha(0xFF000000,0.16f));
                c.fillRoundRect(-L*0.5f+L*0.62f,-W*0.46f,L*0.40f,W*0.92f,W*0.22f,Palette.alpha(col,0.92f));
                c.fillRoundRect(L*0.04f,-W*0.30f,L*0.20f,W*0.60f,W*0.14f,Palette.alpha(0xFFFFFFFF,0.55f));
                c.fillCircle(L*0.42f,-W*0.24f,W*0.075f,Palette.alpha(0xFFFFFFFF,0.9f));
                c.fillCircle(L*0.42f, W*0.24f,W*0.075f,Palette.alpha(0xFFFFFFFF,0.9f));
            } else if(car.type==Level.T_COURIER){
                c.fillRoundRect(-L*0.5f,-W*0.5f,L,W,W*0.34f,col);
                c.fillRoundRect(L*0.02f,-W*0.26f,L*0.22f,W*0.52f,W*0.16f,Palette.alpha(0xFFFFFFFF,0.62f));
                c.fillRoundRect(-L*0.46f,-W*0.34f,L*0.26f,W*0.68f,W*0.18f,Palette.alpha(0xFF000000,0.18f));
                c.fillCircle(L*0.36f,-W*0.24f,W*0.09f,Palette.alpha(0xFFFFFFFF,0.9f));
                c.fillCircle(L*0.36f, W*0.24f,W*0.09f,Palette.alpha(0xFFFFFFFF,0.9f));
            } else {
                c.fillRoundRect(-L*0.5f,-W*0.5f,L,W,W*0.34f,col);
                c.strokeRoundRect(-L*0.5f,-W*0.5f,L,W,W*0.34f,1.5f,Palette.alpha(0xFF000000,0.16f));
                c.fillRoundRect(L*0.02f,-W*0.26f,L*0.22f,W*0.52f,W*0.16f,Palette.alpha(0xFFFFFFFF,0.62f));
                c.fillCircle(L*0.38f,-W*0.24f,W*0.085f,Palette.alpha(0xFFFFFFFF,0.9f));
                c.fillCircle(L*0.38f, W*0.24f,W*0.085f,Palette.alpha(0xFFFFFFFF,0.9f));
            }
            c.restore();
        }
        drawGates(c,g);
    }

    private void drawGates(Canvas2D c,Game g){
        float now=(g.state==Game.ST_PLAN)? g.time : g.playTime;
        for(Level.Gate gate: g.level.gates){
            boolean closed=gate.closedAt(now);
            float open=gate.openness(now);
            float x=sx(gate.x), y=sy(gate.y), ww=gate.w*scale, hh=gate.h*scale;
            float cx=x+ww*0.5f, cy=y+hh*0.5f;
            if(closed) c.fillRoundRect(x-3*scale,y,ww+6*scale,hh,6f,Palette.alpha(Palette.CRASH,0.07f));
            float postR=7f*scale;
            float ang=open*88f;
            if(gate.vertical){
                float topY=y, botY=y+hh;
                float side=(cx<boardLeft+boardSize*0.5f)?1f:-1f;
                c.fillRoundRect(cx-postR,topY-postR,postR*2,postR*2,postR*0.7f,Palette.INK);
                c.fillRoundRect(cx-postR,botY-postR,postR*2,postR*2,postR*0.7f,Palette.INK);
                c.fillCircle(cx+side*postR*2.1f,topY,postR*0.72f,closed?Palette.GATE_RED:Palette.GATE_GREEN);
                float L=hh-postR;
                double th=Math.toRadians(ang);
                float ex=cx+side*(float)Math.sin(th)*L, ey=botY-(float)Math.cos(th)*L;
                barStripes(c,cx,botY,ex,ey,Math.max(5f,6f*scale));
            } else {
                float leftX=x, rightX=x+ww;
                float side=(cy<boardTop+boardSize*0.5f)?1f:-1f;
                c.fillRoundRect(leftX-postR,cy-postR,postR*2,postR*2,postR*0.7f,Palette.INK);
                c.fillRoundRect(rightX-postR,cy-postR,postR*2,postR*2,postR*0.7f,Palette.INK);
                c.fillCircle(rightX,cy+side*postR*2.1f,postR*0.72f,closed?Palette.GATE_RED:Palette.GATE_GREEN);
                float L=ww-postR;
                double th=Math.toRadians(ang);
                float ex=leftX+(float)Math.cos(th)*L, ey=cy+side*(float)Math.sin(th)*L;
                barStripes(c,leftX,cy,ex,ey,Math.max(5f,6f*scale));
            }
        }
    }
    private void barStripes(Canvas2D c,float x1,float y1,float x2,float y2,float sw){
        c.strokeLine(x1,y1,x2,y2,sw+2.5f,0xFF3B4046);
        c.strokeLine(x1,y1,x2,y2,sw,0xFFFFFFFF);
        int seg=5;
        for(int i=0;i<seg;i+=2){
            float f1=(float)i/seg, f2=(float)(i+1)/seg;
            c.strokeLine(x1+(x2-x1)*f1,y1+(y2-y1)*f1,x1+(x2-x1)*f2,y1+(y2-y1)*f2,sw,Palette.GATE_RED);
        }
    }
    private void drawCrash(Canvas2D c,Game g){
        if(g.state!=Game.ST_CRASH) return;
        float k=Math.min(1f,g.crashTimer/0.30f);
        float cx=sx(g.crashX), cy=sy(g.crashY);
        c.strokeCircle(cx,cy,boardSize*0.10f*(0.35f+k*0.9f),boardSize*0.012f,Palette.alpha(Palette.CRASH,0.85f*(1f-k*0.5f)));
        c.fillCircle(cx,cy,boardSize*0.035f*(0.6f+k*0.6f),Palette.alpha(Palette.CRASH,0.55f*(1f-k)));
    }

    private void drawTop(Canvas2D c,Game g){
        backChip(c);
        // pause chip
        c.fillCircle(pauseCx,pauseCy,pauseR,0xFFEDE9DF);
        float b=pauseR*0.34f;
        c.fillRoundRect(pauseCx-b*1.15f,pauseCy-b,b*0.8f,b*2f,b*0.3f,Palette.TEXT);
        c.fillRoundRect(pauseCx+b*0.35f,pauseCy-b,b*0.8f,b*2f,b*0.3f,Palette.TEXT);

        String title="المستوى "+(g.levelIndex+1);
        c.drawText(title,w*0.5f,topBarH*0.40f,h*0.030f,Palette.TEXT,1,true);
        String sub=g.level.challenge?"تحدي · "+g.level.name:g.level.name;
        c.drawText(sub,w*0.5f,topBarH*0.64f,h*0.020f,Palette.TEXT_DIM,1,false);

        // hint
        String hint=null;
        if(g.needRoutesFlash>0) hint="كل سيارة بدها طريق";
        else if(g.state==Game.ST_PLAN&&!g.level.hint.isEmpty()) hint=g.level.hint;
        if(hint!=null){
            int col=g.needRoutesFlash>0?Palette.CRASH:Palette.TEXT_DIM;
            c.drawText(hint,w*0.5f,boardTop-h*0.014f,h*0.021f,col,1,false);
        }
        // shard + par chip on the board's top corner
        float chipY=boardTop+h*0.030f;
        int got=g.shardsGot(), all=g.level.shards.length;
        if(all>0){
            float cw=h*0.105f;
            c.fillRoundRect(boardLeft+boardSize*0.5f-cw*0.5f,chipY-h*0.019f,cw,h*0.038f,h*0.019f,0xE6FFFFFF);
            diamond(c,boardLeft+boardSize*0.5f-cw*0.28f,chipY,h*0.014f,Palette.SHARD,Palette.SHARD_EDGE);
            c.drawText(got+" من "+all,boardLeft+boardSize*0.5f+cw*0.12f,chipY+h*0.009f,h*0.021f,Palette.TEXT,1,true);
        }
    }

    private void drawBottom(Canvas2D c,Game g){
        boolean playing=g.state==Game.ST_PLAY||g.state==Game.ST_CRASH||g.state==Game.ST_CLEAR;
        boolean ready=g.allHaveRoutes()&&g.state==Game.ST_PLAN;
        int bg=(playing||ready)?Palette.INK:0xFFDCD8CF;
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
        String t=playing?"إيقاف":"تشغيل";
        c.drawText(t,playCx,playCy+playR+h*0.036f,h*0.021f,Palette.TEXT_DIM,1,false);

        if(g.state==Game.ST_PLAN){
            if(g.canUndo()){
                c.fillCircle(undoCx,undoCy,btnR,0xFFEDE9DF);
                float a=btnR*0.42f;
                c.strokeLine(undoCx+a*0.7f,undoCy+a*0.25f,undoCx-a*0.75f,undoCy+a*0.25f,3.2f*scale,Palette.TEXT);
                c.fillTriangle(undoCx+a*0.7f,undoCy+a*0.25f,undoCx+a*0.05f,undoCy-a*0.45f,undoCx+a*0.05f,undoCy+a*0.95f,Palette.TEXT);
                c.drawText("تراجع",undoCx,undoCy+btnR+h*0.030f,h*0.018f,Palette.TEXT_DIM,1,false);
            }
            if(g.canClear()){
                c.fillCircle(clearCx,clearCy,btnR,0xFFEDE9DF);
                float a=btnR*0.36f;
                c.strokeLine(clearCx-a,clearCy-a,clearCx+a,clearCy+a,3.2f*scale,Palette.TEXT);
                c.strokeLine(clearCx-a,clearCy+a,clearCx+a,clearCy-a,3.2f*scale,Palette.TEXT);
                c.drawText("مسح",clearCx,clearCy+btnR+h*0.030f,h*0.018f,Palette.TEXT_DIM,1,false);
            }
        }
    }

    private void drawClearCard(Canvas2D c,Game g){
        float a=Math.min(1f,g.clearTimer/0.18f);
        c.fillRect(0,0,w,h,Palette.alpha(0xFF1B1E22,0.5f*a));
        shadow(c,cardX,cardY,cardW,cardH,boardSize*0.05f);
        c.fillRoundRect(cardX,cardY,cardW,cardH,boardSize*0.05f,Palette.CARD);
        float cx=cardX+cardW*0.5f;
        c.drawText("تم المرور",cx,cardY+cardH*0.125f,cardH*0.105f,Palette.OK,1,true);
        c.drawText("المستوى "+(g.levelIndex+1),cx,cardY+cardH*0.195f,cardH*0.050f,Palette.TEXT_DIM,1,false);

        for(int k=0;k<3;k++){
            float sxc=cx+(k-1)*cardW*0.20f;
            int col=(k<g.lastStars)?Palette.GOLD:Palette.STAR_OFF;
            star(c,sxc,cardY+cardH*0.285f,cardW*0.058f,col);
        }
        String[] names={"بدون تصادم","كل الجواهر","أسرع من الوقت"};
        boolean[] ok={g.lastNoCrash,g.lastAllShards,g.lastUnderPar};
        for(int i=0;i<3;i++){
            float my=cardY+cardH*(0.395f+i*0.085f);
            float bx=cardX+cardW*0.145f;
            c.fillCircle(bx,my,cardH*0.028f,ok[i]?Palette.alpha(Palette.OK,0.14f):0xFFF1EDE4);
            if(ok[i]) check(c,bx,my,cardH*0.030f,Palette.OK);
            else cross(c,bx,my,cardH*0.028f,0xFFBDB6A6);
            c.drawText(names[i],cardX+cardW*0.845f,my+cardH*0.018f,cardH*0.048f,ok[i]?Palette.TEXT:Palette.TEXT_DIM,2,false);
        }
        c.drawText(String.format("%.1f ثانية والوقت المطلوب %.1f",g.playTime,g.level.par),cx,cardY+cardH*0.695f,cardH*0.040f,Palette.TEXT_DIM,1,false);

        boolean last=g.levelIndex>=g.levels.length-1;
        pill(c,nextBtnCx(),nextBtnY+nextBtnH*0.5f,nextBtnW,nextBtnH,Palette.INK,0xFFFFFFFF,last?"النهاية":"التالي",cardH*0.062f);
        pill(c,mapBtnCx(),mapBtnY+mapBtnH*0.5f,mapBtnW,mapBtnH,0xFFEDE9DF,Palette.TEXT,"الخريطة",cardH*0.050f);
    }
    private void drawPause(Canvas2D c,Game g){
        c.fillRect(0,0,w,h,Palette.alpha(0xFF1B1E22,0.55f));
        c.drawText("توقّف مؤقت",w*0.5f,h*0.31f,h*0.042f,0xFFFFFFFF,1,true);
        String[] labels={"استئناف","إعادة المرحلة","الخريطة"};
        for(int i=0;i<3;i++){
            int fill=i==0?Palette.INK:0xFFEDE9DF;
            int fg=i==0?0xFFFFFFFF:Palette.TEXT;
            pill(c,w*0.5f,pauseBtnY[i]+pauseBtnH*0.5f,pauseBtnW,pauseBtnH,fill,fg,labels[i],h*0.026f);
        }
    }
}
