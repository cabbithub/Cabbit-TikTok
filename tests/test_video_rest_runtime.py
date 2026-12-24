"""Run the video-break logic: local settings, triggers, fallback and HD link."""
import pathlib
import shutil
import subprocess
import tempfile
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]

STUBS = {
    "android/content/SharedPreferences.java": """package android.content;
public interface SharedPreferences {
 java.util.Map<String,?> getAll();String getString(String k,String d);boolean getBoolean(String k,boolean d);
 int getInt(String k,int d);long getLong(String k,long d);boolean contains(String k);Editor edit();
 interface Editor {Editor putString(String k,String v);Editor putBoolean(String k,boolean v);
  Editor putInt(String k,int v);Editor putLong(String k,long v);void apply();}
}""",
    "android/content/Context.java": """package android.content;
public class Context {
 public static int MODE_PRIVATE=0;public java.util.Map<String,Memory> stores=new java.util.HashMap<>();
 public SharedPreferences getSharedPreferences(String n,int m){Memory p=stores.get(n);if(p==null){p=new Memory();stores.put(n,p);}return p;}
 public android.content.res.Resources getResources(){return new android.content.res.Resources();}
 public android.content.res.AssetManager getAssets(){return new android.content.res.AssetManager();}
 public void startActivity(Intent i){}
 public String getPackageName(){return "test";}
 public static class Memory implements SharedPreferences {
  public java.util.Map<String,Object> values=new java.util.HashMap<>();
  public java.util.Map<String,?> getAll(){return new java.util.HashMap<>(values);}
  public String getString(String k,String d){return values.containsKey(k)?(String)values.get(k):d;}
  public boolean getBoolean(String k,boolean d){return values.containsKey(k)?(Boolean)values.get(k):d;}
  public int getInt(String k,int d){return values.containsKey(k)?(Integer)values.get(k):d;}
  public long getLong(String k,long d){return values.containsKey(k)?(Long)values.get(k):d;}
  public boolean contains(String k){return values.containsKey(k);}
  public Editor edit(){return new Editor(){java.util.Map<String,Object> writes=new java.util.HashMap<>();
   public Editor putString(String k,String v){writes.put(k,v);return this;}
   public Editor putBoolean(String k,boolean v){writes.put(k,v);return this;}
   public Editor putInt(String k,int v){writes.put(k,v);return this;}
   public Editor putLong(String k,long v){writes.put(k,v);return this;}
   public void apply(){for(java.util.Map.Entry<String,Object> e:writes.entrySet())values.put(e.getKey(),e.getValue());}};}
 }
}""",
    "android/content/res/Resources.java": """package android.content.res;
public class Resources {public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}}""",
    "android/util/DisplayMetrics.java": "package android.util;public class DisplayMetrics{public float density=1;}",
    "android/util/TypedValue.java": "package android.util;public class TypedValue{public static final int COMPLEX_UNIT_PX=0,COMPLEX_UNIT_SP=2;}",
    "android/content/res/AssetFileDescriptor.java": """package android.content.res;
public class AssetFileDescriptor {public java.io.FileDescriptor getFileDescriptor(){return new java.io.FileDescriptor();}
 public long getStartOffset(){return 0;}public long getLength(){return 10;}public void close(){}}""",
    "android/content/res/AssetManager.java": """package android.content.res;
public class AssetManager {
 public AssetFileDescriptor openFd(String n)throws java.io.IOException{return new AssetFileDescriptor();}
 public java.io.InputStream open(String n)throws java.io.IOException{return new java.io.ByteArrayInputStream(new byte[]{1,2,3});}
}""",
    "android/app/Activity.java": """package android.app;
public class Activity extends android.content.Context {
 public boolean finishing;public String started;public boolean isFinishing(){return finishing;}
 public android.content.res.AssetManager getAssets(){return new android.content.res.AssetManager();}
 public void startActivity(android.content.Intent i){started=String.valueOf(i.uri);}
}""",
    "android/app/Dialog.java": """package android.app;
public class Dialog {
 public static Dialog last;public boolean shown,dismissed;public Object content;public Object key;
 public Dialog(android.content.Context c,int theme){}
 public void requestWindowFeature(int f){}public void setCancelable(boolean b){}public void setCanceledOnTouchOutside(boolean b){}
 public void setContentView(Object v){content=v;}public void setOnKeyListener(android.content.DialogInterface.OnKeyListener k){key=k;}
 public void show(){shown=true;last=this;}public void dismiss(){dismissed=true;shown=false;}public boolean isShowing(){return shown;}
 public android.view.Window getWindow(){return new android.view.Window();}
}""",
    "android/R.java": "package android;public class R{public static class style{public static int Theme_Black_NoTitleBar_Fullscreen=1;}}",
    "android/content/DialogInterface.java": """package android.content;
public interface DialogInterface {
 interface OnKeyListener{boolean onKey(DialogInterface d,int keyCode,android.view.KeyEvent event);}
}""",
    "android/content/Intent.java": """package android.content;
public class Intent {public static String ACTION_VIEW="view";public static int FLAG_ACTIVITY_NEW_TASK=1;
 public android.net.Uri uri;public Intent(String a,android.net.Uri u){uri=u;}public Intent addFlags(int f){return this;}}""",
    "android/net/Uri.java": """package android.net;
public class Uri {public String s;private Uri(String s){this.s=s;}public static Uri parse(String s){return new Uri(s);}public String toString(){return s;}}""",
    "android/graphics/Bitmap.java": "package android.graphics;public class Bitmap{}",
    "android/graphics/BitmapFactory.java": "package android.graphics;public class BitmapFactory{public static Bitmap decodeStream(java.io.InputStream i){return new Bitmap();}}",
    "android/graphics/Typeface.java": "package android.graphics;public class Typeface{public static int NORMAL=0;public static Typeface create(String s,int n){return new Typeface();}}",
    "android/graphics/drawable/Drawable.java": "package android.graphics.drawable;public class Drawable{}",
    "android/graphics/drawable/ColorDrawable.java": "package android.graphics.drawable;public class ColorDrawable extends Drawable{public ColorDrawable(int c){}}",
    "android/graphics/drawable/GradientDrawable.java": "package android.graphics.drawable;public class GradientDrawable extends Drawable{public void setColor(int c){}public void setCornerRadius(float r){}}",
    "android/media/MediaPlayer.java": """package android.media;
public class MediaPlayer {
 public static final int VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING=1;public static boolean fail;public static int prepared,started;
 public interface OnPreparedListener{void onPrepared(MediaPlayer mp);}
 public interface OnErrorListener{boolean onError(MediaPlayer mp,int what,int extra);}
 public void setDataSource(java.io.FileDescriptor fd,long start,long length)throws java.io.IOException{}
 public void setDisplay(android.view.SurfaceHolder h){}public void setLooping(boolean b){}public void setVolume(float l,float r){}
 public void setVideoScalingMode(int m){}public void setOnPreparedListener(OnPreparedListener l){}
 public void setOnErrorListener(OnErrorListener l){}public void prepareAsync(){if(fail)throw new RuntimeException("no codec");}
 public void reset(){}public void release(){}public void start(){}}""",
    "android/os/Build.java": "package android.os;public class Build{public static class VERSION{public static int SDK_INT=35;}}",
    "android/os/Looper.java": """package android.os;
public class Looper {public static final Looper MAIN=new Looper();public static Looper getMainLooper(){return MAIN;}public static Looper myLooper(){return MAIN;}}""",
    "android/os/Handler.java": """package android.os;
public class Handler {
 public Handler(Looper l){}public void post(Runnable r){r.run();}
 public boolean postDelayed(Runnable r,long d){return true;}public void removeCallbacks(Runnable r){}
}""",
    "android/os/SystemClock.java": "package android.os;public class SystemClock{public static long now=1000000L;public static long uptimeMillis(){return now;}}",
    "android/view/Gravity.java": "package android.view;public class Gravity{public static final int TOP=48,BOTTOM=80,CENTER=17,CENTER_HORIZONTAL=1;}",
    "android/view/KeyEvent.java": "package android.view;public class KeyEvent{public static final int KEYCODE_BACK=4;}",
    "android/view/WindowManager.java": "package android.view;public class WindowManager{public static class LayoutParams{public static final int FLAG_KEEP_SCREEN_ON=1,FLAG_FULLSCREEN=2;}}",
    "android/view/SurfaceHolder.java": """package android.view;
public interface SurfaceHolder {
 interface Callback{void surfaceCreated(SurfaceHolder h);void surfaceChanged(SurfaceHolder h,int f,int w,int h2);void surfaceDestroyed(SurfaceHolder h);}
 void addCallback(Callback c);
}""",
    "android/view/View.java": """package android.view;
public class View {
 public static final int VISIBLE=0,GONE=8;private android.content.Context context;private int visibility=VISIBLE;
 private android.graphics.drawable.Drawable background;private Object click;public int id;
 public View(android.content.Context c){context=c;}public View(){this(null);}
 public android.content.Context getContext(){return context;}
 public android.content.res.Resources getResources(){return new android.content.res.Resources();}
 public void setId(int i){id=i;}public int getId(){return id;}
 public void setBackgroundColor(int c){}public void setBackground(android.graphics.drawable.Drawable d){background=d;}
 public android.graphics.drawable.Drawable getBackground(){return background;}
 public void setVisibility(int v){visibility=v;}public int getVisibility(){return visibility;}
 public void setPadding(int l,int t,int r,int b){}public void setContentDescription(CharSequence s){}
 public void setClickable(boolean b){}public void setFocusable(boolean b){}
 public void setOnClickListener(OnClickListener l){click=l;}public interface OnClickListener{void onClick(View v);}
 public boolean performClick(){if(click instanceof OnClickListener)((OnClickListener)click).onClick(this);return true;}
}""",
    "android/view/ViewGroup.java": """package android.view;
import java.util.*;
public class ViewGroup extends View {
 public static class LayoutParams {public static final int MATCH_PARENT=-1,WRAP_CONTENT=-2;public int width,height;public LayoutParams(int w,int h){width=w;height=h;}}
 public List<View> children=new ArrayList<>();
 public ViewGroup(android.content.Context c){super(c);}
 public void addView(View v){children.add(v);}public void addView(View v,LayoutParams p){children.add(v);}
 public void addView(View v,int i,LayoutParams p){children.add(i,v);}
 public int getChildCount(){return children.size();}public View getChildAt(int i){return children.get(i);}
}""",
    "android/widget/FrameLayout.java": """package android.widget;
public class FrameLayout extends android.view.ViewGroup {
 public static class LayoutParams extends android.view.ViewGroup.LayoutParams {public int gravity,topMargin,bottomMargin;
  public LayoutParams(int w,int h){super(w,h);}public LayoutParams(int w,int h,int g){super(w,h);gravity=g;}}
 public FrameLayout(android.content.Context c){super(c);}
}""",
    "android/widget/TextView.java": """package android.widget;
public class TextView extends android.view.View {
 private CharSequence text="";public TextView(android.content.Context c){super(c);}
 public void setText(CharSequence t){text=t;}public CharSequence getText(){return text;}
 public void setTextColor(int c){}public void setTextSize(int u,float s){}public void setTypeface(android.graphics.Typeface t){}
 public void setGravity(int g){}public void setShadowLayer(float r,float x,float y,int c){}
}""",
    "android/widget/ImageView.java": """package android.widget;
public class ImageView extends android.view.View {
 public enum ScaleType{FIT_CENTER,CENTER_CROP}
 public ImageView(android.content.Context c){super(c);}public void setScaleType(ScaleType s){}
 public void setImageBitmap(android.graphics.Bitmap b){}
}""",
    "android/view/SurfaceView.java": """package android.view;
public class SurfaceView extends View {
 public static class Holder implements SurfaceHolder {
  Callback callback;public void addCallback(Callback c){callback=c;}
  public void fireCreated(){if(callback!=null)callback.surfaceCreated(this);}
 }
 public Holder holder=new Holder();public SurfaceView(android.content.Context c){super(c);}public SurfaceHolder getHolder(){return holder;}
}""",
    "android/view/Window.java": """package android.view;
public class Window {
 public static final int FEATURE_NO_TITLE=1;
 public void setBackgroundDrawable(android.graphics.drawable.Drawable d){}public void setLayout(int w,int h){}
 public void addFlags(int f){}public void setStatusBarColor(int c){}public void setNavigationBarColor(int c){}
}""",
    "cat/narezany/margyt/Margy.java": """package cat.narezany.margyt;
class Margy {static final String PREFS="margyt";static android.content.Context ctx;static android.content.Context context(){return ctx;}}""",
    "cat/narezany/margyt/Diary.java": """package cat.narezany.margyt;
class Diary {static java.util.List<String> said=new java.util.ArrayList<>();static void note(String s){said.add(s);}}""",
    "cat/narezany/margyt/Screen.java": """package cat.narezany.margyt;
class Screen {static android.app.Activity activity;static android.app.Activity now(){return activity;}}""",
    "cat/narezany/margyt/Fonts.java": "package cat.narezany.margyt;class Fonts{static void apply(android.widget.TextView v){}}",
}

