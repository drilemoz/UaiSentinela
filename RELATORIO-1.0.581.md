# Uai Sentinela 1.0.581+581 — relatório técnico

Base: ZIP 1.0.579+579 real; GitHub main retornou 1.0.575+575; pesquisa nas duas contas Drive não retornou ZIP mais recente. AGENTS.md lido e ajustado somente para a nova autorização explícita de download automático.

## Etapa 580 — Central de atualizações

- Cartões de versão instalada/disponível, tamanho, estado, velocidade, progresso e ETA; ações manuais mantidas.
- A consulta passou de 20 para até 40 releases, com cache compartilhado de até 60 s e refresh manual. Rascunhos e prereleases são excluídos. A release mais nova continua detectável mesmo sem APK elegível. Erros HTTP/JSON não equivalem a aplicativo atualizado.
- Histórico ordenado por build, incluindo versões intermediárias presentes na página consultada. Descrições reais, excertos de até 240 caracteres e conteúdo de até 16 mil caracteres por release; formatação simples de Markdown, URLs copiáveis, botão para a página oficial de cada tag. Ausência de descrição indicada explicitamente. Não foi consultada a API de releases em um aparelho; não há paginação além de 40 registros.
- Workflow usa --notes-file RELEASE-<versão>.md para novos rascunhos e atualização de rascunhos existentes; releases já publicadas continuam imutáveis.

## Etapa 581 — Download automático opcional

- Preferências nativas persistentes, inicialmente desligadas, com Wi-Fi não tarifado padrão. JobScheduler persistente (intervalo nominal de 60 min, sujeito a Doze, rede, energia, armazenamento e restrições do Android). Reconcilia agendamento ao retornar à HOME/central.
- Usa o executor serial e o diário AtomicFile já existentes do DownloadManager. Download manual e automático compartilham o mesmo enqueue. Nenhum segundo gerenciador ou instalador.
- Política de rede valida conectividade, ausência de roaming e restrição de dados em segundo plano antes de iniciar; DownloadManager recebe restrições de rede e roaming. Espaço exigido: APK mais reserva de 64 MiB.
- Em interrupções transitórias selecionadas, até três novas tentativas com intervalos mínimos de 1, 2 e 4 horas; rejeição criptográfica não é repetida automaticamente. Download em curso continua gerenciado pelo Android. Cancelar/descartar bloqueia re-download automático do mesmo build, até reativar a opção; manual continua disponível. Desligar preferência não cancela download em curso.
- Verifica SHA-256, tamanho, pacote, versionName/versionCode, assinatura e compatibilidade de bibliotecas nativas ABI. Instalação explícita pelo usuário, com nova verificação. Notificação de APK validado quando o estado for consultado pelo job ou pela tela; sujeita a permissão e às condições do agendamento.

## Limitações e pendências

- SDK Flutter, Android SDK e ADB indisponíveis no ambiente: flutter analyze, flutter test, build APK, assinatura real e testes no Moto G60 pendentes.
- Testes Kotlin/JVM exercitam política pura, não JobScheduler/DownloadManager Android. Testes Python são contratos estáticos. O mecanismo de conclusão não é instantâneo quando app fechado: depende de próxima execução elegível do job. Force-stop, reinício, mudanças de rede/economia de dados, retorno de tela, notificação e instalação devem ser testados em dispositivo.
- A janela preexistente entre enqueue do DownloadManager e gravação do diário não é transação atômica entre os dois serviços; falha abrupta nesse intervalo precisa de validação e eventual recuperação adicional.
- Histórico limitado à página mais recente de até 40 releases, não representa releases fora dessa janela. Formatação Markdown básica, links externos não são executados automaticamente. Sem evidência de correção física do primeiro toque da 577.
- Não foi feita publicação no GitHub nem upload/limpeza no Drive nesta entrega. LauncherActivity.kt não foi alterada.

## Validação executada

- 606 contratos estáticos do launcher aprovados durante o verificador geral.
- 25 regressões do atualizador, ABI, assinatura e distribuição aprovadas na rodada inicial; 23 contratos direcionados (incluindo 5 novos) aprovados após ajustes.
- 82 verificações Kotlin/JVM reais da política de rede, espaço e backoff aprovadas.
- Sincronização de metadados, contrato CI, baseline e destinos de imports locais aprovados (este último parcial por definição).
- Resultado geral: parcial; execução não concluída no ambiente nesta entrega.

## Medidas de arquivos modificados

