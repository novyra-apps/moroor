package app.novyra.moroor;

public interface Canvas2D {
    void fillRect(float x,float y,float w,float h,int color);
    void fillRoundRect(float x,float y,float w,float h,float r,int color);
    void strokeRoundRect(float x,float y,float w,float h,float r,float sw,int color);
    void fillCircle(float cx,float cy,float r,int color);
    void strokeCircle(float cx,float cy,float r,float sw,int color);
    void strokeLine(float x1,float y1,float x2,float y2,float w,int color);
    void strokePolyline(float[] xs,float[] ys,int n,float w,int color);
    void fillTriangle(float x1,float y1,float x2,float y2,float x3,float y3,int color);
    void fillPolygon(float[] xs,float[] ys,int n,int color);
    void drawText(String text,float x,float y,float size,int color,int align,boolean bold);
    void save();
    void restore();
    void translate(float dx,float dy);
    void rotateDeg(float deg);
    void clipRect(float x,float y,float w,float h);
}
