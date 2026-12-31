"""Fetch only official game files for local builds. Nothing here runs in the mod."""
import hashlib
import json
import sys
import urllib.request
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1] / 'lib'
VERSIONS = {
    '26.3': 'bf32ea63c2916b974ab4eaa7af9b7b5a333b6448',
    '26.4': 'f0190f5f04fb8e549dbb7daff8a58763d07aba77'
}


def fetch(target, url, sha1):
    if target.exists() and hashlib.sha1(target.read_bytes()).hexdigest() == sha1:
        return target
    with urllib.request.urlopen(url, timeout=90) as stream:
        data = stream.read()
    if hashlib.sha1(data).hexdigest() != sha1:
        raise ValueError(f'Checksum mismatch for {target.name}')
    target.write_bytes(data)
    return target


def prepare(version):
    key = VERSIONS[version]
    dest = ROOT / version
    dest.mkdir(exist_ok=True, parents=True)
    metadata = fetch(dest / 'version.json',
                     f'https://piston-meta.mojang.com/v1/packages/{key}/{version}.json', key)
    manifest = json.loads(metadata.read_bytes())
    client = manifest['downloads']['client']
    fetch(dest / 'client.jar', client['url'], client['sha1'])

    def library(entry):
        info = entry['downloads']['artifact']
        return fetch(dest / Path(info['path']).name, info['url'], info['sha1'])

    with ThreadPoolExecutor(max_workers=6) as pool:
        libs = list(pool.map(library, [e for e in manifest['libraries']
                                      if len(e['name'].split(':')) == 3]))
    paths = ['client.jar'] + [path.name for path in libs]
    line = 'Class-Path: ' + ' '.join(paths)
    wrapped = '\r\n '.join(line[i:i+68] for i in range(0, len(line), 68))
    with ZipFile(dest / 'classpath.jar', 'w') as archive:
        archive.writestr('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\r\n' + wrapped + '\r\n\r\n')
    print(f'{version} ready with {len(libs)} libraries')


if __name__ == '__main__':
    for selected in sys.argv[1:] or ['26.3']:
        prepare(selected)
