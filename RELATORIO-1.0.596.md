# Relatório técnico — Uai Sentinela 1.0.596+596

## Base
ZIP 594+594, SHA-256 6bd3c92bdd8207353263811b09277c7b59b1c161fb2f2af00e9c72e785e7ddc4. GitHub main pubspec 594; consulta à pasta Drive retornou sem arquivos. Nenhum upload, publicação ou exclusão remota.

## Etapa mapas e planejamento (595 renumerada)
Cabeçalhos compartilhados no planejamento, seleção offline e busca Gemini. Margens 16 dp e raios compartilhados na prévia de rota, diálogos centralizados, camadas e detalhes de POI. Seletores com área mínima de 48 dp, prévia com alternativas em faixa de 48 dp e ações originais mantidas. Mapas e serviços de rota, GPS, cache, previsão, navegação e download mantidos; apenas user-agents atualizados nos serviços.

## Etapa câmeras/monitoramento e revisão (596)
Cabeçalhos comuns na central de câmeras, ao vivo, transmissor, monitor, câmera remota, leitor QR, Media3, presets e configurações auxiliares. Títulos ricos preservados na escala normal, simplificados na fonte ampliada para reduzir altura. Central multicâmera usa lista em fonte ampliada; cartões, botões e editores com tokens compartilhados; RTSP e monitoramento recebem ajustes visuais. Transmissão continua sem voltar implícito, e tela cheia/paisagem preservam seus modos. Sem mudanças nos serviços ou código nativo. Revisão adicional de Sobre, áudio, acesso inicial, bike, ESP32 e modo inicial. Inventário de AppBar e contagem de cartões/diálogos Flutter e nativos anexado ao código. Não alegamos revisão detalhada de todos os componentes restantes; por isso mantemos 90% até completar a última etapa, não 100%.

