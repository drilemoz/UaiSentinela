#!/usr/bin/env python3
"""Guard startup/news/reminder wiring without requiring obsolete const syntax."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def validate(app: str, news: str) -> None:
    def require(pattern, source, message):
        if not re.search(pattern, source, re.S):
            raise ValueError(message)

    require(r'home:\s*(?:const\s+)?DiagnosticRecoveryHost\(\s*child:\s*(?:const\s+)?_StartupGate\(\s*onReady:\s*_enableModuleRequests\s*,?\s*\)\s*,?\s*\)', app,
            'StartupGate deve permanecer na raiz do DiagnosticRecoveryHost e sinalizar os módulos.')
    gate = app.split('class _StartupGateState', 1)[-1].split('class _PermissionReminderHost extends', 1)[0]
    require(r'setState\(\(\)\s*\{[^}]*_launchModeLoaded\s*=\s*true;[^}]*\}\);\s*WidgetsBinding\.instance\.addPostFrameCallback\(\(_\)\s*\{\s*if\s*\(mounted\)\s*widget\.onReady\(\);', gate,
            'A ponte de módulos deve aguardar a inicialização e o primeiro quadro.')
    require(r'if\s*\(completed\s*==\s*null\s*\|\|\s*!_launchModeLoaded\)\s*\{\s*return const Scaffold\(.*?CircularProgressIndicator\(\).*?\}\s*if\s*\(completed\).*?return _PermissionReminderHost\(.*?transmitterExclusive:\s*launchMode\s*==\s*AppLaunchMode\.transmission,\s*child:\s*destination,', gate,
            'O lembrete deve aguardar a inicialização e preservar o modo exclusivo.')
    reminder = app.split('class _PermissionReminderHostState', 1)[-1]
    require(r'Widget build\(BuildContext context\)\s*=>\s*widget\.transmitterExclusive\s*\?\s*widget\.child\s*:\s*UpdateNewsHost\(\s*onHandled:\s*_checkPermissions\s*,\s*child:\s*widget\.child\s*,?\s*\)', reminder,
            'Novidades devem preceder o lembrete, sem interferir no modo exclusivo.')
    require(r'await showDialog<bool>\(.*?if\s*\(acknowledged\s*==\s*true\)\s*await _service\.markShown\(decision\);.*?finally\s*\{\s*if\s*\(mounted\)\s*widget\.onHandled\?\.call\(\);', news,
            'Lembrete deve ocorrer após o tratamento das novidades, inclusive em falha.')


if __name__ == '__main__':
    try:
        validate((ROOT/'lib/app/app.dart').read_text(), (ROOT/'lib/widgets/update_news_host.dart').read_text())
    except ValueError as error:
        raise SystemExit(f'ERRO: {error}')
    print('Contrato de inicialização, novidades e permissões aprovado.')
