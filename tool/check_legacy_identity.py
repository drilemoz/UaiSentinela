#!/usr/bin/env python3
"""Keep the legacy name guard while allowing the exact sync protocol identifier."""
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
LEGACY_NAMES = ('Monitor IA', 'monitor-ia', 'camera_guard_offline', 'uai-sentinela')
SCOPE = ('lib', 'android', 'tool', 'test', 'pubspec.yaml', 'app_identity.json',
         'README.md', 'CHANGELOG.md', 'ARCHITECTURE.md')
PROTOCOL_ID = LEGACY_NAMES[-1]
DECLARATION = f'const val SERVER_APP_ID = "{PROTOCOL_ID}"'
TEST_ASSERTION = f'''self.assertIn('const val SERVER_APP_ID = "{PROTOCOL_ID}"',s)'''
ALLOWED = {
    'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherSyncClient.kt': DECLARATION,
    'tool/android/launcher_home/LauncherSyncClient.kt': DECLARATION,
    'tool/test_launcher_sync_455.py': TEST_ASSERTION,
}


def allowed(path, line, name):
    return name == PROTOCOL_ID and ALLOWED.get(path) == line.strip()


def violations(root=ROOT):
    args = ['grep', '-R', '-F', '-I', '-n', '--exclude-dir=.git', '--exclude=*.zip']
    for name in LEGACY_NAMES:
        args.extend(['-e', name])
    result = subprocess.run(args + ['--', *SCOPE], cwd=root,
                            capture_output=True, text=True, encoding='utf-8', errors='replace')
    if result.returncode not in (0, 1):
        raise RuntimeError('Falha ao executar a busca de identidade antiga.')
    found = []
    for match in result.stdout.splitlines():
        path, number, line = match.split(':', 2)
        if path in ('tool/verify_project.sh', 'tool/check_legacy_identity.py'):
            continue
        for name in LEGACY_NAMES:
            if name in line and not allowed(path, line, name):
                found.append((path, number, name))
    return found


if __name__ == '__main__':
    try:
        errors = violations()
        if errors:
            for path, number, _ in errors:
                print(f'ERRO DE IDENTIDADE: referência antiga em {path}:{number}', file=sys.stderr)
            sys.exit(1)
        print('Identidade: nomes antigos bloqueados; exceções exatas do protocolo verificadas.')
    except (OSError, RuntimeError, ValueError) as exc:
        print(f'ERRO DE IDENTIDADE: {exc}', file=sys.stderr)
        sys.exit(1)
