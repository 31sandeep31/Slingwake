package studio.slingwake.game;
import android.graphics.*;
import android.os.*;
import java.io.*;
import static studio.slingwake.game.Cosmos.*;

public class Studio extends MainActivity {
    void save(String name,Bitmap b){
        try(FileOutputStream f=openFileOutput(name+".png",0)){
            if(!name.equals("icon"))b.setHasAlpha(false);
            b.compress(Bitmap.CompressFormat.PNG,100,f);
        }catch(IOException ex){throw new RuntimeException(ex);}
    }
    void screen(String name){
        Bitmap b=Bitmap.createBitmap(1080,1920,Bitmap.Config.ARGB_8888);
        view.lastTime=0;view.draw(new Canvas(b));save(name,b);
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        view.layout(0,0,1080,1920);
        screen("home");
        view.sound=false;view.start(1291,true,null);
        for(int i=0;i<2400;i++){
            Race g=view.race;
            view.held=!(g.down&&g.distance()<g.next().r*.27);
            view.update();
            if(g.level==0&&g.distance()<13&&!g.flying)screen("aim");
            if(g.level==3&&!g.flying&&view.flash==23)screen("jump");
            if(g.level==5&&!g.flying&&view.flash==9)screen("duel");
            if(g.level>5)break;
        }
        view.preview=1;view.mode(4);screen("hangar");
        Bitmap icon=Bitmap.createBitmap(512,512,Bitmap.Config.ARGB_8888);
        android.graphics.drawable.Drawable mark=getDrawable(R.drawable.mark);
        mark.setBounds(0,0,512,512);mark.draw(new Canvas(icon));save("icon",icon);
        Bitmap feature=Bitmap.createBitmap(1024,500,Bitmap.Config.ARGB_8888);
        Cosmos a=view.a;Canvas c=new Canvas(feature);view.c=c;
        a.fill(WHITE);c.drawBitmap(a.space,new Rect(0,440,720,980),new Rect(0,0,1024,500),a.p);
        a.world(c,748,250,166,2);
        a.world(c,885,81,34,0);
        for(int j=0;j<160;j++){
            float q=j*.017f;
            a.dot(c,720+232*(float)Math.cos(q),212+232*(float)Math.sin(q),8-j*.046f,((255-j)<<24)|0x6fffe0);
        }
        a.ship(c,952,211,-90,2,MINT);
        c.translate(121,183);c.scale(2,2);
        view.label("SLINGWAKE",0,17,40,WHITE,view.italic,Paint.Align.LEFT);
        view.label("O R B I T A L    R A C I N G",3,56,12,MINT,view.normal,Paint.Align.LEFT);
        save("feature",feature);
        finish();
    }
}