| Arquivo | Linhas antes | Linhas depois | KiB antes | KiB depois |
|---|---:|---:|---:|---:|
| `.github/workflows/android-apk.yml` | 375 | 378 | 16.93 | 17.07 |
| `AGENTS.md` | 82 | 82 | 6.49 | 6.68 |
| `ARCHITECTURE.md` | 4310 | 4317 | 423.22 | 423.64 |
| `CHANGELOG.md` | 4904 | 4911 | 433.85 | 434.27 |
| `README.md` | 4248 | 4255 | 360.86 | 361.28 |
| `RELEASE-1.0.581.md` | 0 | 10 | 0.00 | 0.64 |
| `VALIDATION.md` | 3 | 3 | 0.14 | 0.14 |
| `android/app/src/main/AndroidManifest.xml` | 149 | 150 | 7.96 | 8.10 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/UaiSentinelaUpdateInstaller.kt` | 287 | 354 | 15.36 | 19.91 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherUpdateCenter.kt` | 49 | 51 | 2.04 | 2.21 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherUpdateClient.kt` | 77 | 77 | 3.62 | 3.67 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/UpdateAutomationPolicy.kt` | 0 | 15 | 0.00 | 0.82 |
| `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/UpdateSchedule.kt` | 0 | 92 | 0.00 | 5.25 |
| `android/app/src/main/res/xml/gemini_backup_rules.xml` | 6 | 7 | 0.30 | 0.37 |
| `app_identity.json` | 10 | 10 | 0.34 | 0.34 |
| `github-manager.json` | 16 | 16 | 0.35 | 0.35 |
| `lib/app/app.dart` | 500 | 500 | 17.25 | 17.27 |
| `lib/core/app_metadata.dart` | 9 | 9 | 0.27 | 0.27 |
| `lib/screens/app_info_history_panels.dart` | 986 | 988 | 14.90 | 14.93 |
| `lib/screens/app_info_screen_components.dart` | 1838 | 1847 | 78.79 | 79.23 |
| `lib/screens/github_updates_screen.dart` | 254 | 287 | 11.37 | 14.53 |
| `lib/services/geoapify_map_search_service.dart` | 152 | 152 | 6.01 | 6.01 |
| `lib/services/geoapify_poi_service.dart` | 179 | 179 | 7.90 | 7.90 |
| `lib/services/github_release_update_service.dart` | 444 | 536 | 15.54 | 19.39 |
| `lib/services/map_cycling_route_service.dart` | 543 | 543 | 23.40 | 23.40 |
| `lib/services/map_destination_search_service.dart` | 1289 | 1289 | 49.41 | 49.41 |
| `lib/services/map_weather_service.dart` | 853 | 853 | 28.01 | 28.01 |
| `lib/services/offline_map_service.dart` | 1359 | 1359 | 45.12 | 45.12 |
| `lib/services/route_explorer_service.dart` | 1436 | 1436 | 51.09 | 51.09 |
| `lib/services/update_news_catalog.dart` | 28 | 28 | 0.92 | 0.95 |
| `lib/widgets/map_navigation_3d_view.dart` | 1187 | 1187 | 38.03 | 38.03 |
| `pubspec.yaml` | 45 | 45 | 1.05 | 1.05 |
| `test/github_release_update_test.dart` | 193 | 210 | 7.66 | 8.49 |
| `tool/AndroidManifest.xml` | 149 | 150 | 7.96 | 8.10 |
| `tool/android/UaiSentinelaUpdateInstaller.kt` | 287 | 354 | 15.36 | 19.91 |
| `tool/android/gemini_backup_rules.xml` | 4 | 5 | 0.15 | 0.23 |
| `tool/android/launcher_home/LauncherUpdateCenter.kt` | 49 | 51 | 2.04 | 2.21 |
| `tool/android/launcher_home/LauncherUpdateClient.kt` | 77 | 77 | 3.62 | 3.67 |
| `tool/android/launcher_home/UpdateAutomationPolicy.kt` | 0 | 15 | 0.00 | 0.82 |
| `tool/android/launcher_home/UpdateSchedule.kt` | 0 | 92 | 0.00 | 5.25 |
| `tool/kotlin_tests/UpdateAutomation581Test.kt` | 0 | 28 | 0.00 | 1.37 |
| `tool/test_update_automation_581.py` | 0 | 41 | 0.00 | 2.51 |
| `tool/verify_project.sh` | 3509 | 3509 | 273.62 | 273.66 |
| `tool/version_baseline.json` | 6 | 6 | 0.21 | 0.21 |

Nenhum arquivo da base foi removido. Os dois documentos desta entrega são gerados após esta tabela.

## Progresso

6 de 8 etapas implementadas em código (75%); validação física ainda pendente. Próxima versão 1.0.583: central do relógio, energia e revisão visual.
