# Inventário visual 1.0.596

Inventário estático de ocorrências: não representa validação física nem prova de ausência de overflow.

## Cabeçalhos restantes

- `home_screen_redesign.dart`: cabeçalho próprio da Home com controles específicos.
- `phone_pairing_scanner_screen.dart`: barra escura sobre scanner, preservada por contraste e fluxo de leitura.
- `uaisentinela_ui.dart`: implementação do cabeçalho compartilhado.
- Mapa principal e vídeo em tela cheia/paisagem: mantêm HUD e navegação próprios.
- Diálogos de permissões Android: não migrados.

## Ocorrências Flutter por arquivo

| Arquivo | AppBar | Card | AlertDialog | Dialog | Bottom sheet |
|---|---:|---:|---:|---:|---:|
| `lib/app/app.dart` | 0 | 0 | 2 | 0 | 0 |
| `lib/modules/meu_celular/background_energy_screen.dart` | 0 | 0 | 3 | 0 | 0 |
| `lib/modules/meu_celular/battery_watch_tile.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/modules/meu_celular/energy_alert_settings.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/modules/meu_celular/meu_celular_screen.dart` | 0 | 2 | 0 | 0 | 0 |
| `lib/modules/meu_celular/remote_battery_screen.dart` | 0 | 2 | 2 | 0 | 0 |
| `lib/modules/meu_celular/remote_energy_history_screen.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/screens/advanced_settings_screen.dart` | 0 | 1 | 0 | 0 | 0 |
| `lib/screens/alerts_clips_screen.dart` | 0 | 2 | 1 | 0 | 0 |
| `lib/screens/api_service_help.dart` | 0 | 1 | 1 | 0 | 1 |
| `lib/screens/api_services_setup_screen.dart` | 0 | 2 | 2 | 0 | 0 |
| `lib/screens/appearance_settings_screen.dart` | 0 | 1 | 0 | 0 | 0 |
| `lib/screens/audio_settings_screen.dart` | 0 | 2 | 2 | 0 | 0 |
| `lib/screens/bike_mode_screen_components.dart` | 0 | 1 | 0 | 0 | 0 |
| `lib/screens/camera_mode_screen.dart` | 0 | 0 | 2 | 0 | 0 |
| `lib/screens/clock_dashboard_screen.dart` | 0 | 1 | 0 | 0 | 0 |
| `lib/screens/data_usage_screen.dart` | 0 | 7 | 2 | 0 | 0 |
| `lib/screens/error_center_screen.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/screens/error_center_screen_components.dart` | 0 | 1 | 0 | 0 | 0 |
| `lib/screens/esp32_settings_screen.dart` | 0 | 4 | 1 | 0 | 1 |
| `lib/screens/esp32_setup_wizard.dart` | 0 | 5 | 0 | 0 | 0 |
| `lib/screens/events_screen.dart` | 0 | 1 | 1 | 0 | 0 |
| `lib/screens/events_screen_actions.dart` | 0 | 0 | 1 | 1 | 0 |
| `lib/screens/gemini_map_assistant_screen.dart` | 0 | 2 | 0 | 0 | 0 |
| `lib/screens/gemini_map_settings_screen.dart` | 0 | 2 | 1 | 0 | 0 |
| `lib/screens/github_updates_screen.dart` | 0 | 6 | 1 | 0 | 0 |
| `lib/screens/google_maps_key_screen.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/screens/home_screen.dart` | 0 | 0 | 1 | 0 | 1 |
| `lib/screens/home_screen_redesign.dart` | 1 | 0 | 0 | 0 | 1 |
| `lib/screens/launch_mode_screen.dart` | 0 | 1 | 0 | 0 | 0 |
| `lib/screens/map_monitoring_screen.dart` | 0 | 4 | 6 | 1 | 1 |
| `lib/screens/map_monitoring_screen_camera_bike_widgets.dart` | 0 | 1 | 0 | 0 | 0 |
| `lib/screens/map_monitoring_screen_control_widgets.dart` | 0 | 1 | 0 | 0 | 0 |
| `lib/screens/map_monitoring_screen_telemetry_widgets.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/screens/map_workspace_shell.dart` | 0 | 0 | 0 | 0 | 1 |
| `lib/screens/mcrp_camera_screen.dart` | 0 | 0 | 4 | 0 | 0 |
| `lib/screens/monitor_screen.dart` | 0 | 0 | 2 | 0 | 5 |
| `lib/screens/monitor_screen_ai_tools.dart` | 0 | 0 | 1 | 0 | 2 |
| `lib/screens/monitor_screen_fullscreen.dart` | 0 | 0 | 0 | 0 | 1 |
| `lib/screens/monitor_screen_map_explorer.dart` | 0 | 1 | 1 | 0 | 2 |
| `lib/screens/monitor_screen_mcrp_support.dart` | 0 | 0 | 0 | 0 | 1 |
| `lib/screens/monitor_screen_multicamera.dart` | 0 | 0 | 0 | 0 | 1 |
| `lib/screens/monitor_screen_portrait.dart` | 0 | 0 | 0 | 0 | 3 |
| `lib/screens/multi_camera_screen.dart` | 0 | 0 | 4 | 0 | 0 |
| `lib/screens/multi_camera_screen_components.dart` | 0 | 2 | 1 | 0 | 0 |
| `lib/screens/multi_camera_screen_editor.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/screens/multi_camera_screen_lan_discovery.dart` | 0 | 1 | 3 | 0 | 0 |
| `lib/screens/native_transmitter_screen.dart` | 0 | 5 | 2 | 1 | 0 |
| `lib/screens/partner_api_key_screen.dart` | 0 | 2 | 1 | 0 | 0 |
| `lib/screens/phone_pairing_scanner_screen.dart` | 1 | 0 | 0 | 0 | 0 |
| `lib/screens/presets_screen.dart` | 0 | 1 | 1 | 0 | 0 |
| `lib/screens/registered_api_keys_screen.dart` | 0 | 3 | 0 | 0 | 0 |
| `lib/screens/remote_gallery_screen.dart` | 0 | 3 | 1 | 1 | 1 |
| `lib/screens/rtsp_camera_editor_dialog.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/screens/statistics_screen.dart` | 0 | 2 | 0 | 0 | 0 |
| `lib/screens/storage_backup_screen.dart` | 0 | 4 | 3 | 0 | 0 |
| `lib/screens/system_health_screen.dart` | 0 | 1 | 0 | 0 | 0 |
| `lib/screens/system_health_screen_components.dart` | 0 | 2 | 0 | 0 | 0 |
| `lib/screens/trip_planning_offline_widgets.dart` | 0 | 1 | 0 | 0 | 0 |
| `lib/screens/trip_planning_screen.dart` | 0 | 5 | 3 | 1 | 0 |
| `lib/screens/trip_planning_stage_navigation.dart` | 0 | 1 | 0 | 0 | 0 |
| `lib/widgets/diagnostic_recovery_host.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/widgets/export_destination_dialog.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/widgets/help_button.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/widgets/map_poi_details_sheet.dart` | 0 | 2 | 0 | 0 | 0 |
| `lib/widgets/map_radio_panel.dart` | 0 | 0 | 0 | 0 | 1 |
| `lib/widgets/map_workspace_mode_picker.dart` | 0 | 0 | 0 | 0 | 1 |
| `lib/widgets/mcrp_remote_controls.dart` | 0 | 1 | 2 | 0 | 0 |
| `lib/widgets/object_filter_dialog.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/widgets/offline_map_manager_sheet.dart` | 0 | 1 | 8 | 0 | 1 |
| `lib/widgets/remote_bike_status_panel.dart` | 0 | 2 | 0 | 0 | 0 |
| `lib/widgets/session_status_panel_components.dart` | 0 | 0 | 0 | 1 | 1 |
| `lib/widgets/smart_alert_rules_dialog.dart` | 0 | 0 | 1 | 0 | 0 |
| `lib/widgets/uaisentinela_settings_ui.dart` | 0 | 1 | 0 | 0 | 0 |
| `lib/widgets/uaisentinela_ui.dart` | 1 | 0 | 0 | 0 | 0 |
| `lib/widgets/update_news_dialog.dart` | 0 | 0 | 1 | 0 | 0 |

