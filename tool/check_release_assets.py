#!/usr/bin/env python3
"""Compare GitHub release metadata with the four locally verified APKs."""
import hashlib
import json
from pathlib import Path
import sys

ABIS = ('armeabi-v7a', 'arm64-v8a', 'x86_64', 'universal')

def verify_assets(version, directory, release):
    if release.get('tag_name') != f'v{version}':
        raise ValueError('Tag da release divergente')
    expected = {f'UaiSentinela-v{version}-{abi}.apk' for abi in ABIS}
    directory = Path(directory)
    if {p.name for p in directory.glob('*.apk')} != expected:
        raise ValueError('Conjunto local de APKs divergente')
    assets = [a for a in release.get('assets', []) if a.get('name', '').lower().endswith('.apk')]
    if len(assets) != len(expected) or {a.get('name') for a in assets} != expected:
        raise ValueError('Conjunto remoto de APKs divergente')
    for asset in assets:
        path = directory / asset['name']
        with path.open('rb') as stream:
            digest = 'sha256:' + hashlib.file_digest(stream, 'sha256').hexdigest()
        if asset.get('state') != 'uploaded' or asset.get('size') != path.stat().st_size or asset.get('digest') != digest:
            raise ValueError(f'Integridade remota não confirmada: {path.name}')

if __name__ == '__main__':
    try:
        verify_assets(sys.argv[1], sys.argv[2], json.load(sys.stdin))
    except (ValueError, OSError, KeyError) as exc:
        sys.exit(str(exc))
    print('Quatro APKs remotos conferidos por nome, tamanho e SHA-256.')
