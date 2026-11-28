package com.adsilence.tv;
import android.accessibilityservice.*;import android.view.accessibility.*;import android.os.*;import android.media.*;import java.util.regex.*;
public class Detector extends AccessibilityService {
 Handler h=new Handler(Looper.getMainLooper()); AudioManager am; boolean owned=false,previous=false; long start=0,last=0; int scans=0,hits=0; Pattern ad=Pattern.compile("(?i)^(advertisement|commercial break|ad\\s+\\d+\\s+of\\s+\\d+|ad\\s*[:·-]?\\s*\\d{1,2}:\\d{2})$");
 Runnable tick=new Runnable(){public void run(){scan();h.postDelayed(this,1000);}};
 protected void onServiceConnected(){am=getSystemService(AudioManager.class);h.post(tick);}
 public void onAccessibilityEvent(AccessibilityEvent e){} public void onInterrupt(){restore();} public void onDestroy(){h.removeCallbacks(tick);restore();super.onDestroy();}
 boolean match(AccessibilityNodeInfo n,int depth){if(n==null||depth>30)return false;CharSequence[] values={n.getText(),n.getContentDescription()};for(CharSequence v:values)if(v!=null&&ad.matcher(v.toString().trim()).matches())return true;for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null){boolean b=match(c,depth+1);c.recycle();if(b)return true;}}return false;}
 void restore(){if(owned&&am!=null&&am.isStreamMute(3))am.adjustStreamVolume(3,100,0);owned=false;}
 void scan(){AccessibilityNodeInfo n=getRootInActiveWindow();boolean peacock=n!=null&&"com.peacocktv.peacockandroid".contentEquals(n.getPackageName()==null?"":n.getPackageName());boolean hit=peacock&&match(n,0);if(n!=null)n.recycle();long now=SystemClock.elapsedRealtime();boolean auto=getSharedPreferences("state",0).getBoolean("auto",false);if(peacock){scans++;if(hit){hits++;last=now;}getSharedPreferences("state",0).edit().putString("log","Peacock scans: "+scans+"\nAd marker matches: "+hits+"\nLast scan matched: "+hit).apply();}if(owned&&(!auto||!peacock||now-last>3500||now-start>=90000||!am.isStreamMute(3)))restore();if(hit&&!previous&&auto&&!owned&&!am.isStreamMute(3)){am.adjustStreamVolume(3,-100,0);owned=am.isStreamMute(3);start=now;}previous=hit;}
}
