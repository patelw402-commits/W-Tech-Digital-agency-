package in.wtech.governor;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import com.google.android.gms.auth.api.identity.*;
import com.google.android.gms.common.api.Scope;
import org.json.JSONObject;
import java.util.*;

public class Main extends Activity {
    LinearLayout page; TextView status; EditText project,task; Spinner apps;
    final ArrayList<String> packages=new ArrayList<>();
    Models active; int attempt;
    void label(String s,int size){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setPadding(0,15,0,7);page.addView(v);}
    Button button(String s,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setOnClickListener(v->action.run());page.addView(b);return b;}
    public void onCreate(Bundle b){
        super.onCreate(b); ScrollView scroll=new ScrollView(this);page=new LinearLayout(this);page.setOrientation(1);page.setPadding(32,36,32,48);scroll.addView(page);setContentView(scroll);
        label("Agent Governor",30);label("अपना AI खाता चुनें",18);
        button("Continue with ChatGPT",()->connect(false,null));
        project=new EditText(this);project.setSingleLine();project.setHint("Gemini · Google Cloud Project ID");project.setText(getPreferences(0).getString("project",""));page.addView(project);
        button("Google से Gemini जोड़ें",this::google);
        status=new TextView(this);status.setPadding(8,12,8,12);status.setText("खाता चुनें");page.addView(status);
        button("खाता डिस्कनेक्ट करें",()->{attempt++;active=null;if(Governor.service!=null)Governor.service.stop();getSharedPreferences("registration",0).edit().remove("client").remove("subject").apply();status.setText("खाता डिस्कनेक्ट हुआ");});
        label("किस ऐप में काम करना है?",18);apps=new Spinner(this);page.addView(apps);
        ArrayList<String> names=new ArrayList<>();TreeMap<String,String> sorted=new TreeMap<>();JSONObject aliases;
        try{aliases=new JSONObject(Models.read(getAssets().open("apps.json")));}catch(Exception e){aliases=new JSONObject();}
        Iterator<String> keys=aliases.keys();HashMap<String,String> catalog=new HashMap<>();while(keys.hasNext()){String key=keys.next();catalog.put(aliases.optString(key),key);}
        Intent query=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for(ResolveInfo info:getPackageManager().queryIntentActivities(query,0)){
            String pkg=info.activityInfo.packageName;if(pkg.equals(getPackageName()))continue;
            String name=String.valueOf(info.loadLabel(getPackageManager()));if(name.equals(pkg))name=catalog.getOrDefault(pkg,name);
            sorted.put(name+" · "+pkg,pkg);
        }
        names.addAll(sorted.keySet());packages.addAll(sorted.values());apps.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));
        int youtube=packages.indexOf("com.google.android.youtube");if(youtube>=0)apps.setSelection(youtube);
        task=new EditText(this);task.setHint("जैसे – Round2Hell का सबसे नया वीडियो चलाओ");page.addView(task);
        button("फोन कंट्रोल की अनुमति खोलें",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        button("काम शुरू करें",this::start);
    }
    interface Login {Models run()throws Exception;}
    void connect(boolean google,String token){
        int version=++attempt;active=null;String p=project.getText().toString().trim();status.setText("कनेक्ट हो रहा है…");
        Login action=google?()->Models.connect(true,token,p):()->ChatLogin.signIn(this);
        new Thread(()->{try{Models m=action.run();runOnUiThread(()->{if(version==attempt&&!isDestroyed()){active=m;status.setText("जुड़ा है · "+m.model);}});}
            catch(Exception e){runOnUiThread(()->{if(version==attempt)status.setText("लॉगिन पूरा नहीं हुआ · "+e.getMessage());});}}).start();
    }
    void google(){
        String p=project.getText().toString().trim();if(!p.matches("[a-z][a-z0-9-]{4,28}[a-z0-9]")){status.setText("Google Cloud का Project ID भरें");return;}
        getPreferences(0).edit().putString("project",p).apply();active=null;attempt++;
        AuthorizationRequest request=AuthorizationRequest.builder().setRequestedScopes(Collections.singletonList(new Scope("https://www.googleapis.com/auth/cloud-platform"))).build();
        Identity.getAuthorizationClient(this).authorize(request).addOnSuccessListener(r->{try{
            if(r.hasResolution())startIntentSenderForResult(r.getPendingIntent().getIntentSender(),41,null,0,0,0);
            else connect(true,r.getAccessToken());
        }catch(Exception e){status.setText(e.getMessage());}}).addOnFailureListener(e->status.setText("Google OAuth · "+e.getMessage()));
    }
    protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==41&&result==RESULT_OK)try{
        connect(true,Identity.getAuthorizationClient(this).getAuthorizationResultFromIntent(data).getAccessToken());
    }catch(Exception e){status.setText(e.getMessage());}}
    void start(){
        Governor service=Governor.service;
        if(active==null||service==null||packages.isEmpty()||task.getText().toString().trim().isEmpty()){status.setText("खाता, Accessibility अनुमति, ऐप और कमांड चुनें");return;}
        String pkg=packages.get(apps.getSelectedItemPosition()),goal=task.getText().toString().trim(); Models selected=active;
        new AlertDialog.Builder(this).setTitle("इस काम की मंज़ूरी दें?").setMessage(pkg+"\n"+goal+"\n\nचुने हुए ऐप के स्क्रीन लेबल और आपकी कमांड "+(selected.google?"Google Gemini":"OpenAI")+" को भेजे जाएँगे। हर कार्रवाई पर आपकी मंज़ूरी लगेगी।")
            .setNegativeButton("रद्द",null).setPositiveButton("ऐप खोलें",(d,w)->{Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);if(launch!=null){startActivity(launch);service.begin(pkg,goal,selected);}}).show();
    }
}
