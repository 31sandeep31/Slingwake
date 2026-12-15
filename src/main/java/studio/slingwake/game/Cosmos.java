package studio.slingwake.game;
import android.graphics.*;
import java.util.*;
import static java.lang.Math.*;

final class Cosmos {
    static final int MINT=0xff6fffe0,WHITE=0xfff7f6ff,LILAC=0xffaaaad2,GOLD=0xffffd378,PINK=0xffff6bc4;
    final Paint p=new Paint(3);
    final Path path=new Path();
    final Bitmap[] bodies=new Bitmap[5];
    final Bitmap space;
    final int[][] palette={{0xffffed9c,0xffff724e,0xff87298c,0xff1e114b},
      {0xffcffeff,0xff39e5ed,0xff3263db,0xff261058},
      {0xffffb5fe,0xffc264fc,0xff6736d4,0xff201352},
      {0xfffeffc4,0xff8bf792,0xff079d9d,0xff1c1251},
      {0xffffe3d2,0xfffe72ae,0xffc32874,0xff301443}};
    Cosmos(){
        space=Bitmap.createBitmap(720,1680,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(space);c.scale(2,2);c.drawColor(0xff080821);
        glow(c,282,303,302,0x784630a4);glow(c,0,490,251,0x543750ae);
        glow(c,55,208,204,0x40ae337c);
        Random rng=new Random(134);
        for(int j=0;j<6000;j++){
            float x=rng.nextFloat()*400-20,y=(float)(454-.68*x+rng.nextGaussian()*44);
            dot(c,x,y,rng.nextFloat()*1.1f,0x15497fde);
        }
        for(int i=0;i<520;i++){
            float x=rng.nextFloat()*360,y=rng.nextFloat()*840,r=rng.nextFloat();
            dot(c,x,y,r*.79f,Color.argb(50+rng.nextInt(185),200,224,255));
            if(i%29==0){glow(c,x,y,9,0x804daaff);line(c,x-2,y,x+2,y,.6f,0xafffffff);line(c,x,y-3,x,y+3,.55f,0xafffffff);}
        }
        for(int i=0;i<bodies.length;i++)bodies[i]=body(i);
    }
    void fill(int color){p.setStyle(Paint.Style.FILL);p.setColor(color);}
    void dot(Canvas c,float x,float y,float r,int color){fill(color);c.drawCircle(x,y,r,p);}
    void line(Canvas c,float x,float y,float a,float b,float w,int color){
        p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(w);p.setColor(color);c.drawLine(x,y,a,b,p);
    }
    void circle(Canvas c,float x,float y,float r,float w,int color){
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w);p.setColor(color);c.drawCircle(x,y,r,p);
    }
    void glow(Canvas c,float x,float y,float r,int color){
        p.setShader(new RadialGradient(x,y,r,color,color&0xffffff,Shader.TileMode.CLAMP));
        dot(c,x,y,r,WHITE);p.setShader(null);
    }
    Bitmap body(int i){
        Bitmap b=Bitmap.createBitmap(600,600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);
        c.translate(300,300);c.scale(2.4f,2.4f);
        int[] hue=palette[i];glow(c,0,0,125,0xb0000000|(hue[1]&0xffffff));
        c.save();path.reset();path.addCircle(0,0,100,Path.Direction.CW);c.clipPath(path);
        p.setShader(new RadialGradient(-54,-65,182,hue,new float[]{0,.38f,.71f,1},Shader.TileMode.CLAMP));
        dot(c,0,0,101,WHITE);p.setShader(null);
        c.rotate(-24+i*9);
        Random rng=new Random(i+191);
        for(int k=0;k<42;k++){
            float y=rng.nextFloat()*212-110,t=rng.nextFloat()*12;
            path.reset();path.moveTo(-116,y);path.cubicTo(-45,y+36,36,y+21,120,y-3);
            path.lineTo(120,y+t);path.cubicTo(36,y+23+t,-45,y+35+t,-116,y+t);path.close();
            fill(rng.nextBoolean()?0x16ffffff:0x14180049);c.drawPath(path,p);
        }
        for(int k=0;k<260;k++)dot(c,rng.nextFloat()*200-100,rng.nextFloat()*200-100,rng.nextFloat()*1.2f,0x25ffffff);
        p.setShader(new RadialGradient(-29,-32,139,new int[]{0x00000000,0x070d053b,0xcc0b0633},new float[]{0,.62f,1},Shader.TileMode.CLAMP));
        dot(c,0,0,101,WHITE);p.setShader(null);c.restore();
        circle(c,0,0,99,1.6f,0x80facdff);
        return b;
    }
    final RectF dest=new RectF();
    void world(Canvas c,float x,float y,float r,int id){
        float s=r*1.25f;dest.set(x-s,y-s,x+s,y+s);
        fill(WHITE);c.drawBitmap(bodies[id%5],null,dest,p);
    }
    void ship(Canvas c,float x,float y,float angle,float size,int col){
        c.save();c.translate(x,y);c.rotate(angle);c.scale(size,size);
        path.reset();path.moveTo(16,0);path.lineTo(-10,-9);path.lineTo(-6,0);path.lineTo(-10,9);path.close();
        fill(col);c.drawPath(path,p);
        path.reset();path.moveTo(8,0);path.lineTo(-6,-3.3f);path.lineTo(-4,0);path.lineTo(-6,3.3f);path.close();
        fill(0xff322074);c.drawPath(path,p);
        line(c,-10,0,-17,0,2,col);c.restore();
    }
}
