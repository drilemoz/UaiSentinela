# Validação 1.0.517+517

- Base confirmada no pubspec.yaml do ZIP 516; GitHub main 515; pasta do Google Drive consultada sem arquivos retornados. Nenhuma escrita remota.
- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 453 testes aprovados (quatro novos contratos de integração).
- Kotlin/JVM: LauncherWidgetPolicyTest, 70 verificações aprovadas; LauncherRefresh439Test, 300 casos de agendamento aprovados.
- check_release_consistency, check_version_sync, check_latest_baseline e check_startup_news_420 aprovados.
- `tool/verify_project.sh`: execução limitada a 60 segundos, parcial, sem falhas registradas no trecho concluído. Não equivale à validação integral.
- Flutter, Dart e Android SDK não disponíveis: analyze, test, compilação APK e homologação visual/física pendentes. SDK 36, identidade e workflow preservados.
- Widget reutiliza o resumo local da central existente (o mesmo utilizado pelo relógio); sem novas permissões, serviços, consultas remotas ou alterações na autorização de envio periódico. Leitura no trabalhador existente; ciclo de atualização visível a cada minuto, invalidação ao retornar à HOME e fechar a central; descarte de resultados de configuração obsoleta. Estado local não comprova conexão autenticada ativa.
- Espelhos Kotlin idênticos. ZIP completo validado com zipfile.testzip e comparação dos caminhos da versão base: nenhum arquivo removido.
