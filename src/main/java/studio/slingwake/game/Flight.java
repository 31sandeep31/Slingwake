package studio.slingwake.game;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.os.*;
import android.media.*;
import java.time.*;
import java.util.*;
import static java.lang.Math.*;
import static studio.slingwake.game.Cosmos.*;

final class Flight extends View {
    final MainActivity app;
    final Cosmos a=new Cosmos();
    final SharedPreferences prefs;
    final Typeface face=Typeface.create("sans-serif-black",Typeface.NORMAL), italic=Typeface.create("sans-serif-black",Typeface.ITALIC),normal=Typeface.create("sans-serif-medium",Typeface.NORMAL);
    final RectF bounds=new RectF();
    final int ink=0xff100e2f;
    final int[] paint={MINT,GOLD,PINK,0xff9ddaff,0xffc09aff};
    final int[] needed={0,10,30,70,150};
    final String[] skins={"Ion","Solar","Flare","Frost","Nova"};
    final float[] tx=new float[32],ty=new float[32];
    final int[] hits=new int[12];
    final RectF[] regions=new RectF[12];
    int count,pressed=-1,screen=0,skin,top,bot,left,right,tip,flash,trail,head,record,prior,preview;
    boolean sound,held,tapped;
    long lastTime,acc,now;
    float s,h,offset,cam;
    Race race,ghost;
    String rival,opponent;
    Canvas c;
    ToneGenerator tones;
    Flight(Context m){
        super(m);app=(MainActivity)m;prefs=m.getSharedPreferences("pilots",0);
        skin=prefs.getInt("skin",0);sound=prefs.getBoolean("sound",true);
        for(int i=0;i<regions.length;i++)regions[i]=new RectF();
        setOnApplyWindowInsetsListener((v,t)->{
            top=t.getSystemWindowInsetTop();bot=t.getSystemWindowInsetBottom();
            left=t.getSystemWindowInsetLeft();right=t.getSystemWindowInsetRight();invalidate();return t;
        });
    }
    void beep(int tone){
        if(!sound)return;
        try{
            if(tones==null)tones=new ToneGenerator(AudioManager.STREAM_MUSIC,22);
            tones.startTone(tone,85);
        }catch(RuntimeException ex){sound=false;}
    }
    void close(){if(tones!=null)tones.release();}
    void mode(int i){
        screen=i;held=tapped=false;pressed=-1;count=0;lastTime=0;acc=0;
        setKeepScreenOn(i==1);invalidate();
    }
    void pause(){if(screen==1)mode(2);}
    void back(){if(screen==1)pause();else if(screen==2)resumeRun();else mode(0);}
    void resumeRun(){trail=0;mode(1);}
    long today(){return LocalDate.now(ZoneOffset.UTC).toEpochDay();}
    void start(long seed,boolean sprint,String code){
        race=new Race(seed,sprint);rival=code;
        opponent=code==null?"PACER":code.equals(prefs.getString("ghost"+seed,null))?"BEST":"RIVAL";
        ghost=!sprint?null:Race.decode(code==null?Race.pacer(seed):code);
        prior=prefs.getInt(sprint?"best"+seed:"best",0);
        record=0;cam=0;flash=tip=0;trail=0;mode(1);
        if(!sprint)app.load();
    }
    void daily(){long seed=today();start(seed,true,prefs.getString("ghost"+seed,null));}
    void finishRace(){
        mode(3);
        String key=race.sprint?"best"+race.seed:"best";
        record=max(prior,race.points);
        SharedPreferences.Editor edit=prefs.edit().putInt(key,record);
        if(race.sprint&&race.points>prior)edit.putString("ghost"+race.seed,race.code());
        edit.apply();
        beep(ToneGenerator.TONE_PROP_NACK);
    }
    void update(){
        int old=race.level,miss=race.misses,delay=race.delay;
        race.step(held||tapped);tapped=false;
        if(ghost!=null)ghost.step(ghost.inputs.get(ghost.tick));
        if(flash>0)flash--;
        if(tip>0)tip--;
        if(old!=race.level){
            flash=37;beep(race.clean?ToneGenerator.TONE_PROP_ACK:ToneGenerator.TONE_PROP_BEEP);
            int total=prefs.getInt("jumps",0)+1;
            prefs.edit().putInt("jumps",total).apply();
            for(int n:needed)if(n==total)app.toast("New ship color in Hangar");
        }
        if(miss!=race.misses)beep(ToneGenerator.TONE_PROP_NACK);
        if(delay>0)trail=0;
        tx[head]=(float)race.x;ty[head]=(float)race.y;head=(head+1)%32;trail=min(32,trail+1);
        cam+=((float)race.here().y-cam)*.115f;
        if(race.over)finishRace();
    }
    void label(String str,float x,float y,float size,int col,Typeface f,Paint.Align align){
        Paint p=a.p;a.fill(col);p.setTextAlign(align);p.setTextSize(size);p.setTypeface(f);
        c.drawText(str,x,y-(p.ascent()+p.descent())*.5f,p);
    }
    void mid(String str,float y,float size,int col){label(str,180,y,size,col,face,Paint.Align.CENTER);}
    void small(String str,float y,float size,int col){label(str,180,y,size,col,normal,Paint.Align.CENTER);}
    void box(float x,float y,float w,float height,float r,int col){
        a.fill(col);c.drawRoundRect(x,y,x+w,y+height,r,r,a.p);
    }
    void hit(int id,float x,float y,float w,float height){
        hits[count]=id;regions[count++].set(x,y,x+w,y+height);
        if(pressed==id)box(x,y,w,height,15,0x33ffffff);
    }
    void button(int id,String str,float y,int color){
        box(29,y-23,302,50,16,0x80000010);
        box(29,y-25,302,49,16,color==0?0xff28254e:color);
        mid(str,y,16,color==0?WHITE:ink);
        hit(id,29,y-25,302,50);
    }
    void textButton(int id,String str,float x,float y){
        label(str,x,y,14,WHITE,normal,Paint.Align.CENTER);hit(id,x-53,y-23,106,46);
    }
    void title(String str,float y,float size){
        label(str,179,y+3,size,0xff7341de,italic,Paint.Align.CENTER);
        label(str,180,y,size,WHITE,italic,Paint.Align.CENTER);
    }
    void menu(){
        float cy=(h-208)*.55f+3;
        textButton(7,"Hangar",57,32);textButton(8,"How to play",301,32);
        title("SLINGWAKE",89,47);
        small("O R B I T A L    R A C I N G",127,11,MINT);
        float r=min(94,(h-370)*.275f);
        a.world(c,180,cy,r,2);
        c.save();c.translate(180,cy);c.rotate(-23);
        float rx=r*1.61f,ry=r*.65f;
        float angle=now*.0014f;
        for(int k=0;k<150;k++){
            float q=angle-k*.042f;
            float x=rx*(float)cos(q),y=ry*(float)sin(q);
            if(y<0&&x*x+y*y<r*r)continue;
            int color=(paint[skin]&0xffffff)|((int)(255*pow(1-k/150f,3))<<24);
            a.dot(c,x,y,3.3f-k*.018f,color);
        }
        float x=rx*(float)cos(angle),y=ry*(float)sin(angle);
        if(y>=0||x*x+y*y>=r*r)a.ship(c,x,y,(float)toDegrees(atan2(ry*cos(angle),-rx*sin(angle))),1.07f,paint[skin]);
        c.restore();
        a.world(c,39,cy-68,15,0);a.world(c,313,cy+61,24,1);
        small("BEST   "+prefs.getInt("best",0)+"      /      TODAY   "+prefs.getInt("best"+today(),0),h-245,13,LILAC);
        button(1,"Endless flight",h-196,MINT);
        button(2,"Daily sprint    /    45s",h-135,GOLD);
        button(3,"Race a ghost",h-74,0);
        textButton(9,sound?"Sound on":"Sound off",81,h-24);
        textButton(10,"Privacy",279,h-24);
    }
    float sy(double y){return h*.65f+cam-(float)y;}
    void course(){
        int col=paint[skin];
        for(int i=max(0,race.level-1);i<min(race.level+5,race.worlds.length);i++){
            Race.World w=race.worlds[i];float x=(float)w.x,y=sy(w.y),r=(float)w.r;
            if(y< -80||y>h+80)continue;
            boolean target=i==race.level+1;
            a.circle(c,x,y,r,target?1.6f:1,target?0xbb79ffe8:0x667d89d0);
            if(target){
                float pulse=(race.tick%75)/75f;
                a.circle(c,x,y,r+pulse*12,1,((int)((1-pulse)*125)<<24)|0x70ffe8);
            }
            a.world(c,x,y,r*.65f,i);
            if(target){
                a.circle(c,x,y,r*.31f,1.25f,0xddfff9ce);
                a.dot(c,x,y,3,WHITE);
            }
        }
        if(ghost!=null&&ghost.delay==0&&hypot(ghost.x-race.x,ghost.y-race.y)>16){
            float gy=sy(ghost.y);
            if(gy<95||gy>h-60)label(opponent+" "+(gy<95?"↑":"↓"),310,gy<95?110:h-77,11,PINK,face,Paint.Align.CENTER);
            else{
                a.ship(c,(float)ghost.x,gy,(float)-toDegrees(ghost.heading),.88f,PINK);
                label(opponent,(float)ghost.x,gy+21,10,PINK,face,Paint.Align.CENTER);
            }
        }
        for(int j=1;j<trail;j++){
            int u=(head-j+32)%32,v=(u+31)%32;
            a.line(c,tx[u],sy(ty[u]),tx[v],sy(ty[v]),5-j*.145f,(col&0xffffff)|((235-j*7)<<24));
        }
        float x=(float)race.x,y=sy(race.y);
        if(!race.flying&&race.delay==0&&!race.over){
            boolean aligned=race.distance()<race.next().r;
            boolean core=race.distance()<race.next().r*.31;
            int aim=core?GOLD:aligned?MINT:0x9ab7bfec;
            float len=held||race.level==0?239:99;
            for(int k=24;k<len;k+=10){
                float xx=x+k*(float)cos(race.heading),yy=y-k*(float)sin(race.heading);
                if(yy<93||yy>h-115)break;
                if(hypot(xx-race.next().x,yy-sy(race.next().y))<race.next().r*.31)break;
                a.dot(c,xx,yy,aligned?2.1f:1.35f,aim);
            }
            if(aligned)mid(core?"BULLSEYE":held?"RELEASE":"TAP",h-101,15,aim);
        }
        if(race.delay==0)a.ship(c,x,y,(float)-toDegrees(race.heading),.86f,col);
        else mid(race.level==0&&!race.sprint?"TRY AGAIN":"MISSED",h*.48f,24,PINK);
        if(flash>0){
            float u=1-flash/37f;
            float wx=(float)race.here().x,wy=sy(race.here().y);
            for(int j=0;j<26;j++){
                double q=j*2.4;
                float rad=(float)race.here().r+u*(25+j%5*12);
                a.dot(c,wx+rad*(float)cos(q),wy+rad*(float)sin(q),2.7f*(1-u),j%2==0?GOLD:col);
            }
            mid(race.clean?"PERFECT   ×"+race.chain:" +100",h*.37f-20*u,20,race.clean?GOLD:WHITE);
        }
        box(0,0,360,84,0,0xef0b0a25);
        label(""+race.points,19,34,29,WHITE,face,Paint.Align.LEFT);
        label(ghost==null?"SCORE":opponent+"  "+ghost.points,20,64,12,ghost==null?LILAC:PINK,normal,Paint.Align.LEFT);
        mid(race.sprint?((Race.LIMIT-race.tick+59)/60)+"s":"∞",35,25,GOLD);
        small("ORBIT  "+(race.level+1),64,11,LILAC);
        box(291,14,49,52,15,0xff29264d);box(309,31,4,18,2,WHITE);box(319,31,4,18,2,WHITE);
        hit(4,287,8,60,65);
        box(45,h-67,270,6,3,0xff353557);
        box(45,h-67,race.focus*2,6,3,col);
        small(race.delay>0?"Wait for a green line":race.flying?"IN FLIGHT":held?"RELEASE TO LAUNCH":"Hold to slow time  •  Release to fly",h-34,14,WHITE);
    }
    void results(){
        float y=h*.38f;
        a.world(c,357,77,84,1);a.world(c,13,h-97,95,0);
        title(race.sprint?"TIME UP":"DRIFTED OUT",y-147,34);
        mid(""+race.points,y-65,70,WHITE);
        String message=race.sprint&&ghost!=null?(race.points>ghost.points?"YOU WON":race.points==ghost.points?"TIE":opponent+" WON")+"   /   "+ghost.points:
            race.points>prior?"PERSONAL BEST":"BEST   "+record;
        mid(message,y-6,16,GOLD);
        small(race.level+" jumps     •     "+race.perfect+" perfect     •     "+race.bestChain+" best chain",y+32,14,WHITE);
        if(race.sprint){
            button(6,"Share ghost challenge",y+101,GOLD);
            small("Course best   "+record+"    /    "+(race.points>=2500?"Gold":race.points>=1400?"Silver":race.points>=600?"Bronze":"600 for bronze"),y+145,14,LILAC);
        }
        else if(!race.continued&&race.level<race.worlds.length-1){
            button(5,app.ready()?"Watch video   /   1 revive":app.loading?"Loading revive video…":"Retry loading video",y+101,0);
            small(MainActivity.TEST?"Test ad  •  Optional":"Optional  •  Once per flight",y+143,12,LILAC);
        }else small("Revive used",y+102,14,LILAC);
        button(11,"Fly again",y+199,MINT);textButton(0,"Home",180,y+260);
    }
    void details(){
        float y=h*.5f;
        title(screen==4?"HANGAR":screen==5?"FLIGHT SCHOOL":"PRIVACY",y-225,33);
        if(screen==4){
            int total=prefs.getInt("jumps",0);
            a.world(c,180,y-70,78,preview);
            a.ship(c,180,y-70,-32,2.4f,paint[preview]);
            for(int i=0;i<5;i++){
                a.dot(c,64+i*58,y+53,15,paint[i]);
                if(i==preview)a.circle(c,64+i*58,y+53,20,2,WHITE);
                hit(20+i,39+i*58,y+28,50,50);
            }
            mid(skins[preview],y+111,22,WHITE);
            small(total>=needed[preview]?"Equipped  •  "+total+" lifetime jumps":"Unlock in "+(needed[preview]-total)+" jumps",y+147,15,LILAC);
        }else{
            String[] lines=screen==5?new String[]{"Hold anywhere to slow your orbit.","Release when the dots meet the next ring.","Aim through its center for a perfect jump.","","Chain perfect jumps to grow your bonus","and refill the slow-motion meter.","","After orbit 1 a miss ends Endless. In sprint,","you have 45 seconds and free respawns.","Everyone gets the same course each UTC day.","","Share your sprint to race a friend’s ghost."}:
            new String[]{"Scores and ship colors stay on this device.","Clear app storage to erase them.","","Shared codes include the course and inputs.","You decide whether to share a replay.","","Google Mobile Ads can process identifiers,","IP address, interactions and diagnostics","for ads, measurement and fraud prevention.","Google privacy policy  ↗"};
            for(int i=0;i<lines.length;i++)small(lines[i],y-159+i*28,14.5f,i%3==0?MINT:WHITE);
            if(screen==6){hit(14,64,y+72,230,45);button(13,"Ad privacy choices",y+157,0);}
        }
        button(0,"Back home",y+239,MINT);
    }
    @Override protected void onDraw(Canvas canvas){
        c=canvas;count=0;now=SystemClock.uptimeMillis();
        c.drawColor(0xff080821);
        int w=getWidth()-left-right,height=getHeight()-top-bot;
        if(w<=0||height<=0)return;
        s=min(w/360f,height/620f);h=min(840,height/s);offset=left+(w-360*s)*.5f;
        c.save();c.translate(offset,top+(height-h*s)*.5f);c.scale(s,s);c.clipRect(0,0,360,h);
        bounds.set(0,0,360,840);a.fill(WHITE);c.drawBitmap(a.space,null,bounds,a.p);
        if(screen==1){
            if(lastTime!=0)acc+=min(250L,now-lastTime)*60;
            lastTime=now;
            while(acc>=1000&&screen==1){acc-=1000;update();}
        }
        if(screen==0)menu();
        else if(screen==1)course();
        else if(screen==2){title("PAUSED",h/2-90,36);button(12,"Resume",h/2,MINT);button(0,"Leave flight",h/2+69,0);}
        else if(screen==3)results();
        else details();
        c.restore();
        if(screen==1)postInvalidateOnAnimation();
        if(screen==0)postInvalidateDelayed(32);
    }
    void action(int id){
        switch(id){
            case 0:mode(0);break;
            case 1:start(System.nanoTime(),false,null);break;
            case 2:daily();break;
            case 3:app.challenge();break;
            case 4:pause();break;
            case 5:app.reward(race);break;
            case 6:app.share();break;
            case 7:preview=skin;mode(4);break;
            case 8:mode(5);break;
            case 9:sound=!sound;prefs.edit().putBoolean("sound",sound).apply();beep(ToneGenerator.TONE_PROP_BEEP);break;
            case 10:mode(6);break;
            case 11:start(race.seed,race.sprint,rival);break;
            case 12:resumeRun();break;
            case 13:app.privacy();break;
            case 14:
                try{app.startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://policies.google.com/privacy")));}
                catch(ActivityNotFoundException ex){app.toast("policies.google.com/privacy");}break;
            default:if(id>=20){
                preview=id-20;
                if(needed[preview]<=prefs.getInt("jumps",0)){skin=preview;prefs.edit().putInt("skin",skin).apply();}
            }
        }
    }
    int pick(MotionEvent e){
        float x=(e.getX()-offset)/s,y=(e.getY()-top-(getHeight()-top-bot-h*s)*.5f)/s;
        for(int i=0;i<count;i++)if(regions[i].contains(x,y))return hits[i];
        return -1;
    }
    @Override public boolean performClick(){super.performClick();if(pressed>=0)action(pressed);return true;}
    @Override public boolean onTouchEvent(MotionEvent e){
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                pressed=pick(e);
                if(pressed<0&&screen==1){held=true;tapped=true;}
                invalidate();break;
            case MotionEvent.ACTION_UP:
                held=false;
                if(pressed>=0&&pick(e)==pressed)performClick();
                pressed=-1;invalidate();break;
            case MotionEvent.ACTION_CANCEL:held=false;pressed=-1;pause();break;
        }
        return true;
    }
}
