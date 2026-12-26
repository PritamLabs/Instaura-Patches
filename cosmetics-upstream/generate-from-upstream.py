from pathlib import Path
import json,re,zipfile,hashlib,textwrap
import sys
if len(sys.argv)!=2: raise SystemExit('Usage: python cosmetics-upstream/generate-from-upstream.py /path/to/instaeclipse/app/src/main/java/ps/reso/instaeclipse/ui/seekbar')
H=Path(__file__).resolve().parents[1]; E=H/'extensions/instagram/src/main/java/app/hushgram/extension/instagram'; D=E/'cosmetics'; J=Path(sys.argv[1])
pkg='app.hushgram.extension.instagram.cosmetics'
notice='/* Derived from InstaEclipse v1.0.0, GPL-3.0-only; see cosmetics-upstream licenses. */\n'
def textblock(m):
 return ' +\n'.join(json.dumps(l.rstrip()+'\n',ensure_ascii=False) for l in textwrap.dedent(m[1]).splitlines())
for name in 'SceneShaders ScenesA ScenesB ScenesC ScenesD ScenesSmall ScenesSmallA ScenesSmallB JordanScene PalestineScene FranceScene UkScene EnglandScene RussiaScene IndiaScene'.split():
 s=(J/(name+'.java')).read_text().replace('ps.reso.instaeclipse.ui.seekbar',pkg)
 s=re.sub(r'"""\s*\n(.*?)"""',textblock,s,flags=re.S)
 (D/(name+'.java')).write_text(notice+s)
s=(J/'RingArt.java').read_text().replace('ps.reso.instaeclipse.ui.seekbar',pkg)
s=s[:s.index('    /** Whether this ring draws')] + s[s.index('    private float trailF'):]; s=re.sub(r'        if \(picRide\) \{.*?\n        }\n','',s,flags=re.S)
s=re.sub(r'^.*(?:CustomCharacter|picRide|picX|colsVersion).*$\n','',s,flags=re.M)
(D/'RingArt.java').write_text(notice+s)
ids=dict(zip([3,4,5,6,7,8,10,11,12,13,14,15,16,18,19,28,29,*range(38,46)],'CharAnime CharSnail CharCute CharGlass CharArcade CharRocket CharAurora CharHeartbeat CharComet CharThread CharWeb CharOoze CharKatana CharStretch CharCharge CharNinja CharSeaFriend VibeMicDrop VibeStormKeys VibeOrbit VibePaperPlane VibeLowrider VibeCairoRock VibeBlackRose VibePhoenix'.split()))
items=H/'cosmetics-upstream/items'; manifest=[]; cases=[]; live=[]
for id,name in ids.items():
 with zipfile.ZipFile(items/name/'main.zip') as z:
  for kind,file in enumerate(['ring.agsl','ring_small.agsl','chatscene.agsl']):
   b=z.read(file); assert len(b)<60000
   cases.append((id*4+kind,b.decode()))
   manifest.append(dict(key=id*4+kind,pack=name,file=file,sha256=hashlib.sha256(b).hexdigest()))
for i,p in enumerate(sorted(items.glob('*/main.agsl'))):
 if p.parent.name=='ExampleRing': continue
 key=1000+i; b=p.read_bytes(); assert len(b)<60000
 cases.append((key,b.decode())); live.append((p.parent.name.upper(),key,p.parent.name)); manifest.append(dict(key=key,pack=p.parent.name,file=p.name,sha256=hashlib.sha256(b).hexdigest()))
# Divide switches to avoid JVM/DEX code-size limit, exact bytes preserved.
chunks=[cases[i:i+16] for i in range(0,len(cases),16)]
out=notice+'package '+pkg+';\nfinal class EmbeddedPackShaders {\n    static String source(int key) {\n        String s;\n'
for i,ch in enumerate(chunks): out+=f'        if ((s=part{i}(key)) != null) return s;\n'
out+='        return null;\n    }\n'
for i,ch in enumerate(chunks):
 out+=f'    private static String part{i}(int key) {{\n        switch(key) {{\n'
 for k,s in ch: out+=f'            case {k}: return '+json.dumps(s,ensure_ascii=False)+';\n'
 out+='            default: return null;\n        }\n    }\n'
(D/'EmbeddedPackShaders.java').write_text(out+'}\n')
(D/'WallpaperStyle.java').write_text('package '+pkg+';\npublic enum WallpaperStyle {\n    OFF(0,"Original HushGram"),\n'+',\n'.join('    %s(%d,"%s")'%t for t in live)+';\n    public final int key; public final String label;\n    WallpaperStyle(int key,String label){this.key=key;this.label=label;}\n}\n')
(H/'cosmetics-upstream/runtime-shader-manifest.json').write_text(json.dumps(manifest,indent=2)+'\n')
print('Embedded',len(ids),'packs,',len(live),'wallpapers,',len(cases),'exact shader sources')
