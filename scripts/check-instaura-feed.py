"""Release-side preflight for the pinned Instaura feed. Does not install or run MPP code."""
import argparse,hashlib,json,re,zipfile
from pathlib import Path
from email.parser import BytesParser

def require(ok, message):
    if not ok:
        raise ValueError(message)

def validate(info, bundle, digest, previous=None):
    version=info['version']
    require(re.fullmatch(r'[0-9]+\.[0-9]+\.[0-9]+',version),'Invalid version')
    prefix='https://raw.githubusercontent.com/PritamLabs/Instaura-Patches/'
    require(re.fullmatch(re.escape(prefix)+r'[0-9a-f]{40}/'+re.escape('Instaura-Patches-V'+version+'.mpp'),
                         info['download_url']),'Expected commit-pinned raw release URL')
    require(re.fullmatch(r'\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d',info['created_at']),'Unexpected timestamp format')
    if previous:
        old=previous['version']
        require(tuple(map(int, version.split('.')))>=tuple(map(int,old.split('.'))),'Version rollback')
        if version==old:
            for key in ('created_at','download_url','signature_download_url'):
                require(previous.get(key)==info.get(key),'Same-version change to '+key)
    with bundle.open('rb') as f:
        actual=hashlib.file_digest(f,'sha256').hexdigest()
        require(actual==digest,'SHA-256 mismatch')
        f.seek(0)
        with zipfile.ZipFile(f) as z:
            require(len(z.namelist())==len(set(z.namelist())) and z.testzip() is None,'Archive failed validation')
            fields=BytesParser().parsebytes(z.read('META-INF/MANIFEST.MF'),headersonly=True)
            require(fields.get_all('Version')==[version] and fields.get_all('Name')==['Instaura'],'Manifest mismatch')
            for name in ('classes.dex','extensions/instagram.mpe','extensions/shared.mpe'):
                require(z.read(name).startswith(b'dex\n'),'Invalid payload '+name)
    print('Verified',version,actual)

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('feed',type=Path)
    parser.add_argument('bundle',type=Path)
    parser.add_argument('trusted_sha256')
    parser.add_argument('--previous',type=Path)
    args=parser.parse_args()
    validate(json.loads(args.feed.read_text()),args.bundle,args.trusted_sha256,
             json.loads(args.previous.read_text()) if args.previous else None)
