package app.novyra.moroor;

import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;

/** Tiny synthesised impact sounds, written once into the cache. */
public final class Sfx {
    private Sfx(){}
    private static final int RATE = 44100;

    public static File ensure(Context ctx, String name){
        File f = new File(ctx.getCacheDir(), name + ".wav");
        if(f.exists() && f.length() > 44) return f;
        float[] data;
        if(name.equals("crash")) data = crash();
        else if(name.equals("clear")) data = clear();
        else if(name.equals("select")) data = select();
        else if(name.equals("play")) data = play();
        else if(name.equals("star")) data = star();
        else data = set();
        try{
            FileOutputStream out = new FileOutputStream(f);
            out.write(wav(data));
            out.close();
        }catch(Exception e){ return null; }
        return f;
    }

    private static float[] crash(){
        int n = (int)(RATE*0.45f);
        float[] s = new float[n];
        float lp = 0;
        for(int i=0;i<n;i++){
            float t = i/(float)RATE;
            float noise = (float)(Math.random()*2-1);
            lp = lp*0.72f + noise*0.28f;
            float body = (float)Math.sin(2*Math.PI*74*t) * (float)Math.exp(-t*11);
            float grit = lp * (float)Math.exp(-t*18) * 0.85f;
            s[i] = (float)Math.tanh((body*0.85f + grit) * 1.6f) * 0.9f;
        }
        return s;
    }

    private static float[] clear(){
        int n = (int)(RATE*0.42f);
        float[] s = new float[n];
        for(int i=0;i<n;i++){
            float t = i/(float)RATE;
            float v = 0;
            if(t < 0.17f) v = (float)Math.sin(2*Math.PI*784*t) * (float)Math.exp(-t*9);
            else {
                float u = t-0.17f;
                v = (float)Math.sin(2*Math.PI*1046*u) * (float)Math.exp(-u*8);
            }
            s[i] = v*0.55f;
        }
        return s;
    }

    private static float[] set(){
        int n = (int)(RATE*0.07f);
        float[] s = new float[n];
        for(int i=0;i<n;i++){
            float t = i/(float)RATE;
            s[i] = (float)Math.sin(2*Math.PI*1500*t) * (float)Math.exp(-t*55) * 0.5f;
        }
        return s;
    }

    private static float[] star(){
        int n=(int)(RATE*0.36f);
        float[] s=new float[n];
        for(int i=0;i<n;i++){
            float t=i/(float)RATE;
            float v=(float)Math.sin(2*Math.PI*1568*t)*(float)Math.exp(-t*7)*0.45f;
            v+=(float)Math.sin(2*Math.PI*2093*t)*(float)Math.exp(-t*9)*0.30f;
            v+=(float)Math.sin(2*Math.PI*2637*t)*(float)Math.exp(-t*13)*0.18f;
            s[i]=v;
        }
        return s;
    }

    private static float[] select(){
        int n=(int)(RATE*0.05f);
        float[] s=new float[n];
        for(int i=0;i<n;i++){
            float t=i/(float)RATE;
            s[i]=(float)Math.sin(2*Math.PI*920*t)*(float)Math.exp(-t*90)*0.35f;
        }
        return s;
    }

    private static float[] play(){
        int n=(int)(RATE*0.30f);
        float[] s=new float[n];
        float lp=0;
        for(int i=0;i<n;i++){
            float t=i/(float)RATE;
            float env=(float)Math.exp(-t*9);
            float noise=(float)(Math.random()*2-1);
            lp=lp*0.93f+noise*0.07f;
            float tone=(float)Math.sin(2*Math.PI*(420+520*t)*t)*0.35f;
            s[i]=(lp*0.5f+tone)*env*0.7f;
        }
        return s;
    }

    private static byte[] wav(float[] s){
        int n = s.length;
        byte[] b = new byte[44 + n*2];
        int len = n*2;
        b[0]='R'; b[1]='I'; b[2]='F'; b[3]='F';
        put32(b,4,36+len); b[8]='W'; b[9]='A'; b[10]='V'; b[11]='E';
        b[12]='f'; b[13]='m'; b[14]='t'; b[15]=' ';
        put32(b,16,16); put16(b,20,1); put16(b,22,1);
        put32(b,24,RATE); put32(b,28,RATE*2); put16(b,32,2); put16(b,34,16);
        b[36]='d'; b[37]='a'; b[38]='t'; b[39]='a';
        put32(b,40,len);
        for(int i=0;i<n;i++){
            int v = (int)(Math.max(-1f,Math.min(1f,s[i]))*32767);
            b[44+i*2] = (byte)(v & 0xFF);
            b[45+i*2] = (byte)((v >> 8) & 0xFF);
        }
        return b;
    }
    private static void put32(byte[] b,int o,int v){
        b[o]=(byte)(v&0xFF); b[o+1]=(byte)((v>>8)&0xFF); b[o+2]=(byte)((v>>16)&0xFF); b[o+3]=(byte)((v>>24)&0xFF);
    }
    private static void put16(byte[] b,int o,int v){ b[o]=(byte)(v&0xFF); b[o+1]=(byte)((v>>8)&0xFF); }
}
