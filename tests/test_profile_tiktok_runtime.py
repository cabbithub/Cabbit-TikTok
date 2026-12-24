"""Run the TikTok-style profile, oldest-first order and local-only decorations."""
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
    "android/content/res/Resources.java": """package android.content.res;
public class Resources {
 public static java.util.Map<String,Integer> ids=new java.util.HashMap<>();
 public int getIdentifier(String n,String k,String p){return ids.getOrDefault(n,0);}
 public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();}
}""",
    "android/content/Context.java": """package android.content;
public class Context {
 public static int MODE_PRIVATE=0;public java.util.Map<String,Memory> stores=new java.util.HashMap<>();
 public SharedPreferences getSharedPreferences(String n,int m){Memory p=stores.get(n);if(p==null){p=new Memory();stores.put(n,p);}return p;}
 public android.content.res.Resources getResources(){return new android.content.res.Resources();}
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
    "android/util/DisplayMetrics.java": "package android.util;public class DisplayMetrics{public float density=1;}",
    "android/util/TypedValue.java": "package android.util;public class TypedValue{public static final int COMPLEX_UNIT_PX=0,COMPLEX_UNIT_SP=2;}",
    "android/view/Gravity.java": "package android.view;public class Gravity{public static final int START=3,CENTER=17,CENTER_HORIZONTAL=1,CENTER_VERTICAL=16;}",
    "android/graphics/drawable/Drawable.java": """package android.graphics.drawable;
public class Drawable {public int l,t,r,b;public void setBounds(int l,int t,int r,int b){this.l=l;this.t=t;this.r=r;this.b=b;}}""",
    "android/graphics/drawable/GradientDrawable.java": """package android.graphics.drawable;
public class GradientDrawable extends Drawable {public int[] colors;public float radius;
 public void setColors(int[] c){colors=c;}public void setColor(int c){colors=new int[]{c};}public void setCornerRadius(float r){radius=r;}}""",
    "android/view/ViewParent.java": "package android.view;public interface ViewParent{}",
    "android/view/View.java": """package android.view;
public class View {
 public static final int VISIBLE=0,GONE=8,NO_ID=-1;
 private final android.content.Context context;public ViewGroup parent;private int id=-1,visibility=0;
 private ViewGroup.LayoutParams params=new ViewGroup.LayoutParams(-2,-2);
 private final java.util.Map<Integer,Object> tags=new java.util.HashMap<>();
 public Object background;public float alpha=1;public boolean attached=true,shown=true;
 public View(android.content.Context c){context=c;}
 public android.content.Context getContext(){return context;}
 public android.content.res.Resources getResources(){return context.getResources();}
 public void setId(int v){id=v;}public int getId(){return id;}
 public View findViewById(int n){return n==id?this:null;}
 public ViewGroup getParent(){return parent;}
 public Object getTag(int n){return tags.get(n);}public void setTag(int n,Object v){tags.put(n,v);}
 public ViewGroup.LayoutParams getLayoutParams(){return params;}public void setLayoutParams(ViewGroup.LayoutParams p){params=p;}
 public View getRootView(){return parent==null?this:parent.getRootView();}
 public boolean isAttachedToWindow(){return attached;}public boolean isShown(){return shown&&(parent==null||parent.isShown());}
 public int getVisibility(){return visibility;}public void setVisibility(int n){visibility=n;}
 public void setAlpha(float a){alpha=a;}
 public void setBackground(android.graphics.drawable.Drawable d){background=d;}
 public android.graphics.drawable.Drawable getBackground(){return (android.graphics.drawable.Drawable)background;}
}""",
    "android/view/ViewGroup.java": """package android.view;
public class ViewGroup extends View implements ViewParent {
 public static class LayoutParams {
  public static final int MATCH_PARENT=-1,WRAP_CONTENT=-2;public int width,height,gravity;
  public LayoutParams(int w,int h){width=w;height=h;}public LayoutParams(LayoutParams p){this.width=p.width;this.height=p.height;this.gravity=p.gravity;}
 }
 private final java.util.List<View> children=new java.util.ArrayList<>();
 public ViewGroup(android.content.Context c){super(c);}
 public int getChildCount(){return children.size();}public View getChildAt(int i){return children.get(i);}
 public int indexOfChild(View v){return children.indexOf(v);}
 public void removeView(View v){if(children.remove(v))v.parent=null;}
 public void addView(View v){addView(v,children.size(),v.getLayoutParams());}
 public void addView(View v,int i){addView(v,i,v.getLayoutParams());}
 public void addView(View v,LayoutParams p){addView(v,children.size(),p);}
 public void addView(View v,int i,LayoutParams p){if(v.parent!=null)throw new IllegalStateException("already attached");children.add(i,v);v.parent=this;v.setLayoutParams(p);}
 public void setClipChildren(boolean b){}public void setClipToPadding(boolean b){}
 public View findViewById(int n){View own=super.findViewById(n);if(own!=null)return own;for(View v:children){View r=v.findViewById(n);if(r!=null)return r;}return null;}
}""",
    "android/widget/LinearLayout.java": """package android.widget;
