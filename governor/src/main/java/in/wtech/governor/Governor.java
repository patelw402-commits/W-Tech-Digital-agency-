package in.wtech.governor;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Governor extends AccessibilityService {
    static Governor service;
    final Handler ui=new Handler(Looper.getMainLooper());
    int generation,steps;
    String target,task,history;
    Models model;
    LinearLayout panel; TextView message; Button approve;
    WindowManager wm;
    protected void onServiceConnected(){service=this;wm=getSystemService(WindowManager.class);}
    public void onAccessibilityEvent(AccessibilityEvent event){}
    public void onInterrupt(){stop();}
    public void onDestroy(){stop();service=null;super.onDestroy();}
    void stop(){
        generation++;ui.removeCallbacksAndMessages(null);target=null;model=null;task=null;history="";
        if(panel!=null){wm.removeViewImmediate(panel);panel=null;}
    }
    void begin(String pkg,String goal,Models selected){
        stop();target=pkg;task=goal;model=selected;steps=0;
        panel=new LinearLayout(this);panel.setOrientation(1);panel.setBackgroundColor(0xff183040);panel.setPadding(16,6,16,6);
        message=new TextView(this);message.setTextColor(-1);message.setMaxLines(5);message.setText("Agent Governor · ऐप खुल रहा है");panel.addView(message);
        LinearLayout row=new LinearLayout(this);panel.addView(row);approve=new Button(this);approve.setVisibility(View.GONE);row.addView(approve);
        Button halt=new Button(this);halt.setText("रोकें ✕");halt.setOnClickListener(v->stop());row.addView(halt);
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.TOP;wm.addView(panel,p);ui.postDelayed(this::observe,1100);
    }
    static class Screen {
        ArrayList<AccessibilityNodeInfo> nodes=new ArrayList<>();ArrayList<String> labels=new ArrayList<>();int visited;
        void walk(AccessibilityNodeInfo n,int depth){
            if(n==null||depth>36||visited++>650||nodes.size()>=130||n.isPassword())return;
            if(n.isVisibleToUser()){
                String text=n.getText()==null?"":n.getText().toString();String hint=n.getContentDescription()==null?"":n.getContentDescription().toString();
                String caps=(n.isClickable()?" Tap":"")+(n.isEditable()?" Type Enter":"")+(n.isScrollable()?" Scroll":"");
                if(!text.isEmpty()||!hint.isEmpty()||!caps.isEmpty()){
                    String label=(hint+" "+text).trim();if(label.length()>150)label=label.substring(0,150);
                    Rect rect=new Rect();n.getBoundsInScreen(rect);labels.add(nodes.size()+" "+label+" "+caps+" "+rect.toShortString());nodes.add(n);
                }
            }
            for(int i=0;i<n.getChildCount();i++)walk(n.getChild(i),depth+1);
        }
    }
    Screen screen(){
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null||!target.contentEquals(String.valueOf(root.getPackageName()))||getSystemService(KeyguardManager.class).isKeyguardLocked())return null;
        Screen s=new Screen();s.walk(root,0);return s;
    }
    void show(String text,Runnable next,String label){
        message.setText(text);approve.setVisibility(next==null?View.GONE:View.VISIBLE);
        approve.setText(label);approve.setOnClickListener(v->{approve.setVisibility(View.GONE);if(next!=null)next.run();});
    }
    void observe(){
        if(target==null)return;
        if(steps>=30){show("30 स्टेप पूरे हुए। नया काम शुरू करें।",null,"");return;}
        Screen s=screen();
        if(s==null||s.labels.isEmpty()){show("चुना हुआ ऐप खोलकर दोबारा देखें।",this::observe,"दोबारा देखें");return;}
        int current=generation;Models session=model;String goal=task,prior=history,info=new JSONArray(s.labels).toString();
        show("अगली कार्रवाई की जाँच हो रही है…",null,"");
        new Thread(()->{try{JSONObject action=session.next(goal,info,prior);ui.post(()->{if(current==generation)propose(s,action);});}
            catch(Exception e){ui.post(()->{if(current==generation)show("मॉडल से जवाब नहीं मिला · "+e.getMessage(),this::observe,"फिर कोशिश करें");});}}).start();
    }
    void propose(Screen s,JSONObject a){
        String kind=a.optString("action"),value=a.optString("text","");
        if(kind.equals("Done")||kind.equals("Stop")){show("एजेंट का जवाब · "+value,null,"");return;}
        int id=a.optInt("id",-1);
        if(!Arrays.asList("Tap","Type","Scroll","Enter").contains(kind)||id<0||id>=s.nodes.size()||value.length()>2000){show("कार्रवाई समझ नहीं आई।",this::observe,"दोबारा देखें");return;}
        String description=kind+" · "+s.labels.get(id)+(kind.equals("Type")?"\n"+value:"");
        show(description,()->{
            Screen now=screen();AccessibilityNodeInfo original=s.nodes.get(id);
            if(now==null||id>=now.nodes.size()||!original.equals(now.nodes.get(id))||!s.labels.get(id).equals(now.labels.get(id))){show("स्क्रीन बदल गई। नई कार्रवाई देखें।",this::observe,"दोबारा देखें");return;}
            AccessibilityNodeInfo n=now.nodes.get(id);
            Bundle args=new Bundle();int code;
            switch(kind){
                case "Tap":code=AccessibilityNodeInfo.ACTION_CLICK;break;
                case "Scroll":code=AccessibilityNodeInfo.ACTION_SCROLL_FORWARD;break;
                case "Enter":code=AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.getId();break;
                default:code=AccessibilityNodeInfo.ACTION_SET_TEXT;args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,value);
            }
            if(!n.performAction(code,args)){show("ऐप ने कार्रवाई स्वीकार नहीं की।",this::observe,"दोबारा देखें");return;}
            steps++;history+=description+"\n";show("स्क्रीन अपडेट हो रही है…",null,"");ui.postDelayed(this::observe,850);
        },"मंज़ूर करें");
    }
}
