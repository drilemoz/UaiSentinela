# Uai Sentinela 1.0.590+590 — Padronização visual 589–590

Base local 1.0.588+588, extraída do ZIP e conferida no pubspec. GitHub main 1.0.584+584; pesquisa em duas contas Drive sem resultados. Sem publicação ou exclusão remota.

## 589 — Widgets, relógio e gestos
- Editores de aparência/posição do relógio, widgets internos e gestos usam título customizado compartilhado e fechar à direita; mantém Salvar/Cancelar e Limpar quando existente. Fechar descarta o rascunho.
- Editor de posição do widget externo: painel de controles com tema, raio e área de toque comuns, preservando geometria, arraste, redimensionamento e transação.
- Central nativa do relógio com cabeçalho fixo fora do ScrollView, margens de 16 dp e cartões de 18 dp com intervalo de 10 dp; a central Flutter usa cabeçalho compartilhado e SafeArea. Mantidos cache de clima, fontes de dados, periodicidade, atalhos e permissões.

## 590 — Energia, Meu celular e AL Sistemas
- Central nativa de energia mantém cabeçalho fixo e cartões do tema; métricas empilham em larguras abaixo de 360 dp ou fonte acima de 1,2. Mantém leitura compartilhada e controle do serviço existente.
- Meu celular: troca da grade de altura fixa por Wrap com largura calculada por fonte e espaço disponível, sem reduzir artificialmente a fonte dos valores. Cabeçalho comum em Meu celular, energia em segundo plano, outros aparelhos, histórico remoto e posição enviada.
- Central nativa AL Sistemas: ajuda vetorial e fechar fixos fora da rolagem, raio do popup de 24 dp. A tela Flutter de QR usa cabeçalho comum. Fluxo de pareamento, revisão, consentimento e relatórios permanece inalterado.
- Sem alterações em algoritmos de gesto, sensores, permissões, intervalos de coleta, navegação de módulos, serviços ou atualizador. Padronização dos controles de confirmação do sistema e de outros módulos segue nas próximas etapas.

## Dimensão
| Arquivo | Linhas antes | Linhas depois | Bytes antes | Bytes depois |
|---|---:|---:|---:|---:|
| LauncherSettingsUi.kt | 200 | 207 | 12377 | 12919 |
| LauncherWidgetSettings.kt | 107 | 108 | 6153 | 6292 |
| LauncherGestureSettings.kt | 69 | 70 | 4274 | 4471 |
| LauncherClockEditors.kt | 103 | 105 | 7084 | 7373 |
| LauncherClockDialog.kt | 162 | 167 | 9952 | 10372 |
| LauncherEnergyDialog.kt | 153 | 162 | 9139 | 9927 |
| LauncherSyncCenter.kt | 713 | 717 | 51993 | 52300 |
| LauncherWidgetGridEditor.kt | 89 | 99 | 5019 | 5775 |
| LauncherActivity.kt | 2806 | 2806 | 155828 | 155828 |
| clock_dashboard_screen.dart | 273 | 276 | 11215 | 11375 |
| al_sync_qr_screen.dart | 61 | 63 | 2289 | 2344 |
| meu_celular_screen.dart | 378 | 384 | 16491 | 16825 |
| background_energy_screen.dart | 124 | 126 | 10494 | 10546 |
| remote_battery_screen.dart | 376 | 378 | 19803 | 19855 |
| remote_energy_history_screen.dart | 40 | 42 | 2790 | 2842 |
| remote_position_map.dart | 59 | 61 | 3190 | 3248 |

## Validação

- 628 testes estáticos do launcher aprovados (622 anteriores + 6 novos).
- 56 contratos direcionados dos módulos Meu celular e atualizador aprovados, incluindo 19 do atualizador.
- `check_version_sync.py`, `check_release_consistency.py`, `check_latest_baseline.py` e `check_ci_contract.py` aprovados.
- `verify_project.sh`: executado; interrompido após 12 segundos (exit 124), sem falhas na execução final capturada.
- Flutter, Dart e Android SDK não disponíveis: analyze, testes Flutter, compilação APK e testes físicos pendentes. Não há validação visual por captura da nova versão.
- Testar fontes ampliadas, rotação, janelas pequenas, teclado, áreas de toque, fechamento sem salvar, edição de widget e consentimentos de sincronização.

## Progresso
6/10 etapas implementadas (60%). Próxima 592: APIs, armazenamento, backup, diagnósticos, histórico e estatísticas.