public class LinearLayout extends android.view.ViewGroup {
 public static final int HORIZONTAL=0,VERTICAL=1;private int orientation,gravity;
 public static class LayoutParams extends android.view.ViewGroup.LayoutParams {
  public float weight;public int leftMargin,rightMargin,topMargin,bottomMargin;
  public LayoutParams(int w,int h){super(w,h);}public LayoutParams(int w,int h,float x){super(w,h);weight=x;}
  public LayoutParams(LayoutParams p){super(p);weight=p.weight;leftMargin=p.leftMargin;rightMargin=p.rightMargin;topMargin=p.topMargin;bottomMargin=p.bottomMargin;}
  public void setMargins(int l,int t,int r,int b){leftMargin=l;topMargin=t;rightMargin=r;bottomMargin=b;}
 }
 public LinearLayout(android.content.Context c){super(c);}
 public void setOrientation(int n){orientation=n;}public int getOrientation(){return orientation;}
 public void setGravity(int n){gravity=n;}public int getGravity(){return gravity;}
}""",
    "android/widget/TextView.java": """package android.widget;
public class TextView extends android.view.View {
 private int gravity=17,maxLines=4;private float size=22;private CharSequence text="";
 private android.graphics.drawable.Drawable[] draws={null,null,null,null};
 public TextView(android.content.Context c){super(c);}
 public int getGravity(){return gravity;}public void setGravity(int n){gravity=n;}
 public float getTextSize(){return size;}public void setTextSize(int unit,float s){size=s;}
 public int getMaxLines(){return maxLines;}public void setMaxLines(int n){maxLines=n;}
 public void setText(CharSequence t){text=t;}public CharSequence getText(){return text;}
 public android.graphics.drawable.Drawable[] getCompoundDrawables(){return draws.clone();}
 public void setCompoundDrawables(android.graphics.drawable.Drawable l,android.graphics.drawable.Drawable t,
   android.graphics.drawable.Drawable r,android.graphics.drawable.Drawable b){draws=new android.graphics.drawable.Drawable[]{l,t,r,b};}
}""",
    "cat/narezany/margyt/Margy.java": """package cat.narezany.margyt;
class Margy {static final String PREFS="margyt";static android.content.Context ctx;static android.content.Context context(){return ctx;}}""",
    "cat/narezany/margyt/Diary.java": """package cat.narezany.margyt;
class Diary {static java.util.List<String> said=new java.util.ArrayList<>();static void note(String s){said.add(s);}}""",
    "cat/narezany/margyt/SettingsGlyph.java": """package cat.narezany.margyt;
import android.graphics.drawable.Drawable;
class SettingsGlyph {static int made;static Drawable make(String name,int colour){made++;Drawable d=new Drawable();return d;}}""",
    "cat/narezany/margyt/ProfileLayout.java": """package cat.narezany.margyt;
class ProfileLayout {static boolean onScreen(android.view.View view,android.view.View root){
 return view!=null && view.isShown() && view.isAttachedToWindow() && root!=null && root==view.getRootView();}}""",
    "cat/narezany/margyt/NativeRead.java": """package cat.narezany.margyt;
