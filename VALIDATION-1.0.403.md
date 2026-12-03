# Validação 1.0.403+403

- Base exclusiva: `UaiSentinela-v1.0.402-source.zip` (`pubspec.yaml` 1.0.402+402). Não consultado Drive ou repositório remoto.
- 46 testes direcionados aprovados antes da suíte geral; 7 testes direcionados aprovados após adaptação do contrato histórico de previsão.
- `bash tool/verify_project.sh`: etapas iniciais passaram; a primeira execução integral parou na suíte Python porque o teste 361 exigia uma comparação de campo substituída por guarda de identidade do rascunho. O teste foi atualizado para exigir a nova proteção antes da atribuição, sem alterar o código do aplicativo novamente.
- Reexecução integral da suíte `python3 -m unittest discover -s tool -p 'test_*.py' -v`: 656 testes, 655 aprovados, 1 ignorado (SDK Dart ausente), nenhuma falha. Todos os contratos restantes após a suíte foram reexecutados separadamente e passaram (código 0). Não houve uma nova execução única do verificador completo após a adaptação do teste.
- Cinco corpos extraídos comparados byte a byte (texto UTF-8) com o ZIP 402; todos idênticos. Importações e parts locais, metadados, contratos de CI, atualização, assinatura e distribuição aprovados. Diretórios `.github`, `android`, `tool/android`, script de bootstrap e manifesto de template idênticos à base.
- Pendências: Flutter Analyze, Flutter Test, APK release e testes físicos, pois Flutter/Dart/Android SDK não estão disponíveis. A proteção de concorrência é validada estruturalmente, ainda não em execução Flutter.
