package app.novyra.moroor;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

public class AndroidCanvas implements Canvas2D {
    private final Canvas c;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final Path path = new Path();

    public AndroidCanvas(Canvas canvas){
        this.c = canvas;
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
    }

    public void fillRect(float x,float y,float w,float h,int color){
        p.setStyle(Paint.Style.FILL); p.setColor(color);
        c.drawRect(x,y,x+w,y+h,p);
    }
    public void fillRoundRect(float x,float y,float w,float h,float rad,int color){
        p.setStyle(Paint.Style.FILL); p.setColor(color);
        r.set(x,y,x+w,y+h);
        c.drawRoundRect(r,rad,rad,p);
    }
    public void strokeRoundRect(float x,float y,float w,float h,float rad,float sw,int color){
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(sw); p.setColor(color);
        r.set(x+sw*0.5f,y+sw*0.5f,x+w-sw*0.5f,y+h-sw*0.5f);
        c.drawRoundRect(r,rad,rad,p);
    }
    public void fillCircle(float cx,float cy,float rad,int color){
        p.setStyle(Paint.Style.FILL); p.setColor(color);
        c.drawCircle(cx,cy,rad,p);
    }
    public void strokeCircle(float cx,float cy,float rad,float sw,int color){
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(sw); p.setColor(color);
        c.drawCircle(cx,cy,rad,p);
    }
    public void strokeLine(float x1,float y1,float x2,float y2,float w,int color){
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(w); p.setColor(color);
        c.drawLine(x1,y1,x2,y2,p);
    }
    public void strokePolyline(float[] xs,float[] ys,int n,float w,int color){
        if(n<2) return;
        path.reset();
        path.moveTo(xs[0],ys[0]);
        for(int i=1;i<n;i++) path.lineTo(xs[i],ys[i]);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(w); p.setColor(color);
        c.drawPath(path,p);
    }
    public void fillTriangle(float x1,float y1,float x2,float y2,float x3,float y3,int color){
        path.reset();
        path.moveTo(x1,y1); path.lineTo(x2,y2); path.lineTo(x3,y3); path.close();
        p.setStyle(Paint.Style.FILL); p.setColor(color);
        c.drawPath(path,p);
    }
    public void fillPolygon(float[] xs,float[] ys,int n,int color){
        if(n<3) return;
        path.reset();
        path.moveTo(xs[0],ys[0]);
        for(int i=1;i<n;i++) path.lineTo(xs[i],ys[i]);
        path.close();
        p.setStyle(Paint.Style.FILL); p.setColor(color);
        c.drawPath(path,p);
    }
    public void drawText(String text,float x,float y,float size,int color,int align,boolean bold){
        p.setStyle(Paint.Style.FILL); p.setColor(color); p.setTextSize(size);
        p.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
        p.setTextAlign(align==1?Paint.Align.CENTER:(align==2?Paint.Align.RIGHT:Paint.Align.LEFT));
        c.drawText(text,x,y,p);
    }
    public void save(){ c.save(); }
    public void restore(){ c.restore(); }
    public void translate(float dx,float dy){ c.translate(dx,dy); }
    public void rotateDeg(float deg){ c.rotate(deg); }
    public void clipRect(float x,float y,float w,float h){ c.clipRect(x,y,x+w,y+h); }
}
