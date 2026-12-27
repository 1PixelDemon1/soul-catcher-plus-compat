# SPDX-License-Identifier: MIT
"""Prepare Java toolchains and pinned Fabric development dependencies."""
import hashlib
import json
from pathlib import Path
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parents[1]
TOOLS = ROOT / '.tools'
TOOLS.mkdir(exist_ok=True)


def download(url, path):
    request = urllib.request.Request(url, headers={'User-Agent': 'SoulCatcherPlusCompat-development'})
    with urllib.request.urlopen(request, timeout=120) as response, path.open('wb') as output:
        while chunk := response.read(1024 * 1024):
            output.write(chunk)


def java(version):
    if list(TOOLS.glob(f'jdk-{version}*/bin/javac.exe')):
        return
    request = urllib.request.Request(f'https://api.adoptium.net/v3/assets/latest/{version}/hotspot?architecture=x64&image_type=jdk&os=windows', headers={'User-Agent': 'SoulCatcherPlusCompat-development'})
    with urllib.request.urlopen(request, timeout=60) as response:
        package = json.load(response)[0]['binary']['package']
    archive = TOOLS / f'jdk{version}.zip'
    download(package['link'], archive)
    if hashlib.sha256(archive.read_bytes()).hexdigest() != package['checksum']:
        raise RuntimeError('Java archive checksum mismatch')
    with zipfile.ZipFile(archive) as source:
        source.extractall(TOOLS)
    print(f'Project-local Java {version} installed (SHA-256 verified)', flush=True)


def fabric_mods():
    mods = TOOLS / 'fabric-mods'
    mods.mkdir(exist_ok=True)
    for pin in json.loads((ROOT / 'scripts/fabric-mods.json').read_text()).values():
        path = mods / pin['file']
        if path.exists() and hashlib.sha256(path.read_bytes()).hexdigest() == pin['sha256']:
            continue
        url = pin['source']
        if not url.startswith('https://'):
            request = urllib.request.Request(f'https://api.modrinth.com/v2/version/{url}',
                                             headers={'User-Agent': 'SoulCatcherPlusCompat-development'})
            with urllib.request.urlopen(request, timeout=60) as response:
                url = next(f['url'] for f in json.load(response)['files'] if f['filename'] == path.name)
        temp = path.with_suffix('.part')
        download(url, temp)
        if hashlib.sha256(temp.read_bytes()).hexdigest() != pin['sha256']:
            raise RuntimeError(f'Checksum mismatch for {path.name}')
        temp.replace(path)


if __name__ == '__main__':
    java(25)
    java(17)
    fabric_mods()