## Ocorrências nativas (fonte bootstrap)

| Arquivo | AlertDialog.Builder | Dialog | PopupWindow |
|---|---:|---:|---:|
| `tool/android/launcher_home/LauncherActivity.kt` | 9 | 0 | 0 |
| `tool/android/launcher_home/LauncherAppNamesDialog.kt` | 1 | 0 | 0 |
| `tool/android/launcher_home/LauncherAppearanceDialog.kt` | 3 | 0 | 0 |
| `tool/android/launcher_home/LauncherClockDialog.kt` | 0 | 1 | 0 |
| `tool/android/launcher_home/LauncherClockEditors.kt` | 2 | 0 | 0 |
| `tool/android/launcher_home/LauncherContextMenu.kt` | 1 | 0 | 0 |
| `tool/android/launcher_home/LauncherContextPopup.kt` | 0 | 0 | 1 |
| `tool/android/launcher_home/LauncherDiagnostics.kt` | 1 | 0 | 0 |
| `tool/android/launcher_home/LauncherEnergyDialog.kt` | 1 | 1 | 0 |
| `tool/android/launcher_home/LauncherExpandedFolder.kt` | 0 | 1 | 0 |
| `tool/android/launcher_home/LauncherExternalWidget.kt` | 6 | 0 | 0 |
| `tool/android/launcher_home/LauncherFolderDialogs.kt` | 2 | 0 | 0 |
| `tool/android/launcher_home/LauncherGestureSettings.kt` | 2 | 0 | 0 |
| `tool/android/launcher_home/LauncherPageDialogs.kt` | 2 | 0 | 0 |
| `tool/android/launcher_home/LauncherSettingsMenu.kt` | 1 | 0 | 0 |
| `tool/android/launcher_home/LauncherSettingsUi.kt` | 2 | 0 | 0 |
| `tool/android/launcher_home/LauncherShortcutEditor.kt` | 1 | 0 | 0 |
| `tool/android/launcher_home/LauncherSyncCenter.kt` | 13 | 0 | 0 |
| `tool/android/launcher_home/LauncherWidgetSettings.kt` | 1 | 0 | 0 |

Pendência: revisão manual detalhada dos demais cartões e diálogos, e validação de tema, fonte, rotação, teclado e acessibilidade em aparelho.
