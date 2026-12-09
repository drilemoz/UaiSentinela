# Relatório técnico — Uai Sentinela 1.0.597+597

## Base e escopo
- Base local confirmada: 1.0.596+596; SHA-256 `5368e3f9f3eaf1e307435f4cab2c4a503e23aa52cefe526b331ba3445ada7732`.
- GitHub main 1.0.594+594, commit 8c7d2db4b3699f0bef3ce08097c36cb799b6cba9; Android APK run 48411073420 concluído com sucesso. Não há build remoto da 596 ou 597 confirmado.
- Pasta Drive consultada e sem arquivos retornados. Não houve upload, exclusão ou publicação remota.
- Revisão final da implementação visual: 10/10 etapas da fila; não equivale à aprovação visual física. Inventário por arquivo em `docs/REVISAO-VISUAL-1.0.597.md`.

## Alterações
- 80 chamadas de AlertDialog revisadas; 53 recebem rolagem do conteúdo finito, mantendo ações e diálogos com listas/mídia/scroll próprios.
- Tema comum também na entrada QR, margens dos diálogos, popups 24 dp e cartões/listas normais alinhados aos tokens. Prévia de mídia mantém margens anteriores. SafeArea em quatro painéis; telas cheias e permissões preservadas.
- Controles do transmissor com menos colunas e altura natural na fonte ampliada; comandos, sessão e transmissão intactos.
- Editor e gerenciamento de widgets externos nativos com rolagem; confirmação de monitoramento de bateria usa contexto/estilo compartilhado; espelhos Android sincronizados.
- Três contratos históricos do transmissor atualizados para exigir cabeçalho compacto e preservar QR/REC/serviço. Limite de 380 linhas da central de diagnóstico mantido, sem relaxar CI.
- LauncherActivity: 2826 linhas / 156950 bytes, sem alteração.
- Nenhum arquivo da base foi removido. Sem alteração de dependências, permissões, protocolo, serviços, assinatura, algoritmos ou lógica do toque prolongado; serviços de mapas tiveram apenas user-agents sincronizados.

## Validação
- 632 contratos do launcher aprovados na bateria dirigida após ajustes nativos.
- 28 testes dirigidos aprovados, incluindo 7 novos contratos de revisão e 9 do transmissor.
- Metadados, baseline, notas, importações locais e contrato CI aprovados.
- Primeira execução integral encontrou teste legado de título do transmissor; os 3 contratos foram corrigidos. Uma execução por trecho identificou o limite de 380 linhas no diagnóstico, corrigido. Segunda execução integral atingiu limite de 110 s (124), registrou 1059 testes, 1058 aprovados e 1 pulado, sem falha até interrupção; ajustes finais de formatação ocorreram durante a execução. O trecho posterior também apontou uma referência legada a AppBar no verificador 67, atualizada para exigir UaiSentinelaModuleHeader sem retirar a regra de ocultar o cabeçalho em tela cheia. Esse contrato isolado passou. O guard antigo do botão Monitorar exigia 38 dp; agora exige o token de toque de 48 dp, rótulo preservado, e o botão usa densidade padrão. Bateria dirigida de 16 testes após esse ajuste aprovada. Não declarar verificador integral aprovado.
- Flutter/Dart e Android SDK indisponíveis; flutter analyze/test, APK 597 e teste físico pendentes. Testes de fonte não substituem a execução Android. Não foi reexecutada a bateria Kotlin/JVM completa da 591 nesta entrega.
- Próxima ação: publicar pelo fluxo do usuário, confirmar build e validar Moto G60, especialmente toque longo, fonte, tema, rotação e fluxos reais de câmera/mapa.

## Arquivos modificados (71 da base)