class NativeRead {static Object get(Object o,String n){try{return o.getClass().getMethod(n).invoke(o);}catch(Throwable t){return null;}}
 static Object field(Object o,String n){try{return o.getClass().getField(n).get(o);}catch(Throwable t){return null;}}
 static long number(Object o){return o instanceof Number?((Number)o).longValue():0;}}""",
}

HARNESS = r'''package cat.narezany.margyt;
import android.content.Context;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Harness {
 static Context c=new Context();
 static int seq=1;
 static int id(String n){return android.content.res.Resources.ids.computeIfAbsent(n,k->seq++);}
 static LinearLayout row(){return new LinearLayout(c);}
 static TextView text(String n,String value){TextView v=new TextView(c);v.setId(id(n));v.setText(value);v.setLayoutParams(new LinearLayout.LayoutParams(100,-2));return v;}
 static View view(String n){View v=new View(c);v.setId(id(n));return v;}

 static class Post {long t;Post(long t){this.t=t;}public long getCreateTime(){return t;}}
 static class Wrapped {Post p;Wrapped(Post p){this.p=p;}public Object getAweme(){return p;}}

 static LinearLayout profile(boolean own){
  int modern=id("ti2");
  LinearLayout column=row(),avatar=row(),nativeInfo=row(),nameLine=row(),stats=row();
  avatar.addView(view("bms"));avatar.setLayoutParams(new LinearLayout.LayoutParams(128,128));
  View bio=view("bio"),highlights=view("highlights");
  LinearLayout nativeName=row();nativeName.setId(id("t9e"));nativeName.addView(text("t75","Cabbit"));
  View pencil=view("t9f");pencil.setVisibility(own?View.VISIBLE:View.GONE);
  nameLine.addView(nativeName);nameLine.addView(pencil);
  TextView handle=text("t9_","@cabbit");
  nativeInfo.addView(nameLine);nativeInfo.addView(handle);nativeInfo.addView(stats);
  TextView[] numbers=new TextView[3],labels=new TextView[3];View[] cells=new View[3];
  String[] nums={"120","1,2 тыс.","50"},names={"following","followers","likes"};
  for(int i=0;i<3;i++){LinearLayout cell=row();numbers[i]=text("t7t",nums[i]);labels[i]=text("t7s",names[i]);cell.addView(numbers[i]);cell.addView(labels[i]);stats.addView(cell);cells[i]=cell;}
  column.addView(avatar);column.addView(bio);column.addView(highlights);column.addView(nativeInfo);
  return column;
 }
 static TextView find(LinearLayout column,String idName){return (TextView)column.findViewById(id(idName));}
 static View statsCell(TextView number){return (View)number.getParent();}
 static String[] numberTexts(LinearLayout column){List<TextView> all=new ArrayList<>();walk(column,id("t7t"),all);String[] out=new String[all.size()];for(int i=0;i<all.size();i++)out[i]=all.get(i).getText().toString();return out;}
 static void walk(View v,int id,List<TextView> out){if(v instanceof TextView && v.getId()==id)out.add((TextView)v);if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)walk(g.getChildAt(i),id,out);}}

 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args){
  Margy.ctx=c;
  Random random=new Random(5);
  // Defaults: the TikTok-style profile is on, the old order and decorations off.
  check(ProfileTikTok.on(),"profile redesign default on");
  check(!ProfileTikTok.oldFirst(),"oldest order default off");
  check(!ProfileLocal.checkOn() && !ProfileLocal.boostOn(),"local decorations default off");
  check(ProfileTikTok.KEY_ON.equals("profile_tiktok_on") && ProfileTikTok.KEY_OLD.equals("profile_sort_old")
    && ProfileLocal.KEY_CHECK.equals("profile_local_check") && ProfileLocal.KEY_BOOST.equals("profile_local_boost"),"prefs keys");

  // Centered header with a top banner; decorations are local and only on the owner's profile.
  LinearLayout mine=profile(true);
  ProfileLocal.setCheck(c,true);ProfileLocal.setBoost(c,true);
  ProfileTikTok.visit(mine,id("ti2"),id("q4c"),id("tg5"),id("t3i"),id("zmq"));
  View head=mine.getChildAt(0);
  check(ProfileHead.isHeader(head),"centered head built from native pieces");
  check(head instanceof LinearLayout && ((LinearLayout)head).getOrientation()==LinearLayout.VERTICAL,"profile head is vertical");
  check(((LinearLayout)head).getChildCount()==3,"banner, avatar and details");
  View banner=((ViewGroup)head).getChildAt(0);
  check(banner.getBackground() instanceof GradientDrawable && banner!=mine.findViewById(id("bms")),"banner above the avatar");
  check(((LinearLayout)head).getGravity()==Gravity.CENTER_HORIZONTAL,"header centred");
  TextView name=find(mine,"t75");
  Drawable[] draws=name.getCompoundDrawables();
  check(draws[2]!=null,"local checkmark shown beside own name");
  String[] boosted=numberTexts(mine);
  check("3 400".equals(boosted[1]) && "5 150".equals(boosted[2]),"followers and likes boosted on screen: "+Arrays.toString(boosted));
  check("120".equals(boosted[0]),"following untouched");
  // Off switch puts TikTok's own text and drawables back exactly.
  ProfileLocal.setCheck(c,false);ProfileLocal.setBoost(c,false);
  ProfileTikTok.refresh();
  check(find(mine,"t75").getCompoundDrawables()[2]==null,"checkmark removed");
  String[] restored=numberTexts(mine);
  check("120".equals(restored[0]) && "1,2 тыс.".equals(restored[1]) && "50".equals(restored[2]),"native counters restored: "+Arrays.toString(restored));
  check(mine.findViewById(id("bms"))!=null && ProfileHead.isHeader(mine.getChildAt(0)),"redesign still on while decorations off");

  // Another person's profile: even with both local switches on, nothing is decorated.
  ProfileLocal.setCheck(c,true);ProfileLocal.setBoost(c,true);
  LinearLayout theirs=profile(false);
  ProfileTikTok.visit(theirs,id("ti2"),id("q4c"),id("tg5"),id("t3i"),id("zmq"));
  check(find(theirs,"t75").getCompoundDrawables()[2]==null,"no checkmark on somebody else's profile");
  String[] plain=numberTexts(theirs);
  check("1,2 тыс.".equals(plain[1]) && "50".equals(plain[2]),"no boost on somebody else's profile");
  ProfileLocal.setCheck(c,false);ProfileLocal.setBoost(c,false);

  // Oldest-first only while the profile is really on screen and the option is chosen.
  LinearLayout column=profile(true);
  ProfileTikTok.visit(column,id("ti2"),id("q4c"),id("tg5"),id("t3i"),id("zmq"));
  List<Post> posts=Arrays.asList(new Post(300),new Post(100),new Post(200));
  check(ProfileTikTok.sorted(posts)==posts,"newest order untouched when option off");
  ProfileTikTok.setOldFirst(c,true);
  List<Post> sorted=ProfileTikTok.sorted(posts);
  check(sorted!=posts && ((Post)sorted.get(0)).t==100 && ((Post)sorted.get(1)).t==200 && ((Post)sorted.get(2)).t==300,"oldest first on the profile");
  check(((Post)posts.get(0)).t==300,"input list not mutated");
  check(ProfileTikTok.sorted(sorted)==sorted && ((Post)sorted.get(0)).t==100,"already sorted list keeps identity");
  // off-screen profile (feed tab showing) leaves the ordinary feed order alone
  for(int i=0;i<column.getChildCount();i++)column.getChildAt(i).shown=false;
  // the column itself is what must be seen; a hidden ancestor covers the same check
  column.shown=false;
  check(ProfileTikTok.sorted(posts)==posts,"no reordering when profile is not on screen");
  column.shown=true;
  // a list that cannot be dated is left as it was
  List<Object> undated=Arrays.asList(new Post(300),new Object());
  check(ProfileTikTok.sorted(undated)==undated,"undated list untouched");
  List<Wrapped> wrapped=Arrays.asList(new Wrapped(new Post(30)),new Wrapped(new Post(10)),new Wrapped(new Post(20)));
  List<Wrapped> ordered=ProfileTikTok.sorted(wrapped);
  check(((Wrapped)ordered.get(0)).p.t==10 && ((Wrapped)ordered.get(2)).p.t==30,"wrapped posts and reposts sorted too");
  check(Diary.said.isEmpty(),"profile operations record no errors: "+Diary.said);

  // Switching the redesign off restores the original native profile exactly.
  ProfileTikTok.setOn(c,false);
  check(!ProfileHead.isHeader(column.getChildAt(0)) && column.getChildCount()==4,"native profile hierarchy restored");
  check(column.getChildAt(0).findViewById(id("bms"))!=null && column.getChildAt(1).getId()==id("bio"),"native order restored");
  check(find(column,"t75").getParent() instanceof ViewGroup,"name back in native info");
  ProfileTikTok.setOn(c,true);
  check(ProfileHead.isHeader(column.getChildAt(0)),"redesign can be turned on again");
  ProfileTikTok.setOn(c,false);
  check(Diary.said.isEmpty(),"no errors recorded: "+Diary.said);
 }
}'''


class ProfileTikTokTest(unittest.TestCase):
    @unittest.skipUnless(shutil.which("javac") and shutil.which("java"), "JDK required")
    def test_centered_profile_local_decorations_and_old_order(self):
        sources = dict(STUBS)
        for name in ("ProfileHead", "ProfileLocal", "ProfileTikTok"):
            sources[f"cat/narezany/margyt/{name}.java"] = (
                ROOT / f"inject/java/cat/narezany/margyt/{name}.java").read_text(encoding="utf-8")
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

    def test_local_decorations_do_not_touch_the_network(self):
        for name in ("ProfileLocal", "ProfileTikTok"):
            source = (ROOT / f"inject/java/cat/narezany/margyt/{name}.java").read_text(encoding="utf-8")
            for forbidden in ("java.net", "HttpURLConnection", "okhttp", "Socket", "Retrofit", "URLConnection"):
                self.assertNotIn(forbidden, source, f"{name} must stay local")
        backup = (ROOT / "inject/java/cat/narezany/margyt/Backup.java").read_text(encoding="utf-8")
        for key in ("ProfileTikTok.KEY_ON", "ProfileTikTok.KEY_OLD", "ProfileLocal.KEY_CHECK", "ProfileLocal.KEY_BOOST"):
            self.assertIn(key, backup)


if __name__ == "__main__":
    unittest.main()
