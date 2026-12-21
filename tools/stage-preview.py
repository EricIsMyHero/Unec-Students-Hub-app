"""Verify the release APK against the published preview before changing the download."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess

root = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser()
parser.add_argument('--site', type=Path, default=root.parent / 'ericismyhero.github.io')
parser.add_argument('--apk', type=Path, default=root / 'app/build/outputs/apk/release/app-release.apk')
parser.add_argument('--check', action='store_true', help='Verify only, without staging files')
args = parser.parse_args()
sdk = Path(os.environ.get('ANDROID_HOME', '')) / 'build-tools' / '36.0.0'


def tool(name, *arguments):
    cmd = shutil.which(name) or str(sdk / name)
    return subprocess.check_output([cmd, *arguments], text=True)


def inspect(apk):
    if not apk.is_file():
        raise SystemExit(f'Signed APK required: {apk}')
    info = tool('aapt', 'dump', 'badging', apk)
    package = re.search(r"package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'", info)
    if not package or 'application-debuggable' in info:
        raise SystemExit('Expected a non-debuggable application')
    signature = tool('apksigner', 'verify', '--print-certs', apk)
    fingerprints = re.findall(r'certificate SHA-256 digest: ([0-9a-f]+)', signature)
    if len(fingerprints) != 1:
        raise SystemExit('Expected one verified preview signer')
    return package.groups(), fingerprints[0]


index = args.site / 'index.html'
html = index.read_text()
previous = re.search(r'id="rowAndroidDownload" href="(/downloads/unec-students-hub-[\d.]+-preview.apk\?build=\d+)"', html)
if not previous:
    raise SystemExit('Current download link missing')
old_link = previous[1]
(old_package, old_code, old_version), old_signer = inspect(args.site / old_link.split('?')[0].lstrip('/'))
(package, code, version), signer = inspect(args.apk)
if package != old_package or signer != old_signer or int(code) <= int(old_code):
    raise SystemExit('Package, signing certificate or upgrade version mismatch')
links = json.loads((args.site / '.well-known/assetlinks.json').read_text())
if not any(item['target'].get('package_name') == package and
           signer in [f.lower().replace(':', '') for f in item['target']['sha256_cert_fingerprints']]
           for item in links):
    raise SystemExit('Unrecognized app link certificate')
if not re.fullmatch(r'\d+\.\d+\.\d+', version):
    raise SystemExit('Unexpected version name')
new_link = f'/downloads/unec-students-hub-{version}-preview.apk?build={code}'
print(new_link, hashlib.sha256(args.apk.read_bytes()).hexdigest())
if not args.check:
    shutil.copyfile(args.apk, args.site / new_link.split('?')[0].lstrip('/'))
    index.write_text(html.replace(old_link, new_link))
    readme = root / 'README.md'
    readme.write_text(readme.read_text().replace(old_link, new_link).replace(
        f'Android {old_version} preview APK', f'Android {version} preview APK'))
    subprocess.run(['node', 'tools/build-site.mjs'], cwd=args.site, check=True)