HARNESS = r'''package cat.narezany.margyt;
import android.app.Activity;
import android.app.Dialog;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Harness {
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args){
  android.content.Context c=new android.content.Context();
  Margy.ctx=c;Activity activity=new Activity();Screen.activity=activity;
  check(VideoRest.enabled(),"video break is on by default");
  check(VideoRest.mode()==VideoRest.MODE_VIDEOS,"videos mode default");
  check(VideoRest.countTarget()==150,"default 150 videos");
  check(VideoRest.minutesTarget()==90,"default 90 minutes");
  VideoRest.setCount(1);check(VideoRest.countTarget()==100,"100 video lower bound");
  VideoRest.setCount(999);check(VideoRest.countTarget()==300,"300 video upper bound");
  VideoRest.setMinutes(1);check(VideoRest.minutesTarget()==60,"60 minute lower bound");
  VideoRest.setMinutes(999);check(VideoRest.minutesTarget()==120,"120 minute upper bound");
  VideoRest.setMode(99);check(VideoRest.mode()==VideoRest.MODE_VIDEOS,"invalid mode falls back to videos");

  // Counting only unique videos; the break opens at the chosen count.
  VideoRest.setCount(100);VideoRest.setEnabled(c,true);
  for(int i=0;i<3;i++)VideoRest.video("same");
  check(!VideoRest.resting(),"one video counted once");
  for(int i=1;i<100;i++){VideoRest.video("v"+i);if(i<99)check(!VideoRest.resting(),"break waits for 100 videos");}
  check(VideoRest.resting(),"break starts at 100 unique videos");
  Dialog rest=Dialog.last;
  check(rest!=null && rest.shown,"full-screen break dialog shown");
  ViewGroup root=(ViewGroup)rest.content;
  check(root.getChildCount()==4,"surface, poster, timer and button");
  TextView timer=(TextView)root.getChildAt(2),go=(TextView)root.getChildAt(3);
  check("Перерыв 0:30".equals(timer.getText().toString()),"timer starts at 0:30: "+timer.getText());
  check("Продолжить".equals(go.getText().toString()),"continue button label");
  // A broken decoder falls back to the static poster instead of a black screen.
  SurfaceView surface=(SurfaceView)root.getChildAt(0);View poster=root.getChildAt(1);
  android.media.MediaPlayer.fail=true;
  surface.holder.fireCreated();
  check(surface.getVisibility()==View.GONE && poster.getVisibility()==View.VISIBLE,"poster fallback on player error");
  go.performClick();
  check(rest.dismissed && !VideoRest.resting(),"continue closes the break");
  check(Diary.said.size()>=1 && Diary.said.get(0).contains("no codec"),"media fallback recorded for diagnostics");

  // Time mode counts only time the app was actually in front, capped per tick.
  VideoRest.setMode(VideoRest.MODE_TIME);VideoRest.setMinutes(60);
  long base=android.os.SystemClock.now;VideoRest.came(activity);
  android.os.SystemClock.now=base+7200000L;VideoRest.tick();
  check(!VideoRest.resting(),"a huge clock jump is capped, not two hours in one tick");
  for(int i=0;i<58;i++){android.os.SystemClock.now+=60000L;VideoRest.tick();}
  check(!VideoRest.resting(),"waits for the full hour");
  android.os.SystemClock.now+=60000L;VideoRest.tick();
  check(VideoRest.resting(),"break starts after the chosen hour");
  ((TextView)((ViewGroup)Dialog.last.content).getChildAt(3)).performClick();
  VideoRest.paused();

  // HD opens GitHub in the browser; nothing in this feature talks to a server.
  VideoRest.openHd(activity);
  check(activity.started!=null && activity.started.startsWith("https://github.com/cabbithub/Cabbit-TikTok/releases/")
    && activity.started.endsWith("/rest-hd.mp4"),"HD button points at the release asset: "+activity.started);
  check(Diary.said.isEmpty() || !Diary.said.toString().contains("https://github"),"no background request");

  // Off switch stores the choice and stops the feature.
  VideoRest.setEnabled(c,false);
  check(!VideoRest.enabled(),"can be turned off");
  VideoRest.setEnabled(c,true);
  check(VideoRest.enabled(),"can be turned back on");
 }
}'''


