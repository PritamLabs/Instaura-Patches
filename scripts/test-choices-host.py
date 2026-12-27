"""Run actual choice adapter with simulated Android rows. Requires Java 21."""
from pathlib import Path
import subprocess, tempfile, sys
root = Path(sys.argv[1]) if len(sys.argv)>1 else Path(__file__).resolve().parents[1]
source = (root/'extensions/instagram/src/main/java/app/hushgram/extension/instagram/settings/CosmeticChoices.java').read_text()
adapter = source[source.index('final class CosmeticChoices'):].replace('android.graphics.drawable.', '').replace('android.util.', '')
test = """
class Check {
 enum Option { A,B,C,D,E,F,G,H,I,J,K,L,M,N,O,P,Q,R,S,T,U,V,W,X,Y,Z }
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  ListView list=new ListView();
  Option[] choices=Option.values();
  AlertDialog dialog=new AlertDialog(list);
  CosmeticChoices.attach(dialog,"hushgram_cosmetic_feed",choices,7);
  check(list.checked==7 && list.adapter instanceof CosmeticChoices);
  View[] rows=new View[8];
  for(int i=0;i<1000;i++){
   int pos=i%choices.length,slot=i%rows.length;
   ViewGroup row=(ViewGroup)(rows[slot]=list.adapter.getView(pos,rows[slot],list));
   check(row.children.size()==2 && ((PlacePreviewView)row.children.get(1)).choice==choices[pos]);
   check(((Checkable)row).isChecked()==(pos==7));
  }
  System.out.println("1000 binds with 8 rows, previews="+PlacePreviewView.count+", backgrounds="+GradientDrawable.count);
  if(args.length>0){
   check(PlacePreviewView.count==8 && GradientDrawable.count==8);
   PlacePreviewView.fail=true;
   ViewGroup row=(ViewGroup)list.adapter.getView(7,rows[0],list);
   check(row.children.size()==1);
   PlacePreviewView.fail=false;
   check(((ViewGroup)list.adapter.getView(7,row,list)).children.size()==2);
   System.out.println("PASS failure cleanup and retry");
  }
 }
}
class View {
 Object params;
 Object getLayoutParams(){return params;} void setLayoutParams(Object o){params=o;}
 void setActivated(boolean b){} Object getContext(){return this;}
 void setBackground(Object o){} void setClipToOutline(boolean b){}
}
class ViewGroup extends View {
 java.util.List<View> children=new java.util.ArrayList<>();
 void addView(View v,int i,Object lp){children.add(i,v);v.setLayoutParams(lp);}
 void addView(View v,Object lp){addView(v,children.size(),lp);}
 void removeView(View v){children.remove(v);} void removeViewAt(int i){children.remove(i);}
 int getChildCount(){return children.size();}
 ViewGroup getResources(){return this;} ViewGroup getDisplayMetrics(){return this;} float density=2;
}
class LinearLayout extends ViewGroup {
 LinearLayout(Object c){} static int VERTICAL=1,FOCUS_BLOCK_DESCENDANTS=2;
 void setOrientation(int i){} void setDescendantFocusability(int i){}
 static class LayoutParams { LayoutParams(int a,int b){} void setMargins(int a,int b,int c,int d){} }
}
class AbsListView extends ViewGroup { static class LayoutParams {LayoutParams(int a,int b){}} }
interface Checkable {boolean isChecked();void setChecked(boolean b);void toggle();}
class ListAdapter {
 public int getCount(){return 26;} public Object getItem(int i){return i;}
 public long getItemId(int i){return i;} public boolean isEnabled(int i){return true;}
 public boolean areAllItemsEnabled(){return true;} public boolean hasStableIds(){return true;}
 public View getView(int i,View v,ViewGroup p){return v==null?new View():v;}
}
class BaseAdapter extends ListAdapter {}
class ListView extends AbsListView {
 ListAdapter adapter=new ListAdapter();int checked;
 ListAdapter getAdapter(){return adapter;} int getCount(){return adapter.getCount();}
 void setItemChecked(int i,boolean b){checked=i;} void setSelection(int i){}
 boolean isItemChecked(int i){return i==checked;}
}
record AlertDialog(ListView getListView){}
class DialogChoices {static void swap(ListView l,ListAdapter a){l.adapter=a;}}
class Log {static void w(String t,String m){}}
class GradientDrawable {
 static int count; GradientDrawable(){count++;}void setColor(int c){} void setCornerRadius(float r){}
}
class PlacePreviewView extends View {
 static int count;static boolean fail; Enum<?> choice;
 PlacePreviewView(Object c,String k,Enum<?> o){count++;bindChoice(o);}
 void bindChoice(Enum<?> o){if(fail)throw new RuntimeException();choice=o;}
 int heightPx(){return 128;}
}
"""
with tempfile.TemporaryDirectory() as d:
    path=Path(d)/'Check.java'
    path.write_text(test+adapter)
    subprocess.run(['java',str(path)]+(['reuse'] if 'bindChoice' in adapter else []),check=True)
