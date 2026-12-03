# Validação — 1.0.399+399

- Base local: `UaiSentinela-v1.0.398-source.zip`; não consultado repositório ou Drive remoto por continuidade da base exclusiva.
- Log APK 8: sete apontamentos do analisador reproduzidos como contratos de fonte; nenhum diagnóstico de compilação ou falha de teste Flutter foi reportado porque as etapas seguintes não foram executadas.
- Comparação de fontes: 13 métodos de telemetria idênticos à versão 398; as 23 classes de monitoramento permanecem idênticas, salvo separação física e linhas em branco. Workflow e bootstrap preservados.
- Flutter/Dart e SDK Android indisponíveis no ambiente: análise estática real, testes Flutter, compilação, assinatura efetiva e testes em aparelho permanecem pendentes. O gate do GitHub Actions não foi afrouxado.
- Integração online não implementada.
- `bash tool/verify_project.sh`: execução integral concluída com código de saída 0 após adaptação dos contratos de fonte à estrutura modular. A suíte de descoberta executou 646 testes: 645 aprovados, 1 ignorado por ausência do Dart SDK, 0 falhas. Os testes e verificadores adicionais invocados pelo script também passaram.
- `tool/check_import_targets.py` e `tool/check_ci_contract.py`: aprovados.
