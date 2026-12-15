package studio.slingwake.game;
import java.util.Random;
public class Checks {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        Random r=new Random(485);
        int best=0;
        for(int i=0;i<1000;i++){
            Race a=new Race(i,true);
            while(!a.over){
                boolean hold=i%2==0?r.nextInt(7)!=0:!(a.down&&a.distance()<a.next().r*.3);
                a.step(hold);
            }
            check(a.tick==2700);
            if(i%2==1)check(a.level>=7);
            Race b=Race.decode(a.code());
            while(!b.over)b.step(b.inputs.get(b.tick));
            check(a.points==b.points&&a.level==b.level&&a.x==b.x&&a.misses==b.misses);
            b.revive();check(b.over);
            best=Math.max(best,b.points);
        }
        for(int i=1;i<=200;i++){
            Race pacer=Race.decode(Race.pacer(i));
            while(!pacer.over)pacer.step(pacer.inputs.get(pacer.tick));
            check(pacer.points>0);
        }
        Race c=new Race(7,false);
        while(c.level==0)c.step(!(c.down&&c.distance()<14));
        c.step(true);while(!c.over)c.step(false);
        c.revive();check(!c.over&&c.continued);
        c.step(true);while(!c.over)c.step(false);
        c.revive();check(c.over);
        for(String code:new String[]{"SW1-a","SW1-abcdefghijklmnop","x",c.code()+"!"}){
            try{Race.decode(code);throw new AssertionError();}catch(IllegalArgumentException expected){}
        }
        System.out.println("1000 replay matches, sprint and revive restrictions, malformed input OK. Top score "+best);
    }
}
