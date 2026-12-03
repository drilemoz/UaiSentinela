# Validação 1.0.404+404

Base exclusiva: ZIP 1.0.403 entregue nesta conversa; pubspec confirmado. Nenhuma consulta, alteração ou publicação remota. Nenhum arquivo original removido.

- `bash tool/verify_project.sh`: exit 0; descoberta unittest: 660 testes, 659 aprovados, 1 ignorado (Dart ausente).
- Contratos direcionados do atualizador (367/369/404), assinatura e distribuição: 21 testes aprovados.
- `check_release_consistency.py`, `check_latest_baseline.py`, `check_import_targets.py`, `check_ci_contract.py`: aprovados.
- Nove novos casos Flutter no teste do atualizador: não executados, Flutter/Dart indisponíveis. Android SDK ausente: analyze, testes Flutter, build e teste físico da seleção ABI/instalação pendentes.
- Workflow, Gradle, bootstrap e manifests idênticos à base; instalador nativo alterado apenas para expor `Build.SUPPORTED_ABIS` em ordem, sem alterar a validação ou instalação. Cópia ativa e de bootstrap iguais.
- Próxima etapa: download persistente em segundo plano, pausa/retomada e notificações (405). Integração online AL Sistemas adiada.
- Economia real depende dos tamanhos dos ativos publicados; sem medições de APK desta versão.