## Arquivos modificados (linhas / bytes antes → depois)
- `ARCHITECTURE.md`: 4378 / 437380 → 4386 / 437827.
- `CHANGELOG.md`: 4972 / 448267 → 4980 / 448714.
- `README.md`: 4316 / 373529 → 4324 / 373976.
- `VALIDATION.md`: 24 / 1099 → 32 / 1546.
- `app_identity.json`: 10 / 352 → 10 / 352.
- `github-manager.json`: 16 / 354 → 16 / 354.
- `lib/core/app_metadata.dart`: 9 / 278 → 9 / 278.
- `lib/screens/access_guide_screen.dart`: 492 / 18676 → 494 / 18776.
- `lib/screens/advanced_settings_screen.dart`: 221 / 7792 → 221 / 7831.
- `lib/screens/app_info_history_panels.dart`: 1004 / 15528 → 1006 / 15558.
- `lib/screens/app_info_screen.dart`: 103 / 3316 → 104 / 3370.
- `lib/screens/app_info_screen_components.dart`: 1923 / 84905 → 1933 / 85403.
- `lib/screens/audio_settings_screen.dart`: 568 / 21785 → 570 / 21884.
- `lib/screens/bike_mode_screen.dart`: 364 / 12860 → 366 / 12961.
- `lib/screens/esp32_settings_screen.dart`: 977 / 36139 → 980 / 36288.
- `lib/screens/esp32_setup_wizard.dart`: 1274 / 48260 → 1272 / 48226.
- `lib/screens/gemini_map_assistant_screen.dart`: 166 / 6806 → 167 / 6860.
- `lib/screens/launch_mode_screen.dart`: 243 / 8064 → 245 / 8156.
- `lib/screens/mcrp_camera_screen.dart`: 712 / 26543 → 713 / 26609.
- `lib/screens/media3_rtsp_test_screen.dart`: 254 / 9692 → 255 / 9746.
- `lib/screens/monitor_connect_screen.dart`: 267 / 9833 → 266 / 9870.
- `lib/screens/monitor_screen.dart`: 1348 / 52177 → 1351 / 52321.
- `lib/screens/monitor_screen_components_dashboard.dart`: 387 / 11632 → 387 / 11698.
- `lib/screens/monitor_screen_detection_panel.dart`: 245 / 8966 → 245 / 9010.
- `lib/screens/multi_camera_screen.dart`: 526 / 18791 → 530 / 19067.
- `lib/screens/multi_camera_screen_components.dart`: 440 / 16079 → 440 / 16142.
- `lib/screens/multi_camera_screen_editor.dart`: 246 / 10691 → 246 / 10732.
- `lib/screens/native_transmitter_screen.dart`: 749 / 32984 → 750 / 32993.
- `lib/screens/offline_area_selection_screen.dart`: 375 / 14024 → 375 / 14063.
- `lib/screens/presets_screen.dart`: 92 / 3727 → 93 / 3781.
- `lib/screens/remote_gallery_screen.dart`: 559 / 23018 → 559 / 23030.
- `lib/screens/rtsp_camera_editor_dialog.dart`: 509 / 21259 → 510 / 21343.
- `lib/screens/trip_planning_screen.dart`: 2053 / 88247 → 2055 / 88398.
- `lib/services/geoapify_map_search_service.dart`: 152 / 6152 → 152 / 6152.
- `lib/services/geoapify_poi_service.dart`: 179 / 8092 → 179 / 8092.
- `lib/services/map_cycling_route_service.dart`: 543 / 23958 → 543 / 23958.
- `lib/services/map_destination_search_service.dart`: 1289 / 50600 → 1289 / 50600.
- `lib/services/map_weather_service.dart`: 853 / 28682 → 853 / 28682.
- `lib/services/offline_map_service.dart`: 1359 / 46206 → 1359 / 46206.
- `lib/services/route_explorer_service.dart`: 1436 / 52321 → 1436 / 52321.
- `lib/services/update_news_catalog.dart`: 27 / 784 → 29 / 1020.
- `lib/widgets/map_centered_dialog.dart`: 73 / 2332 → 74 / 2436.
- `lib/widgets/map_layer_picker_panel.dart`: 335 / 12972 → 336 / 13103.
- `lib/widgets/map_navigation_3d_view.dart`: 1187 / 38944 → 1187 / 38944.
- `lib/widgets/map_poi_details_sheet.dart`: 398 / 13881 → 399 / 14004.
- `lib/widgets/map_route_preview_card.dart`: 178 / 7856 → 177 / 7880.
- `lib/widgets/uaisentinela_ui.dart`: 405 / 12862 → 409 / 13025.
- `pubspec.yaml`: 45 / 1074 → 45 / 1074.
- `tool/verify_project.sh`: 3511 / 280360 → 3512 / 280417.
- `tool/version_baseline.json`: 6 / 274 → 6 / 275.

## LauncherActivity
- `android/app/src/main/kotlin/alsistemas/uaisentinela/launcher/LauncherActivity.kt`: 2826 linhas, 156950 bytes; sem mudanças.
- `tool/android/launcher_home/LauncherActivity.kt`: 2826 linhas, 156950 bytes; sem mudanças.

# Validação 1.0.596+596

- Cinco novos contratos estáticos de mapas/câmeras aprovados. Bateria dirigida pós-alterações: 32 testes aprovados (inclui os cinco e regressões anteriores).
- `tool/verify_project.sh`: execução limitada a 70 s, código 124. Foram registrados 910 testes em 56 baterias, 909 aprovados e 1 pulado; nenhuma falha até a interrupção. Essa execução começou antes dos últimos ajustes de tokens visuais; não equivale à aprovação integral do ZIP final.
- Versionamento, consistência de release, baseline e contrato CI conferidos. Regras de Flutter analyze estrito preservadas.
- Flutter/Dart e Android SDK indisponíveis. Flutter analyze, Flutter test, compilação APK e teste físico não executados. Kotlin/JVM completo não reexecutado nesta entrega; código nativo intacto.
- Não foi confirmado o resultado do build remoto da 594; main foi conferido na versão 594.
- Inventário textual disponível em `docs/INVENTARIO-VISUAL-1.0.596.md`. Ainda falta revisão manual detalhada dos demais cartões/diálogos e validação física. Fila conservadora: 90% (9/10 etapas); etapa final iniciada, não certificada como concluída.

## Próximo passo
Confirmar build e concluir revisão visual final dos diálogos/cartões restantes; validar fonte ampliada, tema, rotação, tela pequena, teclado, TalkBack, toque prolongado e fluxos reais de mapas/câmera.
