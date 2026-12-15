package studio.slingwake.game;

import java.util.*;
import java.nio.*;
import java.util.zip.CRC32;
import static java.lang.StrictMath.*;

final class Race {
    static final int LIMIT=2700;
    static class World {
        final double x,y,r;
        World(double x,double y,double r){this.x=x;this.y=y;this.r=r;}
    }
    World[] worlds=new World[140];
    final Random r;
    final BitSet inputs=new BitSet();
    final long seed;
    final boolean sprint;
    int tick,level,points,chain,perfect,bestChain,focus=135,delay,misses;
    double x,y,vx,vy,phase,dir=1,heading;
    boolean flying,over,down,continued,clean;
    Race(long seed,boolean sprint){
        this.seed=seed;this.sprint=sprint;
        r=new Random(seed);
        worlds[0]=new World(160,0,56);
        generate(1);phase=-1.35;orbit();
    }
    void generate(int from){
        for(int i=from;i<worlds.length;i++){
            World prev=worlds[i-1];
            double tx=i==1?218:66+r.nextInt(229);
            if(i>1 && abs(tx-prev.x)<45)tx=prev.x<180?prev.x+76:prev.x-76;
            worlds[i]=new World(tx,prev.y+(i==1?186:158+r.nextInt(65)),i<3?52:39+r.nextInt(16));
        }
    }
    World here(){return worlds[level];}
    World next(){return worlds[min(level+1,worlds.length-1)];}
    void orbit(){
        World a=here();
        x=a.x+a.r*cos(phase);y=a.y+a.r*sin(phase);
        heading=phase+dir*PI/2;
    }
    double distance(){
        double dx=next().x-x,dy=next().y-y;
        if(dx*cos(heading)+dy*sin(heading)<0)return 999;
        return abs(dx*sin(heading)-dy*cos(heading));
    }
    void respawn(){
        flying=false;phase=-1.35;dir=1;down=false;orbit();focus=135;
    }
    void revive(){if(!sprint&&over&&!continued&&level<worlds.length-1){continued=true;over=false;respawn();}}
    void step(boolean held){
        if(over)return;
        if(held)inputs.set(tick);
        tick++;
        if(delay>0){if(--delay==0)respawn();}
        else if(!flying){
            if(!held&&down){
                double speed=6.3+min(level,24)*.075;
                vx=speed*cos(heading);vy=speed*sin(heading);flying=true;
                clean=distance()<=next().r*.31;
            }else{
                double speed=.043+min(level,25)*.0009;
                if(held&&focus>0){speed*=.29;focus--;}
                phase+=dir*speed;orbit();
            }
            down=held;
        }else{
            x+=vx;y+=vy;
            World b=next();double dx=x-b.x,dy=y-b.y;
            if(dx*dx+dy*dy<=b.r*b.r){
                flying=false;down=false;level++;
                dir=dx*vy-dy*vx>0?1:-1;
                phase=atan2(dy,dx);orbit();
                chain=clean?chain+1:0;
                bestChain=max(bestChain,chain);
                points+=100+(clean?50*min(6,chain):0);
                if(clean)perfect++;
                focus=min(135,focus+(clean?95:34));
                if(level==worlds.length-5){
                    int old=worlds.length;
                    worlds=Arrays.copyOf(worlds,old*2);
                    generate(old);
                }
            }else if(x< -8||x>368||y<here().y-125||y>b.y+65){
                misses++;chain=0;
                if(sprint||level==0)delay=48;else over=true;
            }
        }
        if(sprint&&tick>=LIMIT)over=true;
    }
    // Generate a reproducible practice opponent using the same controls as a player.
    static String pacer(long seed){
        Race bot=new Race(seed,true);
        while(!bot.over){
            boolean fire=bot.down && bot.distance()<bot.next().r*.84;
            bot.step(!fire);
        }
        return bot.code();
    }
    String code(){
        byte[] keys=inputs.toByteArray();
        ByteBuffer b=ByteBuffer.allocate(12+keys.length);
        b.putLong(seed).put(keys);
        CRC32 crc=new CRC32();crc.update(b.array(),0,b.position());
        b.putInt((int)crc.getValue());
        return "SW1-"+Base64.getUrlEncoder().withoutPadding().encodeToString(b.array());
    }
    static Race decode(String s){
        if(!s.startsWith("SW1-")||s.length()>500)throw new IllegalArgumentException();
        byte[] raw=Base64.getUrlDecoder().decode(s.substring(4));
        if(raw.length<12||raw.length>350)throw new IllegalArgumentException();
        ByteBuffer b=ByteBuffer.wrap(raw);
        CRC32 crc=new CRC32();crc.update(raw,0,raw.length-4);
        if(b.getInt(raw.length-4)!=(int)crc.getValue())throw new IllegalArgumentException();
        Race ghost=new Race(b.getLong(),true);
        ghost.inputs.or(BitSet.valueOf(Arrays.copyOfRange(raw,8,raw.length-4)));
        return ghost;
    }
}
