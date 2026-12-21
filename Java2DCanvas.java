import app.novyra.moroor.Canvas2D;
import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayDeque;

public class Java2DCanvas implements Canvas2D {
    private final Graphics2D g;
    private final ArrayDeque<Object[]> stack = new ArrayDeque<>();
    private String fontFamily = "Noto Sans Arabic";

    public Java2DCanvas(Graphics2D g){
        this.g = g;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
    private Color col(int argb){ return new Color(argb, true); }

    public void fillRect(float x,float y,float w,float h,int c){ g.setColor(col(c)); g.fill(new Rectangle2D.Float(x,y,w,h)); }
    public void fillRoundRect(float x,float y,float w,float h,float r,int c){
        g.setColor(col(c)); float rr=Math.min(r,Math.min(w,h)*0.5f);
        g.fill(new RoundRectangle2D.Float(x,y,w,h,rr*2,rr*2));
    }
    public void strokeRoundRect(float x,float y,float w,float h,float r,float sw,int c){
        g.setColor(col(c)); float rr=Math.min(r,Math.min(w,h)*0.5f);
        g.setStroke(new BasicStroke(sw)); g.draw(new RoundRectangle2D.Float(x,y,w,h,rr*2,rr*2));
    }
    public void fillCircle(float cx,float cy,float r,int c){ g.setColor(col(c)); g.fill(new Ellipse2D.Float(cx-r,cy-r,r*2,r*2)); }
    public void strokeCircle(float cx,float cy,float r,float sw,int c){
        g.setColor(col(c)); g.setStroke(new BasicStroke(sw)); g.draw(new Ellipse2D.Float(cx-r,cy-r,r*2,r*2));
    }
    public void strokeLine(float x1,float y1,float x2,float y2,float w,int c){
        g.setColor(col(c)); g.setStroke(new BasicStroke(w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Float(x1,y1,x2,y2));
    }
    public void strokePolyline(float[] xs,float[] ys,int n,float w,int c){
        if(n<2) return;
        g.setColor(col(c)); g.setStroke(new BasicStroke(w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        Path2D.Float p=new Path2D.Float(); p.moveTo(xs[0],ys[0]);
        for(int i=1;i<n;i++) p.lineTo(xs[i],ys[i]);
        g.draw(p);
    }
    public void fillTriangle(float x1,float y1,float x2,float y2,float x3,float y3,int c){
        g.setColor(col(c));
        Path2D.Float p=new Path2D.Float(); p.moveTo(x1,y1); p.lineTo(x2,y2); p.lineTo(x3,y3); p.closePath();
        g.fill(p);
    }
    public void fillPolygon(float[] xs,float[] ys,int n,int c){
        if(n<3) return;
        g.setColor(col(c));
        Path2D.Float p=new Path2D.Float(); p.moveTo(xs[0],ys[0]);
        for(int i=1;i<n;i++) p.lineTo(xs[i],ys[i]);
        p.closePath(); g.fill(p);
    }
    public void drawText(String text,float x,float y,float size,int c,int align,boolean bold){
        g.setColor(col(c));
        g.setFont(new Font(fontFamily, bold?Font.BOLD:Font.PLAIN, Math.max(6,Math.round(size))));
        FontMetrics fm=g.getFontMetrics();
        float dx=x;
        if(align==1) dx=x-fm.stringWidth(text)*0.5f;
        else if(align==2) dx=x-fm.stringWidth(text);
        g.drawString(text, dx, y);
    }
    public void save(){ stack.push(new Object[]{g.getTransform(), g.getClip()}); }
    public void restore(){ if(!stack.isEmpty()){ Object[] st=stack.pop(); g.setTransform((AffineTransform)st[0]); g.setClip((Shape)st[1]); } }
    public void translate(float dx,float dy){ g.translate(dx,dy); }
    public void rotateDeg(float deg){ g.rotate(Math.toRadians(deg)); }
    public void clipRect(float x,float y,float w,float h){ g.clip(new Rectangle2D.Float(x,y,w,h)); }
}
