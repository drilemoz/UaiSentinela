# Uai Sentinela 1.0.588+588 — Padronização visual 587–588

Base local confirmada 1.0.586+586. GitHub main 1.0.584+584; pesquisa nas duas contas Drive sem resultados. Sem publicação ou exclusão remota.

## 587 — Atualizações
- Cabeçalho compartilhado, retorno à direita quando a rota permite e uma única ação de consulta, desabilitada durante operações incompatíveis. Versão instalada e última publicada em colunas, empilhadas em largura pequena ou fonte ampliada. Se não houver publicação conhecida, exibe travessão; em erro ou consulta pendente, distingue última conhecida de publicada. Não simula versão remota.
- Estado consolidado; data em formato brasileiro; preferências com mesmo padding e divisor. Download/instalação em cartões. Histórico expansível com chave por tag, margem padrão, notas reais, links automáticos de comparação suprimidos da apresentação e preservados nas notas originais. Resumo omite URLs brutas; conteúdo e release oficial seguem acessíveis.
- Mantidos DownloadManager, JobScheduler, SHA-256, ABI, pacote, assinatura, confirmação manual, cancelamento e preferências. Sem alteração do fluxo nativo de downloads ou da seleção de releases.

## 588 — Configurações
- Menu nativo com cabeçalho e pesquisa fora do ScrollView, margem 16 dp, espaço de 10 dp entre categorias/opções, versão real apenas na raiz sem pesquisa. Ícones/linhas reutilizáveis; layout adaptável à fonte. 33 rotas preservadas. Alteração no estilo compartilhado navigationRow também afeta outros consumidores desse componente.
- Editores de aparência HOME, gaveta, dock e ícones com cabeçalho fixo, ajuda e fechar (equivalente a cancelar edição); mantidos Salvar, Restaurar, Cancelar e confirmação de restauração.
- Ajustes gerais e aparência Flutter adotam cabeçalho comum. O título redundante dos ajustes gerais foi removido. Não altera preferências ou navegação persistida.

## Validação
- 622 testes estáticos do launcher aprovados (618 anteriores + 4 novos); 19 contratos do atualizador aprovados. Versionamento, release e base sincronizados. Novo teste Dart de notas antigas incluído, não executado localmente.
- Verificador geral iniciado, interrompido por limite de execução, sem falha registrada no trecho capturado. Flutter/Dart indisponíveis: analyze, testes Flutter, APK e teste de interação/altura real no Moto G60 pendentes. Cabeçalhos fixos e teclado precisam de validação em janela baixa e fonte ampliada.
- SDK 36, assinatura, workflow e identidade preservados. Não houve alteração da LauncherActivity.

## Dimensão
| Arquivo | Linhas antes | Linhas depois | Bytes antes | Bytes depois |
|---|---:|---:|---:|---:|
| github_updates_screen.dart | 287 | 303 | 14883 | 15706 |
| github_release_update_service.dart | 536 | 544 | 19853 | 20237 |
| settings_screen.dart | 355 | 348 | 13702 | 13485 |
| appearance_settings_screen.dart | 117 | 117 | 4098 | 4117 |
| LauncherSettingsMenu.kt | 126 | 128 | 7553 | 7921 |
| LauncherSettingsUi.kt | 199 | 200 | 12214 | 12377 |
| LauncherAppearanceDialog.kt | 315 | 320 | 25699 | 26319 |
| LauncherActivity.kt | 2806 | 2806 | 155828 | 155828 |

## Progresso
4/10 etapas implementadas (40%); próxima 590: widgets, relógio, gestos, energia, celular e sincronização. Percentual não equivale a validação física.