class VideoRestTest(unittest.TestCase):
    @unittest.skipUnless(shutil.which("javac") and shutil.which("java"), "JDK required")
    def test_local_break_logic_and_fallback(self):
        sources = dict(STUBS)
        sources["cat/narezany/margyt/VideoRest.java"] = (
            ROOT / "inject/java/cat/narezany/margyt/VideoRest.java").read_text(encoding="utf-8")
        sources["cat/narezany/margyt/Text.java"] = (
            ROOT / "inject/java/cat/narezany/margyt/Text.java").read_text(encoding="utf-8")
        sources["cat/narezany/margyt/Harness.java"] = HARNESS
        with tempfile.TemporaryDirectory() as folder:
            files = []
            for name, content in sources.items():
                path = pathlib.Path(folder) / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(content, encoding="utf-8")
                files.append(str(path))
            built = subprocess.run(["javac", "-encoding", "UTF-8", "-d", folder, *files],
                                   capture_output=True, text=True)
            self.assertEqual(0, built.returncode, built.stderr)
            run = subprocess.run(["java", "-cp", folder, "cat.narezany.margyt.Harness"],
                                 capture_output=True, text=True)
            self.assertEqual(0, run.returncode, run.stderr)

    def test_assets_and_no_network_requests(self):
        loop = ROOT / "assets/rest/rest_loop.mp4"
        poster = ROOT / "assets/rest/rest_poster.jpg"
        hd = ROOT / "assets/rest.mp4"
        self.assertTrue(loop.is_file() and loop.stat().st_size > 100000, "compressed loop bundled")
        self.assertTrue(poster.is_file() and poster.stat().st_size > 1000, "poster fallback bundled")
        self.assertTrue(hd.is_file() and hd.stat().st_size > 1000000, "HD original present for release")
        source = (ROOT / "inject/java/cat/narezany/margyt/VideoRest.java").read_text(encoding="utf-8")
        for forbidden in ("HttpURLConnection", "okhttp", "Retrofit", "Socket", "URLConnection", "HttpClient"):
            self.assertNotIn(forbidden, source, "video break must stay offline")
        build = (ROOT / "margyt/build.py").read_text(encoding="utf-8")
        self.assertIn('"assets/margyt/rest.mp4"', build)
        self.assertIn('"assets/margyt/rest_poster.jpg"', build)


if __name__ == "__main__":
    unittest.main()
