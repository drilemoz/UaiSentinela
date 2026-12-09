# Uai Sentinela 1.0.586+586 — Padronização visual (585–586)

Base confirmada: ZIP 1.0.584+584, GitHub main 1.0.584+584. A pesquisa Drive nas duas contas não retornou ZIP mais novo. Não houve envio ou exclusão remota.

## 585 — Componentes compartilhados
- Reaproveitamento de LauncherDesign, LauncherSettingsUi, uaisentinela_design.dart, uaisentinela_ui.dart e uaisentinela_settings_ui.dart.
- Tokens: margem 16 dp, espaço 10 dp entre cartões, raios 18/24/12 dp, alvo 48 dp e ícone 24 dp.
- Flutter: margem vertical padrão de 5 dp em cartões, diálogo 24 dp, controles e cabeçalho reutilizável. O novo cabeçalho é disponibilizado para migrações seguintes; ainda não foi aplicado a todos os módulos. Margens explícitas de telas existentes são mantidas. Grades de altura fixa e temas precisam de conferência no aparelho.
- Contrato e fila documentados em docs/DESIGN-SYSTEM-586.md.

## 586 — Pastas, gaveta e contexto
- Popup arredondado, cores do tema ativo e preferência de opacidade respeitada. Modo expandido opaco com barras compatíveis. Controles continuam funcionais.
- Ícones 64 dp, largura adaptável 2–4 colunas, altura de linha baseada na fonte real e área disponível calculada em fileiras inteiras. Cabeçalho compacto, sem contagem redundante em pasta não vazia. Rolagem preservada; em tela extremamente baixa pode haver uma única linha parcialmente visível para não bloquear o conteúdo. Margem interna 12 dp é exceção deliberada para permitir quatro colunas quando há espaço.
- Nomes menores apenas na pasta Sentinela, preservando catálogo, IDs e descrição acessível. Novo vetor distinto do launcher, respeitando overrides existentes.
- Gaveta separa título/ações em largura estreita ou fonte ampliada; pesquisa e gestos não alterados. Menu contextual arredondado, ícones 24 dp, toque 48 dp, destaque semântico para exclusão, rolagem.
- Ajustes em três contratos estáticos históricos para refletir o raio, tokens de toque e adoção do tema (quatro expectativas falharam e foram corrigidas); sem suprimir testes de navegação. Testes Kotlin históricos ampliados para a nova política.

## Validação
- 618 testes estáticos do launcher aprovados (613 anteriores + 5 novos).
- 19 testes direcionados de atualizações aprovados.
- 124 verificações Kotlin/JVM de ordenação e altura de pasta aprovadas.
- 19.063 verificações Kotlin/JVM de pasta, geometria e edição aprovadas.
- Verificadores release, version sync e latest baseline aprovados.
- Verificador geral iniciado, mas interrompido pelo limite da ferramenta; resultados parciais sem falhas registradas. Não equivale a aprovação completa.
- Flutter, Dart e Android SDK indisponíveis: flutter analyze, flutter test (incluindo novos testes de widget), APK e revisão física no Moto G60 pendentes. Sem validação visual real.
- SDK 36, assinatura, workflow, identidade e comportamento de atualização preservados.

## Dimensão dos componentes
| Arquivo | Linhas base | Linhas novas | Bytes base | Bytes novos |
|---|---:|---:|---:|---:|
| LauncherActivity.kt | 2798 | 2806 | 155038 | 155828 |
| LauncherDesign.kt | 54 | 62 | 2604 | 2964 |
| LauncherAppNamesDialog.kt | 176 | 192 | 12019 | 13463 |
| LauncherExpandedFolder.kt | 54 | 55 | 2833 | 3201 |
| LauncherContextMenu.kt | 99 | 102 | 5580 | 5929 |
| LauncherFolderPreferencesPolicy.kt | 30 | 38 | 1824 | 2161 |
| LauncherDrawerFolders.kt | 41 | 53 | 2542 | 3113 |

## Progresso
2 de 10 etapas implementadas (20%). Próxima entrega: 1.0.588, etapas 587/588 (central de atualizações e configurações do launcher).
