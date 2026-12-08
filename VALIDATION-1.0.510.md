# Validação 1.0.510+510 — 08/12/2026

- Base: ZIP local 1.0.509+509; GitHub main 1.0.508+508; pasta Drive consultada, sem arquivos. Nenhuma alteração remota.
- Build 63: `tool/test_ui_diagnostics_319.py`, `test_capture_in_material_app`, falhava porque exigia lista de um único observador. Agora verifica a presença dos dois observadores sem exigir lista exclusiva. Os seis testes passaram, incluindo o que bloqueou a CI.
- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 425 testes estáticos aprovados (cinco novos).
- `python3 -m unittest -q tool/test_ui_diagnostics_319.py tool/test_map_background_refactor_349.py tool/test_launcher_maps_510.py`: 15 aprovados (cinco deles já contados na suíte de launcher).
- Kotlin/JVM: `LauncherWidgetPolicyTest` compilado com `LauncherModuleRequest.kt` e `LauncherWidgetPolicy.kt`; 24 verificações aprovadas.
- `check_release_consistency.py`, `check_version_sync.py`, `check_latest_baseline.py`: aprovados.
- Verificador integral `tool/verify_project.sh` iniciado, interrompido por limite do ambiente; sem falhas no trecho executado. O teste específico do build 63 foi executado separadamente e aprovado. Não equivale à aprovação integral.
- Sem Flutter/Android SDK: analyze, testes Flutter, build e homologação no Moto G60 pendentes.
- Incidente do dispositivo é da versão 502, exportado pela 505: processo cached, reason 3, SIGKILL/status 9, trim 80, PSS 53.643 KiB. Não demonstra vazamento de memória. Limpeza adicional do cache de resultados de pesquisa quando inativo sob pressão é mitigação, não garantia de permanência do processo.
- HTTP 503 do Open-Meteo: cache preservado; após falha, consulta automática respeita 10 minutos, manual continua disponível. Não elimina a indisponibilidade do servidor.
- Bússola: falha esperada de sensor indisponível encerra a assinatura nesta sessão do mapa, descarta orientação antiga e mantém alternativas existentes por GPS/rota. Reabrir tela permite nova tentativa.
- Teste manual: Widgets e atalhos > Conteúdo > Mapas e localização > Salvar. Verificar que o toque abre o mapa compartilhado, não consulta localização na HOME e não cria rota adicional. Testar retorno, modo desktop, GPS indisponível, HTTP 503 e recuperação após encerramento pelo Android.
- Nenhum arquivo original removido; package, manifesto, permissões, assinatura, workflow e SDK 36 preservados.
