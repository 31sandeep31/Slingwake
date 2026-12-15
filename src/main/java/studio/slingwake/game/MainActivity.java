package studio.slingwake.game;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import com.google.android.gms.ads.*;
import com.google.android.gms.ads.rewarded.*;
import com.google.android.ump.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends Activity {
    Flight view;
    ConsentInformation consent;
    RewardedAd ad;
    boolean initialized,loading,visible;
    long loaded;
    String failure="";
    static final boolean TEST=BuildConfig.UNIT.startsWith("ca-app-pub-3940256099942544/");
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(0xff080822);getWindow().setNavigationBarColor(0xff080822);
        view=new Flight(this);setContentView(view);
        if(Build.VERSION.SDK_INT>=33)getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,this::back);
        consent=UserMessagingPlatform.getConsentInformation(this);
        consent.requestConsentInfoUpdate(this,new ConsentRequestParameters.Builder().build(),
            ()->UserMessagingPlatform.loadAndShowConsentFormIfRequired(this,error->prepare()),
            this::consentFailure);
    }
    void consentFailure(FormError error){failure="Privacy service unavailable";prepare();}
    void prepare(){
        if(isDestroyed()||isFinishing()||(!TEST&&!consent.canRequestAds()))return;
        if(initialized){load();return;}
        initialized=true;
        new Thread(()->MobileAds.initialize(getApplicationContext(),s->runOnUiThread(this::load))).start();
    }
    boolean ready(){return ad!=null && SystemClock.elapsedRealtime()-loaded<3300000;}
    void load(){
        if(!initialized||isDestroyed()||isFinishing()||loading||ready()||(!TEST&&!consent.canRequestAds()))return;
        loading=true;view.invalidate();
        RewardedAd.load(this,BuildConfig.UNIT,new AdRequest.Builder().build(),new RewardedAdLoadCallback(){
            public void onAdLoaded(RewardedAd value){
                android.util.Log.i("Slingwake","Rewarded loaded");loading=false;ad=value;loaded=SystemClock.elapsedRealtime();failure="";view.invalidate();
            }
            public void onAdFailedToLoad(LoadAdError e){
                loading=false;ad=null;failure="Ad unavailable";view.invalidate();
                android.util.Log.i("Slingwake","Rewarded load status "+e.getCode()+(TEST?" "+e.getMessage():""));
            }
        });
    }
    void reward(Race game){
        if(game.sprint||game.continued||!game.over||visible)return;
        if(!ready()){load();toast(loading?"Loading a video…":"No video available");return;}
        RewardedAd show=ad;ad=null;visible=true;
        AtomicBoolean earned=new AtomicBoolean(false);
        show.setFullScreenContentCallback(new FullScreenContentCallback(){
            @Override public void onAdDismissedFullScreenContent(){
                visible=false;
                if(earned.get()&&view.race==game){game.revive();view.resumeRun();}
                else toast("No reward earned");
                load();
            }
            @Override public void onAdFailedToShowFullScreenContent(AdError e){
                visible=false;toast("Video unavailable");load();
            }
        });
        show.show(this,r->{earned.set(true);android.util.Log.i("Slingwake","Reward earned");});
    }
    void privacy(){
        if(consent.getPrivacyOptionsRequirementStatus()==ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED){
            UserMessagingPlatform.showPrivacyOptionsForm(this,e->{ad=null;prepare();});
        }else toast("No additional privacy choices available");
    }
    void toast(String text){Toast.makeText(this,text,Toast.LENGTH_SHORT).show();}
    void share(){
        Intent i=new Intent(Intent.ACTION_SEND).setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT,"Beat my "+view.race.points+" in Slingwake! Open Race a ghost and paste this challenge.\n"+view.race.code()+(TEST?"":"\nhttps://play.google.com/store/apps/details?id="+getPackageName()));
        startActivity(Intent.createChooser(i,"Challenge a friend"));
    }
    void challenge(){
        EditText input=new EditText(this);
        input.setHint("SW1-…");input.setMaxLines(4);
        new AlertDialog.Builder(this).setTitle("Race a ghost").setMessage("Paste the challenge or the whole message from a friend.").setView(input)
          .setPositiveButton("Race",(d,w)->{
            try{
                String s=input.getText().toString();s=s.substring(s.indexOf("SW1-")).split("\\s+")[0];
                Race ghost=Race.decode(s);
                view.start(ghost.seed,true,s);
            }catch(IllegalArgumentException|IndexOutOfBoundsException ex){toast("Check the challenge code");}
          }).setNegativeButton("Cancel",null).show();
    }
    void back(){if(view.screen==0)finish();else view.back();}
    @android.annotation.SuppressLint("GestureBackNavigation")
    @Override public void onBackPressed(){back();}
    @Override protected void onPause(){view.pause();super.onPause();}
    @Override protected void onDestroy(){view.close();super.onDestroy();}
}
