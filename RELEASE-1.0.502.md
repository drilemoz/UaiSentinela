# Uai Sentinela 1.0.502+502

Base: ZIP local 1.0.501 corrigido.

- Corrige a análise estática do atualizador, com bloco explícito na condição de início do download.
- Mantém o download em segundo plano e as verificações de integridade e assinatura da versão anterior.
- Sincroniza o versionamento, documentação e histórico de mudanças sem alterar as funções do launcher.

## Buildfix

GitHub Actions Android APK #60, commit d227eebb1bd507efd89a7c02220ffc2ef881a81a: flutter analyze --fatal-infos --fatal-warnings rejeitou a condição sem chaves em lib/services/github_release_update_service.dart:377:38 (curly_braces_in_flow_control_structures). A correção local envolve o return em um bloco, sem alterar a condição. Nenhuma alteração no repositório ou workflow. A integração dos módulos fica para a próxima versão.