- `ARCHITECTURE.md`: 4386 → 4394 linhas; 437827 → 438249 bytes.
- `CHANGELOG.md`: 4980 → 4980 linhas; 448714 → 448714 bytes.
- `README.md`: 4324 → 4332 linhas; 373976 → 374398 bytes.
- `VALIDATION.md`: 32 → 36 linhas; 1546 → 1636 bytes.
- `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherEnergyDialog.kt`: 162 → 163 linhas; 9927 → 10007 bytes.
- `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherExternalWidget.kt`: 708 → 709 linhas; 44052 → 44179 bytes.
- `app_identity.json`: 10 → 10 linhas; 352 → 352 bytes.
- `github-manager.json`: 16 → 16 linhas; 354 → 354 bytes.
- `lib/app/app.dart`: 500 → 502 linhas; 17688 → 17742 bytes.
- `lib/core/app_metadata.dart`: 9 → 9 linhas; 278 → 278 bytes.
- `lib/core/uaisentinela_design.dart`: 275 → 280 linhas; 10496 → 10698 bytes.
- `lib/main.dart`: 70 → 71 linhas; 2217 → 2253 bytes.
- `lib/modules/meu_celular/background_energy_screen.dart`: 126 → 126 linhas; 10546 → 10582 bytes.
- `lib/modules/meu_celular/battery_watch_tile.dart`: 126 → 127 linhas; 6027 → 6055 bytes.
- `lib/modules/meu_celular/energy_alert_settings.dart`: 27 → 27 linhas; 2007 → 2025 bytes.
- `lib/modules/meu_celular/remote_battery_screen.dart`: 378 → 379 linhas; 19855 → 19897 bytes.
- `lib/screens/advanced_settings_screen.dart`: 221 → 222 linhas; 7831 → 7894 bytes.
- `lib/screens/api_services_setup_screen.dart`: 489 → 490 linhas; 21162 → 21188 bytes.
- `lib/screens/app_info_history_panels.dart`: 1006 → 1008 linhas; 15558 → 15588 bytes.
- `lib/screens/app_info_screen_components.dart`: 1933 → 1943 linhas; 85403 → 85888 bytes.
- `lib/screens/appearance_settings_screen.dart`: 117 → 118 linhas; 4117 → 4185 bytes.
- `lib/screens/audio_settings_screen.dart`: 570 → 572 linhas; 21884 → 21946 bytes.
- `lib/screens/camera_mode_screen.dart`: 771 → 773 linhas; 26438 → 26492 bytes.
- `lib/screens/data_usage_screen.dart`: 449 → 451 linhas; 15777 → 15831 bytes.
- `lib/screens/error_center_screen.dart`: 380 → 380 linhas; 13610 → 13635 bytes.
- `lib/screens/esp32_settings_screen.dart`: 980 → 981 linhas; 36288 → 36314 bytes.
- `lib/screens/esp32_setup_wizard.dart`: 1272 → 1273 linhas; 48226 → 48290 bytes.
- `lib/screens/events_screen.dart`: 365 → 366 linhas; 13431 → 13457 bytes.
- `lib/screens/events_screen_actions.dart`: 198 → 200 linhas; 7045 → 7151 bytes.
- `lib/screens/gemini_map_settings_screen.dart`: 210 → 211 linhas; 8926 → 8952 bytes.
- `lib/screens/github_updates_screen.dart`: 303 → 304 linhas; 15706 → 15732 bytes.
- `lib/screens/google_maps_key_screen.dart`: 296 → 297 linhas; 11965 → 11991 bytes.
- `lib/screens/launch_mode_screen.dart`: 245 → 246 linhas; 8156 → 8243 bytes.
- `lib/screens/map_monitoring_screen.dart`: 7315 → 7319 linhas; 309529 → 309633 bytes.
- `lib/screens/mcrp_camera_screen.dart`: 713 → 715 linhas; 26609 → 26661 bytes.
- `lib/screens/monitor_screen.dart`: 1351 → 1354 linhas; 52321 → 52397 bytes.
- `lib/screens/monitor_screen_map_explorer.dart`: 712 → 712 linhas; 35782 → 35800 bytes.
- `lib/screens/multi_camera_screen.dart`: 530 → 534 linhas; 19067 → 19175 bytes.
- `lib/screens/multi_camera_screen_components.dart`: 440 → 441 linhas; 16142 → 16183 bytes.
- `lib/screens/multi_camera_screen_lan_discovery.dart`: 206 → 208 linhas; 9391 → 9508 bytes.
- `lib/screens/native_transmitter_screen.dart`: 750 → 755 linhas; 32993 → 33577 bytes.
- `lib/screens/partner_api_key_screen.dart`: 204 → 205 linhas; 8070 → 8096 bytes.
- `lib/screens/presets_screen.dart`: 93 → 95 linhas; 3781 → 3873 bytes.
- `lib/screens/remote_gallery_screen.dart`: 559 → 560 linhas; 23030 → 23160 bytes.
- `lib/screens/statistics_screen.dart`: 141 → 141 linhas; 6432 → 6492 bytes.
- `lib/screens/storage_backup_screen.dart`: 281 → 283 linhas; 13477 → 13567 bytes.
- `lib/screens/trip_planning_screen.dart`: 2055 → 2057 linhas; 88398 → 88470 bytes.
- `lib/services/geoapify_map_search_service.dart`: 152 → 152 linhas; 6152 → 6152 bytes.
- `lib/services/geoapify_poi_service.dart`: 179 → 179 linhas; 8092 → 8092 bytes.
- `lib/services/map_cycling_route_service.dart`: 543 → 543 linhas; 23958 → 23958 bytes.
- `lib/services/map_destination_search_service.dart`: 1289 → 1289 linhas; 50600 → 50600 bytes.
- `lib/services/map_weather_service.dart`: 853 → 853 linhas; 28682 → 28682 bytes.
- `lib/services/offline_map_service.dart`: 1359 → 1359 linhas; 46206 → 46206 bytes.
- `lib/services/route_explorer_service.dart`: 1436 → 1436 linhas; 52321 → 52321 bytes.
- `lib/services/update_news_catalog.dart`: 29 → 29 linhas; 1020 → 1007 bytes.
- `lib/widgets/diagnostic_recovery_host.dart`: 176 → 177 linhas; 7319 → 7353 bytes.
- `lib/widgets/export_destination_dialog.dart`: 39 → 40 linhas; 1299 → 1323 bytes.
- `lib/widgets/map_navigation_3d_view.dart`: 1187 → 1187 linhas; 38944 → 38944 bytes.
- `lib/widgets/mcrp_remote_controls.dart`: 583 → 584 linhas; 24756 → 24786 bytes.
- `lib/widgets/object_filter_dialog.dart`: 174 → 176 linhas; 6810 → 6983 bytes.
- `lib/widgets/offline_map_manager_sheet.dart`: 1700 → 1704 linhas; 71082 → 71209 bytes.
- `lib/widgets/session_status_panel_components.dart`: 668 → 669 linhas; 23273 → 23308 bytes.
- `pubspec.yaml`: 45 → 45 linhas; 1074 → 1074 bytes.
- `tool/android/launcher_home/LauncherEnergyDialog.kt`: 162 → 163 linhas; 9927 → 10007 bytes.
- `tool/android/launcher_home/LauncherExternalWidget.kt`: 708 → 709 linhas; 44052 → 44179 bytes.
- `tool/test_native_default_transmitter_278.py`: 45 → 45 linhas; 2469 → 2496 bytes.
- `tool/test_transmitter_redesign_283.py`: 49 → 50 linhas; 2660 → 2713 bytes.
- `tool/test_transmitter_remote_rec_276.py`: 53 → 54 linhas; 2966 → 3019 bytes.
- `tool/verify_project.sh`: 3512 → 3514 linhas; 280417 → 280611 bytes.
- `tool/verify_release_67.py`: 50 → 50 linhas; 3294 → 3312 bytes.
- `tool/version_baseline.json`: 6 → 6 linhas; 275 → 295 bytes.
