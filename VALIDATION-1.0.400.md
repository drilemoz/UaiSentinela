# Validação — 1.0.400+400

- Base local exclusiva: `UaiSentinela-v1.0.399-source.zip`, sem consulta remota.
- Os oito métodos extraídos foram comparados à base; os corpos são idênticos após desconsiderar as duas guardas preventivas descritas no relatório de refatoração.
- Testes direcionados ao planejamento e refatoração: 101 executados, todos aprovados.
- `bash tool/verify_project.sh`: execução integral concluída com código de saída 0. A suíte de descoberta executou 649 testes: 648 aprovados, 1 ignorado por ausência do Dart SDK, 0 falhas. Os verificadores adicionais do script também passaram.
- `tool/check_version_sync.py` e `tool/check_import_targets.py`: aprovados. Workflow, SDK 36, assinatura configurada e distribuição por arquitetura preservados.
- Flutter/Dart e SDK Android indisponíveis: Flutter Analyze, Flutter Test, compilação e assinatura efetiva do APK, validação no dispositivo permanecem pendentes. O gate rigoroso do GitHub Actions não foi alterado.
- Nenhum novo log de build foi anexado. As correções do APK 8 foram preservadas. Não houve integração online nem novas funcionalidades.
