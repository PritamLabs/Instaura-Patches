from pathlib import Path
import subprocess,tempfile,shutil
root=Path('work')
orig=root/'instaeclipse/app/src/main/java/ps/reso/instaeclipse/ui/seekbar'
port=root/'HushGram-0.0.25/extensions/instagram/src/main/java/app/hushgram/extension/instagram/cosmetics'
files=['SeekBarShaders','SeekBarScenes','ExtraShaders','CountryShaders','VibeShaders','MoodShaders','SolidShaders']
results=[]
for directory,pkg,release,stub in [(orig,'ps.reso.instaeclipse.ui.seekbar','17','CustomCharacter'),(port,'app.hushgram.extension.instagram.cosmetics','11','SeekBarArt')]:
 with tempfile.TemporaryDirectory() as tmp:
  d=Path(tmp)
  for name in files: shutil.copyfile(directory/(name+'.java'),d/(name+'.java'))
  (d/(stub+'.java')).write_text('package '+pkg+'; class '+stub+' { static final int '+('STYLE' if stub=='CustomCharacter' else 'PICTURE_STYLE')+'=20; }')
  (d/'ShaderCheck.java').write_text('''package '''+pkg+''';
import java.util.*;
import java.security.*;
import java.nio.charset.StandardCharsets;
public final class ShaderCheck {
  static void emit(String name,String source) throws Exception {
    byte[] bytes=MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8));
    StringBuilder h=new StringBuilder(); for(byte b:bytes) h.append(String.format("%02x",b & 255));
    System.out.println(name+" "+h);
  }
  public static void main(String[] args) throws Exception {
    for(int i=1;i<=45;i++){if(i==20 || (i>=30&&i<=37))continue;emit("seek-"+i,SeekBarShaders.source(i));emit("heart-"+i,ExtraShaders.heart(i));}
    emit("story-tube",SolidShaders.TUBE); emit("typing-dots",SolidShaders.DOTS);
  }
}''')
  subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-source',release,'-target',release,'-d',str(d/'classes')]+[str(p) for p in d.glob('*.java')],check=True)
  out=subprocess.check_output(['java','-cp',str(d/'classes'),pkg+'.ShaderCheck'],text=True)
  results.append(out)
if results[0]!=results[1]:
 import difflib
 print('MISMATCH'); print(''.join(difflib.unified_diff(results[0].splitlines(True),results[1].splitlines(True))))
 raise SystemExit(1)
print('PASS: all 74 generated shader source strings byte-identical; port shader-only Java classes compiled with -source 11 -target 11.')
print(results[1])
