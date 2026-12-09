# Sistema visual — Uai Sentinela 1.0.586

Base existente: `LauncherDesign`, `LauncherSettingsUi`, `uaisentinela_design.dart`, `uaisentinela_ui.dart` e `uaisentinela_settings_ui.dart`. Não criar sistemas concorrentes.

| Token | Valor dp |
|---|---:|
| Margem de tela | 16 |
| Separação entre cartões | 10 |
| Raio de cartão | 18 |
| Raio de diálogo | 24 |
| Raio de controle | 12 |
| Ícone de cabeçalho | 24 |
| Alvo de toque | 48 |
| Ícone de pasta | 64 |

Cabeçalhos: título à esquerda e ações à direita (voltar, pesquisar, ajuda, fechar quando aplicável). Nunca fechar rota raiz sem ação explícita. Em espaços estreitos, adaptar controles e permitir rolagem. O componente Flutter UaiSentinelaModuleHeader está disponível; migração dos módulos será gradual a partir da 587. O tema usa margem vertical padrão de 5 dp por cartão (10 dp entre cartões); preservar margens explícitas quando necessárias, conferir grades de altura fixa e telas densas no dispositivo. Não aplicar margem nova aos controles de mapa/câmera em tela cheia sem revisão.

Pastas: popup arredondado com tema ativo, opacidade configurada no fundo; tela cheia opaca, barras do sistema compatíveis com tema. 12 dp internos na pasta são exceção para acomodar quatro ícones de 64 dp quando há largura disponível. Altura calculada por fileiras inteiras considerando fonte, cabeçalho e espaço vertical; tela muito baixa mantém rolagem. Contagem apenas para vazio/seleção, rótulos curtos apenas na pasta Sentinela com descrição acessível completa. Não alterar IDs, nomes persistidos ou permissões.

Fila: 585 tokens e componentes; 586 pastas/gaveta/contexto; 587 atualizações; 588 configurações launcher; 589 widgets/relógio/gestos; 590 energia/celular/sincronização; 591 APIs/backup; 592 diagnóstico/histórico/estatísticas; 593 mapas/viagens; 594 câmeras/monitoramento e revisão geral.
