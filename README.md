**Versão atual:** `1.0.600+600`

## 1.0.600+600 — BuildFix APK 96

- Corrige a abertura do diálogo de código privado após selecionar a forma de conexão, preservando a Central de Energia.
- Corrige `use_build_context_synchronously` sem reduzir a severidade do analisador.
- Sem alterações de layout ou arquitetura do launcher.

[Notas](RELEASE-1.0.600.md) · [Validação](VALIDATION-1.0.600.md)

## 1.0.599+599 — Central de Energia

- Redesenha a Central de Energia com indicador circular, grade 2 × 2, atalhos e painéis próprios.
- Laboratório com cartões de modalidades, Power Bank, durações ampliadas e gráficos de corrente medida.
- Histórico local separado, filtros, datas brasileiras e dispositivos com adição por QR ou código em diálogo.

- Preserva a base 598 e o tema global.
- Serviço de monitoramento contínuo e teste nativo ainda mutuamente exclusivos. Histórico de testes locais e nativos consolidado; registros contínuos permanecem acessíveis separadamente.

[Notas](RELEASE-1.0.599.md) · [Validação](VALIDATION-1.0.599.md)

## 1.0.598+598 — Estabilidade dos toques na grade

- Corrige a perda do aplicativo selecionado durante toques curtos e prolongados na tela inicial e na gaveta.
- Preserva a identidade e a célula selecionadas no início do toque; não abre outro aplicativo se o vínculo mudar.
- Diagnóstico registra recuperação do alvo e motivos de rejeição sem nomes de aplicativos ou coordenadas.

[Notas](RELEASE-1.0.598.md) · [Validação](VALIDATION-1.0.598.md)

## 1.0.597+597 — Revisão visual final

- Diálogos de confirmação e formulários finitos com rolagem para fontes ampliadas e telas pequenas.
- Tema compartilhado também na entrada QR; popups, filtros e controles de câmera alinhados aos tokens visuais.
- Editor de altura dos widgets externos com rolagem, preservando ações, dados e serviços.

[Notas](RELEASE-1.0.597.md) · [Validação](VALIDATION-1.0.597.md)

## 1.0.596+596 — Mapas, câmeras e revisão visual

- Mapas e planejamento com cabeçalhos comuns, painéis e prévia de rota alinhados ao padrão visual.
- Câmeras e monitoramento com cabeçalhos comuns, cartões e diálogos padronizados e lista adaptada à fonte ampliada.
- Revisão de telas auxiliares, mantendo tela cheia, transmissão, rotas e correções anteriores.

[Notas](RELEASE-1.0.596.md) · [Validação](VALIDATION-1.0.596.md)

## 1.0.594+594 — BuildFix APK 92

- Corrige a condição de erro da tela de armazenamento e backup, mantendo a análise estática estrita.
- Fila visual permanece em 80%; nenhuma etapa nova ou mudança funcional.

[Notas](RELEASE-1.0.594.md) · [Validação](VALIDATION-1.0.594.md)

## 1.0.593+593 — APIs, armazenamento, diagnóstico e histórico (592–593)

- APIs, uso de dados, armazenamento e backups com cabeçalhos comuns, ações agrupadas e confirmação de limpeza manual.
- Diagnóstico, histórico, galeria e estatísticas com rolagem e filtros adaptáveis, preservando relatórios e dados.
- Corrige o erro de sintaxe do relógio no build 91, sem alterar a lógica de toque prolongado.

[Notas](RELEASE-1.0.593.md) · [Validação](VALIDATION-1.0.593.md)

## 1.0.591+591 — Correção prioritária de toque prolongado

- Toque prolongado da HOME e gaveta usa a posição reconhecida pelo GridView, com validação de identidade e posição do aplicativo.
- Rejeita células vazias, pastas e vínculos reciclados sem escolher outro aplicativo; diagnóstico distingue menu direto, alvo perdido e vínculo inválido.
- Correção prioritária de interação; a fila visual permanece em 60%.

[Notas](RELEASE-1.0.591.md) · [Validação](VALIDATION-1.0.591.md)

## 1.0.590+590 — Widgets, relógio, gestos, energia e sincronização (589–590)

- Widgets, relógio e gestos com cabeçalhos e margens padronizados, preservando edição e preferências.
- Centrais nativas de relógio, energia e AL Sistemas com controles fixos e cartões alinhados ao tema.
- Meu celular e telas relacionadas com cabeçalho comum e métricas adaptáveis ao tamanho da fonte.

[Notas](RELEASE-1.0.590.md) · [Validação](VALIDATION-1.0.590.md)

## 1.0.588+588 — Central de atualizações e configurações (587–588)

- Central de atualizações compacta com versões instalada e publicada, consulta única, preferências alinhadas e histórico sem URLs automáticas de comparação.
- Configurações do launcher com cabeçalhos fixos, categorias e controles padronizados, sem alterações nas rotas ou preferências.
- Telas Flutter de configurações e aparência adotam o cabeçalho compartilhado.

[Notas](RELEASE-1.0.588.md) · [Validação](VALIDATION-1.0.588.md)

## 1.0.586+586 — Padrão visual e pastas/gaveta (585–586)

- Base visual compartilhada com espaçamento de cartões, raios, controles e cabeçalho de módulos padronizados.
- Pastas com cantos arredondados, tema claro e escuro, grade compacta de 64 dp, nomes curtos nos atalhos Sentinela e rolagem por fileiras inteiras.
- Gaveta com cabeçalho adaptável e menus de contexto alinhados ao padrão visual, preservando gestos e preferências.

[Notas](RELEASE-1.0.586.md) · [Validação](VALIDATION-1.0.586.md)

## 1.0.584+584 — Correção do build 88

- Correção da análise estática na central do relógio, mantendo os cartões e o comportamento da versão anterior.
- Teste de regressão para a inclusão opcional do botão no cabeçalho, sem relaxar as verificações do workflow.

[Notas](RELEASE-1.0.584.md) · [Validação](VALIDATION-1.0.584.md)

## 1.0.583+583 — Relógio, sincronização e energia (582–583)

- Central do relógio com atualização do clima no cabeçalho do cartão, bateria e AL Sistemas acessíveis pelo cartão inteiro e estado local de sincronização.
- Central de energia com barra de carga, métricas reais, autonomia, avisos, monitoramento e atalhos de histórico, testes e economia.

[Notas](RELEASE-1.0.583.md) · [Validação](VALIDATION-1.0.583.md)

## 1.0.581+581 — Central de atualizações e download opcional (580–581)

- Central de atualizações com versão instalada e disponível, progresso, histórico de releases reais e acesso à descrição oficial.
- Download automático opcional, desligado por padrão, com agendamento persistente do Android, rede e espaço verificados e instalação manual.

[Notas](RELEASE-1.0.581.md) · [Validação](VALIDATION-1.0.581.md)

## 1.0.579+579 — Cabeçalhos e preferências de pastas (578–579)

- Cabeçalhos do launcher com ícones vetoriais de 48 dp de área de toque, pesquisa recolhida e controles à direita.
- Pastas com fundo branco, grade de 64 dp, abertura em tela inteira ou popup, ordenação persistente e posição configurável na gaveta.

[Notas](RELEASE-1.0.579.md) · [Validação](VALIDATION-1.0.579.md)

## 1.0.577+577 — Pasta Sentinela e abertura dos módulos (576–577)

- Pasta automática Sentinela na HOME, compartilhando o catálogo da gaveta sem substituir atalhos e widgets.
- Abertura dos módulos com tarefa Flutter separada e diagnóstico correlacionado de despacho e navegação; validação física pendente.

[Notas](RELEASE-1.0.577.md) · [Validação](VALIDATION-1.0.577.md)

## 1.0.575+575 — Reconhecimento físico e consistência de gestos (etapas 574–575)

- Reconhecimento dos toques físicos extraído para um controlador independente.
- Limpeza de estados e temporizadores ao finalizar gestos; cancelamento unificado de pressionamentos na HOME e na gaveta.

[Notas](RELEASE-1.0.575.md) · [Validação](VALIDATION-1.0.575.md)

## 1.0.573+573 — Roteamento de gestos (etapas 572–573)

- Roteamento dos gestos de navegação da HOME e da gaveta extraído para um controlador independente.
- Estados de consumo do toque e rolagem circular centralizados; reciclagem dos eventos de cancelamento protegida.

[Notas](RELEASE-1.0.573.md) · [Validação](VALIDATION-1.0.573.md)

## 1.0.571+571 — Refatoração de gestos e menu contextual (etapas 570–571)

- Gestos dos indicadores de páginas e do acionador da gaveta extraídos da atividade principal.
- Ciclo de vida do menu contextual e publicação adiada do catálogo centralizados em controlador independente.

[Notas](RELEASE-1.0.571.md) · [Validação](VALIDATION-1.0.571.md)

## 1.0.569+569 — Refatoração de ícones e catálogo (etapas 568–569)

- Personalização de ícones e importação de imagens extraídas para um controlador independente.
- Preparação dos nomes e ordenação do catálogo de aplicativos separadas da atividade principal.

[Notas](RELEASE-1.0.569.md) · [Validação](VALIDATION-1.0.569.md)

## 1.0.567+567 — Pastas expandidas e refatoração (etapas 566–567)

- Pastas da gaveta em tela inteira branca, com ícones maiores, título e botão de fechar.
- Editores do relógio e consulta do catálogo de aplicativos extraídos da atividade principal.

[Notas](RELEASE-1.0.567.md) · [Validação](VALIDATION-1.0.567.md)

## 1.0.565+565 — Pastas da gaveta e refatoração (etapas 564–565)

- Gaveta com pasta automática Sentinela e agrupamento dos atalhos em pastas existentes, sem modificar a HOME.
- Identificação dos alvos de toque e composição do menu contextual extraídas em componentes independentes.

[Notas](RELEASE-1.0.565.md) · [Validação](VALIDATION-1.0.565.md)

## 1.0.563+563 — Interface e persistência de widgets (etapas 562–563)

- Montagem da janela, margens e barra de pesquisa da HOME extraídas em componentes independentes.
- Persistência transacional dos widgets externos separada do host Android, preservando formato e dados existentes.

[Notas](RELEASE-1.0.563.md) · [Validação](VALIDATION-1.0.563.md)

## 1.0.561+561 — Relógio independente e espaçamento de menus (etapas 560–561)

- Grade da HOME independente da posição do relógio; validação de novos posicionamentos sobre os atalhos visíveis.
- Construção e aparência do relógio extraídas da atividade principal; editor de atalhos com espaçamento e rolagem.

[Notas](RELEASE-1.0.561.md) · [Validação](VALIDATION-1.0.561.md)

## 1.0.559+559 — Revisão estrutural (etapas 558–559)

- Gerenciamento de páginas e edição de atalhos extraídos da atividade principal, preservando os dados e ações existentes.
- Aplicação das animações da grade separada do controle de navegação, sem adicionar recursos.

[Notas](RELEASE-1.0.559.md) · [Validação](VALIDATION-1.0.559.md)

## 1.0.557+557 — Refatoração do dock e memória (etapas 556–557)

- Dock com renderização separada e limpeza de caches centralizada, preservando os gestos existentes.
- Configurações com Voltar legível, lupa, ajuda e X no cabeçalho; recuperação limitada de carregamentos de ícones descartados ou malsucedidos.

[Notas](RELEASE-1.0.557.md) · [Validação](VALIDATION-1.0.557.md)

## 1.0.555+555 — Refatoração da HOME e gaveta (etapas 554–555)

- Indicador de páginas da HOME separado da atividade principal, preservando a navegação e a aparência.
- Catálogo, pesquisa, cache e paginação da gaveta organizados em controlador independente, sem novos recursos.

[Notas](RELEASE-1.0.555.md) · [Validação](VALIDATION-1.0.555.md)

## 1.0.553+553 — Refatoração de arraste e toques (etapas 552–553)

- Sessão de arraste e identificação dos destinos da HOME separadas em controlador próprio, sem alterar as regras de movimentação.
- Observação de toques, limpeza de eventos e reconhecimento de deslizes extraídos da atividade principal, sem novos recursos.

[Notas](RELEASE-1.0.553.md) · [Validação](VALIDATION-1.0.553.md)

## 1.0.551+551 — Refatoração da grade (etapas 550–551)

- Adaptador da grade da HOME e da gaveta separado da atividade principal, preservando a aparência e os gestos existentes.
- Atualização dos dados de células e pesquisa centralizada no adaptador, sem modificar as preferências ou adicionar recursos.

[Notas](RELEASE-1.0.551.md) · [Validação](VALIDATION-1.0.551.md)

## 1.0.549+549 — Pastas na grade (etapas 548–549)

- Criação de pasta na grade da HOME ao arrastar um atalho sobre outro e aguardar a sobreposição; o destino mantém a célula e os demais atalhos são preservados.
- Adição de atalhos a pastas da grade, miniaturas com ícones, armazenamento conjunto de membros e posição e diagnóstico de agrupamento.

[Notas](RELEASE-1.0.549.md) · [Validação](VALIDATION-1.0.549.md)

## 1.0.547+547 — Alvos da HOME e navegação (etapas 546–547)

- Correção do listener compartilhado de rolagem e validação do alvo pelo componente vinculado ao ícone visível, preservando a identidade durante reciclagem de células.
- Botão Voltar no cabeçalho das configurações, junto à ajuda; gesto de abrir gaveta também iniciado sobre ícones da HOME antes do pressionamento prolongado.

[Notas](RELEASE-1.0.547.md) · [Validação](VALIDATION-1.0.547.md)

## 1.0.545+545 — Consolidação de gestos (etapa 545)

- Consolidação dos gestos: coordenadas compartilhadas para toques e arrastes, cancelamento seguro de soltura deslocada e diagnóstico consistente da área.
- Refatoração do estado visual pressionado e conferência das posições salvas da HOME e dock em memória após arrastar.

[Notas](RELEASE-1.0.545.md) · [Validação](VALIDATION-1.0.545.md)

## 1.0.544+544 — Pastas, gestos e memória (etapas 543–544)

- Pastas com controlador independente, validação dos atalhos e remoção direta pelo menu contextual.
- Gestos da HOME e dock toleram pequenos movimentos; diagnóstico distingue motivos de rejeição. Cache de pesquisa liberado em segundo plano e seletores com orçamento de ícones limitado.

[Notas](RELEASE-1.0.544.md) · [Validação](VALIDATION-1.0.544.md)

## 1.0.542+542 — Movimentação da HOME e dock (etapas 541–542)

- Arraste direto da tela inicial, gaveta e dock sem ativar o modo de organização; posições da HOME preservam células livres.
- Toque e pressão prolongada do dock usam o controlador compartilhado; diagnóstico distingue início, resultado e cancelamento do arraste.

[Notas](RELEASE-1.0.542.md) · [Validação](VALIDATION-1.0.542.md)

## 1.0.540+540 — Menu contextual e gaveta (etapas 539–540)

- Menu contextual compacto junto ao ícone, com edição de nome e ícone e organização em opções secundárias.
- Controlador de toques aplicado a todos os estilos da gaveta; atualização da pesquisa adiada durante gestos e menus.

[Notas](RELEASE-1.0.540.md) · [Validação](VALIDATION-1.0.540.md)

## 1.0.538+538 — Abertura e controlador de gestos (etapas 537–538)

- Toques físicos nos ícones da HOME desktop e gaveta passam por um controlador único, com proteção contra clique duplicado e alvo alterado.
- Abertura de aplicativos com controle de solicitações e atualização do catálogo após falha; gestos e abertura modularizados.

[Notas](RELEASE-1.0.538.md) · [Validação](VALIDATION-1.0.538.md)

## 1.0.536+536 — Diagnóstico de interações do launcher

- Diagnóstico de toques, menus, gestos e abertura de aplicativos no relatório TXT local.
- Registro limitado em memória, sem nomes de aplicativos ou coordenadas; início da separação da lógica de gestos.

[Notas](RELEASE-1.0.536.md) · [Validação](VALIDATION-1.0.536.md)

## 1.0.535+535 — Menu e arraste direto na HOME

- Toque prolongado com prévia não interativa do menu; movimento continua disponível até soltar.
- Arrastar da gaveta e na HOME sem precisar ativar o modo de organização; proteção contra rolagem e gestos concorrentes.

[Notas](RELEASE-1.0.535.md) · [Validação](VALIDATION-1.0.535.md)

## 1.0.534+534 — Correção preventiva do Android APK #72

- Correção da incompatibilidade entre o nome da etapa de assinatura e o verificador preventivo do Android APK #72.
- Verificação antecipada do contrato de CI e testes de regressão da leitura do manifesto real dos APKs.

[Notas](RELEASE-1.0.534.md) · [Validação](VALIDATION-1.0.534.md)

## 1.0.533+533 — Validação de distribuição e regressões

- Validação dos quatro APKs publicados por nome, tamanho e SHA-256 antes de liberar a release.
- Proteção contra sobrescrita de releases já publicadas e revisão dos contratos de regressão.

[Notas](RELEASE-1.0.533.md) · [Validação](VALIDATION-1.0.533.md)

## 1.0.532+532 — Ícones internos e fluidez da gaveta

- Ícones vetoriais próprios para os módulos internos e configurações do launcher, preservando as personalizações.
- Cache de ícones com reaproveitamento de solicitações em andamento, ícone temporário neutro e pré-carregamento limitado ampliado.

[Notas](RELEASE-1.0.532.md) · [Validação](VALIDATION-1.0.532.md)

## 1.0.531+531 — Gestos e remoção de atalhos

- Origem do toque preservada, cancelamento de gestos e limpeza de estados visuais reciclados.
- Remoção de atalhos e dock explícita, sem religar um atalho em ações repetidas.

[Notas](RELEASE-1.0.531.md) · [Validação](VALIDATION-1.0.531.md)

## 1.0.530+530 — Menu contextual e identidade do APK

- Menu contextual com ações rápidas, ícones vetoriais e layout compartilhado em todos os caminhos.
- Versão instalada visível no launcher; validação do nome e código reais do APK no atualizador e no workflow.

[Notas](RELEASE-1.0.530.md) · [Validação](VALIDATION-1.0.530.md)

## 1.0.529+529 — Cache, fluidez e revisão da HOME

- Cache meteorológico consistente na HOME e na central, com descarte de previsões expiradas.
- Abertura suave da central nativa e limpeza do destaque residual da grade de aplicativos.

[Notas](RELEASE-1.0.529.md) · [Validação](VALIDATION-1.0.529.md)

## 1.0.528+528 — Menu, ocultação e atalhos

- Menu contextual arredondado e integrado ao tema, com opções de ocultar e restaurar aplicativos da gaveta.
- Toque prolongado reforçado na HOME e remoção explícita de atalhos, sem desinstalar aplicativos.

[Notas](RELEASE-1.0.528.md) · [Validação](VALIDATION-1.0.528.md)

## 1.0.527+527 — Carregamento e cartões compactos

- Indicador de carregamento na HOME com percentual, corrente líquida e estimativa até 100%, quando disponível.
- Cartões nativos de bateria e AL Sistemas compactos, com barra de carga e métricas de energia.

[Notas](RELEASE-1.0.527.md) · [Validação](VALIDATION-1.0.527.md)

## 1.0.526+526 — Relógio nativo e previsão

- Central do relógio nativa integrada à HOME, sem abrir o Flutter pelo launcher.
- Previsão compacta com seis horários em rolagem horizontal, ícones e cache compartilhado com Mapas.

[Notas](RELEASE-1.0.526.md) · [Validação](VALIDATION-1.0.526.md)

## 1.0.525+525 — Pesquisa e ícones

- Barra de pesquisa integrada e arredondada, com lupa vetorial e atalho da Play Store apenas por ícone.
- Tamanho padrão de 64 dp na HOME, no dock e na gaveta; preferências salvas continuam respeitadas.

[Notas](RELEASE-1.0.525.md) · [Validação](VALIDATION-1.0.525.md)

## 1.0.524+524 — Revisão final e estabilidade

- Preservação da posição da gaveta durante mudanças no catálogo e renomeação de aplicativos.
- Restauração do modo Últimos instalados após recriação da tela.
- Intervalo de nova tentativa meteorológica baseado em tempo monotônico e verificação da permissão antes de publicar o cache.
- Revisão final dos módulos, gestos, memória e contratos de integração; roteiro de homologação manual.

[Notas](RELEASE-1.0.524.md) · [Validação](VALIDATION-1.0.524.md)

## 1.0.523+523 — Desempenho e memória do launcher

- Pré-carregamento especulativo de ícones limitado à gaveta aberta e sem pesquisa, com início adiado e lote reduzido.
- Cancelamento do pré-carregamento ao sair da gaveta, pausar ou receber alerta de memória; resultados especulativos obsoletos não entram no cache.
- Últimos instalados ordenados apenas na atualização do catálogo, mantendo a pesquisa e a posição da gaveta.
- Preservação da resolução configurada, dos pacotes de ícones, do relógio e da previsão do tempo.

[Notas](RELEASE-1.0.523.md) · [Validação](VALIDATION-1.0.523.md)

## 1.0.522+522 — Previsão e pesquisa na HOME

- Previsão na HOME a partir do cache meteorológico existente, com renovação em primeiro plano pela última localização consultada.
- Pesquisa na HOME com últimos aplicativos instalados e acesso à Play Store.
- Opções para ocultar previsão e pesquisa; preservação da posição da gaveta e dos ícones personalizados.
- Cache atualizado sem novo GPS ou serviço em segundo plano; acesso à central do relógio mantido.

[Notas](RELEASE-1.0.522.md) · [Validação](VALIDATION-1.0.522.md)

## 1.0.521+521 — Pacotes, posição da gaveta e restauração

- Pacotes de ícones: associação exata prioritária e alternativa inequívoca por pacote, com diagnóstico e reaplicação.
- Memória da posição da gaveta por aplicativo de referência, preservada durante pesquisas temporárias.
- Restauração confirmada das configurações e widgets exclusivos do launcher.
- Preservação de viagens, câmeras, APIs, vínculo AL Sistemas e preferências gerais.

[Notas](RELEASE-1.0.521.md) · [Validação](VALIDATION-1.0.521.md)

## 1.0.520+520 — Consolidação de lógica compartilhada

- Leitura de bateria compartilhada entre relógio e Meu celular, sem novo temporizador.
- Regra única de estado do vínculo AL Sistemas para central, relógio e widget.
- Formatação brasileira dos comprovantes confirmados no launcher.
- Preservação das permissões, consentimentos, configurações e recursos existentes.

[Notas](RELEASE-1.0.520.md) · [Validação](VALIDATION-1.0.520.md)

## 1.0.519+519 — Configurações integradas e interface compacta

- Acesso direto entre os ajustes nativos do launcher e as configurações gerais do Sentinela.
- Ações de APIs e ajuda compactas, com quebra responsiva e áreas de toque de 48 dp.
- Relógio com datas em português do Brasil e previsão horária sem corte lateral.
- Preferências e serviços existentes preservados; nenhuma nova permissão.

[Notas](RELEASE-1.0.519.md) · [Validação](VALIDATION-1.0.519.md)

## 1.0.518+518 — Organização dos widgets e atalhos

- Configuração de atalhos internos agrupada por categoria, com contador e ordem visível.
- Setas permitem alterar a sequência dos atalhos antes de salvar; novos atalhos entram ao final.
- IDs, preferências, limite de quatro atalhos e widget interno único preservados.
- Nenhum serviço, permissão ou consulta adicional na HOME.

[Notas](RELEASE-1.0.518.md) · [Validação](VALIDATION-1.0.518.md)

## 1.0.517+517 — Integração AL Sistemas

- Widget opcional AL Sistemas mostra vínculo local, último envio confirmado e pendências.
- Leitura local em trabalhador existente, sem novas consultas remotas, serviços ou autorização de envio.
- Atualização ao voltar à HOME, ao fechar a central de sincronização e a cada minuto enquanto o widget está visível.
- Preservados relógio, atalhos e configurações anteriores; estado local não significa conexão autenticada ativa.

[Notas](RELEASE-1.0.517.md) · [Validação](VALIDATION-1.0.517.md)

## 1.0.516+516 — Histórico, galeria e estatísticas

- Histórico, Galeria e Estatísticas disponíveis como widgets opcionais e atalhos, com os dados existentes do Sentinela.
- Galeria e Estatísticas ganham entradas próprias na gaveta e rotas compartilhadas com a navegação interna.
- Galeria aberta pelo launcher exige seleção de câmera antes de conectar; estatísticas permitem tentar novamente após falha de carregamento.
- Preservados relógio, gestos, ícones, IDs anteriores e limite de quatro atalhos.

[Notas](RELEASE-1.0.516.md) · [Validação](VALIDATION-1.0.516.md)

## 1.0.515+515 — Correção do build 66

- Corrigida a construção da condição climática opcional na central do relógio, eliminando o lint que bloqueou o build 66.
- Preservadas a previsão, a bateria, o AL Sistemas e as correções de gestos; análise rigorosa do Flutter mantida.

[Notas](RELEASE-1.0.515.md) · [Validação](VALIDATION-1.0.515.md)

## 1.0.514+514 — Relógio e gestos da HOME

- Toque no relógio abre a central de horário, previsão, bateria e AL Sistemas; edição permanece nas configurações da HOME.
- Previsão reutiliza Mapas, bateria reutiliza Meu celular e AL Sistemas exibe vínculo local e último envio confirmado sem enviar dados.
- Pressão longa reconhecida abre o menu após breve janela de arraste, ou ao soltar; o arraste usa movimento a partir da pressão reconhecida.
- Toques em aplicativos diferentes não são bloqueados pelo antiduplo clique; abertura pela HOME não reconstrói a gaveta desnecessariamente.

[Notas](RELEASE-1.0.514.md) · [Validação](VALIDATION-1.0.514.md)

## 1.0.513+513 — Câmeras e monitoramento na HOME

- Widgets opcionais Câmeras e Monitoramento abrem as telas existentes pela HOME e pelo modo desktop.
- Atalho rápido Monitoramento reutiliza a conexão e a configuração de análise por IA; não inicia câmera ou rede na HOME.
- Central de câmeras evita criar temporizador após descarte da tela e cancela temporizador anterior antes de recriá-lo.
- Preservados os IDs anteriores, limite de quatro atalhos e demais integrações do launcher.

[Notas](RELEASE-1.0.513.md) · [Validação](VALIDATION-1.0.513.md)

## 1.0.512+512 — Planejamento de viagens na HOME

- Widget opcional Planejamento de viagem abre o editor e a biblioteca compartilhada pelo launcher.
- Acesso às rotas, etapas e viagens salvas sem iniciar GPS, rede ou carregar arquivos de viagem na HOME.
- Integração reutiliza o catálogo, a navegação e as preferências existentes, sem novos serviços ou permissões.
- Preservadas a renderização dos ícones da 511 e as configurações dos demais widgets.

[Notas](RELEASE-1.0.512.md) · [Validação](VALIDATION-1.0.512.md)

## 1.0.511+511 — Nitidez dos ícones do launcher

- Ícones rasterizados no tamanho físico de cada superfície, com cache por componente e resolução.
- Pacotes de ícones usam a resolução codificada de imagens PNG, WebP e JPEG sem escala de densidade prévia.
- Imagens pessoais em PNG sem perdas, com limite de 512 pixels e preservação de proporções e transparência.
- HOME, gaveta, dock e prévias de pastas preservam tamanhos configurados sem máscaras adicionais.

[Notas](RELEASE-1.0.511.md) · [Validação](VALIDATION-1.0.511.md)

## 1.0.510+510 — Mapas e correções do build 63

- Correção do teste preventivo de navegação do build 63, preservando os dois observadores.
- Widget opcional Mapas e localização abre o mapa compartilhado sem iniciar GPS na HOME.
- Bússola indisponível: orientação de reserva e suspensão de novas tentativas na sessão; HTTP 503: intervalo automático de dez minutos.
- Liberação do cache de pesquisa da gaveta sob pressão de memória em segundo plano.

[Notas](RELEASE-1.0.510.md) · [Validação](VALIDATION-1.0.510.md)

## 1.0.509+509 — Recursos compartilhados do celular

- Widget de memória e armazenamento mostra percentual em uso, espaço livre e capacidade total.
- Toque em Memória e armazenamento para abrir Meu celular; Tempo ligado abre Saúde do sistema.
- Leituras compartilhadas são renovadas ao retornar à HOME, sem novos serviços ou temporizadores.

[Notas](RELEASE-1.0.509.md) · [Validação](VALIDATION-1.0.509.md)

## 1.0.508+508 — Energia compartilhada na HOME

- Widget opcional Energia e autonomia na HOME, inclusive no modo desktop.
- Painel rápido, widget e resumo compartilham uma leitura real e o ciclo de atualização de 15 segundos.
- Diagnóstico da origem da corrente e acesso ao painel sem criar outro serviço ou histórico.

[Notas](RELEASE-1.0.508.md) · [Validação](VALIDATION-1.0.508.md)

## 1.0.507+507 — Navegação compartilhada dos módulos

- Atalhos reconhecem módulos já abertos pelo launcher ou pela navegação interna.
- Telas abertas são preservadas; módulos cobertos não são duplicados nem fecham edições automaticamente.
- A pilha acompanha abertura, retorno, remoção e substituição de telas, mantendo as permissões existentes.

[Notas](RELEASE-1.0.507.md) · [Validação](VALIDATION-1.0.507.md)

## 1.0.506+506 — Personalização dos módulos internos

- Personalize os nomes e ícones dos módulos do Sentinela, sem alterar suas funções.
- Use imagens pessoais, ícones de referência ou pacotes instalados; restaure o ícone original quando desejar.
- A pesquisa reconhece o nome original e o personalizado; a gaveta, HOME, pastas e dock compartilham a mesma aparência.

[Notas](RELEASE-1.0.506.md) · [Validação](VALIDATION-1.0.506.md)

## 1.0.505+505 — Correção do layout inicial da gaveta

- Corrigida a altura das células ao abrir a gaveta de aplicativos, antes de exibir a primeira página.
- A grade normal é recalculada após o layout definitivo; a pesquisa mantém seu próprio espaçamento.
- Preservados os módulos, atalhos, pastas, dock e as opções de aparência.

[Notas](RELEASE-1.0.505.md) · [Validação](VALIDATION-1.0.505.md)

## 1.0.504+504 — Módulos na tela inicial, pastas e dock

- Os 14 módulos podem ser fixados na tela inicial, no dock e em pastas, sem criar novos aplicativos.
- Arraste os módulos da gaveta ou use o menu de atalhos para adicionar, mover e remover.
- Ícones locais em todas as superfícies e persistência compartilhada com os atalhos existentes.

[Notas](RELEASE-1.0.504.md) · [Validação](VALIDATION-1.0.504.md)

## 1.0.503+503 — Módulos na gaveta de aplicativos

- Os 14 módulos internos do Sentinela aparecem na gaveta junto aos aplicativos, em todos os modos de exibição.
- Pesquisa por nome, descrição e categoria; ícones nativos imediatos e navegação pelo catálogo existente.
- Atalhos internos não são aplicativos instalados: não há desinstalação ou fixação automática na tela inicial nesta etapa.

[Notas](RELEASE-1.0.503.md) · [Validação](VALIDATION-1.0.503.md)

## 1.0.502+502 — Catálogo de módulos do launcher

- Catálogo de 14 destinos do Sentinela organizado por categorias, com descrições e ícones no menu do launcher.
- Atalho para conectar ao monitoramento existente, sem iniciar captura ou análise automaticamente pelo catálogo.
- Energia rápida e AL Sistemas reutilizam as centrais nativas; os atalhos e identificadores anteriores são preservados.

[Notas](RELEASE-1.0.502.md) · [Validação](VALIDATION-1.0.502.md)

## 1.0.501+501 — Central de atualizações e revisão das configurações

- Configurações reorganizadas, categorias descritivas e central de atualização e backup.
- Download de atualização em segundo plano pelo Android, com progresso, cancelamento e opção Wi-Fi.
- Recuperação do download após reabertura, validação de tamanho, SHA-256, versão, pacote e assinatura antes da instalação.

[Notas](RELEASE-1.0.501.md) · [Validação](VALIDATION-1.0.501.md)

## 1.0.500+500 — Correções da gaveta: ícones, pesquisa e paginação

- Antecipação de ícones e cache adaptativo, sem ícone genérico durante a carga normal.
- Gaveta sem indicador de páginas; navegação lateral e índice alfabético preservados.
- Pesquisa vertical com ícones e rótulos em tamanho fixo; SDK 36 e integração AL Sistemas mantidos.

[Notas](RELEASE-1.0.500.md) · [Validação](VALIDATION-1.0.500.md)

## 1.0.499+499 — Modelos de relógio e recuperação de widgets

- Sete modelos digitais de relógio, novas fontes e prévia em tempo real.
- Preserva views de widgets vinculados e oferece recuperação de configuração e carregamento.
- Ignora resultados de widgets com ID divergente; SDK 36 e integração AL Sistemas mantidos.

[Notas](RELEASE-1.0.499.md) · [Validação](VALIDATION-1.0.499.md)

## 1.0.498+498 — Eficiência do launcher e cache de ícones

- Cancela carregamentos obsoletos de ícones e libera a thread ociosa.
- Reduz consultas repetidas do catálogo e respeita a cadência da bateria.
- Atualiza miniaturas ao retornar e reduz retenção de pacotes; SDK 36 e integração AL Sistemas mantidos.

[Notas](RELEASE-1.0.498.md) · [Validação](VALIDATION-1.0.498.md)

## 1.0.497+497 — Pastas com miniaturas e organização interna

- Pastas com miniaturas de até quatro aplicativos e contador de atalhos.
- Abertura em grade com busca, animação discreta e opção de lista.
- Ordenação interna por posição sem alterar favoritos ou dock; SDK 36 e integração AL Sistemas mantidos.

[Notas](RELEASE-1.0.497.md) · [Validação](VALIDATION-1.0.497.md)

## 1.0.496+496 — Personalização individual dos ícones

- Personalização individual de ícones na HOME, gaveta, dock e pastas.
- Permite importar imagem local, escolher ícone de aplicativo ou pacote instalado e restaurar o original.
- Preserva preferências, usa cache limitado e fallback seguro; SDK 36 e integração AL Sistemas mantidos.

[Notas](RELEASE-1.0.496.md) · [Validação](VALIDATION-1.0.496.md)

## 1.0.495+495 — Correção APK 56 e gestos

- Corrige conflito de tipos Boolean/Int no editor de widgets identificado no APK 56.
- Gestos rápidos com limiar adaptativo e reconhecimento no soltar; evita cliques acidentais no dock.
- Protege início do arraste contra exceções e preserva rolagem circular, SDK 36 e integração AL Sistemas.

[Notas](RELEASE-1.0.495.md) · [Validação](VALIDATION-1.0.495.md)

## 1.0.494+494 — Rolagem circular e transições de páginas

- Rolagem circular opcional na gaveta horizontal, grade vertical e lista, ativada por padrão.
- Transições independentes entre páginas da HOME e efeitos direcionais na gaveta horizontal.
- Preserva posições, pesquisa, backup, Android SDK 36 e integração AL Sistemas.

[Notas](RELEASE-1.0.494.md) · [Validação](VALIDATION-1.0.494.md)

## 1.0.493+493 — Animações leves da gaveta

- Transições opcionais na grade da gaveta e no retorno à HOME: desvanecer, deslizar ou zoom suave.
- Respeita a desativação de animações do Android e cancela transformações ao tocar, mudar layout ou sair da tela.
- Preferências anteriores, backup, SDK 36 e integração AL Sistemas preservados.

[Notas](RELEASE-1.0.493.md) · [Validação](VALIDATION-1.0.493.md)

## 1.0.492+492 — Espaçamento e distribuição da HOME

- Espaçamentos horizontal e vertical da HOME independentes, incluindo zero real e modo automático.
- Distribuição padrão, compacta ou ajustada à altura disponível, sem reduzir ícones ou fontes.
- Migração das preferências antigas e backup dos novos ajustes, preservando os atalhos.
- Base exclusiva 1.0.491; integração AL Sistemas, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.492.md) · [Validação](VALIDATION-1.0.492.md)

## 1.0.491+491 — Personalização do relógio

- Relógio da HOME com fontes, cores e formato de 12 ou 24 horas.
- Segundos opcionais e data completa, abreviada, numérica ou oculta.
- Prévia ao vivo e preferências de estilo independentes da posição e tamanho, com backup.
- Base exclusiva 1.0.490; integração AL Sistemas, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.491.md) · [Validação](VALIDATION-1.0.491.md)

## 1.0.490+490 — Gaveta compacta e edição direta de widgets

- Gaveta compacta com busca expansível por ícone e paginação acima da grade.
- Remoção da seta inferior da gaveta, preservando a navegação e liberando espaço.
- Edição direta dos widgets encaixados com contorno, arraste, redimensionamento e confirmação.
- Base exclusiva 1.0.489; integração AL Sistemas, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.490.md) · [Validação](VALIDATION-1.0.490.md)

## 1.0.489+489 — Widgets nas células da HOME

- Posicionamento de widgets externos em retângulos de células livres da HOME.
- Ocupação conjunta com atalhos: conflitos e incompatibilidades preservam o widget na área anterior.
- Seleção de tamanho e posição por página; migração do registro local sem perder vínculos.
- Base exclusiva 1.0.488; integração AL Sistemas, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.489.md) · [Validação](VALIDATION-1.0.489.md)

## 1.0.488+488 — Posição e largura dos widgets

- Widgets externos por página ou compartilhados entre todas as páginas da HOME.
- Largura horizontal de 25% a 100% e alinhamento individual, respeitando os limites do provedor.
- Migração do registro local sem alterar IDs, altura ou ordem dos widgets existentes.
- Base exclusiva 1.0.487; integração AL Sistemas, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.488.md) · [Validação](VALIDATION-1.0.488.md)

## 1.0.487+487 — Múltiplos widgets externos

- Até quatro widgets externos na área rolável da HOME, com o mesmo host Android.
- Gerenciamento individual de ordem, altura e remoção, mantendo os demais vínculos.
- Migração do registro local anterior e proteção contra remoção de IDs em caso de registro ilegível.
- Base exclusiva 1.0.486; integração AL Sistemas, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.487.md) · [Validação](VALIDATION-1.0.487.md)

## 1.0.486+486 — Transparência dos fundos

- Opacidade independente dos fundos dos atalhos da HOME, dock, gaveta e pasta aberta.
- Gaveta com fundo parcialmente translúcido quando o papel de parede está ativo, sem reduzir a opacidade dos ícones ou textos.
- Preferências no backup e restauração independente, preservando os padrões anteriores.
- Base exclusiva 1.0.485; grade, relógio, indicadores, desinstalação, AL Sistemas, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.486.md) · [Validação](VALIDATION-1.0.486.md)

## 1.0.485+485 — Indicadores de páginas

- Indicadores de páginas da HOME com estilos padrão, pontos, numérico ou combinado.
- Visibilidade automática, permanente ou oculta; tamanho, posição e alinhamento configuráveis.
- Seção recolhível com prévia, preferências no backup e restauração isolada da HOME.
- Base exclusiva 1.0.484; gaveta, atalhos, relógio, desinstalação, AL Sistemas, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.485.md) · [Validação](VALIDATION-1.0.485.md)

## 1.0.484+484 — Posicionamento e desinstalação

- Menu de toque prolongado com opção Desinstalar aplicativo e confirmação do Android.
- Segure e solte para abrir ações ou mantenha pressionado e arraste para mover o atalho.
- Escolha explícita de célula livre ou troca de posição na HOME, sem alterar os demais atalhos.
- Base exclusiva 1.0.483; limite de 24 atalhos, relógio, margens, gaveta, AL Sistemas, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.484.md) · [Validação](VALIDATION-1.0.484.md)

## 1.0.483+483 — Edição direta do relógio

- Edição direta do relógio na HOME com arraste de um dedo e gesto de pinça de dois dedos.
- Prévia real da posição e tamanho, com Salvar e Cancelar sem abrir o editor de ajustes.
- Proteção dos atalhos e cancelamento ao sair da HOME; editor com controles deslizantes preservado.
- Base exclusiva 1.0.482; margens, gaveta, integração, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.483.md) · [Validação](VALIDATION-1.0.483.md)

## 1.0.482+482 — Margens personalizáveis da HOME

- Margens laterais e verticais da área de trabalho configuráveis de 0 a 24 dp, com opção Automático.
- A grade, o relógio e o dock respeitam as margens e as áreas reservadas pelo Android.
- Preferências preservadas no backup e na restauração exclusiva da HOME.
- Base exclusiva 1.0.481; gaveta, integração, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.482.md) · [Validação](VALIDATION-1.0.482.md)

## 1.0.481+481 — Refinamento da HOME e relógio

- Margens laterais da HOME reduzidas para 4 dp no modo desktop, respeitando as áreas do Android.
- Editor do relógio com prévia em tempo real, arraste de posição e gesto de pinça de dois dedos.
- Tamanho máximo do relógio ampliado para 112 sp; ajustes são gravados somente ao salvar.
- Base exclusiva 1.0.480; geometria da gaveta, integração, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.481.md) · [Validação](VALIDATION-1.0.481.md)

## 1.0.480+480 — Desempenho e memória

- Pesquisa da gaveta reaproveita resultados ao trocar de página e evita cópias desnecessárias.
- Cache de ícones mantém uma parcela limitada ao sair da HOME, com descarte sob pressão de memória.
- Menos atualizações redundantes da grade e consultas ao Android para o dock já configurado.
- Base exclusiva 1.0.479; geometria adaptativa, SDK 36, dependências, integração e workflow preservados.

[Notas](RELEASE-1.0.480.md) · [Validação](VALIDATION-1.0.480.md)

## 1.0.479+479 — Grade adaptativa e diálogos

- Grade da gaveta calcula linhas efetivas, com modo automático e compactação adaptativa.
- Sete menus antigos migrados para listas de ações compartilhadas; seletores longos em formato vertical.
- Preferências, rotas, integração AL Sistemas, SDK 36, dependências e workflow preservados.
- Base exclusiva 1.0.478.

[Notas](RELEASE-1.0.479.md) · [Validação](VALIDATION-1.0.479.md)

## 1.0.478+478 — Componentes visuais compartilhados

- Componentes nativos compartilhados para campos, ajuda, estados, botões e seletores.
- Configurações Flutter com seções reutilizáveis, tema e seleção adaptados a fontes grandes.
- Preferências, rotas e integração AL Sistemas preservadas.
- Base exclusiva 1.0.477; SDK 36, dependências e workflow mantidos.

[Notas](RELEASE-1.0.478.md) · [Validação](VALIDATION-1.0.478.md)

## 1.0.477+477 — Listas e seletores

- Seletor compartilhado de aplicativos com ícones, nomes, pesquisa e seleção múltipla na HOME.
- Pastas com pesquisa e remoção por identificador interno, sem exibir nomes de pacote.
- Widgets externos com pesquisa e contador; prévias associadas ao provedor original.
- Base exclusiva 1.0.476; sem alteração de rotas, preferências, SDK, permissões, integração ou workflow.

[Notas](RELEASE-1.0.477.md) · [Validação](VALIDATION-1.0.477.md)

## 1.0.476+476 — Diálogos e menus

- Diálogos da HOME, páginas, pastas e seleção de aplicativos com tema compartilhado.
- Menus de toque prolongado com ícones e tema claro ou escuro.
- Tema Flutter com diálogos e menus mais consistentes.
- Base exclusiva 1.0.475; 26 rotas e motores preservados.

[Notas](RELEASE-1.0.476.md) · [Validação](VALIDATION-1.0.476.md)

## 1.0.475+475 — Gestos e comportamento

- Gestos com setas, ação atual e seletor de ações temático.
- Restauração de gestos em rascunho, aplicada somente ao salvar.
- Ajuda de comportamento e menu alternativo de ações dos aplicativos padronizado.
- Base exclusiva 1.0.474; 26 rotas, motor de gestos e preferências preservados.

[Notas](RELEASE-1.0.475.md) · [Validação](VALIDATION-1.0.475.md)

## 1.0.474+474 — Widgets, relógio e dock

- Widgets internos com interruptores, contador e limite de quatro atalhos.
- Relógio com controle de visibilidade, posição e tamanho em diálogos temáticos.
- Dock com seleção pesquisável por ícone e nome; gestão de widgets externos com visual unificado.
- Base exclusiva 1.0.473; 26 rotas preservadas, sem alterações de persistência, permissões, SDK, dependências ou integração AL Sistemas.

[Notas](RELEASE-1.0.474.md) · [Validação](VALIDATION-1.0.474.md)

## 1.0.473+473 — Ícones, nomes e organização dos menus

- Pacote de ícones separado do dock, com prévia de até três aplicativos.
- Central de nomes dos aplicativos com pesquisa e ícones originais; relógio em Widgets.
- Seletores mais compactos e restauração independente das quatro áreas de aparência.
- Base exclusiva 1.0.472; 26 rotas, sem alterações de preferências persistidas, SDK, dependências, permissões ou integração AL Sistemas.

[Notas](RELEASE-1.0.473.md) · [Validação](VALIDATION-1.0.473.md)

## 1.0.472+472 — Configurações da gaveta

- Configurações exclusivas da gaveta: grade vertical, horizontal e lista.
- Seletores adaptados ao modo escolhido, acesso direto e ajuda de pesquisa local.
- Restauração isolada da gaveta, sem alterar HOME, dock ou pacote de ícones.
- Base exclusiva 1.0.471; 24 rotas, sem mudanças nas preferências, SDK, dependências, permissões ou integração AL Sistemas.

[Notas](RELEASE-1.0.472.md) · [Validação](VALIDATION-1.0.472.md)

## 1.0.471+471 — Configurações da tela inicial

- Configurações da tela inicial separadas em grade, ícones e nomes, estilo e papel de parede.
- Seletores compactos, interruptores, ajuda contextual e gestão visual de páginas.
- Restauração por seção sem alterar as outras preferências; integração AL Sistemas preservada.
- Base exclusiva 1.0.470. 23 rotas (22 anteriores e uma nova). Sem migração de preferências, alteração de SDK, dependências, protocolo ou permissões.

[Notas](RELEASE-1.0.471.md) · [Validação](VALIDATION-1.0.471.md)

## 1.0.470+470 — Configurações compactas do launcher

- Configurações do launcher com pesquisa por categoria e opção, sem depender de acentos.
- Menu nativo compacto com ajuda contextual, ícones e navegação por categorias.
- Componentes visuais reutilizáveis com tema e cores compartilhados; integração AL Sistemas preservada.
- Base exclusiva 1.0.469; 22 ações existentes mantidas. Sem alteração de protocolo, permissões, persistência, SDK ou dependências. Auditoria e primeira fase visual; homologação pendente.

[Notas](RELEASE-1.0.470.md) · [Validação](VALIDATION-1.0.470.md) · [Auditoria](RELATORIO-LAUNCHER-1.0.470.md)

## 1.0.469+469 — Refinamento da sincronização

- Central AL Sistemas compacta, com ajuda contextual e ações lado a lado.
- Aplicativos com ícones, busca, filtros e revisão antes do envio.
- Sincronização imediata autorizada e intervalos de 5 e 10 minutos quando aceitos pelo painel.
- Seleção individual manual de localização e apps preservada; novas categorias não são autorizadas automaticamente. Relatórios omitidos continuam limpando as categorias correspondentes no servidor. Compatibilidade de intervalos negociada (fallback 15 min ou mais).
- Base local 1.0.468; AL Sistemas 3.0.90 para intervalos menores. Revisão visual restrita à central; demais opções do launcher pendentes de auditoria.

[Notas](RELEASE-1.0.469.md) · [Validação](VALIDATION-1.0.469.md)

## 1.0.468+468 — Pareamento guiado

- Botões de abrir central do painel (`/#sync`), colar convite por ação explícita e limpar campo. A leitura não autoriza vínculo; confirmação existente preservada. Não lê clipboard automaticamente, não adiciona permissões. Mensagens distinguem convite de 10 minutos e credencial técnica de 90 dias. AL Sistemas 3.0.89 simplifica a geração. Base local 1.0.467; sem consulta remota.

[Notas](RELEASE-1.0.468.md) · [Validação](VALIDATION-1.0.468.md)

## 1.0.467+467 — Estabilização AL Sistemas

- Validade local do vínculo verificada antes de parear (resposta), consultar capacidades ou enviar relatório. A central distingue vínculo vencido de vínculo válido localmente; não comprova revogação remota. Relógio do dispositivo deve estar correto.
- Confirmação de relatório exige sequência inteira JSON e protocolo de capacidades exige inteiro JSON, sem coerção de strings ou frações. Pendência preservada até confirmação válida.
- Sincronização periódica pausa na sessão diante de vínculo vencido, pendência incompatível, redirecionamento ou falhas HTTP definitivas. Após corrigir, reautorizar localmente; reiniciar o processo também reinicia o estado de pausa. Falhas temporárias continuam no intervalo autorizado. Nenhuma mudança de escopo, coleta ou permissões.
- Mensagens de formato/tamanho e acesso recusado mais específicas. QR e convite manual preservados. Base AL Sistemas 3.0.88 (3.0.87 para convite manual); sem mudança no servidor.
- Encerramento da lista de implementação, não homologação em produção. Retomar desenvolvimento do launcher a partir deste ZIP. Drive/GitHub não consultados.

[Notas](RELEASE-1.0.467.md) · [Validação](VALIDATION-1.0.467.md)

## 1.0.466+466 — Pareamento por QR Code

- Leitor separado usa mobile_scanner já existente, aberto explicitamente pela central AL Sistemas. Aceita somente envelope `alsistemas-sync-v1:` seguido de convite no formato do servidor. Nenhum endereço é obtido do QR; a origem HTTPS configurada continua sujeita à confirmação.
- A leitura preenche o convite no campo protegido; o usuário ainda precisa conectar e autorizar. Sem pareamento automático por leitura, sem novas permissões ou dependências, sem alteração dos outros leitores. Entrada manual preservada. QR exibido pelo painel AL Sistemas 3.0.88, sem serviço externo. A VPS 3.0.87 continua compatível por convite manual.
- Base local 1.0.465+465. Drive/GitHub não consultados; homologação Android/VPS pendente.

[Notas](RELEASE-1.0.466.md) · [Validação](VALIDATION-1.0.466.md)


## 1.0.465+465 — Histórico técnico e diagnóstico

- Histórico opcional, desmarcado por padrão em envios manuais e nas autorizações periódicas anteriores. Requer bateria básica ou recursos; contrato `healthHistory: {consent: true}`. O servidor AL Sistemas 3.0.87 mantém até 50 amostras dos últimos sete dias, de percentual/temperatura da bateria e percentual usado de RAM/armazenamento, sem histórico de localização, rede ou inventário. Omissão em relatório novo limpa o histórico; omissão de uma fonte limpa suas métricas anteriores. Desativação local não apaga dados já enviados; enviar sem histórico ou revogar no painel.
- Reenvio exige autorização de histórico idêntica à pendência. Preferência periódica ligada ao vínculo, sem novos serviços, coleta em segundo plano ou permissões. A seleção manual sem histórico pode limpar o histórico acumulado; a sincronização periódica continua somente em primeiro plano.
- Diagnóstico local mostra validade declarada, rede, última sequência confirmada, instante local UTC da confirmação, reenvio duplicado, pendência manual/periódica e autorização de histórico. Não mostra credenciais ou conteúdo das amostras. Consulta autenticada de capacidades permanece separada, sem telemetria. Não há leitura do histórico administrativo no Android.
- Base local 1.0.464+464, contrato local VPS 3.0.87. Sem consulta remota, alteração na VPS, dependências ou workflow.

[Notas](RELEASE-1.0.465.md) · [Validação](VALIDATION-1.0.465.md)

## 1.0.464+464 — Sincronização periódica em primeiro plano

- Central AL Sistemas: autorização explícita, escolha de 15/30/60/120/240/480/1440 minutos e categorias técnicas independentes (bateria básica, avançada, recursos e rede). Desativada por padrão; autorização local vinculada ao ID e origem do vínculo, armazenada em arquivo privado sem backup. Sem localização, inventário ou histórico automático.
- Agendamento pelo ciclo de vida da LauncherActivity, somente quando retomada; pausa remove callbacks, cancela novas tentativas e invalida a geração. Um envio HTTP já iniciado pode terminar. Primeiro envio após o intervalo, nova sessão de processo reinicia a contagem. Sem serviço em segundo plano, wake lock ou permissões novas; não funciona com tela apagada ou outro aplicativo aberto.
- Relatório inclui `syncPolicy` com consent=true e intervalMinutes. Sem internet validada ou operação concorrente, aguarda próximo intervalo. O reenvio automático aceita somente pendência periódica com mesmo intervalo e escopo; a recuperação manual compatível pode repetir o intervalo original após confirmação. Não há envio automático de pendências manuais. Novo relatório remove categorias omitidas no servidor, inclusive localização/inventário anteriormente compartilhados; envio manual novo sem política remove a indicação de intervalo até o próximo periódico. Desativar não transmite relatório nem apaga dados já enviados; revogação no painel permanece disponível.
- Base local 1.0.463+463 e contrato AL Sistemas 3.0.87. Sem consulta remota, mudanças na VPS, permissões, dependências ou workflows. Homologação em Android/VPS pendente.

[Notas](RELEASE-1.0.464.md) · [Validação](VALIDATION-1.0.464.md)

# Uai Sentinela

## 1.0.463+463 — Inventário autorizado de aplicativos

- Sexta categoria opcional, desmarcada por padrão. Após seleção explícita, a lista de aplicativos iniciáveis do perfil atual é apresentada, sem selecionar tudo. Escolha de 1 a 20 pacotes distintos; revisão de nome, pacote, versão e código antes do envio. Não inclui dados de uso, conteúdo ou histórico.
- Usa LauncherApps e PackageManager, sem nova permissão. O contrato `applications` contém consent, items e truncated=false (subconjunto escolhido, não inventário completo). Campos desconhecidos são nulos; falha de leitura cancela a amostra.
- Reenvio pendente requer os mesmos pacotes e categorias; reutiliza metadados originais e criptografia existente. Limite HTTP de relatório 32 KiB; demais rotas 2 KiB; armazenamento criptografado limitado a 64 KiB. Novo relatório sem inventário remove a amostra no servidor.
- Base local 1.0.462+462 e AL Sistemas 3.0.87; sem consulta remota, novas permissões, dependências ou workflow. Sincronização periódica e QR permanecem pendentes.

[Notas](RELEASE-1.0.463.md) · [Validação](VALIDATION-1.0.463.md)

## 1.0.462+462 — Central AL Sistemas: aparência e conexão simplificada

- Janela nativa com tema claro/escuro, tokens LauncherDesign, superfície opaca, cartões, campos e botões estilizados; opções técnicas recolhidas e ajuda separada.
- Origem padrão `https://painel.iguatama.online` pré-preenchida, editável em configurações avançadas. Nenhuma conexão antes de autorização inicial. Atalho abre o painel no navegador sem transmitir o convite. Convite individual continua obrigatório; não existe cadastro anônimo nem credencial administrativa embutida.
- Após confirmação, cria ID local se ausente, grava endereço, efetua pareamento, consulta capacidades e envia primeiro relatório sem categorias de telemetria. Falha posterior ao pareamento preserva credencial e informa que a verificação ou relatório não foi confirmado; reenvio manual sem categorias pode recuperar pendência.
- Ao abrir a central já vinculada, verifica automaticamente a conexão autenticada; não envia relatório automaticamente nessa reabertura. A seleção manual de bateria, recursos, rede e localização aproximada permanece desmarcada e exige confirmação por envio. Sem coleta periódica, execução remota ou localização em segundo plano.
- Base local 1.0.461+461; Drive/GitHub não consultados. Sem alterações na VPS, permissões, dependências ou workflow. Inventário e sincronização periódica continuam pendentes.

[Notas](RELEASE-1.0.462.md) · [Validação](VALIDATION-1.0.462.md)

## 1.0.461+461 — Correção do build 37

- O log da verificação preventiva da 1.0.459 aponta falso positivo na proteção de identidade: o identificador do protocolo AL Sistemas coincide com um nome legado bloqueado.
- O verificador agora permite exclusivamente a declaração do identificador nos dois clientes Kotlin espelhados e sua asserção de contrato. Outros nomes, caminhos e linhas continuam bloqueados; mensagens incluem arquivo e linha.
- Preserva todos os recursos da 1.0.460, inclusive criptografia e localização pontual. Nenhuma mudança de protocolo, SDK, dependência, permissão ou workflow. Inventário de aplicativos adiado; próxima etapa 1.0.462.
- Base local 1.0.460+460 conferida. Drive/GitHub não consultados.

[Notas](RELEASE-1.0.461.md) · [Validação](VALIDATION-1.0.461.md)

## 1.0.460+460 — Localização pontual aproximada

- Quinta categoria opcional, desmarcada por padrão. Ação manual usa somente a última amostra de rede já disponível (até 15 minutos), mediante permissão Android existente. Não solicita atualizações de localização. Coordenadas arredondadas a duas casas decimais, margem de precisão acrescida de 2 km, horário UTC; prévia e confirmação antes do envio.
- Relatório pendente idêntico é apresentado novamente para confirmação; amostra expirada ou incompatível exige revogação do vínculo e novo pareamento. Nenhuma coleta automática, GPS ativo, histórico de trajetos ou novas permissões.
- Relatórios pendentes e sequência agora são protegidos por AES-GCM com Android Keystore, em AtomicFile privado. Arquivos JSON antigos são lidos e migrados na próxima gravação. Não compatível com downgrade do leitor de relatórios.
- Contrato AL Sistemas 3.0.87: `location` contém consent, latitude, longitude, accuracyM, measuredAt. Painel mostra última amostra até 24 horas; novo relatório sem localização ou revogação remove o campo. Não é localização ao vivo.

Base local 1.0.459+459; Drive/GitHub não consultados. Homologação Android/VPS pendente.

[Notas](RELEASE-1.0.460.md) · [Validação](VALIDATION-1.0.460.md)


## 1.0.459+459 — Rede autorizada no AL Sistemas

- Quarta categoria independente, desmarcada inicialmente, com confirmação a cada envio. Reenvio pendente exige seleção idêntica, inclusive rede.
- `networkDetails` utiliza `ConnectivityManager` e `NetworkCapabilities`: transporte ativo, internet validada pelo Android, indicação de rede tarifada, estimativas de banda em kbit/s. Sinal Wi-Fi em 0–4 quando RSSI válido é fornecido no Android 10 ou posterior; sinal móvel não é consultado. VPN aparece como `other`. Ausência de rede ativa é `offline`; demais valores indisponíveis são null.
- Não executa teste de velocidade, não transmite SSID, IP, operadora ou identificadores de célula, não adiciona permissões nem coleta em segundo plano. A bateria básica continua com rede `unknown`; os detalhes ficam na categoria Conexão do painel. Sem histórico de rede.
- Mantém o contrato da versão 3.0.87. Um novo relatório que omite a categoria remove a última amostra no servidor; a revogação é necessária para abandonar definitivamente uma pendência sem reenvio.

Base local 1.0.458+458; Drive/GitHub não consultados. Relatório pendente em armazenamento privado sem backup, sem criptografia; credenciais protegidas pelo Keystore. Homologação Android/VPS pendente.

[Notas](RELEASE-1.0.459.md) · [Validação](VALIDATION-1.0.459.md)

## 1.0.458+458 — Recursos autorizados no AL Sistemas

- Nova seleção independente, desmarcada por padrão: RAM, armazenamento interno e processador, com confirmação manual.
- Reutiliza SharedDeviceResources. Totais e disponibilidade em bytes; núcleos lógicos disponíveis ao processo; modelo SoC somente no Android 12 ou superior quando informado pelo sistema. Dados indisponíveis são null.
- Reenvio idêntico exige a mesma seleção das três categorias. Sem histórico de recursos, coleta automática, novos identificadores, permissões, dependências ou workflows.

Base local 1.0.457+457; contrato AL Sistemas 3.0.87. Drive/GitHub não consultados. Pendência em armazenamento privado sem backup, sem criptografia; credenciais protegidas pelo Keystore. Homologação Android/VPS pendente.

[Notas](RELEASE-1.0.458.md) · [Validação](VALIDATION-1.0.458.md)

## 1.0.457+457 — Bateria autorizada no AL Sistemas

- Compartilhamento manual de bateria básica e avançada, com seleção independente desmarcada por padrão e confirmação antes do envio.
- Reutiliza BatteryReader; valores ausentes são null. Corrente instantânea em µA, contador em µAh, sem estimativas nem identificação de rede (unknown).
- Reenvio de payload pendente somente quando a seleção coincide; sem novas permissões ou coleta em segundo plano. Novo relatório sem categoria remove a última amostra no servidor; revogação do vínculo é necessária para cancelamento definitivo de uma pendência sem reenvio.

Base local 1.0.456+456 e contrato AL Sistemas 3.0.87. Drive/GitHub não consultados. O arquivo de relatório pendente fica privado no armazenamento sem backup, não criptografado; credenciais continuam protegidas pelo Keystore. Sem novos workflows ou dependências.

[Notas](RELEASE-1.0.457.md) · [Validação](VALIDATION-1.0.457.md)

## 1.0.456+456 — Relatório básico AL Sistemas

- Envio manual com confirmação explícita, sem telemetria ou tarefas automáticas.
- Relatório mínimo com seis campos, versão instalada e contadores zero (nenhuma transferência de conteúdo).
- Sequência persistente por vínculo e retry idêntico após falha; somente resposta autenticada aceita e correspondente confirma o envio. Conflito HTTP 409 preserva pendência.

Base local 1.0.455+455; contrato AL Sistemas 3.0.87 conferido. Nenhuma permissão, dependência ou workflow novo. Não foram consultados Drive/GitHub. Testes reais Android/VPS pendentes. O servidor remove extensões omitidas no novo relatório; nesta versão não há extensões compartilhadas. Esquecer vínculo limpa também a sequência local; revogar no painel permanece necessário.

[Notas](RELEASE-1.0.456.md) · [Validação](VALIDATION-1.0.456.md)

## 1.0.455+455 — Pareamento AL Sistemas

- Pareamento manual com AL Sistemas 3.0.87 via convite de uso único.
- Credencial individual protegida pelo Android Keystore e vinculada ao endereço HTTPS.
- Consulta autenticada de capacidades; sem envio de telemetria ou tarefas em segundo plano.

Base: ZIP 1.0.454+454 fornecido nesta conversa e contrato APARELHOS-3.0.87.md do ZIP AL Sistemas 3.0.87. Sem alterações remotas, novas permissões, dependências, workflow ou assinatura. Relatórios, consentimentos de telemetria e homologação real continuam pendentes. Esquecer localmente não revoga o vínculo no servidor.

[Notas](RELEASE-1.0.455.md) · [Validação](VALIDATION-1.0.455.md)

## 1.0.454+454 — Gerenciamento de páginas da HOME

- Gerenciamento de páginas com prévia textual, quantidade de atalhos e identificação da página atual.
- Reordenação de páginas secundárias e exclusão segura de qualquer página secundária vazia.
- Rolagem circular opcional da HOME, incluída no backup do launcher.

A primeira página permanece fixa por causa do relógio nativo. A reordenação das demais preserva as listas e células persistidas, remapeia a seleção e grava tudo em uma única edição de preferências. A exclusão exige página secundária vazia, inclusive no registro de células; não exclui aplicativos do dispositivo. A rolagem circular não altera a gaveta. O limite de cinco páginas e 24 posições por página permanece; não há prévia gráfica ou arraste de páginas nesta versão. Backups anteriores continuam aceitos; a opção circular tem padrão desativado. Sem alterações em permissões, telemetria, workflow, assinatura ou dependências.

Base: ZIP local e GitHub main 1.0.453+453 confirmados; busca Drive Primary sem resultados. Nenhuma alteração remota.

[Notas](RELEASE-1.0.454.md) · [Validação](VALIDATION-1.0.454.md)

## 1.0.453+453 — Correção de compilação Kotlin do APK 34

- Corrigida a referência ao adaptador da HOME no clique de célula vazia.
- Utilizada a chamada nativa setStackFromBottom para manter a grade junto ao dock.
- Preservadas as opções de personalização e a integração existente.

Log APK 34: Flutter Analyze sem problemas e 742 testes Flutter aprovados no build anterior; compilação Kotlin falhou nas linhas 572 e 790. Dentro de GridView.apply, adapter resolve para ListAdapter, não AppsAdapter; qualificação explícita corrige o escopo. O setter Java setStackFromBottom(boolean) evita a propriedade Kotlin incorreta. As duas cópias nativas foram sincronizadas. Sem alterações em dependências, assinatura, workflow ou protocolo remoto. A entrega 453 é exclusivamente buildfix; a personalização das páginas fica para 454.

Base: ZIP local 1.0.452+452, GitHub main 1.0.451+451, buscas Drive vazias. Nenhuma alteração remota.

[Notas](RELEASE-1.0.453.md) · [Validação](VALIDATION-1.0.453.md)

## 1.0.452+452 — Personalização fina da HOME e gaveta

- Tamanho independente dos ícones do dock, com opção automática.
- Espaçamento e tamanho dos nomes configuráveis na HOME, gaveta e dock.
- Transição suave opcional na gaveta, com preferências incluídas no backup.

Novas preferências no mesmo LauncherAppearance, com validação e inclusão no backup existente. Dock automático mantém o tamanho HOME limitado a 48 dp; manual aceita 32–64 dp, limitado visualmente pela largura das cinco células. Espaçamentos automáticos mantêm os valores anteriores; opções 2, 4, 6, 8 e 12 dp. Na HOME/gaveta, o espaçamento afeta o cálculo da grade e o hit-test usa o espaçamento real. No dock, afeta o padding horizontal de cada célula sem alterar a ordem. Nomes 10–16 sp, com altura da grade calculada a partir da métrica do texto do Android e ajuste ao esconder nomes. Transição opcional de opacidade de 150 ms ao abrir/fechar gaveta e mudar páginas por setas/gesto, cancelada ao pausar/destruir. Padrão sem animação; não acrescenta temporizadores ou serviços. Preserva limites e IDs lógicos de 24 posições por página, cinco células do dock (uma reservada à gaveta), ícones e formatos de backup antigos. Não modifica serviços integrados ou dependências.

Base: ZIP local 1.0.451+451; GitHub main 1.0.450+450; buscas Drive vazias. Nenhuma alteração remota.

[Notas](RELEASE-1.0.452.md) · [Validação](VALIDATION-1.0.452.md)

## 1.0.451+451 — Personalização de grade e gaveta

- Gaveta com grade vertical, horizontal por páginas e lista vertical.
- Personalização de tamanho dos ícones, linhas, colunas e pacotes de ícones instalados.
- Grade da HOME começa junto ao dock; posições lógicas e backups preservados.

A gaveta oferece três modos com busca e índice alfabético preservados. Horizontal usa páginas com setas e gesto lateral, recalculadas pelo espaço disponível; lista usa uma coluna. Tamanhos HOME/gaveta 32–64 dp; colunas automáticas ou 3–6, linhas automáticas ou 3–8 (limitadas pelo espaço e tamanho mínimo). Dock mantém limite de 48 dp. A HOME exibe as células em linhas invertidas, da base para cima, preservando IDs lógicos e arraste; relógio móvel ainda reserva espaço, e os 24 atalhos por página permanecem, com rolagem quando não cabem. Pacotes instalados descobertos por intents de temas compatíveis; leitura local de recursos appfilter.xml, sem iniciar outro app, com fallback de ícone individual. Não suporta todos os formatos proprietários, máscaras ou calendários dinâmicos. Novas preferências entram no backup existente; backups antigos continuam aceitos. Sem alterações nos serviços integrados, dependências ou workflow. A validação física ainda é necessária para confirmar disposição, gestos, renderização e consumo de memória.

Base: ZIP e GitHub main 1.0.450+450 confirmados; Drive não localizado. Nenhuma alteração remota.

[Notas](RELEASE-1.0.451.md) · [Validação](VALIDATION-1.0.451.md)

## 1.0.450+450 — Remoção de redundâncias da HOME

- Remove a interface antiga de backup da HOME, preservando o motor e a leitura de arquivos legados.
- Remove o download nativo desativado e a entrada de instalação antiga, mantendo o atualizador geral e suas verificações.
- Preserva navegação, telemetria, monitoramento de bateria e configurações existentes.

O fluxo nativo legado de seleção de documento e download de APK foi retirado, incluindo executor de backup e callbacks da HOME. O armazenamento compartilhado, revisão da HOME, validação e formatos antigos continuam disponíveis. O único caminho de instalação usa o arquivo privado do atualizador geral e valida hash, pacote, versão e assinatura. A consulta automática leve da HOME continua ativa; a seleção de releases Kotlin e Dart ainda é distinta. Não apaga backups ou APKs antigos do armazenamento do aparelho.

Base: ZIP local 1.0.449+449 confirmado; GitHub main 1.0.448; buscas Drive vazias. Nenhuma alteração remota.

[Notas](RELEASE-1.0.450.md) · [Validação](VALIDATION-1.0.450.md)

## 1.0.449+449 — Correção APK 32 e navegação compartilhada

- Corrige curly_braces_in_flow_control_structures do APK 32 sem alterar o workflow.
- Abertura dos módulos usa leitura não destrutiva e confirmação por identificador, preservando pedidos durante perda de foco.
- Mantém pilha de navegação, modo normal e isolamento de aplicativos externos.

APK 32: `lib/modules/meu_celular/battery_watch_tile.dart:49:30`, info `curly_braces_in_flow_control_structures`, exit 1. Adicionadas chaves ao if que envolve setState. Sem mudança no comportamento nem nos flags fatal-infos/fatal-warnings.

A caixa de pedidos nativa mantém o prazo original de 120 segundos e a lista de destinos permitidos. Flutter verifica onboarding e foco antes de consultar `peek`, verifica foco novamente após a resposta, e confirma `acknowledge` somente depois de encaminhar ou rejeitar deliberadamente o pedido. O token monotônico impede a confirmação antiga de remover um pedido mais novo. A rota atual igual não é empilhada novamente; rotas anteriores e edições são preservadas. O mailbox é volátil e mantém somente o pedido mais recente. Se um novo pedido chegar durante a entrega do anterior, ambos podem ser abertos sequencialmente. Não muda affinities, processo, atividades de terceiros ou serviço de bateria. Não mantém Flutter residente à força. Não garante eliminação de recargas causadas pelo Android.

Base: ZIP 1.0.448+448 e GitHub main 1.0.448 confirmados; buscas Drive vazias. Nenhuma alteração remota.

[Notas](RELEASE-1.0.449.md) · [Validação](VALIDATION-1.0.449.md)

## 1.0.448+448 — Correção APK 31 e AL Sistemas compartilhado

- Corrige unnecessary_underscores da análise estática do APK 31 sem relaxar o workflow.
- AL Sistemas usa o mesmo painel nativo nas configurações gerais e na HOME, com identidade local preservada.
- Endereço HTTPS do servidor salvo localmente, sem transmissão ou autenticação automática.

O log do APK 31 registra `unnecessary_underscores` em `lib/services/appearance_settings_service.dart:130:77`. Substituído o parâmetro ignorado `StackTrace __` por `StackTrace _`, conforme a regra de wildcards do SDK Dart. A serialização e o tratamento de erro continuam inalterados. Não foi alterado o comando `flutter analyze --fatal-infos --fatal-warnings`.

O painel `LauncherSyncCenter` existente é aberto também por Configurações → AL Sistemas através do canal nativo `uaisentinela/launcher`, com fechamento ao pausar/destruir a Activity. O ID de instalação existente não é recriado. Endereço HTTPS opcional, salvo explicitamente no diretório privado excluído de backup, com escrita AtomicFile; aceita somente origem HTTPS sem usuário, senha, caminho, query ou fragmento. Remoção explícita disponível. A interface exibe endereço não verificado e sincronização desativada. Não há chamadas de rede ao servidor, credenciais, coleta adicional, envio automático, nova permissão ou serviço. O contrato da API remota, autenticação e consentimentos de compartilhamento permanecem pendentes. A telemetria de bateria da 447 foi preservada.

Base: ZIP local 1.0.447+447, GitHub retornou 1.0.446+446; pasta Drive não localizada. Nenhuma alteração remota.

[Notas](RELEASE-1.0.448.md) · [Validação](VALIDATION-1.0.448.md)

## 1.0.447+447 — Monitoramento local de bateria resiliente e compartilhado

- Monitoramento local de bateria pode continuar após remover a tarefa dos recentes e ser recuperado pelo Android.
- Painel de energia da HOME controla o mesmo serviço do Meu celular, com estado ativo ou interrompido.
- Parada explícita revoga a autorização; testes temporários não reiniciam automaticamente.

O serviço existente `BatteryWatchService` mantém notificação visível, histórico limitado e alertas locais. O monitor contínuo autorizado usa START_STICKY; a preferência `my_phone_watch_state` é salva antes do pedido de início e revogada ao parar ou detectar notificações bloqueadas. O laboratório não usa START_STICKY e termina ao remover tarefa. Não há receiver de boot, alarmes, wake lock, recuperação automática ao abrir HOME ou tentativa de contornar Parar/Forçar parada do sistema. Após interrupção sem recriação pelo Android, a HOME e Meu celular oferecem retomada manual mediante consentimento. O estado informa notificações e restrição em segundo plano. A HOME reutiliza a atualização já existente; nenhuma nova consulta periódica. Registros de início, parada, recriação e remoção de tarefa entram no AppDiagnostics. Intervalo nominal de 15 s permanece, sem garantia de cadência em suspensão. Compartilhamento remoto e câmera permanecem inalterados. A integração AL Sistemas foi adiada para a próxima etapa, priorizando a continuidade de bateria solicitada.

Base local e GitHub: 1.0.446+446; Drive não localizado.

[Notas](RELEASE-1.0.447.md) · [Validação](VALIDATION-1.0.447.md)

## 1.0.446+446 — Diagnóstico compartilhado e recuperação por sessão

- Diagnóstico geral acessível pela HOME, com estado do launcher no relatório compartilhado.
- Registros de falhas e ações separados por sessão para proteger evidências durante a recuperação.
- Ciclo de vida registra raiz da tarefa, recriação e finalização sem identificar aplicativos externos.

O coletor `AppDiagnostics` existente permanece único. O menu Sistema e diagnóstico da HOME abre o diagnóstico geral; o resumo nativo filtrado e exportação TXT continuam disponíveis sem inicializar Flutter. O relatório geral inclui o último estado HOME observado e os eventos de ciclo de vida das Activities próprias. As chaves de falhas e ações usam ID de sessão; registros legados continuam legíveis. A recuperação escolhe a falha anterior mais recente compatível com o início salvo, preserva até três incidentes e limpa somente chaves antigas capturadas após persistência; múltiplas falhas antes de uma recuperação podem ser condensadas na mais recente. Ações de sessão antiga são limpas após gravar a sessão atual. Falha inesperada na recuperação bloqueia novas gravações da sessão anterior e confirmação de incidentes; reiniciar pode permitir nova tentativa. A primeira atualização de formato ainda depende do último clique legado. O relatório não observa o processo do ChatGPT nem prova sua saída. Sem novo serviço, permissão ou dependência.

[Notas](RELEASE-1.0.446.md) · [Validação](VALIDATION-1.0.446.md)

## 1.0.445+445 — Energia e telemetria compartilhadas

- Bateria e temperatura da HOME e Saúde do sistema reutilizam amostras recentes do leitor existente.
- RAM e armazenamento usam um único leitor nativo compartilhado.
- Painel rápido de energia encaminha ao Meu celular, preservando amostras novas nos testes e alertas.

A HOME e a tela Saúde do sistema usam `BatteryReader.sharedSnapshot`, com idade máxima de 1 s pelo relógio monotônico. Leituras explícitas do Meu celular, monitor de alertas e compartilhamento continuam usando `snapshot` fresco; o botão Atualizar da HOME também força leitura nova. Uma leitura fresca alimenta o cache das interfaces sem alterar timestamps. Eventos explícitos invalidam o cache. Falhas não retornam uma amostra antiga. O leitor `SharedDeviceResources` coleta RAM disponível/total e volume interno disponível/total, reutilizando um snapshot por até 2 s; falhas isoladas retornam null, nunca zero inventado. PSS do próprio processo e CPU permanecem separados, pois têm semântica distinta. O diálogo rápido mantém a periodicidade anterior e inclui um acesso à tela existente Meu celular, sem novo timer, serviço, permissão ou histórico. O módulo de câmera transmissora mantém sua telemetria específica; não houve consolidação de todos os sensores. O ganho físico de bateria e latência depende de medições.

[Notas](RELEASE-1.0.445.md) · [Validação](VALIDATION-1.0.445.md)

## 1.0.444+444 — Backup e restauração compartilhados

- Backup geral reúne perfil de monitoramento, aparência e organização da HOME.
- Importação e exportação JSON pela tela compartilhada, com suporte aos formatos legados.
- Validação antes de restaurar, reutilização do motor nativo e atualização da HOME ao retornar.

O formato geral `uaisentinela-settings`, esquema 2, contém `profile`, `appearance` e `launcher` (Android). Aceita o esquema 1 geral sem campo format e o esquema 1 `uaisentinela-launcher`. O menu HOME abre Armazenamento e backup do Sentinela. A interface antiga foi mantida no código para limpeza futura; o motor de validação e gravação é reaproveitado. A importação de arquivo usa SAF Android (2 MiB de limite geral e 256 KiB para HOME), confirmação explícita e validação de todos os blocos antes de escrever. O backup geral não inclui arquivos de mídia, papel de parede, IDs de widgets externos, chaves de APIs, userinfo RTSP ou chave de acesso remoto; os nomes dos apps, URLs e parâmetros de conexão (inclusive consultas potencialmente sensíveis) podem estar presentes. Não é um backup completo de todos os dados do aplicativo. A exportação externa cria também uma cópia local. A restauração de perfil propaga falhas de escrita; HOME tenta rollback das próprias seções. As três persistências não formam uma transação única: uma falha de E/S após a validação pode deixar restauração parcial e é sinalizada. A HOME é recriada uma vez ao retomar após a restauração. Sem dependências, permissões ou alterações de workflow.

[Notas](RELEASE-1.0.444.md) · [Validação](VALIDATION-1.0.444.md)

## 1.0.443+443 — Aparência geral compartilhada

- Tema geral e cor principal compartilhados entre a HOME e o Sentinela.
- Aparência geral acessível pelo menu da HOME, sem seletor de tema duplicado.
- Preferências gravadas em sequência com substituição atômica do arquivo.

A fonte única é o arquivo `appearance_settings.json` existente, escrito pelo serviço Flutter e lido pela HOME ao iniciar e retomar. O tema geral prevalece sobre escolhas antigas específicas do launcher; a chave legada permanece no backup, mas não afeta a renderização. O padrão sem arquivo é sistema/turquesa. O novo acesso Tema e cores gerais usa o catálogo existente. As quatro cores principais usam os mesmos tokens nativos e Flutter; os demais papéis Material, componentes Android e cores de segurança podem diferir. Dock, grade, papel de parede, relógio, gestos e widgets permanecem locais. A HOME poderá recriar sua Activity quando o tema ou a cor mudar, não a cada retorno sem mudanças. Sem novo serviço, canal, permissões, SDK ou dependências. A sincronização não exige iniciar Flutter para ler as preferências. Backup geral será tratado na etapa 444.

[Notas](RELEASE-1.0.443.md) · [Validação](VALIDATION-1.0.443.md)

## 1.0.442+442 — Atualizador compartilhado

- Atualizador geral reutilizado pelo launcher, sem fluxo manual duplicado.
- Consulta compartilhada de releases com cache de 60 segundos e controle de concorrência.
- Verificação automática da HOME preservada, sem iniciar Flutter em segundo plano.

Os acessos da HOME, inclusive o atalho antigo `updates`, abrem a tela geral pelo catálogo permitido. A HOME consulta o GitHub sem iniciar Flutter; a consulta automática de ambos os lados reutiliza o mesmo corpo de resposta por 60 s, inclusive falhas, com serialização e atualização manual que ignora o cache (exceto solicitação concorrente). A seleção de releases permanece validada em Kotlin e Dart; download e instalação são acessíveis somente pela tela geral, mantendo confirmação e verificações de APK. A implementação de download nativa legada permanece no fonte, sem chamada na HOME, para revisão posterior. Não há migração de APKs já baixados pelo atualizador antigo; será preciso baixá-los novamente no atualizador geral. Sem mudança de SDK, dependências, permissões, engine ou afinidade.

[Notas](RELEASE-1.0.442.md) · [Validação](VALIDATION-1.0.442.md)

## 1.0.441+441 — Núcleo de navegação compartilhado

- Catálogo compartilhado de telas entre a HOME e o Sentinela.
- Acesso aos módulos existentes de tema, backup, diagnóstico e atualizações pela HOME.
- Auditoria de duplicidades e separação explícita dos recursos exclusivos da área de trabalho.

O registro tipado SharedModule é usado pela rota permitida do launcher, pelos ajustes Flutter e pelos acessos existentes ao atualizador. A lista da HOME passa de sete para onze destinos Flutter, sem criar telas ou serviços duplicados. Os atalhos nativos de energia, atualização, backup de layout e diagnóstico HOME continuam disponíveis; sua consolidação ocorrerá em etapas específicas. O canal, a caixa postal com TTL, o onboarding e as restrições de modo continuam inalterados. Não há migração de dados nem mudança de processo, engine, manifesto, SDK ou dependências. Consulte `docs/INTEGRACAO-MODULOS-441.md`.

[Notas](RELEASE-1.0.441.md) · [Validação](VALIDATION-1.0.441.md)

## 1.0.440+440 — Revisão de estabilidade

- Relatórios do launcher não aparecem após minimizar a HOME.
- Diagnóstico distingue instâncias simultâneas e registra o horário real dos eventos.
- Revisão de regressões e roteiro de teste de aplicativos recentes no Android 12.

A revisão mantém a API LauncherApps, a afinidade da HOME, os limites de cache e a temporização sob demanda. O diálogo de diagnóstico invalida pedidos visuais ao pausar, sem cancelar exportação explícita de TXT; os registros de ciclo de vida distinguem instâncias por identidade e removem instâncias destruídas. Os eventos guardam o horário de entrada na fila, não o de processamento. A causa do desaparecimento do ChatGPT não foi comprovada; o aplicativo só tem acesso a seus próprios dados de diagnóstico. Sem mudanças de SDK, permissões ou dependências.

[Notas](RELEASE-1.0.440.md) · [Validação](VALIDATION-1.0.440.md)

## 1.0.439+439 — Desempenho e consumo energético

- Atualizações da HOME sob demanda, sem temporizador periódico quando não há telemetria visível.
- Menos consultas de memória e armazenamento, textos atualizados apenas quando mudam.
- Agrupamento de eventos de pacote para reduzir reconstruções do catálogo.

A política `LauncherRefreshPolicy` mantém um único agendamento da HOME em primeiro plano. Sem painel de energia, relógio do painel clássico ou widget interno de dados visíveis, não há tick periódico próprio da HOME. O relógio desktop usa o TextClock do Android; o relógio clássico acompanha a virada do minuto. A energia continua com intervalo máximo nominal de 15 s e atualização manual, a memória/armazenamento a cada 30 s e tempo ligado a cada 60 s (intervalos de consulta independentes para os widgets internos). Eventos de pacotes são agrupados com 350 ms de espera, invalidando resultados obsoletos e preservando a atualização na retomada. Sem novas permissões, serviços, alterações no SDK, dependências ou atualizador.

[Notas](RELEASE-1.0.439.md) · [Validação](VALIDATION-1.0.439.md)

## 1.0.438+438 — Memória do launcher

- Cache de ícones adaptado à classe de memória e à pressão de RAM.
- Liberação de cache e cancelamento de carregamentos de ícones quando a HOME fica oculta.
- Redução de cache das prévias de widgets sob pressão e descarte de tarefas canceladas do catálogo.

O orçamento do cache de ícones varia entre 1, 2 e 4 MiB conforme memoryClass/isLowRamDevice. Em pressão baixa (10), crítica (15) ou UI oculta (20+), o teto diminui para até 1 MiB, 512 KiB ou 256 KiB, sem voltar a crescer até a retomada após onStop. Em onStop, a fila e callbacks de ícones são invalidados, o cache é esvaziado e novas cargas suspensas; onResume reativa e atualiza a grade/dock uma vez. O cache de prévias segue o teto de pressão. Tarefas canceladas do catálogo são retiradas da fila. Bitmaps visíveis não são reciclados à força; não há limite global de RAM nem encerramento de apps de terceiros. Sem mudanças de permissões, SDK ou dependências.

[Notas](RELEASE-1.0.438.md) · [Validação](VALIDATION-1.0.438.md)

## 1.0.437+437 — Seletor visual de widgets externos

- Seletor de widgets externos com nome e prévia visual, sem identificadores técnicos.
- Prévia estática sob demanda, cache limitado e ícone de reserva quando indisponível.
- Encerramento do carregamento ao fechar o seletor; vínculo e configuração Android preservados.

O seletor mantém todos os widgets HOME do perfil disponível, ordenados por nome, inclusive nomes iguais. A prévia estática vem de AppWidgetProviderInfo.loadPreviewImage; quando ausente, exibe o ícone do provedor ou uma indicação Sem prévia. Não renderiza previewLayout, prévias dinâmicas ou RemoteViews de terceiros no seletor. Os recursos são carregados sob demanda em uma thread, fila de 24, raster até 256 px e cache de 2 MiB; esses limites não incluem a decodificação temporária dos recursos nem imagens já visíveis. O diálogo é fechado ao sair da HOME. Mantém um widget externo ativo, fluxo de autorização e configuração, journal e redimensionamento existentes. Sem novas dependências, permissões ou alterações no workflow.

[Notas](RELEASE-1.0.437.md) · [Validação](VALIDATION-1.0.437.md)

## 1.0.436+436 — Relógio independente da área de trabalho

- Relógio interno maior, móvel por arraste e com ajuste de tamanho e posição.
- Remoção e restauração do relógio com preferências persistentes e backup local.
- Área reservada sem sobreposição de atalhos; dock e posições lógicas preservados.

O relógio permanece na primeira página. Toque para ajustar, remover, adicionar ou restaurar; mantenha pressionado e arraste para mover dentro da superfície útil. Tamanho preferido de 64 sp, ajustável de 32 a 88 sp, com redução automática para caber. Posição normalizada (0–100%). A grade permanece contígua e rolável, no maior espaço acima ou abaixo do relógio; mover para o centro pode deixar espaço vazio e reduzir a área visível da grade. Não altera células salvas, dock ou widgets externos. Preferências antigas de visibilidade são preservadas; backup novo inclui posição e tamanho, aceita backups anteriores, mas versões anteriores podem rejeitar as novas chaves. Sem novas dependências, permissões ou mudanças no workflow.

[Notas](RELEASE-1.0.436.md) · [Validação](VALIDATION-1.0.436.md)

## 1.0.435+435 — Arraste direto e espaçamentos da área de trabalho

- Movimentação direta dos ícones na área de trabalho, sem ativar o modo Organizar.
- Posições livres na grade invisível, troca de ícones e espaçamentos verticais mais compactos.
- Preservação das posições salvas, ações de atalhos, acessibilidade e dock central.

A grade mantém 24 posições por página, sem coordenadas arbitrárias. Segure e arraste para uma célula visível; soltar sobre outro ícone troca os dois de posição. Segurar e soltar na posição de origem abre as ações do atalho. O modo Organizar continua disponível para dock, pastas e opções existentes. TalkBack mantém o menu de ações. Cancelar antes de soltar preserva as posições; o retorno à HOME atualiza a interface sem perder alterações já salvas. Sem mudanças em relógio, widgets externos, abertura dos aplicativos, permissões, SDK 36 ou workflow.

[Notas](RELEASE-1.0.435.md) · [Validação](VALIDATION-1.0.435.md)

## 1.0.434+434 — Dock transparente e gaveta central

- Gaveta de aplicativos fixa no centro do dock, com quatro posições para atalhos.
- Dock transparente por padrão, com espaçamentos uniformes e sem segunda barra na HOME.
- Preservação dos atalhos existentes, gestos, personalização e acesso à gaveta com dock oculto.

A atualização aplica uma migração única do fundo do dock para transparente, inclusive em instalações existentes; a opção de fundo pode ser reativada depois nas configurações. A ordem persistida dos quatro atalhos não muda. A gaveta não ocupa uma posição de aplicativo nem recebe atalhos por arraste; posições vazias permanecem na barra. O controle inferior antigo fica visível apenas na gaveta ou se o dock estiver oculto. Sem mudanças nas regras de abertura dos apps, diagnóstico, widgets, relógio, permissões, SDK 36 ou workflow.

[Notas](RELEASE-1.0.434.md) · [Validação](VALIDATION-1.0.434.md)

## 1.0.433+433 — Ciclo de vida e abertura de aplicativos

- Abertura de aplicativos pela API oficial do launcher Android.
- Proteção contra toques duplicados e reconstruções redundantes ao retornar à HOME.
- Diagnóstico de foco, tarefas e pressão de memória sem identificar aplicativos externos.

A causa dos fechamentos do ChatGPT e da ausência nos recentes permanece não confirmada. A API LauncherApps pode aplicar a mesma política de tarefas que o Intent anterior; o envio bem-sucedido não prova que o aplicativo permaneceu ativo. Mantidos manifesto, afinidades HOME/Flutter, exclusão apenas do launcher nos recentes, SDK 36 e workflow. Sem novas permissões ou dependências.

[Notas](RELEASE-1.0.433.md) · [Validação](VALIDATION-1.0.433.md)

## 1.0.432+432 — Diagnóstico e estabilização do launcher

- Proteção da tela HOME contra encerramento indevido ao pressionar Voltar.
- Diagnóstico nativo com histórico de incidentes, memória, etapas e exportação TXT.
- Compatibilidade de navegação Android 12 e registro de falhas de widgets e atualizações.

A causa do fechamento no Moto G60 ainda não foi confirmada. O diagnóstico diferencia encerramento do Android, ANR e exceções registradas. O caminho é Configurações do launcher > Diagnóstico do launcher padrão > Exportar TXT. Sem novas dependências, permissões ou alterações no workflow.

[Notas](RELEASE-1.0.432.md) · [Validação](VALIDATION-1.0.432.md)

## 1.0.431+431 — Backup e restauração do launcher

- Exportação local da organização e das preferências do launcher em JSON.
- Importação com validação de formato e confirmação antes de substituir configurações.
- Preservação das credenciais, dos dados do Sentinela e dos vínculos de widgets externos.

Configurações do launcher > Backup e restauração. Exportação e importação pelo seletor de documentos Android. O arquivo contém apenas preferências permitidas: páginas, células, dock, pastas, nomes, aparência, relógio, widgets internos e gestos. Não inclui chaves, telemetria, fotos, papel de parede ou IDs de widgets externos. A restauração substitui essas preferências somente após validar e confirmar; os aplicativos não são instalados pelo backup. Atalhos indisponíveis permanecem armazenados. Se uma gravação falhar, tenta restaurar as preferências anteriores. Sem novas dependências ou permissões.

[Notas](RELEASE-1.0.431.md) · [Validação](VALIDATION-1.0.431.md)


## 1.0.430+430 — Gestos personalizáveis

- Gestos configuráveis nas quatro direções da área de trabalho.
- Acesso à gaveta e troca de páginas por deslizamento na grade, com proteção contra conflitos de toque.
- Menu de gestos com restauração dos padrões.

Configurações do launcher > Gestos. Padrões: cima abre gaveta, esquerda avança página, direita volta página, baixo desativado. Cada direção aceita nenhuma ação, gaveta, próxima/anterior página, ajustes, módulos ou energia. A detecção atua na grade da área de trabalho, não intercepta widgets, dock, gaveta, modo Organizar, arraste ou exploração por toque. Se houver rolagem vertical disponível, ela tem prioridade. Os controles anteriores permanecem como alternativa acessível.

[Notas](RELEASE-1.0.430.md) · [Validação](VALIDATION-1.0.430.md)


## 1.0.429 — Experiência da área de trabalho

- Área de trabalho sem botões fixos de adição e ajustes, com relógio removível e dock inicial.
- Arraste local da gaveta para a área de trabalho, dock e pastas, com proteção dos atalhos existentes.
- Configurações em categorias e nomes personalizados por componente, com restauração do nome original.

O relógio digital com data aparece na primeira página e pode ser ocultado pelo menu da área de trabalho ou pela categoria Área de trabalho. O dock é inicializado apenas se nunca foi configurado, usando aplicativos instalados que o Android consegue resolver para telefone, mensagens, navegador e câmera; pode ter menos de quatro atalhos. Na gaveta, mantenha um ícone pressionado e arraste para a HOME; soltar em célula vazia fixa o atalho; destinos ocupados não substituem outros apps. O arraste é local e preserva origem. Leitores de tela mantêm o menu de ações. O ícone Configurações do launcher na gaveta é interno, não um APK separado. Toque prolongado em um ícone fixado ou no dock abre menu contextual compacto; Renomear atalho altera o nome exibido em todas as ocorrências do mesmo componente, sem alterar o aplicativo instalado; Restaurar remove o nome personalizado. O seletor múltiplo continua como alternativa pelo menu contextual da área de trabalho. Os controles inferiores de adicionar e ajustes foram removidos; permanece o acesso à gaveta. O relógio usa TextClock nativo, em faixa compartilhada somente na primeira página, não é widget externo arrastável. As categorias preservam todos os comandos anteriores. Sem novas permissões ou dependências.

[Notas](RELEASE-1.0.429.md) · [Validação](VALIDATION-1.0.429.md)

## 1.0.428 — Widgets redimensionáveis

- Redimensionamento vertical de widgets externos com controle deslizante e confirmação de altura.
- Limites de tamanho definidos pelo provedor, com opção de restaurar a altura padrão.
- Preservação do vínculo existente e ajuste da dimensão comunicada ao Android.

Em Widgets externos, selecione Redimensionar altura, ajuste o controle e confirme Salvar. Cancelar não grava; Padrão restaura a altura inicial indicada pelo provedor. O limite local é 64 a 480 dp, respeitando os limites verticais válidos do provedor dentro dessa faixa. Widgets sem redimensionamento vertical usam altura fixa. A altura antiga é mantida no journal e limitada na renderização, sem alterar o ID ou exigir nova autorização. Dimensões reais continuam informadas por updateAppWidgetSize. Um widget por vez, largura integral da faixa compartilhada, sem arraste de bordas ou posicionamento em células. Sem novas permissões ou dependências.

[Notas](RELEASE-1.0.428.md) · [Validação](VALIDATION-1.0.428.md)

## 1.0.427 — Arraste, pastas e dock

- Arraste de atalhos da área de trabalho ou dock para pastas existentes, preservando a origem.
- Alvo Nova pasta no modo Organizar, com confirmação de nome antes de gravar.
- Seletores diretos de aplicativos no dock e nas pastas, respeitando limites e duplicidades.

No modo Organizar, arraste um atalho para uma pasta existente ou para + Pasta. O novo alvo abre a edição do nome antes de criar a pasta; cancelar não grava nada. A cópia entre áreas não apaga o atalho original. Soltar sobre outro aplicativo na grade continua trocando posições. O botão de adição do dock abre o seletor sem sair da HOME, e o menu Organizar de cada pasta oferece Adicionar aplicativo. As pastas continuam compartilhadas entre páginas em uma faixa própria. Arraste direto da gaveta, criação de pasta por sobreposição de dois ícones e arraste de membros para fora da pasta permanecem pendentes. Sem alterações no HOME, permissões ou dependências.

[Notas](RELEASE-1.0.427.md) · [Validação](VALIDATION-1.0.427.md)

## 1.0.426 — Grade com posições livres

- Grade de 24 posições por página, com espaços vazios e organização persistente.
- Arraste para uma posição vazia ou troca entre ícones existentes no modo Organizar.
- Migração dos favoritos anteriores sem perda de atalhos; adição em posição escolhida.

O modo desktop usa posições lógicas de 0 a 23 por página, mantendo a lista de favoritos legada e as células em uma única edição de preferências. A migração é preguiçosa: favoritos antigos aparecem em ordem e as posições são persistidas na primeira alteração. Soltar um item do dock em uma célula vazia copia o atalho; não substitui um favorito existente. A gaveta e o painel opcional mantêm a lista compacta. Remover um favorito deixa uma vaga. No modo Organizar, toque uma vaga para selecionar um aplicativo; mantenha um ícone pressionado para arrastar. As colunas responsivas continuam existentes, por isso mudar a orientação ou a quantidade de colunas pode alterar a posição visual, mantendo o índice lógico. A grade ainda pode rolar verticalmente. Pastas e widgets continuam em áreas próprias; arraste direto da gaveta e entre páginas permanece pendente.

[Notas](RELEASE-1.0.426.md) · [Validação](VALIDATION-1.0.426.md)

## 1.0.425 — Nova gaveta

- Gaveta com pesquisa compacta, retorno à tela inicial e limpeza da busca.
- Pesquisa local por nome ou pacote, sem distinção de maiúsculas e acentos, mantendo a ordem alfabética.
- Índice A–Z, contagem de resultados e rolagem rápida; atualização da busca sem reconstruir o dock ou as pastas.

O catálogo mantém a ordenação pelo Collator do Android. LauncherDrawerPolicy normaliza e indexa nomes e pacotes uma vez por atualização do catálogo; a busca aceita múltiplas palavras. O índice mostra somente seções existentes dos resultados atuais e usa a primeira posição de cada seção. A gaveta permanece opaca, e o teclado só abre mediante interação. A busca não altera favoritos e não acessa a rede. O menu A–Z é um diálogo, não uma barra lateral; perfis de trabalho, ocultação de aplicativos e drag da gaveta ficam pendentes.

[Notas](RELEASE-1.0.425.md) · [Validação](VALIDATION-1.0.425.md)

## 1.0.424 — Papel de parede

- Papel de parede do Android na área de trabalho, sem copiar imagens para o aplicativo.
- Escurecimento configurável, nomes dos aplicativos legíveis e dock translúcido.
- Gaveta e painel opcional preservados com fundo opaco; seletor de papel de parede pelo sistema.

A área de trabalho usa FLAG_SHOW_WALLPAPER e uma superfície translúcida; não lê o arquivo da imagem nem solicita permissão de armazenamento. O escurecimento padrão é 55%, com opções 0, 20, 35, 55 e 70%. Os rótulos brancos usam sombra e voltam às cores do tema na gaveta. O dock, se habilitado, recebe fundo preto translúcido. A gaveta e o painel legado mantêm fundo opaco. O seletor usa ACTION_SET_WALLPAPER, sujeito à disponibilidade do fabricante. A renderização real, inclusive papéis animados e barras do Android 12/16, precisa de testes no aparelho.

[Notas](RELEASE-1.0.424.md) · [Validação](VALIDATION-1.0.424.md)

## 1.0.423 — Área de trabalho

- Área de trabalho com controles planos, indicador de páginas discreto e pastas com apresentação simplificada.
- Adição múltipla de aplicativos por seleção explícita, respeitando as vagas da página.
- Menu de contexto da área de trabalho e estado vazio funcional, preservando a organização existente.

Modo desktop: área de aplicativos com estado vazio central e ação Adicionar aplicativos; botão + discreto, gaveta e ajustes na base. Indicador de páginas sem cartões e pastas com estilo plano. O menu de contexto oferece organização, widgets, pastas, páginas e configurações. A seleção múltipla verifica duplicatas, disponibilidade e capacidade antes de persistir; cancelar não modifica a página. Nenhum preenchimento automático. Painel antigo preservado. Papel de parede, posicionamento livre e gestos globais permanecem pendentes.

[Notas](RELEASE-1.0.423.md) · [Validação](VALIDATION-1.0.423.md)

## 1.0.422 — Launcher como entrada principal

- Launcher Kotlin como entrada principal e diagnóstico da Activity HOME resolvida pelo Android.
- Área de trabalho limpa por padrão, sem cartões ou botões de monitoramento fixos.
- Sentinela disponível como ícone na gaveta e nos atalhos; organização e módulos preservados.

Entrada MAIN/LAUNCHER passa para LauncherActivity em filtro separado do HOME; MainActivity continua acessível explicitamente para módulos, notificações e atalhos antigos. Diagnóstico em engrenagem; papel HOME não substitui a resolução real. Voltar na HOME confirmada não encerra a tela; prévia não padrão pode fechar. O Android continua controlando a seleção. Área limpa por padrão, painel antigo opcional em Aparência; widgets configurados permanecem visíveis. A grade ainda é sequencial, e o papel de parede do sistema, gestos globais e posicionamento livre ficam para etapas posteriores.

[Notas](RELEASE-1.0.422.md) · [Validação](VALIDATION-1.0.422.md)

## 1.0.421 — Páginas da tela inicial

- Até cinco páginas de favoritos com navegação por setas e gesto lateral no indicador.
- Criação e remoção da última página vazia; cópia e movimentação de atalhos entre páginas.
- Preservação dos favoritos existentes na primeira página e dock, pastas e widgets compartilhados.

[Notas](RELEASE-1.0.421.md) · [Validação](VALIDATION-1.0.421.md)

## 1.0.420 — Buildfix 19

- Correção da verificação preventiva da build 19 para a inicialização atual.
- Preservação da ordem de novidades e lembrete de permissões e do modo exclusivo.
- Testes antecipados do contrato de inicialização, incluindo mutações de regressão.

[Notas](RELEASE-1.0.420.md) · [Validação](VALIDATION-1.0.420.md)

## 1.0.419 — Widgets externos

- Suporte a um widget externo do Android na área rolável da tela inicial.
- Seleção de provedores, autorização e configuração pelo sistema, com remoção e três alturas.
- Persistência local do vínculo, limpeza de IDs órfãos e escuta limitada ao ciclo visível do launcher.

[Notas](RELEASE-1.0.419.md) · [Validação](VALIDATION-1.0.419.md)

## 1.0.418 — Reformulação visual

- Tela inicial redesenhada com cartão de relógio, fundo em degradê e feedback de toque.
- Estilos Painel e Compacto, com adaptação automática em janelas baixas.
- Controles superiores roláveis e limitados à altura disponível, preservando espaço para a grade.

[Notas](RELEASE-1.0.418.md) · [Validação](VALIDATION-1.0.418.md)

## 1.0.417 — Preparação AL Sistemas

- Painel nativo AL Sistemas com diagnóstico local da rede e estado explícito da sincronização.
- Identidade aleatória da instalação, criada somente por ação do usuário e armazenada sem backup.
- Descritor local versionado e atalho configurável; nenhum envio de dados ou endpoint presumido.

[Notas](RELEASE-1.0.417.md) · [Validação](VALIDATION-1.0.417.md)

## 1.0.416 — Integração dos módulos

- Menu nativo de módulos e sete novos atalhos configuráveis para telas existentes.
- Energia e atualizações permanecem nativos; demais módulos abrem o Flutter somente ao toque.
- Ponte interna de uso único, respeitando configuração inicial e modo de transmissão exclusiva.

[Notas](RELEASE-1.0.416.md) · [Validação](VALIDATION-1.0.416.md)

## 1.0.415 — Widgets e atalhos internos

- Widgets internos opcionais de memória, armazenamento e tempo ligado na tela inicial.
- Até quatro atalhos rápidos configuráveis para energia, atualizações e ajustes do Android.
- Preferências independentes e leitura apenas quando o widget está visível, reaproveitando o ciclo existente.

[Notas](RELEASE-1.0.415.md) · [Validação](VALIDATION-1.0.415.md)

## 1.0.414 — Pastas de aplicativos

- Pastas de aplicativos na tela inicial, com criação, renomeação e exclusão confirmada.
- Atalhos adicionados por menu de aplicativos, com remoção individual e ordem persistente das pastas.
- Favoritos, dock, arraste e cache de ícones preservados; sem novas permissões ou dependências.

[Notas](RELEASE-1.0.414.md) · [Validação](VALIDATION-1.0.414.md)

## 1.0.413 — Organização por arrastar e soltar

- Modo Organizar na tela inicial, com arraste dos favoritos e do dock.
- Reordenação persistente e cópia entre favoritos e dock, respeitando os limites de cada área.
- Menu de ações preservado; arrastes locais cancelados ao sair do modo ou mudar a lista de aplicativos.

[Notas](RELEASE-1.0.413.md) · [Validação](VALIDATION-1.0.413.md)

## 1.0.412 — Desempenho do launcher

- Carrega nomes e componentes dos aplicativos antes dos ícones; ícones são solicitados somente pelas células exibidas.
- Cache de ícones limitado a 4 MiB, com fila limitada e proteção contra células recicladas.
- Reaproveita a lista ao retomar, invalida por mudanças de pacotes e libera cache sob pressão de memória.

[Notas](RELEASE-1.0.412.md) · [Validação](VALIDATION-1.0.412.md)

## 1.0.411 — Correção da build 14

- Corrige a divergência do versionCode Android que bloqueou a build 14.
- Verifica os metadados da versão antes dos testes demorados do workflow.
- Preserva a central nativa de atualizações e os módulos do Sentinela.

[Notas](RELEASE-1.0.411.md) · [Validação](VALIDATION-1.0.411.md)

## 1.0.410 — Central nativa de atualizações

- Central nativa de atualizações no launcher, com consulta manual e aviso ao retomar.
- Seleção por ABI, download manual cancelável e verificação de tamanho e SHA-256.
- Instalação manual com verificação de pacote, versão e assinatura; fluxo Flutter preservado.

[Notas](RELEASE-1.0.410.md) · [Validação](VALIDATION-1.0.410.md)

## 1.0.409 — Painel nativo de energia

- Painel nativo de energia acessível pelo cartão de bateria ou pelas configurações do launcher.
- Corrente e potência líquidas, tensão, temperatura, fonte de alimentação e previsão de autonomia usando o leitor existente.
- Atualização a cada 15 segundos somente na interface ativa; sem novos serviços, permissões ou dependências.

[Notas](RELEASE-1.0.409.md) · [Validação](VALIDATION-1.0.409.md)

## 1.0.408 — Personalização do launcher

- Tema independente do launcher, com opção de seguir o Sentinela ou o Android.
- Tamanho dos ícones e colunas independentes para favoritos e gaveta, ajustados à largura disponível.
- Opções de visibilidade dos nomes, dock e cartão de bateria; restauração sem apagar atalhos.

[Notas](RELEASE-1.0.408.md) · [Validação](VALIDATION-1.0.408.md)

## 1.0.407 — Dock, gestos e organização

- Dock nativo independente com até quatro aplicativos e ordem persistente.
- Gestos verticais em áreas dedicadas, com acesso por toque à gaveta e ao início.
- Reordenação de favoritos e dock pelo menu do ícone; módulos Flutter e atualizador preservados.

[Notas](RELEASE-1.0.407.md) · [Validação](VALIDATION-1.0.407.md)

## 1.0.406 — Organização da tela inicial

- Tela inicial nativa com favoritos persistentes e gaveta separada de aplicativos, sem o nome do aplicativo no topo.
- Toque prolongado para fixar, remover ou abrir informações do aplicativo; botão Voltar retorna ao início.
- Configurações de launcher, bateria e módulos Flutter preservados; sem novas permissões ou dependências.

[Notas](RELEASE-1.0.406.md) · [Validação](VALIDATION-1.0.406.md)

## 1.0.405 — Início da migração nativa

- Primeira tela inicial nativa em Kotlin, opcional, com seleção do launcher padrão pelo Android.
- Design claro e escuro herdado, lista de aplicativos com busca e leitura de bateria reaproveitada.
- Módulos Flutter, atualizador por arquitetura, assinatura e SDK 36 preservados durante a migração.

[Abrir guia](docs/LAUNCHER-MIGRATION.md) · [Validação](VALIDATION-1.0.405.md)

## 1.0.404 — Atualização por arquitetura

- Atualizador seleciona automaticamente o APK compatível com a arquitetura do Android, com universal como reserva.
- Central de atualizações informa a arquitetura e o tamanho do download antes da confirmação.
- Seleção mantém SHA-256 obrigatório e verificações de pacote, versão e assinatura; bloqueia ações com release desatualizada.

[Notas](RELEASE-1.0.404.md) · [Validação](VALIDATION-1.0.404.md)

## 1.0.403 — Refatoração e consistência do planejamento

- Separados os componentes de clima, etapas e preparação offline do planejamento e os widgets de localização do mapa.
- Resultados assíncronos antigos não sobrescrevem edições recentes da viagem.
- Contratos de regressão e documentação atualizados, sem novas funcionalidades.

[Relatório](REFACTOR-REPORT-1.0.403.md) · [Validação](VALIDATION-1.0.403.md)

## 1.0.402 — Refatoração e consistência da bateria

- Separados os componentes de pontos de interesse, aparência raster e fontes de câmera do mapa.
- Cálculos de planejamento offline separados da interface do gerenciador.
- Corrigida média de corrente obsoleta em janelas inválidas e protegida a leitura de horários inválidos da bateria.

[Relatório](REFACTOR-REPORT-1.0.402.md) · [Validação](VALIDATION-1.0.402.md)

## 1.0.401 — Bateria e identidade visual

- Percentual da bateria exibido por padrão no ícone da notificação do monitoramento local.
- Previsão de tempo até 100% ou 0% na notificação e na tela Meu celular, calculada com dados reais de bateria.
- Novo ícone adaptativo com escudo e margem interna de segurança, preservado no bootstrap Android.

## 1.0.400 — Refatoração de renderização e prévia

- Renderização Google Maps, câmera em tela cheia e prévia de cicloviagem separadas em componentes menores.
- Proteção contra traçado insuficiente na prévia e na verificação de cobertura do mapa de viagem.
- Contratos de regressão e documentação atualizados, sem nova funcionalidade ou integração online.

[Relatório](REFACTOR-REPORT-1.0.400.md) · [Validação](VALIDATION-1.0.400.md)

## 1.0.399 — Refatoração e correção do APK 8

- Corrigidos os sete apontamentos do Flutter Analyze do APK 8 no módulo Meu celular, mantendo o analisador rigoroso.
- Painéis de telemetria do mapa e componentes de monitoramento separados por responsabilidade, preservando o comportamento.
- Histórico e documentação atualizados; nenhuma nova funcionalidade ou integração online.

[Relatório](REFACTOR-REPORT-1.0.399.md) · [Validação](VALIDATION-1.0.399.md)

## 1.0.398 — Refatoração estrutural

- Histórico de versões reorganizado em componentes menores, preservando a ordem e os textos existentes.
- Widgets auxiliares da tela de mapas separados por responsabilidade, sem mudança de comportamento.
- Documentação de manutenção indexada e contratos de versão sincronizados; integração online continua adiada.

[Índice de documentação](docs/INDEX.md) · [Relatório de refatoração](REFACTOR-REPORT-1.0.398.md)

## 1.0.397 — Estabilização offline de Meu celular

- Histórico remoto opcional de até 500 leituras de bateria, apelidos locais e alertas visuais com limites configuráveis.
- Exportação de arquivos CSV e JSON de energia pelo seletor de compartilhamento Android; nenhum código de sessão ou GPS exportado.
- Reconexão limitada à sessão autorizada e à tela ativa, permissão de rede local também na consulta; sincronização online adiada até AL Sistemas.

## 1.0.396 — Histórico energético e testes nativos

- Histórico contínuo privado durante monitoramento local, com rotação de dois arquivos de 128 KiB e exclusão manual.
- Testes nativos de energia com a tela apagada, serviço visível, duração de 5 a 30 minutos e até 40 testes registrados.
- Relatórios com média ponderada, mínimos, máximos e previsão conservadora; sem preencher lacunas de suspensão do Android.

## 1.0.395 — Posição compartilhada offline

- Envio voluntário de posição pontual pela sessão LAN criptografada, válido por cinco minutos e revogável no aparelho de origem.
- Mapa offline com pacote MBTiles ativo; sem consulta externa, histórico GPS ou rastreamento contínuo.
- Posição é uma fotografia temporal, não ao vivo. Testes Android e entre dispositivos pendentes.

## 1.0.394 — Compartilhamento de bateria em segundo plano

- Compartilhamento de bateria em segundo plano por serviço Android nativo, iniciado explicitamente pelo proprietário e visível em notificação permanente com ação Parar compartilhamento.
- Sessão limitada a duas horas, chave aleatória em memória, sem reinício automático; encerramento ao remover a tarefa, revogar notificações ou perder o endereço de rede.
- Protocolo LAN v1 preservado: AES-256-GCM, desafio por consulta, limites de tempo e tamanho; somente campos de bateria, sem localização ou outros dados pessoais.
- Consulta remota continua na tela ativa e retoma ao voltar ao aplicativo. O histórico de laboratório ainda depende da tela ativa. Sem novas dependências ou permissões declaradas.
- Próximas etapas: localização autorizada e integração aos mapas; sincronização online e backend autenticado. Testar o funcionamento em dois dispositivos reais antes de considerar a integração estável.

## 1.0.393 — Monitoramento local e alertas

- Monitoramento local de bateria em segundo plano, ativado pelo usuário, com notificação permanente e ação Parar.
- Alertas de bateria baixa, temperatura elevada e desconexão da fonte, com controle de repetição.
- Reconexão de bateria remota na tela ativa com intervalos progressivos de 5 a 40 segundos.
- Limites iniciais: 15% (rearme a 20%) e 45 °C (rearme a 42 °C); amostragem local solicitada a cada 15 s, sujeita ao Android.
- Serviço Android specialUse, não exportado, iniciado somente por ação explícita, sem reinício automático, encerrado ao remover a tarefa. Usa permissões já existentes.
- Monitoramento remoto em segundo plano ainda não implementado; a sessão LAN termina ao fechar a tela ou colocar o app em segundo plano. O laboratório continua dependente da tela ativa.
- Próximo: serviço de compartilhamento remoto autorizado, com revogação e notificação visível; depois localização remota e sincronização online.

## 1.0.392 — Bateria remota

- Pareamento de bateria por QR ou código privado de sessão; ambos os aparelhos devem executar 1.0.392 na mesma rede privada IPv4.
- Compartilhamento iniciado pelo proprietário do aparelho, com escolha explícita de IP. Chave aleatória de 256 bits, em memória, renovada a cada sessão. O código é confidencial.
- AES-256-GCM adaptado de CryptoBox do Uai Remoto, com domínio de autenticação separado por direção, nonce de 96 bits e desafio aleatório verificado na resposta. HTTP local transporta apenas o pacote criptografado; não há TLS ou autenticação de identidade além da posse do código.
- Consulta de porcentagem, corrente líquida, temperatura, tensão, potência e fonte, com atualização a cada 5 segundos; última leitura marcada como não atual em caso de erro.
- Sem GPS, câmera, acesso a arquivos, internet ou novos privilégios. O compartilhamento e a consulta são encerrados ao sair da tela ou colocar o app em segundo plano. Sem pareamento persistente nesta etapa.
- Próxima etapa: serviço de monitoramento autorizado em segundo plano, alertas e reconexão controlada.

## 1.0.391 — Laboratório de energia

- Laboratório local com testes solares, elétricos, de descarga e livres, presets de 5 a 30 minutos.
- Histórico privado de até 80 sessões, checkpoints a cada 15 segundos e gravação atômica.
- Corrente mínima, máxima e média ponderada pelo tempo, temperatura média/máxima, variação percentual e cobertura válida.
- Previsão pela tendência observada quando há evidência suficiente; lacunas não entram na média.
- Testes somente com a tela Meu celular visível; ao sair ou colocar em segundo plano, a sessão é encerrada como interrompida. Nenhuma permissão nova.
- Potência líquida da bateria não equivale à potência do painel. Sem sincronização remota nesta etapa.


## 1.0.390 — Meu celular

- Novo módulo Meu celular com leitura local avançada de bateria.
- Corrente líquida com sinal preservado e potência no terminal da bateria.
- Leitura sob demanda, sem novos serviços ou permissões; integração remota em etapas futuras.

## 1.0.389 — APKs individuais e Releases

- APKs release separados por arquitetura, sem download agrupado.
- Publicação dos quatro APKs individuais no GitHub Releases, com assinatura permanente obrigatória.
- Verificação das bibliotecas nativas e do limite de tamanho antes de publicar.

Os APKs `armeabi-v7a`, `arm64-v8a`, `x86_64` e `universal` são independentes. Desde 1.0.404, o atualizador prefere a ABI compatível informada pelo Android; o universal é reserva. Versão, pacote, hash e assinatura continuam verificados.

## 1.0.388 — Correção de assinatura do build Android 2

- Corrigida a interrupção do build 2 quando o novo repositório não possui Secrets de assinatura.
- Sem credenciais, o CI gera APKs de teste com chave temporária, disponíveis apenas nos artefatos do Actions.
- Releases e atualizações oficiais continuam exigindo a mesma chave permanente de assinatura.

Consulte [assinatura de APKs](docs/ANDROID-SIGNING.md) para configurar a chave permanente.

## 1.0.387 — Correção do build Android 1

- Corrigidos os quatro avisos de API obsoleta nos mapas do build Android 1.
- Migradas as atribuições para ExpandableAttributionLayer do flutter_map 8.4.0, preservando os créditos OpenStreetMap.
- Mantidos o Flutter Analyze rigoroso, o identificador Android e o atualizador.

## 1.0.386 — Uai Sentinela

- Identidade pública Uai Sentinela e pacote Android alsistemas.uaisentinela, sem migração de instalações anteriores.
- Atualizador, APKs e diretório UaiSentinela; repositório drilemoz/UaiSentinela.
- Documentação, testes, canais nativos, protocolos e metadados sincronizados com a nova identidade.

## 1.0.385 — Nova identidade

- Nova identidade Uai Sentinela, com pacote Android alsistemas.uaisentinela e instalação independente.
- Atualizações pelo repositório drilemoz/UaiSentinela, com APKs e armazenamento UaiSentinela.
- Identificadores, protocolos, arquivos, testes e documentação padronizados, sem migração da instalação anterior.


## 1.0.384 — Correção do build 328

- Corrigido o teste Flutter da comparação de rotas para validar o nome do provedor.
- Preservados os nomes das APIs, as distâncias, os tempos estimados e a seleção de alternativas.
- Mantidas as verificações do YOLO26s offline e do Flutter Analyze.

## 1.0.383 — Correção do build 327

- Corrigida a incompatibilidade do Python na preparação do modelo YOLO26s offline.
- O GitHub Actions utiliza Python 3.12 para a exportação e validação do modelo.
- Preservadas as validações do modelo real e as integrações de mapas e GPS.


## 1.0.382 — Correção do build 326

- Corrigidos os dois avisos fatais de blocos if no Flutter Analyze do build Android 326.
- Preservadas as regras de pernoite e seleção de rotas em modo chuva.
- Adicionados testes de regressão para os blocos corrigidos.

## 1.0.381 — Correção do build 325

- Corrigida a verificação preventiva da prévia de rotas que bloqueava o build Android 325.
- Preservados os avisos de pavimento, relevo e segurança para cicloviagens.
- Sincronizados os contratos e metadados da versão sem desativar testes.

## 1.0.380 — Correção do build 324

- Corrigida a verificação preventiva que interrompia o build Android 324.
- Testes de integração Geoapify atualizados sem desativar as verificações.
- Metadados e testes de versão sincronizados para preservar as próximas atualizações.

## 1.0.379 — Integração complementar de mapas

- Cache em memória: 30 min para reversa (64 entradas) e 15 min para POIs (32 entradas); SDK Android 36 explícito.
- Geoapify: endereço aproximado ao selecionar ponto no mapa, com fallback Nominatim e cache temporário.
- Mapas: consulta manual complementa categorias ausentes via Geoapify; economia de dados preservada.
- Mais detalhes de água, banheiros, estacionamentos e campings; origem dos pontos preservada ao atualizar GPS.
- Sem consulta automática adicional de complemento; resultados e horários não verificados em campo.

## 1.0.378 — Integrações de mapas e apoios

- Geoapify: busca de pontos de apoio ao longo da rota e detalhes disponíveis de contato.
- Rotas com identificação do provedor; ORS para bicicleta, carro e caminhada, Geoapify também para moto.
- Testes individuais de busca, pontos de interesse e roteamento; fallback preservado.
- Amostragem de apoios não exaustiva, até quatro chamadas Geoapify por busca; Overpass complementa.
- Sem confirmação de acesso real, potabilidade, horário de funcionamento ou segurança da via.



## 1.0.377+377 — GPS, pavimento e APIs

- GPS: aquisição de alta precisão, limite de espera e reconexão.
- Preferências de pavimento compartilhadas entre Mapas e Planejamento.
- OpenRouteService migrado ao novo endpoint HeiGIT e alternativas com dados de superfície.
- Geoapify integrado como fallback de roteamento de bicicleta, com informações de superfície.



## 1.0.376 — Correção de análise estática dos builds 320 e 321

- Removeu `!` desnecessário em `lib/services/bike_trip_planner.dart`: a análise Dart identifica corretamente o alvo de distância como não nulo nesse ramo.
- A matemática e o comportamento de divisão da viagem permanecem inalterados.
- Incluiu contrato preventivo para o aviso `unnecessary_non_null_assertion` no CI.
- Testes e empacotamento locais não substituem a nova execução de `flutter analyze` e do APK no GitHub Actions.

## 1.0.375 — Correções de segurança no planejamento da cicloviagem

- Estágios avançam sempre: paradas candidatas não geram retrocesso nem distância negativa.
- Meta em quilômetros tem limite diário de pedal, além da janela de chegada prevista com pausas e almoço; dados de relevo reais ainda geram avisos específicos na prévia.
- Data posterior bloqueia escolher partida no passado. Lupa abre o campo de busca em tela cheia.
- O mapa-base online memoriza o estado no armazenamento local; cancelar Nova rota restaura configurações e destinos.
- Sem Flutter SDK no ambiente local: análise Dart, testes Flutter e compilação Android permanecem pendentes do CI.

## 1.0.374 — Programação e metas de cicloviagem

- O assistente de Nova rota foi dividido em 3 etapas: origem/destino, data/horário/pausas e ritmo/metas.
- A data continua obrigatória; ao escolher Hoje, horários passados impedem avançar e apresentam aviso.
- O modo tradicional por horas foi preservado. O modo por quilômetros aceita 5–300 km para só a primeira etapa ou todas as etapas, com planejamento e JSON persistentes.
- A etapa por distância é um objetivo aproximado, não uma promessa de água, pernoite, segurança, altitude ou cumprimento do horário. Limite de chegada permanece um alerta.
- A prévia mostra data/hora de chegada estimada a partir do último dia, das pausas e do almoço, sem dias de descanso.
- Novos testes Dart e Python; é necessário validar no CI Flutter/Android.

## 1.0.373 — Correção do Flutter Analyze no build Android APK 317

- O workflow 317 aprovou a verificação preventiva com 561 testes, mas parou em `flutter analyze --fatal-infos --fatal-warnings` por `curly_braces_in_flow_control_structures` em `lib/screens/trip_planning_screen.dart:546`.
- A condicional de descarte de rota não salva foi envolvida em um bloco `{ ... }` explícito, sem mudar o estado atualizado ou os fluxos de confirmação do usuário.
- Incluído teste de regressão `tool/test_build317_flutter_analyze_372.py` para evitar retorno do padrão de if sem chaves nesse trecho.
- Preservados navegação por dias, controles recolhíveis, conferências offline e avisos de segurança. Build Android e testes Flutter aguardam execução no CI.

## 1.0.371 — Correção da verificação preventiva Android APK 316

- O workflow 316 parou em `tool/check_route_preview_229.py` antes de `flutter analyze`, `flutter test` ou da compilação Android: o verificador exigia texto de cautela substituído na reorganização da 1.0.370.
- Restaurada a advertência completa no painel recolhível **Localidades e pontos de apoio**: proximidade geométrica não confirma passagem pela via, acesso seguro, água nem hospedagem. A informação segue acessível ao expandir a seção.
- Preservados os slides de dias, animação, conferências offline, dados de clima e elevação, e ações de salvar/exportar sem alterar cálculos. Restabelecido o aviso de conferência antiga para parada alterada.
- `check_route_preview_229.py`: 11 contratos aprovados. Verificação geral `tool/verify_project.sh` finalizada com código 0, 561 testes em `unittest discover` (560 aprovados, 1 pulado sem Dart). Flutter SDK local indisponível; compilação, análise, testes Flutter e uso em aparelho pendentes de novo CI.

## 1.0.370 — Planejamento da cicloviagem mais compacto

- O painel da viagem prioriza o destino, a distância, o tempo e a quantidade de dias, sem exigir rolagem por todos os dias.
- As etapas são exibidas uma por vez, com Anterior, Próximo dia, indicadores numéricos (até 14 dias) e gesto de deslizar lateralmente, sem recalcular a rota.
- O cartão diário destaca distância, horário, subida estimada (quando disponível), avisos e conferência de acesso, água e pernoite; detalhes, previsão salva e coordenadas permanecem acessíveis.
- A prévia do mapa só é renderizada ao expandir a seção. Clima, reserva de subida, arquivos MBTiles e apoios ficam em Ferramentas e ajustes.
- Salvar é ação principal; exportação GPX/JSON e descarte estão no menu de ações. Nenhuma alteração no formato da biblioteca ou na regra de confirmação das paradas.

## 1.0.369 — Atualizações do GitHub sem falso "atualizado"

- Detecção de versão independente da disponibilidade de APK universal dentro do limite de tamanho.
- Release superior aparece no painel; se não houver APK universal elegível, link para Releases oficial.
- APK universal até 600 MiB com SHA-256 verificado, confirmação de download, integridade/assinatura/pacote confirmados pelo Android antes da instalação.
- Nenhum download automático. Sem rede, modo offline permanece funcional.

## 1.0.368 — Painel Próximos pontos ampliado

- Diálogo Próximos pontos passa de 420 dp para 570 dp quando não há resultados ou existe erro, e de 650 dp para 690 dp quando há resultados ou consulta em andamento.
- Limite vertical do diálogo passa de 86% para 92% da área disponível, respeitando as restrições e barras de sistema; não altera servidores, GPS ou filtros.
- Mudança exclusivamente visual, com botão de fechar, ações e estado offline preservados.

## 1.0.367 — Atualizador GitHub Releases em Sobre

- Integração do fluxo inspirado no atualizador do Uai Cortes: consulta automática de Releases ao abrir/retomar (janela anti-repetição de 60 s), aviso não intrusivo quando há nova versão e acesso manual em **Sobre → Verificar atualizações**.
- Repositório público fixo `drilemoz/UaiSentinela` (sem API key/PAT) e seleção estrita de `UaiSentinela-vVERSÃO+BUILD-universal.apk`. Ignora rascunhos, Releases antigas, arquivos de outras arquiteturas, nomes incorretos ou URLs não correspondentes ao repositório.
- Download **somente após confirmação do usuário**, com progresso por bytes, MiB/s, tempo restante aproximado, cancelamento, limites de tamanho e conferência SHA-256 informado pelo GitHub. Sem SHA-256, bloqueia instalação interna e oferece a página oficial.
- No Android, valida novamente SHA-256, applicationId `alsistemas.uaisentinela`, versionCode superior e certificado de assinatura igual ao instalado; então abre o instalador do sistema. Requer autorização Android de fonte de instalação e jamais desinstala o aplicativo nem instala silenciosamente.
- Falha de rede não bloqueia o uso offline do Uai Sentinela; câmera, mapas e sensores permanecem independentes.
- Testes Dart de política de Releases e testes estruturais de integração. `flutter analyze`, `flutter test` e APK devem ser confirmados pelo CI.

## 1.0.366 — Correção do analisador Flutter APK 311

- Removido somente o import direto redundante de `package:geolocator_android/geolocator_android.dart` em `location_tracking_service.dart`, conforme `flutter analyze` no workflow APK 311.
- A dependência Android continua em `pubspec.yaml`; `AndroidSettings` é acessível via `geolocator` nesta versão de dependências, como confirmado pelo próprio analisador.
- GPS passivo, detecção de leitura antiga, consulta de pontos e fallback offline preservados, sem alteração de permissões ou política de precisão.
- Um novo teste estrutural verifica o import e o contrato de GPS. Build Flutter/Android requer confirmação pelo próximo GitHub Actions.

## 1.0.365 — Diagnóstico GPS e pontos no mapa

- Status correto de GPS: posição recente, leitura antiga, sem permissão ou localização desligada são estados distintos.
- Android usa `geolocator_android` para atualização passiva aproximadamente a cada 15 s, apenas com mapa visível, sem ativar gravação.
- Consulta de POIs Overpass com dois endpoints, prazos por servidor e mensagens sem stacktraces; manutenção do fallback e de pacotes offline.
- Busca manual pelo centro do mapa, mesmo quando a leitura do GPS não está disponível.
- Validação Flutter/análise Android pendente no CI; comportamento do GPS precisa de teste em aparelho.

## 1.0.364 — Correção da análise Flutter no Planejamento offline

- Corrigido aviso fatal `invalid_null_aware_operator` do workflow Android APK 309 na apresentação de notas offline vinculadas a paradas verificadas.
- A correção não altera a persistência nem o comportamento de conferência e mantém a auditoria de preparação offline, mapas MBTiles, POIs e o itinerário inteligente.
- Adicionado teste preventivo de regressão; `flutter analyze`, `flutter test` e compilação Android seguem pendentes de execução no GitHub Actions.

## 1.0.363 — Auditoria de preparação offline da cicloviagem

- Em **Planejamento → Preparação offline antes de sair**, toque em **Verificar preparação offline** para executar diagnóstico 100% local sem GPS, internet, download ou serviço de fundo.
- Confere se cada MBTiles cadastrado existe como arquivo não vazio, detecta mapa ausente/inacessível e aviso de expiração do cache conforme metadados. Não modifica nem apaga arquivos.
- Amostra a geometria do trajeto em até 121 pontos espaçados por distância e compara com a **união** dos limites geográficos declarados dos mapas disponíveis, apontando possíveis lacunas e dias afetados. MBTiles sem bounds produz **cobertura desconhecida**, nunca falsamente garantida. Não abre/verifica cada tile e zoom; a porcentagem dos bounds é apenas triagem.
- Verifica pacotes de POI **já salvos** e encontra até 300 apoios dentro de 2,5 km geométricos do corredor, limitando a análise a 1.200 candidatos para conter uso de CPU; contabiliza também as localidades persistidas no itinerário da viagem.
- Calcula quantas etapas possuem **conferência manual válida** e quantos pernoites intermediários ainda precisam de confirmação. Registros antigos vinculados a outra parada não contam.
- Resultado em tela, sob demanda e associado à instância atual da viagem; alterações no planejamento exigem nova verificação. O relatório não é persistido nem cria falsas garantias de acesso, água, hospedagem ou dados cartográficos completos.
- Flutter SDK não disponível localmente: `flutter analyze`, `flutter test` e build Android devem ser executados no GitHub Actions.

## 1.0.362 — Conferência manual de paradas para uso offline

- Cada etapa do Planejamento permite anotar **acesso conferido, água conferida, pernoite conferido** e observações locais de até 500 caracteres. Todos os itens começam desmarcados; estar perto da linha da rota não implica serviço disponível.
- Ao tocar **Salvar no aparelho**, a anotação é persistida imediatamente na biblioteca local, mesmo que o roteiro ainda não tenha sido salvo manualmente. Não liga GPS, não pede internet e não consulta serviços remotos.
- A conferência fica ligada ao dia, à alternativa selecionada, à distância acumulada e às coordenadas do local sugerido. Ao mudar a rota/divisão dos dias, os registros antigos são mantidos para referência, porém ficam marcados para revisão em vez de serem indevidamente reutilizados.
- Compatibilidade de JSON: `stopChecks` é opcional; viagens antigas continuam abrindo. O limite é de 400 registros, aceitando dias numerados até 730. Registros individuais inválidos são descartados sem perder a rota. Exportação JSON inclui observações em texto simples; exportação GPX contém só trilha e waypoints básicos.
- A contagem de etapas com conferência válida é exibida ao lado dos avisos. Informações são **marcadas pelo usuário**, sem verificação oficial de acesso, água ou vagas. CI Flutter/Android necessário para compilar.

## 1.0.361 — Divisão inteligente de etapas e paradas offline

- No Planejamento, a opção **Divisão inteligente dos dias** (ativada para novos roteiros, reversível) distribui as etapas por tempo de pedal estimado e pela reserva configurada para subidas documentadas, quando o provedor fornece altitudes por vértice.
- O algoritmo usa esforço acumulado para definir pontos de corte e evitar escolher localidades que excedam o orçamento de pedal do dia ou tornem os dias restantes inviáveis pelo mesmo limite. Cidades e pontos de apoio são **candidatos**, jamais pernoites, água ou acesso garantidos. Sem candidato adequado, registra parada aproximada sem confirmação.
- A quantidade de dias é recalculada no modo inteligente; a alternativa tradicional permanece disponível. Sem perfil de elevação ou com reserva 0, não se inventa esforço adicional.
- A prévia exibe marcadores numerados de final de etapa (até 80) e diferencia candidatos de paradas aproximadas; nenhum é tratado como hospedagem confirmada.
- Modo offline: só lê geometria, altitudes e locais já disponíveis na viagem. Não liga GPS nem faz consultas de rede; consulta de clima permanece manual e é invalidada se o itinerário mudar.
- Mantidos mapas MBTiles, câmeras, sensores, APIs e políticas de cache. Os novos campos são opcionais no JSON; viagens antigas continuam abrindo. **Requer build Flutter/Android no CI**.

## 1.0.360 — Reserva de subida e avaliação de etapas

- Novo controle opcional de **reserva de minutos por 100 m de subida documentada** (0, 5, 10, 15 ou 20 min). O valor é escolhido pelo usuário, não calculado automaticamente como velocidade real. A simulação não extrapola dados de altitude ausentes.
- O horário estimado das etapas considera pausas, almoço e a reserva escolhida; a tela sinaliza chegada além do **limite pessoal de horário**, excesso de pedalada diária e pernoite sem lugar confirmado. Esses avisos funcionam offline e não substituem avaliação de segurança ou pôr do sol.
- A duração base e o número inicial de dias continuam derivados da velocidade média configurada; a reserva não muda automaticamente o itinerário nem escolhe novas cidades.
- Os novos controles são guardados na viagem e aceitam arquivos antigos com valores padrão neutros. Mudar a reserva invalida a previsão meteorológica anterior, e uma nova consulta manual usa o horário simulado.
- Nenhuma nova requisição automática de GPS, internet ou clima. Todas as funcionalidades existentes são preservadas.

## 1.0.359 — Relevo persistido e clima por etapa no Planejamento

- O parser de rotas ORS passa a manter a terceira coordenada (altura), quando recebida, e guarda o ganho e a perda total no arquivo de rotas. Versões antigas sem esse dado continuam legíveis; **não se inventa altitude**.
- A prévia apresenta ganho e perda totais do provedor e, quando houver perfil de altitudes válido, mostra uma **estimativa de desnível por etapa**, calculada pela geometria. A cobertura percentual sinaliza se há lacunas. **Os tempos continuam usando velocidade fixa**.
- O Planejamento permite selecionar uma data de partida e solicitar **explicitamente** a previsão Open-Meteo por etapa. O horário estimado usa o calendário escolhido, a duração prevista e o fuso configurado no aparelho. São feitas no máximo oito consultas por toque, sem serviço em segundo plano. A amostra é pontual (metade de cada dia) e não representa todo o trecho.
- Os resultados (chuva, precipitação, temperatura, rajadas), com data da consulta, ficam na viagem salva e podem ser lidos offline. Uma previsão armazenada **não é atualizada automaticamente**, e dados antigos recebem aviso.
- Datas além da previsão disponível não recebem números de outro dia. Não há previsão confiável de tempestades severas nesta etapa e nenhum alerta substitui a Defesa Civil ou o INMET. Verifique avisos oficiais antes de viajar.

## 1.0.358 — Correção do workflow APK 305 (Flutter Analyze)

- Corrigida condição de coordenadas inválidas em `lib/services/map_destination_search_service.dart`: bloco com chaves para o `continue` exigido por `flutter analyze --fatal-infos --fatal-warnings` (linha 613 da 1.0.357).
- Sem mudança da lógica de filtro das coordenadas nem consultas de cidade, buffers de apoio, itinerário offline, mapas MBTiles ou fluxo GPS.
- Criado teste preventivo para detectar o retorno da instrução sem chaves; `flutter analyze` e o APK ainda precisam da confirmação em CI.

## 1.0.357 — Itinerário de cidades e apoios ao longo da rota

- Mostra localidades e POIs offline próximos do traçado em **ordem de percurso**, com km aproximado desde a origem e distância linear até a geometria. O acesso por estrada e a passagem efetiva não são confirmados.
- Ao criar ou reabrir uma rota ainda sem pontos vinculados, o planejador consulta apenas o **índice local** (cidades salvas/recentes, índice de nomes e pacotes de pontos). Não liga GPS ou internet automaticamente.
- Busca online de apoios somente ao tocar no botão, com amostragem por distância geográfica (em vez de no máximo 8 índices arbitrários), consultas em lotes de 6 posições e parada por falha/limite HTTP 429 ou 503. Não garante catálogo exaustivo; servidores públicos podem falhar.
- Marcadores de apoios offline passam a usar proximidade geométrica aos segmentos da rota, reduzindo perdas ocasionadas por amostragem esparsa de vértices.
- Arquivo da viagem mantém os locais encontrados (até 100) para consulta futura sem rede. Matriz de estradas offline, previsão de chuva e cálculo de esforço nas subidas **não foram implementados nesta versão**.

## 1.0.356 — Buildfix APK 303: análise estática do Planejamento

- Corrigido `curly_braces_in_flow_control_structures` em duas condições do arquivo `lib/screens/trip_planning_screen.dart` reportadas pelo `flutter analyze --fatal-infos --fatal-warnings` no workflow APK 303.
- As correções apenas adicionam blocos com chaves à guarda do provedor MBTiles e ao contador de cobertura da rota; o comportamento original foi preservado.
- Incluído teste estrutural `tool/test_build303_flutter_analyze_356.py` para cobrir os dois pontos do erro.
- Nenhuma mudança em cálculos de rota, limites de cache Stadia, dados offline ou políticas de rede. `flutter analyze` e o APK ainda exigem validação no CI.

## 1.0.355 — Correção do workflow Android APK 302

- O teste preventivo de `tool/test_trip_planning_wizard_285.py` não fixa mais o nome de um argumento interno (`route`/`trip`). Lê o nome do parâmetro real de `_preview(PlannedBikeTrip ...)` e exige que mapa e ações recebam esse mesmo objeto.
- Incluído `tool/test_build302_trip_guard_355.py` para prevenir reincidência do bloqueio do workflow 302.
- Nenhuma funcionalidade do Planejamento ou dos pacotes de mapas/pontos offline foi removida ou substituída.
- **Limite de validação:** a falha encontrada nos logs aconteceu antes de `flutter analyze`/Gradle; estes ainda exigem execução no GitHub Actions.

## 1.0.354 — Pacotes POI e mapa do planejamento offline (etapa 1)

- Abertura explícita de pacotes locais de pontos sem depender de localização GPS: itens aparecem na lista/mapa com indicação de que não há distância atualizada.
- Quando uma consulta manual de região falha no HTTP/Overpass, o app verifica pacotes locais para essa área e evita eliminar os itens persistidos.
- Corrigido cache obsoleto de pontos quando o usuário está longe de todas as regiões salvas.
- Planejamento pode exibir MBTiles raster importado/baixado previamente e permite selecionar o arquivo; mantém aviso quando os limites indicam trechos sem cobertura ou não permitem comprovação.
- Marcadores dos pontos salvos a até ~2,5 km das amostras da rota, além dos locais já associados à viagem. A proximidade não confirma acesso por via.
- O limite de cache direto Stadia permanece respeitado. Para mapas grandes, use arquivo MBTiles de fonte que autorize armazenamento offline.
- **Ainda não implementados nesta etapa:** análise altimétrica de esforço, cidades intermediárias automáticas e previsão de chuva em cada etapa. Não há novo motor de recálculo offline.

## 1.0.353 — Correção do workflow APK 300

Corrigidas as expectativas fixas de versão no verificador preventivo, agora dependentes do `pubspec.yaml`. Mantidas a central de APIs, exportação `.env`, transporte RTSP e mapas da 1.0.352.


## 1.0.352 — Central de APIs e exportação em texto

A central permite consultar e revelar por toque as credenciais salvas, exportar/importar um arquivo `.env` UTF-8 sem criptografia e importar backups antigos `.uaisentinelaapis` com senha. A chave do Google Maps embutida no APK não é exportada. Botões Colar/Copiar/Verificar ficam na mesma linha na tela Google Maps. Dados continuam protegidos no armazenamento do Android; o arquivo `.env` exportado contém chaves em texto legível.

## 1.0.351 — Recuperação da base 1.0.350 e RTSP automático

A base oficial volta a ser a 1.0.350 (confirmada no Google Drive e nos ZIPs locais), com **todos os arquivos preservados**. Integra o monitor RTSP automático UDP/TCP e sua configuração por câmera, sem substituir otimizações posteriores de mapas, cicloviagem e diagnóstico por código da linha paralela 1.0.341. `AGENTS.md` agora exige checagem da última versão antes de alterar. Consulte `RELEASE-1.0.351.md` e `VALIDATION-1.0.351.md`.

**Versão anterior:** `1.0.350+350`


## Correção do APK 294 — 1.0.350

`flutter analyze --fatal-infos --fatal-warnings` sinalizou um retorno condicional sem chaves em `MapMonitoringScreen._refreshBattery`. O bloco foi explicitado sem alterar o comportamento do GPS, câmera, rotas ou telemetria; contrato de regressão incorporado à verificação preventiva. Consulte `RELEASE-1.0.350.md` e `VALIDATION-1.0.350.md`. Compilação Flutter e APK dependem de GitHub Actions.

## Economia de energia e modularização dos mapas — 1.0.349

O temporizador do HUD e a leitura contínua da bússola são suspensos quando a aba Mapas fica oculta ou o aplicativo sai do primeiro plano, voltando ao retornar. A política do HUD e a identificação das fontes de câmera foram extraídas para serviços testáveis. As atualizações de bateria e rádio evitam reconstruir a tela quando o valor não mudou. A navegação ativa segue usando o serviço de primeiro plano já existente, sem perder a rota. Isto não implementa roteamento viário totalmente offline nem altera os protocolos de câmera. Consulte `RELEASE-1.0.349.md` e `VALIDATION-1.0.349.md`.

## Estabilidade, conectividade e autonomia — 1.0.348

O status online do mapa valida uma resposta HTTPS 204 (não apenas DNS), com prazo curto e repetição adaptativa. Consulta passiva ao GPS usa precisão moderada/35 m, enquanto navegação e gravação mantêm precisão alta/8 m. O receiver de recuperação interno não é exportado; eventos protegidos de boot/atualização usam receiver próprio. O HUD evita rebuilds globais ociosos frequentes, e pushes sucessivos cancelam builds automáticos antigos sem cancelar execução manual. O tráfego HTTP em rede local continua permitido para câmeras/radio; isso não equivale a criptografia. O motor de roteamento viário totalmente offline ainda não está implementado: exige dados rodoviários e um motor compatíveis, testados em Android.

## Visual do mapa simplificado — 1.0.347

O botão de camadas agora abre um painel compacto em três abas: Aparência (quatro temas e Sistema/Dia-noite), Provedor (mapa atual ou Google Maps, quando compilado com chave) e Base (cinco estilos). As escolhas são provisórias até tocar em OK; Cancelar descarta. O painel mostra uma explicação curta da opção selecionada, bloqueia opções indisponíveis e não contém atalhos de Serviços e APIs. A central única de chaves continua em Configurações. Os mapas offline e seus dados não foram alterados. Ver `RELEASE-1.0.347.md` e `VALIDATION-1.0.347.md`.

## APK 291 — testes de recuperação de incidentes (1.0.346)
- Corrigidas três expectativas antigas de título no teste Flutter da recuperação: eventos de outra versão mostram "Falha recuperada de versão anterior".
- Adicionado teste que confirma "Erro detectado no último uso" para incidentes da versão atual.
- O comportamento funcional do diagnóstico introduzido em 1.0.345 foi preservado.


## Recuperação de encerramentos Android — 1.0.346

O Uai Sentinela agora correlaciona informações do Android ao processo anterior (PID e horários), distingue encerramento em cache por memória de crashes e ANRs, mostra a versão da sessão original no aviso e tenta consultar novamente o diagnóstico caso a API nativa não esteja pronta na inicialização. Ao voltar do segundo plano, incidentes ainda não exibidos podem ser recuperados. O app não trata como falha um encerramento normal ou solicitado pelo usuário; Android pode não disponibilizar motivo para todos os encerramentos. Sem telemetria externa ou rastreamento persistente em segundo plano. Ver `RELEASE-1.0.346.md` e `VALIDATION-1.0.346.md`.


## APK 289 — teste da prévia Bike e planejamento unificado (1.0.344)

`flutter analyze` e a verificação preventiva passaram no APK 289. `flutter test` falhou em `test/map_route_preview_card_test.dart:76`, pois o teste procurava "Carregando plano" mesmo sem existir plano pré-calculado. A UI correta exibe "Planejar viagem" e permite abrir o editor unificado desde que exista uma rota selecionada. O teste agora acompanha esse comportamento e cobre a ação do botão antes e depois de existir o plano. Ver `RELEASE-1.0.344.md` e `VALIDATION-1.0.344.md`.

## APK 288 — correção do Flutter Analyzer (1.0.343)

O workflow passou pela validação preventiva, mas `flutter analyze --fatal-infos --fatal-warnings` retornou dois diagnósticos `info` fatais em `map_monitoring_screen.dart`. Na linha da abertura de rota salva, o `if` agora possui chaves; no fallback de uma rota Bike opcional, a lista usa elemento anulável `?_cyclingRoute` (Dart moderno). Os contratos de regressão verificam ambos antes do analyzer. Funcionalidade do planejamento unificado de 1.0.341 preservada. Ver `RELEASE-1.0.343.md` e `VALIDATION-1.0.343.md`.

## Correção preventiva do workflow APK 287 — 1.0.342

`test/app_metadata_test.dart` não contém mais versões fixas de releases passados. Compara a versão e o build declarados em `AppMetadata` com os valores reais de `pubspec.yaml` durante `flutter test`; o verificador Python também exige esse contrato. Foi corrigido o bloqueio preventivo do APK 287 sem modificar a lógica do planejador unificado. Ver `RELEASE-1.0.342.md` e `VALIDATION-1.0.342.md`.

**Versão anterior:** `1.0.341+341`

**Versão histórica:** `1.0.341+341`

## Planejamento único de cicloviagem 1.0.341

O menu **Planejamento** e o botão **Plano** de **Mapas** agora abrem o mesmo editor de viagem. Quando a rota vem do mapa, o traçado, as alternativas e o destino são recebidos sem uma segunda consulta de roteamento. Velocidade, horas por dia e equilíbrio usam as preferências da aba Mapas; horários, intervalos e almoço persistem em preferências compartilhadas. A biblioteca de viagens (`uaisentinela_planned_trips.json`) recebe tanto o botão **Salvar** do editor quanto o botão **Salvar offline** de Mapas. Rotas salvas anteriormente em `uaisentinela_saved_route.json` são preservadas e importadas conservadoramente quando a biblioteca é aberta. O botão de prévia do Planejamento abre a rota diretamente no mapa, sem exigir que se procure manualmente por “Rota salva”. Alterar uma prévia não inicia navegação, e novos roteamentos ainda exigem internet. O mapa offline MBTiles continua independente da geometria da rota. Ver `RELEASE-1.0.341.md` e `VALIDATION-1.0.341.md`.

**Versão anterior:** `1.0.340+340`

**Versão em 1.0.340:** `1.0.340+340`

## Correção do workflow APK 285 — política de Novidades

Corrigido o teste da política de Novidades que procurava uma frase já removida da versão anterior e, por isso, não injetava uma mensagem inválida. O teste passa a localizar uma mensagem existente no catálogo atual antes de simular `TODO` ou uma mensagem vazia; o validador também rejeita entradas vazias, sem proibir mensagens legítimas de correção de erros. A validação anterior falhou antes de `flutter analyze` ou da compilação Android. Três verificações preventivas legadas do MapLibre agora reconhecem o modo TLHC/TextureView e dispensam a antiga montagem por `AnimatedOpacity`. As melhorias de MBTiles/MapLibre da versão 1.0.339 foram preservadas. `tool/verify_project.sh` passou (435/436 testes Python aprovados, 1 ignorado); ainda é necessário testar em APK real. Ver `RELEASE-1.0.340.md` e `VALIDATION-1.0.340.md`.

**Versão anterior:** `1.0.339+339`

## Estabilidade de mapas 1.0.339 — MBTiles e PlatformView Android

Provedores MBTiles usados por `TileLayer` deixam de fechar o banco no mesmo frame da troca de mapas; a tela libera a referência e o SQLite recebe uma janela de drenagem de 45 s para leituras assíncronas. A exclusão lógica do pacote é imediata, mas seu arquivo só é removido quando não existem leitores do aplicativo; arquivos órfãos são limpos na próxima inicialização. O MapLibre 3D passa a usar TextureView/TLHC (com fallback HC), sem `AnimatedOpacity(0)` na montagem; mudanças de estado do serviço offline e da conectividade não reinicializam o 3D sem necessidade. `flutter analyze`, `flutter test` e APK ainda precisam de validação no CI e no aparelho. Consulte `RELEASE-1.0.339.md` e `VALIDATION-1.0.339.md`.

## Mapas offline 1.0.338 — MBTiles, seleção correta e downloads seguros

O modo **Offline** força o uso do MBTiles raster ativo, mesmo quando o Google Maps SDK estiver configurado e o celular tiver internet. **Automático** usa o mapa online com conexão e o pacote local como fallback sem rede; **Online** mantém o provedor online como preferência, usando o pacote local se a rede cair. A cobertura é avaliada no centro visualizado e no zoom; a faixa mostra quando falta pacote, há limite de região/zoom ou o corredor não está verificado. Os metadados do pacote não comprovam a presença de todos os tiles: teste a região antes de viajar.

Downloads Stadia em lote têm repetição limitada para falhas transitórias, limite por resposta, timeout e cancelamento de conexões; os downloads de MBTiles por URL verificam espaço livre e conteúdo válido. A atualização mantém a cópia antiga até que a nova seja validada, recusando-a quando não houver espaço para ambos dentro do limite de cache. Importação/download não troca silenciosamente o modo escolhido. Mapas do Google não são exportados para uso offline. **MBTiles raster não traz um motor de recálculo de rotas offline**. Consulte `RELEASE-1.0.338.md` e `VALIDATION-1.0.338.md`.

**Versão anterior:** `1.0.337+337`

## Navegação 1.0.337+337 — português brasileiro, segurança GPS e painel compacto

As requisições do ORS passam a pedir instruções em português (`pt`), e o Valhalla em `pt-BR`. Uma normalização offline cobre mensagens conhecidas em inglês de rotas antigas, inclusive voz. A navegação começa com um painel reduzido e pode ser expandida manualmente; pontos sem dados deixam de ocupar espaço no painel. A interface e a orientação de manobras deixam de usar posições GPS com mais de 20 segundos; distâncias da rota continuam identificadas como planejadas quando falta localização atual. O traçado Google/OSM tem cor explícita e largura menor. Durante navegação ativa, evita exibir o atalho Navegar duplicado na linha superior. Consulte `RELEASE-1.0.337.md` e `VALIDATION-1.0.337.md`. Flutter analyze/test e APK devem ser validados no CI.

**Versão anterior:** `1.0.336+336`

## Correção 1.0.336+336 · APK 281 (Flutter Analyze)

Corrigidos os oito diagnósticos de `flutter analyze --fatal-infos --fatal-warnings` no workflow 281: acesso anulável à descida da rota, import redundante e asserção redundante no backup de APIs, além de cinco guardas `if` sem chaves em Geoapify e ORS. Os comportamentos de busca, navegação, segurança das credenciais e mapa offline foram preservados. A compilação Flutter/Android ainda precisa de validação em CI. Ver `RELEASE-1.0.336.md` e `VALIDATION-1.0.336.md`.

**Versão anterior:** `1.0.335+335`


## Atualização 1.0.335+335 · Integração de APIs e mapa

Geoapify é consultado após a confirmação de destino quando houver chave; Nominatim/OSM permanece como alternativa, e Geoapify Places pode buscar POIs quando o Overpass retorna vazio. OpenRouteService oferece rotas para bicicleta, com geometria, manobras e elevação fornecidas pelo provedor; Valhalla permanece como alternativa automática. Open-Meteo amplia a previsão para 48 horas e adiciona índice UV e radiação solar, além de previsão em três locais da rota por toque. Pontos próximos permitem consultar a região de um local selecionado sem alterar alertas baseados no GPS. O menu do mapa oferece escolha de até dois atalhos rápidos, sem duplicar botões automáticos. Tudo opcional, sem chave obrigatória, preservando MBTiles/OSM offline. Integridade e testes estáticos não substituem Flutter analyze, APK ou chamadas reais com credenciais.

**Versão anterior:** `1.0.334+334`



## Atualização 1.0.334+334 · Backup de APIs e ajustes na busca/mapa

A central Serviços e APIs exporta/importa um backup portátil `.uaisentinelaapis` criptografado por senha, com prévia/confirmacão de substituição de credenciais. Apenas chaves fornecidas no aparelho são exportadas; `MAPS_API_KEY` do manifesto e Open-Meteo não entram no arquivo. Busca direta de cidades evita esperar pela IA quando a entrada é somente um nome de local; Overpass e Nominatim têm limites de espera e exibem estados de falha. O cabeçalho "Mapas" foi removido para juntar Uai Sentinela, Explorar, Perto, Região, Rota e Camadas na mesma faixa. Google Maps permanece online; mapas offline continuam no fluxo OSM/MBTiles, respeitando termos de licença. Testes Android pendentes.

**Versão anterior:** `1.0.333+333`

## Atualização 1.0.333+333 · Google Maps via chave do APK

O Google Maps SDK exige chave no manifesto do APK; o build do GitHub Actions aceita o Secret opcional `MAPS_API_KEY` e o Gradle aceita a mesma variável de ambiente ou `android/local.properties` local. Não há chave real no repositório. A chave digitada no aplicativo continua criptografada para gerenciamento, mas **não ativa o SDK** nesta instalação; a central distingue claramente as duas situações. Sem chave no APK, usa OSM/offline. O Map SDK ainda precisa de teste autenticado em dispositivo com pacote e SHA-1 autorizados. Geoapify e ORS continuam só configuração/teste; Open-Meteo, Gemini e Stadia preservados. Ver `RELEASE-1.0.333.md` e `VALIDATION-1.0.333.md`.

## Atualização 1.0.332+332 · Correção Flutter Analyze (APK 278)

O APK 278 passou pela verificação preventiva (385 testes), mas o `flutter analyze --fatal-infos --fatal-warnings` falhou em `lib/sources/rtsp_camera_source.dart:281` por `curly_braces_in_flow_control_structures`. Foi adicionado um bloco explícito `{ return; }` à guarda de reconexão, sem alterar condições, temporização ou funcionalidade. Novo teste de regressão impede o retorno do lint. Fontes MCRP H.264/MJPEG, IA, mapas e central de APIs preservados. Ver `RELEASE-1.0.332.md` e `VALIDATION-1.0.332.md`.

## Atualização 1.0.331+331 · Correção do verificador MCRP (APK 277)

O gate legado MCRP 245 não reconhecia a IA com H.264 introduzida na 1.0.330. Contratos agora confirmam decodificação separada (JPEG pelo parser MJPEG; H.264 por LibVLC e snapshots RGB), sem desativar a IA. Nenhuma modificação funcional de codec. Ver `RELEASE-1.0.331.md` e `VALIDATION-1.0.331.md`.

**Versão anterior:** `1.0.330+330`


## Atualização 1.0.330+330 · H.264 entre celulares e RTSP sem quadros

Monitoramento e tela MCRP recebem H.264 Annex-B por HTTP `/h264/<token>` com LibVLC `demux=h264`, além de MJPEG `/live/<token>`. Alternância por `x-stream-codec` ou resposta HTTP 409; IA local usa snapshots quando habilitada. O watchdog de RTSP monitora primeira captura e ausência prolongada de snapshots, mesmo com `isPlaying`, mantendo reconexões limitadas. Preservados os módulos de mapas, sensores, navegação e Media3 isolado. Build Android e testes físicos permanecem pendentes. Ver `RELEASE-1.0.330.md` e `VALIDATION-1.0.330.md`.

**Versão anterior:** `1.0.329+329`

## Atualização 1.0.329+329 · Estabilidade de RTSP

Reconexão limitada a três tentativas por sessão (2, 5 e 10 segundos), watchdog iniciado após anexar o player, confirmação independente do primeiro quadro quando o VLC permite snapshot e logs sem credenciais. O LibVLC continua sendo o motor do monitoramento/IA; a prévia Media3 permanece isolada para evitar regressão em H.265 e na captura da IA. Não inclui gravação RTSP nem JPEG manual. Ver `RELEASE-1.0.329.md` e `VALIDATION-1.0.329.md`.


## Atualização 1.0.328+328 · Configurações sem APIs duplicadas

Em Configurações > Preferências, a entrada **Serviços e APIs** é o único ponto de acesso às seis integrações. Os atalhos individuais de Gemini e Google Maps foram removidos dessa tela; no painel do mapa e no aviso de busca Gemini, as credenciais também são gerenciadas pela central. Chaves salvas, telas internas, ajuda e mapas offline foram preservados; inclui a busca unificada, o rádio e o cabeçalho do mapa da outra variante 1.0.327. Ver `RELEASE-1.0.328.md` e `VALIDATION-1.0.328.md`.

## Atualização 1.0.327+327 · Central de APIs e ajuda

Central única com seis provedores opcionais: Gemini, Google Maps, Stadia Maps, Geoapify, OpenRouteService e Open-Meteo. Instruções por provedor e guia geral, com links oficiais e alertas sobre limites. As novas chaves Geoapify e OpenRouteService são protegidas no Android e podem ser salvas, copiadas, removidas e testadas manualmente. O clima Open-Meteo existente não precisa de chave. A integração de Geoapify na busca e OpenRouteService em rotas ocorrerá em versões futuras. Veja `RELEASE-1.0.327.md` e `VALIDATION-1.0.327.md`.

**Versão histórica:** `1.0.326+326`

## Atualização 1.0.326+326 · Serviços e APIs na primeira abertura

Após as permissões, uma nova etapa opcional reúne Gemini, Google Maps Platform e Stadia Maps, com links para obtenção das chaves e acesso às interfaces de gerenciamento e teste existentes. O assistente somente conclui o onboarding depois desta etapa, pode ser retomado após uma interrupção, e não reaparece em atualizações. Em Configurações > Serviços e APIs as três opções continuam disponíveis. A navegação offline funciona sem credenciais. Veja `RELEASE-1.0.326.md` e `VALIDATION-1.0.326.md`.

## Atualização 1.0.325+325 · Gemini opcional no UaiSentinela Maps

Configurações > Gemini para Mapas: chave protegida pelo Android Keystore/AES-GCM (separada do Google Maps), salvar, revelar, ocultar, colar, copiar, remover, seleção de modelo e teste de conexão real. A busca tradicional do mapa possui ação **Buscar com Gemini**: transforma a solicitação em texto de consulta, confirma locais por Nominatim/OpenStreetMap/índice local e só então oferece um ponto navegável. Sem chave, rede ou resultados, a navegação offline normal permanece disponível. Nenhuma chave, pergunta ou coordenada é registrada no diagnóstico ou embarcada no código. Consulte `RELEASE-1.0.325.md` e `VALIDATION-1.0.325.md`.

## Atualização 1.0.324+324 · Busca e interface dos Mapas

Pesquisa de cidades/municípios pelo nome com consulta online explícita e resultados selecionáveis; assistente de ritmo reorganizado em duas linhas; mapa sob cabeçalho translúcido, prévia adaptativa e melhor distinção de GPS/rumo. A comparação continua limitada às métricas realmente disponíveis. Ver `RELEASE-1.0.324.md` e `VALIDATION-1.0.324.md`.

## Atualização 1.0.323+323 · Ajustar ritmo em navegação ativa

O painel detalhado da navegação de bicicleta agora contém **Ajustar ritmo**: altere velocidade média, horas por dia, equilíbrio e uso do histórico sem encerrar a rota. O tempo restante e o planejamento por dias são recalculados; a navegação mantém o painel aberto. As ações são identificadas no diagnóstico sem registrar coordenadas ou valores de campos. Ver `RELEASE-1.0.323.md` e `VALIDATION-1.0.323.md`.

## Atualização 1.0.322+322 · Retorno da navegação detalhada e diagnóstico em segundo plano

A configuração manual de velocidade e horas por dia da bicicleta volta a ser solicitada ao calcular prévia de rota, e a navegação passa a exibir o painel detalhado desde o início. A nova trilha de menus de Mapas é nomeada; o gravador tenta persistir amostras de recursos a cada 30 segundos em segundo plano, enquanto o Android mantiver o processo executando. Os limites e testes estão em `RELEASE-1.0.322.md` e `VALIDATION-1.0.322.md`.


## Atualização 1.0.321+321 · Correção do Flutter Test no build 269

O build 269 aprovou o `flutter analyze` e avançou até os testes Flutter, mas um teste do menu principal terminou com timers de 3 segundos pendentes do novo registro nativo de interações. O teste agora instala e remove um gravador Android simulado, verifica as três ações das abas e aguarda o processamento assíncrono, sem desabilitar o diagnóstico real. O novo pacote contém `RELEASE-1.0.321.md` e `VALIDATION-1.0.321.md`. A compilação APK ainda depende do GitHub Actions.


## Atualização 1.0.320+320 · Correção do Flutter Analyze no build 268

O workflow APK 268 executou com sucesso 333 testes Python da 1.0.319, porém `flutter analyze --fatal-infos --fatal-warnings` bloqueou o build com dois lints em código do diagnóstico de toques: `curly_braces_in_flow_control_structures` e `unnecessary_import`. Ambos foram eliminados sem alterar os eventos capturados ou a retenção dos dados. `tool/test_build268_flutter_analyze_320.py` previne seu retorno. Registro de menus, Media3 experimental, VLC, IA e mapas preservados. O novo workflow deve confirmar Flutter analyze/test e APK. Mais detalhes em `RELEASE-1.0.320.md`.

## Atualização 1.0.319+319 · Trilha de diagnóstico das interações

Agora o diagnóstico automático persiste cada toque reconhecido (região 3×3, sem coordenadas exatas), transições de tela, abas e ações nomeadas da Central de Câmeras/Media3, mesmo quando não há IA ou captura ativa. Interações são persistidas com prioridade e o Android guarda um checkpoint síncrono do último toque recebido. A exportação manual apresenta a trilha anterior e a atual em uma seção específica; o relatório automático preserva eventos na sessão congelada. Até 120 eventos recentes, sem teclas, campos editáveis, senhas, parâmetros da câmera ou upload. A coleta não garante reter ações que nunca chegaram ao Android antes da queda. Detalhes: `RELEASE-1.0.319.md`.

## Atualização 1.0.318+318 · Correção Flutter Analyze APK 266

O build 266 parou na análise estática por enviar `CameraEndpoint.address` (`String?`) ao `Media3RtspTestScreen.url` (`String`). O menu de teste Media3 agora só oferece a prévia quando a câmera é RTSP e tem endereço não vazio, com promoção de tipo segura. Mantém a rota Media3 H.264 experimental sem IA, enquanto Monitorar permanece no VLC. Não implementa ainda o cadastro com prévia obrigatória, previsto para uma próxima versão. Ver `RELEASE-1.0.318.md`.

## Atualização 1.0.317+317 · RTSP Media3 H.264 (teste isolado)

No menu de uma câmera RTSP cadastrada, selecione **Testar H.264 com Media3** para abrir um player nativo Android independente, sem IA e sem gravação. O player usa Media3 ExoPlayer/RTSP/UI 1.8.0 (mesma versão do rádio), solicita TCP conforme preferência, reporta o primeiro frame realmente renderizado e mostra código de falha sem expor credenciais; pausa em segundo plano e libera recursos ao fechar. O botão **Monitorar** segue no LibVLC até que IA e MCRP sejam migrados/testados. Esta etapa NÃO valida automaticamente câmeras ao salvar, tema da próxima versão. Não presume suporte a H.265. Diagnóstico real em aparelho e CI ainda necessários. Detalhes: `RELEASE-1.0.317.md`.

## Atualização 1.0.316+316 · Testes de recuperação (APK 264)

O workflow 264 passou em `flutter analyze` sem apontamentos, mas teve 3 falhas de `pumpAndSettle timed out` nos testes da abertura com incidente pendente. O carregamento animado permanece visível atrás do diálogo, impedindo que `pumpAndSettle` encontre repouso. Os três testes agora aguardam o diálogo por quadros limitados e verificam as ações sem desativar a animação do app. O teste de ausência de incidente continua com `pumpAndSettle`; exportação e reconhecimento de incidente permanecem validados. Código de produção sem alterações comportamentais. Detalhes: `RELEASE-1.0.316.md`. APK Release e testes Flutter corrigidos precisam de confirmação no próximo GitHub Actions.

## Atualização 1.0.315+315 · Correção do APK 263

Corrigidos três diagnósticos de `flutter analyze --fatal-infos --fatal-warnings` no build 263: import redundante do serviço de diagnóstico, import relativo em teste Dart e chamada de `print` no script. Nenhuma lógica de captura, transmissão, exportação ou recuperação foi modificada. A compilação do APK ainda deve ser confirmada no GitHub Actions. Detalhes: `RELEASE-1.0.315.md`.

## Atualização 1.0.314+314 · Diagnóstico automático

Coleta automática em todos os modos, com histórico limitado de desempenho e falhas. Ao reabrir após erro não tratado ou encerramento anormal informado pelo Android, oferece exportar o relatório anterior para Downloads. Nada é enviado automaticamente. Detalhes e limites: `RELEASE-1.0.314.md`.

## Atualização 1.0.313+313 · Fluidez da transmissão e gravação

REC recebe quadros independentemente da compressão de rede; orientação MP4 por metadado e conversão direta no encoder reduzem o trabalho por quadro. H.264 passa a preservar a sequência com recuperação por quadro-chave. Removido teto adicional de 5 FPS da rede durante REC, com proteções térmicas mantidas. Opções de 15/24/30 FPS disponíveis; começar em 480p/10 FPS e medir no A3.

Detalhes e roteiro: `RELEASE-1.0.313.md`. APK/Flutter e testes físicos ainda precisam de confirmação.

## Atualização 1.0.312+312 · CPU e memória no A3

- Novo card mostra CPU do processo, memória do Uai Sentinela (PSS) e RAM livre/total durante Transmissão.
- Gravação MP4 recebe prioridade sobre compressão de vídeo para a rede. O visualizador continua funcionando com taxa de quadros reduzida durante REC; sem visualizador, publica quadros periódicos.
- Eco não limita artificialmente a FPS da câmera durante gravação, mas proteção térmica permanece. A fluidez real precisa ser testada no Redmi A3.
- Movimento global da bicicleta não é gatilho adequado para iniciar/parar REC; manter manual por ora e planejar dashcam circular.

## Atualização 1.0.311+311 · Cronômetros contínuos no A3

- Na tela de transmissão, os dois cronômetros agora avançam visualmente a cada segundo, com `Stopwatch` monotônico.
- O status nativo/MCRP continua atualizado a cada 3 segundos; não há aumento de consultas à câmera ou à rede.
- A contagem local se sincroniza com o tempo nativo, inclusive após o aplicativo voltar para primeiro plano ou a gravação ser reiniciada.
- A mudança é apenas na apresentação dos tempos: não altera os FPS, a gravação MP4 ou o fluxo MJPEG.

## Atualização 1.0.310+310 · Correção de minificação R8 do APK 260

- O workflow 260 passou em `flutter analyze` (0 apontamentos) e nos **579 testes Flutter**, mas falhou em `:app:minifyReleaseWithR8` na compilação Release.
- O plugin `google_mlkit_text_recognition` referencia quatro scripts opcionais ausentes (chinês, devanágari, japonês e coreano), embora a leitura de placas brasileiras use OCR Latin.
- As oito classes ausentes registradas no log receberam `-dontwarn` específicos em `android/app/proguard-rules.pro`; a compilação usa `proguardFiles` no `release` e conserva a minificação, a assinatura e a dependência Latin.
- A configuração também é mantida em `tool/android/proguard-rules.pro` e restaurada automaticamente por `tool/bootstrap_android.sh` quando necessário.
- Galeria Remota, fotografia local no A3, OCR de placas e gravação anteriores preservados. Novo GitHub Actions precisa confirmar o APK Release.

## Atualização 1.0.309+309 · Correção Flutter Analyze APK 259

- O workflow APK 259 analisou a versão 1.0.308 e encerrou em `flutter analyze --fatal-infos --fatal-warnings` por duas ocorrências de `curly_braces_in_flow_control_structures`.
- `lib/screens/remote_gallery_screen.dart`: atualização de progresso `setState` sob `if (mounted)` com bloco explícito.
- `lib/services/vehicle_capture_service.dart`: limitação de fotos por câmera com bloco `if` e `continue` explícitos.
- Funcionalidades de Galeria Remota, fotos por cena e gravação do A3 preservadas. APK e Flutter Test aguardam novo GitHub Actions.

## Atualização 1.0.308+308 · Correção Flutter Analyze APK 258

- Eliminados 8 apontamentos do analisador Flutter registrados no workflow APK 258, que analisou a versão 1.0.306 e não chegou à compilação do APK.
- No Histórico, a mensagem de falha ao salvar a preferência usa a guarda do `BuildContext` correto. A atualização visual da placa é delegada a um método de `State`, eliminando acesso protegido via `extension`.
- Na Galeria Remota, os `if` exigidos recebem chaves; o guarda de capturas de veículos também segue a recomendação do Dart. Importação redundante de `dart:typed_data` removida no OCR.
- Não altera as funções de REC, fotos do A3, Galeria MCRP ou OCR. Verificação real do Flutter Analyze e APK pendente no próximo workflow.

## Atualização 1.0.307+307 · REC otimizado e fotos no A3

- O gravador MP4 recebe o frame rotacionado antes da compressão JPEG/H.264 usada na transmissão e preserva o horário original do quadro, com contadores de quadros ocupados no transmissor.
- O transmissor pode guardar fotos JPEG por mudança de cena, habilitadas manualmente, com cadência máxima de uma a cada 30s e até 60/h; não é detector de carros.
- Com o serviço de câmera ativo, funciona mesmo com a interface do Note 11 fechada. Foto automática é suspensa durante REC e em calor alto para poupar bateria.
- Fotos salvas são visíveis na Galeria Remota pelo Wi-Fi local. Não se promete captura de todos os veículos ou trabalho depois de encerrar o serviço no A3.

## Atualização 1.0.306+306 · Galeria remota A3 ⇄ Note 11

- **Galeria** agora integra a navegação inferior com seis destinos, mantendo mapas, monitor e Histórico. Reutiliza o protocolo MCRP autenticado do transmissor Uai Sentinela / Minha Câmera, sem novos serviços de nuvem.
- Escolha aparelhos salvos, cadastre a URL privada ou leia QR do A3; consulte fotos e vídeos, filtre, visualize e baixe individualmente ou em seleção múltipla. Transferência com progresso e cancelamento seguro, sem apagar originais.
- Aba **Recebidos** mostra cópias locais offline; fotos MP4/JPEG e outros formatos suportados podem também ser publicados na galeria Android. Cópias privadas não contêm token no nome; downloads incompletos são removidos.
- Transmissor A3 deve estar ligado, com serviço MCRP ativo e os dois aparelhos na mesma rede Wi-Fi; o envio de vídeo ao vivo e a gravação são independentes da Galeria. Esta versão não altera gravação nem habilita IA autônoma no A3.

## Atualização 1.0.305+305 · veículos e OCR offline

- Histórico > **Fotografar veículos automaticamente**: opção persistente, desativada até o usuário ligar; a detecção de carro/moto/ônibus/caminhão usa a IA já ativa e dois quadros consecutivos, não OCR permanente.
- Suprime repetições por região por 60 segundos e por câmera por 8 segundos; resultados dependem de visibilidade/estabilidade da câmera. Não garante fotografar todos os veículos.
- Histórico > registro do veículo > **Escanear placa**: OCR ML Kit local no recorte do veículo, com segunda tentativa no quadro completo; reconhece padrões brasileiros antigo e Mercosul, com edição, cópia e persistência local.
- Não consulta marca/modelo/propietário por placa e não usa Plate Recognizer nem transmite imagens pela internet. O histórico mantém limite de 200 registros e as rotinas de limpeza existentes.

## Atualização 1.0.304+304 · APK 255

- Eliminada ambiguidade do teste Flutter de zoom: título do modal agora é localizado dentro de uma superfície identificada, sem confundir com o botão Zoom atrás do painel.
- Preservados comandos MCRP de gravação, zoom, vídeo e lanterna.
- Adicionada regressão específica para evitar a falha recorrente de seleção global de texto. Flutter e APK ainda precisam ser confirmados pelo CI.

## Atualização 1.0.303+303 · APK 254

- Corrigido teste Flutter do controle remoto para a interface de zoom compacta (X, zoom original por ícone, título reduzido).
- Preservados comandos de zoom, vídeo, lanterna e gravação do transmissor, sem mudanças funcionais.
- Flutter Analyze passou no build 254; o APK depende de teste Flutter e compilação no novo workflow.

## Atualização 1.0.302+302 · APK 253

- Gate de Novidades corrigido: aceita notas de manutenção, verifica versão e rejeita catálogos inconsistentes.
- Corrigido somente o processo de verificação e metadados; nenhum fluxo de câmera, RTSP ou transmissão foi alterado.
- Build Flutter/Android ainda pendente do próximo GitHub Actions.

## 1.0.300+300: build 251 corrigido (2026-10-19)

- Reparo dos 2 testes preventivos que encerraram o workflow APK 251 antes da análise Flutter.
- Validação da versão atual por `pubspec.yaml`, sem número de build antigo fixado em regressão histórica.
- Estado `ready` do transmissor promovido com segurança e reutilizado nos botões locais.
- Funções RTSP/ONVIF, vídeo, IA e MCRP preservadas.
- Build Android e testes reais continuam pendentes de CI/aparelho.

## 1.0.299+299: assistente de conexão RTSP (2026-10-19)

- Editor RTSP simplificado, IP e porta independentes, presets de caminhos conhecidos e opção personalizada.
- Colar URL completa preenche automaticamente host, porta, caminho e credenciais.
- Busca Wi-Fi sob demanda com ONVIF e TCP, seleção da câmera encontrada.
- Teste DESCRIBE/SDP sob demanda com Basic/Digest MD5; distingue perfil de vídeo, 401/403, 404 e ausência de resposta.
- Busca de caminhos RTSP sob demanda na LAN, sem persistir estado não confirmado.
- Transporte TCP configurável por câmera; modo padrão VLC como alternativa.
- Corrigida exigência do caminho /stream1; pode salvar RTSP válido sem confirmar o vídeo.

## 1.0.298+298: estado MCRP e tempo REC no Ao vivo (2026-10-19)

- Ao vivo distingue AO VIVO, PAUSADO e SEM CONEXÃO; máscara opaca impede quadro congelado na pausa.
- Tempo da transmissão e gravação abaixo do vídeo, obtidos do status do transmissor, mesmo sem espectadores; sem contagem fictícia no receptor.
- Tela Transmissão mostra estado parado e tempo de REC quando aplicável. Preserva comandos e segurança.
- Base 1.0.297: cartões Animais e zoom compacto mantidos.

## 1.0.297: interface de detecções e zoom
- Contador de animais visíveis, novo estado Monitorando cena e zoom compacto na parte inferior.
- Sincronização de pausa/transmissão e tempo de gravação ainda pendente.

## 1.0.292+292 · Ajustes no build 245

- Três erros do build 244 não se repetiram: decodificação RTSP validada; build 245 mostrou apenas dois avisos `curly_braces_in_flow_control_structures`.
- As guardas de exclusividade do transmissor na inicialização (`app.dart`) e no serviço de consumo (`data_usage_service.dart`) usam blocos com chaves sem alterar condições nem ciclos de vida.
- Preservados controle MCRP, uso em segundo plano, política Eco/térmica, scanner híbrido, câmera preferida e restauração de modo.
- Compilação do APK permanece pendente do novo workflow.

## 1.0.291+291 · Compatibilidade do scanner LAN e análise Flutter

- Workflow APK 244: ajustados dois blocos condicionais exigidos pela análise estática Dart.
- Scanner de câmeras: decodificação Latin-1 dos bytes de resposta TCP/RTSP com transformação tipada compatível (`Stream<Uint8List>`).
- Preservados transmissor exclusivo, política térmica, preferências persistidas e protocolos MCRP/RTSP/ONVIF.
- Próxima compilação Flutter/Android ainda precisa confirmar esta entrega.

## 1.0.290+290 · Transmissor Exclusivo e autonomia

- O papel Transmissão salvo é restaurado ao abrir o Uai Sentinela e sincronizado com o guard nativo antes de criar a UI. Mudar de papel finaliza serviço e gravação com confirmação.
- O transmissor fica sem barra para mapas/IA/câmeras receptoras e impede inicializações paralelas de monitoramento, rádio, telemetria ESP32, segurança Bike e uso de dados.
- Servidor MCRP preserva pareamento; usa contador de espectadores reais, com redução de compressão de quadros sem espectadores e sem REC. A câmera permanece aberta para reconexão rápida, portanto não há promessa de consumo zero.
- Política térmica usa estado do Android e temperatura da bateria; reduz FPS/qualidade em calor elevado, protegendo gravações em eventos críticos.
- A economia/aquecimento ainda exigem comparação física no Redmi A3.

## 1.0.290+290 · Descoberta de rede corrigida

- Escanear rede executa WS-Discovery ONVIF e anúncio Uai Sentinela em paralelo a varredura TCP controlada das portas 554, 8554, 10554, 8555, 7447, 80, 8080 e 5000, inspirada no Minha Câmera 1.4.76.
- Intervalo calculado pelo IPv4/máscara real da rede Wi-Fi via Android. Sub-redes grandes limitadas a 254 endereços próximos; hotspot WLAN/AP aceito e nenhuma sondagem em redes móveis públicas.
- A busca indica progresso, distingue RTSP confirmado de serviço TCP/HTTP não verificado e cancela a varredura ao fechar o diálogo.
- Permissão `CHANGE_WIFI_MULTICAST_STATE` e multicast lock temporário; contrato do canal nativo sincronizado com bootstrap Android.
- Descoberta Uai Sentinela continua informativa: pareamento MCRP requer QR e nunca transmite chaves.

## 1.0.290+290 · Controle remoto e retomada de câmera

- Ao vivo recorda a última câmera escolhida, inclusive depois de navegar entre abas. Quando ela estiver inacessível, abre a local sem substituir a preferência anterior.
- Transmissor nativo MCRP expõe comandos autenticados `transmission/stop` e `transmission/start`. O primeiro **pausa a captura**, não encerra a escuta do serviço; é possível reiniciar enquanto o foreground service estiver vivo e o Android permitir.
- Na pausa, câmera/EGL, codificação e wakelocks são liberados; gravação ativa bloqueia a pausa para preservar o arquivo. O token privado não é anunciado pelo scanner.
- A temperatura exibida é da bateria fornecida pelo Android, não a do processador. Sem medições em aparelho real não é possível afirmar a redução efetiva em °C ou mAh.
- Protocolos anteriores sem `X-Transmitting` preservam seus controles existentes sem oferecer botões de transmissão incompatíveis.

## 1.0.290+290 · Rede, câmeras e monitoramento

- Escanear rede Wi-Fi manualmente: Uai Sentinela identificado sem expor token, ONVIF via WS-Discovery.
- RTSP: nome/URL/usuário/senha separados, caixa maior, configuração assistida.
- Monitor em tela cheia com rotação horizontal, contraste, atalhos Foto/REC e painel remoto MCRP.
- Detector auxiliar Possível pessoa fica opt-in; modelo IA principal permanece.

## 1.0.286+286 · Estabilidade do Planejamento (build 239)

- Corrigidos os três avisos `curly_braces_in_flow_control_structures` apontados pelo Flutter Analyzer em `trip_planning_screen.dart` (GPS, ajuste de ritmo e exclusão de viagem).
- Mantidas as funções do assistente, o uso voluntário de GPS, o armazenamento e a exportação de rotas, sem alterar a lógica de execução.
- Adicionado teste de regressão para impedir a remoção das chaves desses blocos.
- Os 201 testes Python passaram no CI do build 239; o Flutter Analyze falhou antes da compilação Android. É necessário confirmar o novo workflow.

## 1.0.285+285 · Planejamento em assistente

- Abra **Planejamento** na Home e escolha **Nova rota**. A tela inicial conserva a lista de viagens salvas sem mostrar formulário antes da ação.
- Assistente de duas etapas: origem/destino (incluindo **Meu local** por GPS voluntário) e velocidade, jornada, pausas e saída.
- Após a consulta online, o resultado traz mapa, distâncias e divisão em dias. Ações **Salvar**, **Apagar** e **Exportar** (GPX/JSON) ficam junto ao mapa.
- Traçados salvos permanecem consultáveis offline, mas recálculo e busca de cidade nova exigem internet.

## 1.0.284+284 · Planejamento na Home

- Card **Planejamento**: escolha cidades sem GPS, consulte sugestões locais e pesquise online somente ao confirmar.
- Calcule rotas alternativas para bicicleta, ajuste velocidade e horas por dia, veja pernoites aproximados, pausas e horários.
- Biblioteca de viagens salva geometrias, manobras e preferências para visualização offline, sem prometer roteamento offline.
- Tema inicial Sistema preservado; verificador legado de tema sincronizado com esse padrão.

## 1.0.283+283: transmissão renovada e tema do sistema (2026-10-18)

- Tela `Uai Sentinela · Transmissão`: QR no cabeçalho, acessível em janela central tematizada, com código azul de alto contraste e pequeno selo Uai Sentinela; endereço privado e token MCRP inalterados.
- Transmissão ativa em painel compacto com tempos separados de transmissão e REC, telemetria MCRP, FPS, temperatura, bateria e câmera.
- Controles locais sempre visíveis durante transmissão pronta, com ícones, ações rápidas Foto/REC e escolhas temáticas por pop-up para câmera, Eco, FPS, resolução e lanterna.
- Novas instalações seguem automaticamente o modo claro/escuro do Android. Preferências de tema já persistidas permanecem intactas.
- Serviço Kotlin, gravação com tela apagada, funcionamento offline, protocolos MCRP e cadastros existentes preservados.
- Flutter analyze, flutter test, APK Android e leitura do QR com sobreposição devem ser confirmados no GitHub Actions e em aparelhos reais.

## 1.0.282+282: Home com funções claras e estado do sistema (2026-10-18)

- Removida a seção Acessos rápidos, cujos destinos já estão na barra inferior fixa.
- Os quatro cartões de Modo passam a indicar operações: Monitorar, Transmitir, Receber e ESP32.
- Três cartões compactos continuam iniciando a fonte configurada, abrindo Uso de dados e exibindo Ajuste em pop-up.
- Faixa Estado do sistema exibe somente configuração conhecida (fonte, IA habilitada/desabilitada, agenda e áreas), sem inventar estado ativo da câmera; abre Telemetria.
- A disposição se ajusta à altura disponível, com rolagem em telas curtas e faixa de estado próxima ao rodapé em telas altas.
- Nenhuma alteração nos motores de IA, gravação, transmissão, rede, sensores ou mapa.

## 1.0.281+281: Home em três cartões (2026-10-18)

- Câmera celular, Uso de dados e Ajuste ficam lado a lado em cartões compactos no painel Monitoramento atual.
- Ajuste abre um pop-up com rolagem, preservando todos os recursos antes disponíveis em Preparar monitoramento.
- Acesso rápido Telemetria substitui o rótulo Diagnóstico e ganhou grade menos alta.
- Módulos, regras, transmissão MCRP e mapas permanecem independentes.

## 1.0.280+280: Central de Câmeras mais compacta (2026-10-18)

- Aviso de independência/contagem movido para botão de ajuda na mesma linha dos indicadores.
- QR, Celular, RTSP e ESP32 agora cabem numa linha em telas de celular com ícones acima do texto.
- Câmera local agora aparece como **Câmera celular**, sem linha técnica redundante.
- Cartões em uma coluna têm altura natural; último evento sobe para perto do cabeçalho.
- Compatibilidade de cadastro, status e pareamento preservada.

## 1.0.279+279: barra de navegação fixa e acesso a Mapas (2026-10-18)

- Adicionada a seção **Mapas** à navegação principal: Início, Histórico, Ao vivo, Câmeras, Mapas e Ajustes.
- A barra permanece nas seis áreas principais e no transmissor nativo; Ao vivo a oculta apenas em tela cheia e usa trilho lateral nas larguras maiores.
- Mantidos QR/pareamento, controles MCRP, transmissor nativo e o mapa offline. Destinos usam navegação centralizada, sem acumular múltiplas telas principais.
- Os fluxos auxiliares, leitores QR, diálogos e experiências imersivas conservam suas barras/rotas específicas.
- Flutter/Android precisam de validação no GitHub Actions.

## 1.0.278+278: transmissor nativo único nas telas do aplicativo (2026-10-17)

- O botão Transmissão, o seletor inicial, Ajustes e os acessos da Home passam a abrir diretamente o transmissor Kotlin/MCRP, com estado, QR recolhível e Controles locais de emergência.
- A prévia e o transmissor Dart antigo deixam de ter rotas visíveis; o código legado é preservado temporariamente para rollback, mas não é iniciado por nenhum ponto de entrada.
- Cadastro de câmera remota e conexão direta no Ao vivo usam o rótulo padrão Câmera remota, preservando nomes personalizados e compatibilidade do QR anterior.
- Motor MJPEG, token de pareamento e comando REC seguem inalterados. Build Flutter/Android e validação com os dois celulares devem ser confirmados.

## 1.0.277+277: ajuste de análise estática no transmissor (2026-10-17)

- O APK 230 chegou à análise Flutter com os testes preventivos aprovados; havia um aviso `invalid_null_aware_operator` na tela de transmissão.
- Removido o operador de nulidade redundante na mensagem de espera dos quadros, sem alterar o comportamento do serviço MCRP nativo.
- Adicionado teste preventivo para a expressão; continuam necessários `flutter analyze`, `flutter test` e APK pelo GitHub Actions.

## 1.0.276+276: controle remoto e transmissor simplificado (2026-10-17)

- Modo transmissor nativo exibe estado, duração, bateria, temperatura, FPS e REC sem prévia local. QR e controles locais foram organizados em painéis expansíveis.
- O painel **Ao vivo** inicia e para a gravação no transmissor por MCRP, consulta o estado real após o comando e sinaliza perda de comunicação sem assumir que REC parou.
- Câmeras remotas ganham identificação Uai Sentinela/celular remoto nas telas ativas; o formato do QR MCRP v1 e sua compatibilidade com o aplicativo legado permanecem intactos.
- Testes completos Flutter/Android e validação de transmissão no Redmi A3 continuam necessários.

## 1.0.275+275: integração NV21 do transmissor nativo, APK 228 (2026-10-17)

- Corrigida a classe ausente `Nv21Frames`, utilizada na captura MJPEG do serviço nativo para rotacionar os quadros em 0°, 90°, 180° e 270°.
- Fonte Kotlin preservada também em `tool/android/native_transmitter`, permitindo recriar o Android sem perder a implementação.
- Controles MCRP, Ao vivo e transmissor Flutter anterior mantidos. Compilação Android e teste no Redmi A3 ainda necessários.

## 1.0.274+274: correção do Flutter Analyze, APK 227 (2026-10-17)

- Corrigido acesso anulável ao estado de gravação do transmissor nativo em duas expressões Dart.
- Adicionadas chaves no bloco condicional do alerta na tela de transmissão, atendendo à análise com lint fatal.
- Preservados serviços Kotlin MCRP e controles remotos; o build Android ainda deve validar a compilação nativa.

## 1.0.273+273: transmissor nativo experimental (2026-10-17)

- Migração inicial do serviço Kotlin do Minha Câmera, com captura Android independente da Activity do Flutter e controle MCRP v1.
- Início voluntário do motor nativo, QR privado, gravação, foto, FPS, qualidade, zoom, lanterna e Eco pelo receptor.
- Modo transmissor Flutter anterior preservado como alternativa; estabilidade, consumo, temperatura e tela apagada requerem teste no Redmi A3.

## 1.0.272+272: controle remoto Minha Câmera no Ao vivo (2026-10-17)

- Ao selecionar uma fonte de câmera Minha Câmera `/live/` privada, o monitor **Ao vivo** passa a exibir controles remotos para gravação, foto, câmera frontal/traseira, Eco, lanterna, zoom 0..100%, resolução e FPS.
- O controle também está no menu do monitor, acessível em paisagem/tela cheia; a IA continua no receptor. Para evitar interrupção do MJPEG, troca de codec fica disponível na tela MCRP independente, não no monitor Ao vivo.
- A tela MCRP reutiliza o painel visual do receptor e consulta telemetria de zoom/lanterna/FPS medido do transmissor 1.4.74; compatibilidade de novos comandos depende do firmware/app remoto.
- Esta fase **não incorpora o transmissor Kotlin ao Flutter**, nem altera o Minha Câmera instalado. A segurança permanece restrita à URL privada local e ao token de pareamento.

## 1.0.271+271: painel de detecções e contador experimental (2026-10-17)

- Ao vivo mostra pessoas e veículos visíveis separadamente, agrupando outras categorias em um painel menor e arrastável.
- Em **Detecções**, uma chave ativa manualmente o contador **experimental** de carros/motos/ônibus/caminhões que atravessam a linha vertical central, exigindo IA e rastreamento ativos.
- A contagem é apenas da sessão atual do Uai Sentinela (não persiste e não roda no Minha Câmera). É válida apenas com **câmera fixa** e pode falhar por FPS baixo, perda de IDs ou deslocamento da câmera; requer testes físicos antes do uso real.
- Não altera codificação MJPEG, captura em segundo plano ou reconhecimento no aparelho remoto.

## 1.0.270+270: correção do build 223 (2026-10-17)

- Corrigido `tool/verify_project.sh`, que ainda exigia o `versionCode` da versão anterior apesar de todos os metadados estarem atualizados.
- A versão é conferida dinamicamente contra `pubspec.yaml`; verificador deve rejeitar metadados conflitantes.
- Sem alterações adicionais de interface sobre a 1.0.269.

## 1.0.269+269: Ao vivo mais prático e organizado (2026-10-16)

- O botão **Mapa** do Ao vivo passa a mostrar o mapa compacto da sessão como ação principal.
- O botão **Áudio** abre um popup/modal com acesso direto aos controles de voz e sons.
- O painel **Status da sessão** recebeu organização visual nova, com ícones, chips e melhor alinhamento das informações.
- A visualização de fotos em **Eventos** ficou mais segura e prioriza o snapshot do evento quando houver também um clipe.


## 1.0.268+268: FPS da IA na câmera local (2026-10-16)

- Antes a câmera local ficava limitada artificialmente a aproximadamente 1,1 quadro por segundo analisado, ainda que a IA terminasse rapidamente. O intervalo efetivo agora segue a preferência (padrão 400 ms) e respeita o perfil Bike.
- Em **Configurações > Avançado > Intervalo da IA**, ajuste de 400 ms (~2,5 FPS alvo) para 300 ou 250 ms conforme CPU, bateria e temperatura; a prévia CameraPreview mantém fluxo independente.
- Maior FPS é uma meta de amostragem, não garantia da taxa real. Priorize conforto térmico e autonomia.

## 1.0.267+267: compilação do diagnóstico interativo (APK 221, 2026-10-16)

- Corrige quatro avisos `invalid_use_of_protected_member` no `flutter analyze` do APK 221. As extensões de `monitor_screen_ai_tools.dart` passam a atualizar a interface por método pertencente a `_MonitorScreenState`, sem chamar `setState` protegido diretamente.
- O diagnóstico continua não modal, troca modelos durante a medição, registra segmentos e oferece relatório; preservados os visores de duas câmeras e os valores de bateria/temperatura MCRP da versão anterior.
- 141 testes preventivos passaram no workflow 221; o build Android completo precisa ser repetido com esta versão.

## 1.0.266+266: Ao vivo, diagnóstico livre e telemetria Minha Câmera (2026-10-16)

- Duas câmeras usam painéis altos em retrato, inclusive com mapa, sem recortar/esticar o MJPEG; a tela permite rolar.
- Diagnóstico da IA sem modal durante a medição: até 10 minutos, troca de modelo durante o teste, linhas de tempo, FPS por segmento, fonte desconectada/falhas observadas e relatório acessível.
- Minha Câmera consulta `/control/<token>/status` a cada cinco segundos para bateria e temperatura (décimos de °C); ausência do cabeçalho é exibida como indisponível, sem falsificar dados.

## 1.0.265+265: ajuste do teste Flutter do modelo padrão (APK 219, 2026-10-16)

- O workflow 219 exportou e validou o YOLO26s real (38.319.452 bytes, entrada NCHW 1×3×640×640, saída 1×84×8400); a etapa Flutter Analyze também passou.
- Corrigido o teste Flutter que ainda exigia Automático como padrão, apesar da mudança intencional para YOLO26s na versão 1.0.263.
- Automático permanece selecionável, sem mudança na política de fallback nem no modo Transmissão.
- Adicionados checador e três testes preventivos para evitar regressão; validação do APK prossegue no GitHub Actions.

## 1.0.264+264: compatibilidade da exportação YOLO26s no CI (2026-10-16)

- Corrige a falha do APK 218: PyTorch 2.13 removeu `aten.cholesky`, ainda referenciado pelo LiteRT Torch durante a exportação. Adicionada compatibilidade restrita ao exportador, sem alterar a IA no Android.
- Exportador instala par PyTorch 2.13 / torchvision 0.28, LiteRT Torch 0.9.4 e usa `ai-edge-litert` para validação do modelo.
- Download EfficientDet-Lite2 usa URL oficial do MediaPipe em substituição ao endpoint com HTTP 403.
- Publicação continua bloqueada se o YOLO26s real não for validado e incluído no APK.

## 1.0.263+263: YOLO26s como padrão com validação obrigatória (2026-10-16)

- YOLO26s se torna o modelo padrão da análise no receptor. Automático segue disponível, priorizando YOLO26s.
- O workflow exige exportação LiteRT válida e confirma que cada APK contém um modelo real, impedindo publicação silenciosa só com EfficientDet.
- Fallback em execução, seleção manual, diagnósticos, câmera remota e Transmissão sem IA preservados.
- YOLO26s real ainda precisa ser gerado pelo CI; fonte carrega um marcador, não os pesos.

## 1.0.262+262: Ao vivo multicâmera e faixa compacta (2026-10-16)

- Ao vivo no retrato mostra duas transmissões empilhadas e com tamanhos iguais, em vez de PiP sobreposto. Com uma só câmera, mantém o vídeo único.
- Faixa superior mostra nome da câmera, bateria e temperatura reais da telemetria (traço quando indisponíveis), sem cartão Receptor IA; controles compactos de modelo e diagnóstico mantidos.
- Rótulos de detecção e cartão Detectados mostram nomes sem IDs de rastreio e porcentagens.
- Relatórios 1.0.261 inspecionados: modelo ativo EfficientDet-Lite0, maior custo na decodificação/conversão da Minha Câmera MJPEG 1920×1080. Melhoria de configuração da resolução remota indicada.

## 1.0.261+261: correção do lint no seletor de câmera (APK 215, 2026-10-16)

- Corrigido o lint `curly_braces_in_flow_control_structures` de `monitor_screen_multicamera.dart:249` usando um bloco `{ return; }` sem alterar a condição de escolha da câmera.
- Preservada a frontal como vídeo principal, a captura local limitada para análise e os controles de modelo/diagnóstico da IA no receptor.
- Adicionado verificador do APK 215 e quatro testes preventivos; compilação Flutter e validação física seguem pendentes.

## 1.0.260+260: frontal como principal e fluidez do Ao vivo (2026-10-16)

- Ao selecionar **Câmera frontal**, ela substitui a câmera principal e ocupa toda a área de vídeo, com análise de IA nessa fonte; a frontal não é mais aberta como miniatura PiP usando outro CameraController.
- O pipeline compartilhado CameraX seleciona a lente solicitada e preserva a lente também ao reiniciar; segundas fontes locais concorrentes são encerradas antes da troca.
- A conversão RGB da câmera local usa intervalo mínimo de 900 ms, independente da prévia nativa, para reduzir sobrecarga de CPU e risco de congelamento; isso pode reduzir a frequência de análise.
- Quadros descartados por detector ocupado deixam de reconstruir a tela desnecessariamente.
- Relatório real da 1.0.259 confirmou **EfficientDet-Lite0**, mediana de 1,25 FPS analisado, 214 ms de inferência e 459 ms de atraso total; YOLO26s não estava carregado. Corrigir a cadência não prova FPS superior: objetivo é manter a interface fluida.
- Preservados seletor de modelos, diagnóstico/exportação de relatório e transmissão sem IA.
- Build, hardware e estabilidade final dependem de validação no Android.

## 1.0.259+259: análise estática do APK 213 (2026-10-16)

- Removida declaração duplicada do getter `activeDetectorModel` em `monitor_controller_ai_support.dart`, motivo da falha no `flutter analyze` do workflow Android APK 213.
- Incluído verificador preventivo e três testes para evitar que a duplicação volte.
- Mantidos painel de modelo Automático, diagnóstico de 15/30/60 segundos, recepção de vídeo e modo Transmissão sem IA.
- Flutter analyze/test e build Android completos permanecem dependentes do GitHub Actions.

## 1.0.258+258: modelos e diagnóstico diretamente no Ao vivo (2026-10-16)

- Faixa Receptor IA / Local ganha dois botões quadrados compactos: escolher modelo e iniciar diagnóstico.
- Escolha persistida, Automático como padrão; exibido sempre o detector realmente carregado e seu eventual fallback.
- Teste de 15, 30 ou 60 segundos com contagem regressiva, resumo de FPS, latência, quadros, resolução, temperatura disponível e exportação ZIP via seletor do Android.
- Troca de modelo conserva a fonte de vídeo e não adiciona IA ao modo Transmissão.
- Lints de imports e tipo numérico do workflow Android APK #212 ajustados.

## 1.0.257+257: YOLO26s no receptor com fallback e análise offline (2026-10-16)

- Adicionada compatibilidade ao detector YOLO26s no monitor, incluindo entradas RGB/255 NHWC/NCHW, formatos raw e end-to-end e classes COCO-80.
- Exportação oficial do YOLO26s preparada para o GitHub Actions; se falhar, o APK usa EfficientDet-Lite2/Lite0/SSD sem desativar a vigilância.
- Transmissão de imagem continua sem análise local; a IA permanece no receptor para câmera própria, outro celular, MCRP, RTSP e ESP32.
- O nome do detector efetivamente carregado permanece no diagnóstico, para distinguir YOLO26s de fallback. Não há resultados de benchmark no Dimensity 920 ainda.
- YOLO26s é AGPL-3.0. A distribuição requer cumprimento da licença ou licença comercial válida da Ultralytics.

## 1.0.256+256: alertas de entrada e saída com evidência (2026-10-16)

- Impede que a perda temporária de uma pessoa detectada seja anunciada como saída e a redetecção, como entrada.
- No monitor, eventos de zona exigem cruzamento de área **personalizada**, duas observações consistentes após a mudança, movimento local confirmado, deslocamento mínimo, confiança suficiente e detecção real (não pista sintética).
- A área da tela inteira não produz evento de cruzamento sem uma fronteira observável. A detecção de objetos e alertas normais permanecem acessíveis.
- Acrescenta resguardo de 20 segundos contra falas repetidas para o mesmo tipo de evento/classe/área, incluindo trocas indevidas de ID.
- Testes Flutter cobrindo objetos estáticos, reaparições, oscilações na borda, cruzamentos reais e tela inteira; seis novos testes preventivos Python.
- Falsos positivos do classificador (como móveis e mosquiteiro) ainda podem aparecer visualmente: a solução evita anúncios espúrios de transição, sem prometer correção do modelo.

## 1.0.255+255: correção do Android APK 209 (2026-10-16)

- Corrigidos os 35 apontamentos do `flutter analyze` da 1.0.254: getter público `aiEnabled`, seis declarações indevidas de `dividerColor` e duas interpolações com chaves desnecessárias.
- Não modifica os controles da câmera/IA, estilo do monitor, mapa offline, GPS nem fontes MCRP/RTSP/ESP32.
- Adicionadas verificações e testes preventivos do build 209; análise Dart real e APK precisam ser confirmados no GitHub Actions.

## 1.0.254+254: controles de IA e ajustes visuais no Ao vivo (2026-10-16)

- Corrige as cores do strip embutido no Ao vivo, incluindo Receptor (IA), bateria e selo do mapa.
- Adiciona um botão sobre o vídeo para ligar ou desligar a IA local sem trocar a câmera.
- Mostra no canto inferior da imagem a resolução e o FPS da análise, de forma discreta.
- O selo da câmera local volta a exibir "Ao vivo" e o cartão Detectados informa quando a análise está desativada.

## 1.0.253+253: ajuste do analisador no monitor (2026-10-16)

- Corrigido o único lint `curly_braces_in_flow_control_structures` identificado pelo workflow Android APK 207, em `lib/screens/monitor_screen_fullscreen.dart:56`.
- O guard de visibilidade do minimapa agora usa chaves `{ return; }`, preservando exatamente a condição, estado e efeitos existentes.
- Sem alteração dos cartões da Home, das câmeras, MCRP, IA ou serviços de GPS, mantendo a inicialização do mapa sob demanda.
- Adicionados verificador e quatro testes Python de regressão; análise Flutter e build Android precisam ser executados novamente no GitHub Actions.

## 1.0.252+252: Home com quatro modos e Minha Câmera em Câmeras (2026-10-15)

- Home exibe somente **Ao vivo**, **Transmissão**, **Remoto** e **ESP32**. O cartão separado **Minha Câmera** foi removido para evitar caminhos duplicados.
- A seção **Câmeras** continua cadastrando Minha Câmera via QR e oferecendo **Controles e arquivos** para câmeras compatíveis. Nenhum MCRP, vídeo MJPEG, gravação, download ou registro foi removido.
- O botão **Ao vivo** permanece dedicado à câmera deste aparelho; para outra câmera cadastrada, abra **Câmeras** e selecione a fonte.
- Mapas/GPS continuam sob demanda, sem alteração de permissões ou inicialização.
- Testar tela em celular e confirmar Flutter analyze/test/build no GitHub Actions.

## 1.0.251+251: Ao vivo local e mapa sob demanda (2026-10-15)

- O cartão e o botão **Ao vivo** da Home e das abas principais abrem o monitor na câmera deste aparelho sem abrir seletor de fontes.
- Câmeras RTSP/MCRP/ESP32 continuam disponíveis na área **Câmeras**; retorno de sessão em segundo plano preserva a fonte persistida.
- Tela Ao vivo não inicializa GPS, exploração de rotas nem MBTiles na entrada; só depois de ativar/abrir o mapa. O mapa da Home continua acessível no atalho **Mapa**.
- GPS de gravação/navegação iniciado pelo usuário não é desligado ao fechar o monitor.
- Testar no aparelho e no GitHub Actions para confirmar permissões, retorno e consumo de bateria.

## 1.0.250+250: Home principal restaurada (2026-10-15)

- No modo normal, a primeira tela volta a ser a Home com **Modos**, **Acessos rápidos** e **Monitoramento atual**, como no layout anterior.
- Os cinco cartões da referência (Ao vivo, Transmissão, Remoto, Minha Câmera, ESP32) voltam a aparecer. Minha Câmera abre o painel MCRP com QR e câmeras salvas.
- O botão **Mapa** leva ao mapa completo (`MapWorkspaceShell`), com exploração, navegação e ferramentas; modo Bike ainda entra diretamente no mapa.
- Retomada automática de monitoramento e entradas dedicadas de transmissão/recepção permanecem inalteradas.

## 1.0.249+249: builds sem espera de dez minutos (2026-10-15)

- Workflow Android-APK-204: análise estática aprovada e 529 testes Flutter aprovados; um teste de interface com I/O real dentro do relógio simulado aguardou o timeout de 10 minutos. **O APK nem começou a compilar**.
- O teste `mcrp_saved_cameras_screen_test.dart` agora usa um cadastro em memória; os testes independentes da persistência continuam exercitando disco real, sem `testWidgets`.
- `flutter test` possui limite de 2 minutos por teste e a etapa de testes limite total de 7 minutos, para revelar travamentos mais cedo. Não houve redução da cobertura nem supressão de testes.
- Sem mudanças nos componentes de produção (MJPEG, QR, controles MCRP, IA, monitor e mapas). SDK Flutter/Android e aparelho ainda aguardam o CI.

## 1.0.248+248: seleção central em Câmeras e Ao vivo (2026-10-15)

- Cadastre e renomeie o Minha Câmera diretamente em **Câmeras** pelo QR ou URL /live/token. A opção de controles fica no menu do cadastro; o botão próprio da Home foi removido.
- **Ao vivo** abre a seleção de fontes cadastradas, inclusive o Redmi A3. A fonte RTSP anteriormente inválida não impede escolher MJPEG.
- Câmeras salvas pelo painel MCRP na 1.0.247 são importadas para o registro central uma vez, com proteção nativa do token e exclusão sem recadastro automático.
- O monitor ganhou o atalho **Voltar ao início**. O protocolo das câmeras e o modelo local de IA continuam inalterados.
- `flutter analyze`, `flutter test` e o APK ainda dependem do GitHub Actions.

## 1.0.247+247: câmeras Minha Câmera salvas localmente (2026-10-15)

- Depois de conectar por QR/URL no painel MCRP, use **Salvar esta câmera** para escolher um nome. O ato de conectar sozinho não registra a câmera; o cadastro é opcional.
- **Câmeras salvas** permite reconectar com um toque ou remover com confirmação, mesmo após reiniciar o aplicativo. O nome e o IP/porta aparecem na lista, nunca o token completo do QR.
- Lista limitada a 20 entradas e URL validada novamente ao abrir; arquivo JSON armazenado somente no diretório de suporte privado do aplicativo. Como o QR contém token de acesso, proteger backups do aparelho.
- Transmissão MJPEG, IA local opcional, MCRP, QR e módulos de mapas não foram alterados.



**Buildfix 1.0.246:** o workflow Android-APK-201 identificou um `if` sem chaves na guarda de inferência do painel MCRP. Corrigida a sintaxe sem mudar o comportamento do detector; QR, MJPEG, controles, modo legado e Galeria preservados. Acrescentados cinco testes preventivos. [BUILD-201-REPORT-1.0.246.md](BUILD-201-REPORT-1.0.246.md).

**Novidade 1.0.245:** painel Minha Câmera reúne comandos remotos, QR, prévia MJPEG e detecção por IA local opcional na mesma tela. Reconexão automática usa o receptor MJPEG já existente; se `/mcrp/info` estiver ausente (HTTP 404), a câmera 1.4.35 conecta pelo status legado sem acesso à biblioteca avançada. Fotos e vídeos podem ser publicados nas pastas públicas do Android. Corrigido o lint fatal do build 200. H.264 experimental não é inferido neste painel. Veja [BUILD-200-REPORT-1.0.245.md](BUILD-200-REPORT-1.0.245.md).

**1.0.244+244 (MCRP v1 completo):** controles autenticados, vídeo MJPEG/H.264 experimental, diagnóstico e biblioteca remota de fotos/vídeos via QR e Wi-Fi local. Preservada a integração 1.0.242/243 que já recebe MJPEG no monitor e envia quadros à IA. Veja [docs/MCRP_V1.md](docs/MCRP_V1.md).

# Uai Sentinela

**1.0.243+243 (buildfix Android-APK-198):** a verificação preventiva passou, mas o `flutter analyze --fatal-infos --fatal-warnings` detectou três avisos na integração Minha Câmera: concatenação de rota HTTP, `if` sem chaves e import redundante. Corrigidos apenas estes detalhes, sem alteração no QR, MJPEG, comportamento da câmera remota ou IA local. Adicionados cinco testes Python de regressão e guardas estruturalmente verificáveis. O CI deve reconfirmar analyze, Flutter Test e APK.

**1.0.242+242 (integração Minha Câmera 1.4.35):** Uai Sentinela aceita o QR HTTP privado `/live/<token>` do Minha Câmera (IPv4 local, porta de transmissão informada pelo QR), recebe MJPEG contínuo por Wi-Fi/hotspot sem internet e envia JPEGs amostrados ao detector de IA do próprio Uai Sentinela. A visualização é desacoplada da análise para poupar bateria; em **Modo Monitor > Receber e analisar** há um seletor que desativa a inferência e mantém somente o vídeo. O Redmi A3 continua apenas transmitindo, sem alteração em seu aplicativo. Central multicâmera também verifica o endpoint de status do Minha Câmera, e o receptor pode ser selecionado nas telas de outros celulares já existentes. Em H.264, alterar codec para MJPEG no Minha Câmera antes de conectar. Testes Flutter/Android e condições reais de latência ainda precisam ser confirmados no CI/aparelho.


**1.0.241+241 (buildfix Android-APK-196):** o CI passou no `flutter analyze` e concluiu 499 testes Flutter, com uma falha de expectativa na telemetria (`553` isolado em vez de `553 m`). O mesmo caso também comparava a precisão `±8` sem sua unidade (`±8 m`); ambas as expectativas foram alinhadas ao `Text.rich` original para eliminar o erro atual e a próxima falha previsível. Acrescentados teste de widget em modo compacto, checagem preventiva e testes de regressão por mutação. Nenhum código de produção do mapa ou serviços foi alterado; novo CI ainda obrigatório.


**1.0.240+240 (buildfix Android-APK-195):** o CI aprovou `flutter analyze`, mas três expectativas de `flutter test` não correspondiam à saída visual existente: a telemetria usa `Text.rich` com valor e unidade juntos (`19.8 km/h`) e o HUD mostra `GPS · 92°`. Atualizadas apenas essas expectativas e acrescentado gate preventivo; componentes, GPS, rotas, serviços, callbacks e aparência inalterados. Flutter Test completo e APK aguardam reexecução no GitHub Actions.


**1.0.239+239 (buildfix Android-APK-194):** `super.key` adicionado aos dez construtores públicos dos widgets modulares do mapa; sem alterar lógica, layout ou callbacks. Corrige as dez mensagens `use_key_in_widget_constructors` que bloqueavam `flutter analyze --fatal-infos --fatal-warnings`. Novos contratos de regressão; compilação/testes Flutter pendentes de CI.

**1.0.238+238 (refatoração gradual, etapa 6):** controle visual de gravação no banner movido para `lib/widgets/map_navigation_record_control.dart`, preservando as ações de iniciar, pausar, retomar, encerrar e exportar GPX sem modificar o serviço ou cronômetro. Sete novos testes Flutter e contratos preventivos; validação Android depende do CI.

**1.0.237+237 (refatoração gradual, etapa 5):** células de métricas e pontos próximos da navegação reunidas em `lib/widgets/map_navigation_metrics.dart`. Textos, ícones, distâncias e estilos preservados; cálculos e dados continuam na tela principal. Sete testes Flutter e contratos preventivos novos. Flutter/Android ainda dependem de CI e dispositivo.

**1.0.236+236 (refatoração gradual, etapa 4):** seletor visual de alternativas de navegação extraído para `lib/widgets/map_route_alternatives_button.dart`, preservando comparação, índices e callbacks. Sem mudança de estado, serviços ou persistência. Corrigida a validação isolada mapa/rádio que continha um número de build incorreto; agora executada no gate preventivo. Testes Flutter adicionados e execução Flutter/Android pendente de CI.

**1.0.235+235 (refatoração gradual, etapa 3):** cartão de prévia de rotas extraído para `lib/widgets/map_route_preview_card.dart`, preservando a apresentação, alternativas e callbacks de rota. Nenhum serviço, controlador, schema ou gravação alterados. Testes estruturais e widgets novos; execução Flutter/Android pendente no CI.

**1.0.234+234 (refatoração gradual, etapa 2):** faixa de telemetria visual extraída para `lib/widgets/map_telemetry_strip.dart`. Mantidos os cinco cartões, indicação de GPS/clima desatualizado, callbacks e layouts; sem mudanças de lógica, serviços ou dados. Testes Flutter novos adicionados, ainda dependentes de SDK/CI.

**1.0.233+233 (refatoração gradual, etapa 1):** extração sem mudança intencional de aparência ou comportamento: indicadores passivos do HUD e conjunto visual de zoom agora vivem em `lib/widgets/map_status_indicators.dart` e `lib/widgets/map_zoom_controls.dart`. Eventos continuam sendo tratados pela tela de mapa. Testes de widgets e contratos de integração adicionados. Flutter analyze/test/build Android e aparelho real dependem do CI.

**1.0.232+232 (compatibilidade do Android APK #191):** o `flutter analyze` da versão anterior detectou uma condicional sem bloco na recuperação de rotas offline. Esta entrega coloca o retorno entre chaves, sem alterar o comportamento, e adiciona teste preventivo. A versão 1.0.231 havia passado na validação Python do projeto, mas não no Flutter Analyze, portanto testes Flutter e APK ainda precisam passar no CI. O teste manual das quatro versões 228 a 231 continua pendente antes da refatoração.

**1.0.231+231 (offline e autonomia):** o mapa diferencia local fora dos limites, nível de zoom além dos detalhes baixados e MBTiles sem limites conhecidos; corredores de trajeto deixam claro que o retângulo do arquivo não significa cobertura completa. O monitor de conectividade usa sondagens de 15 segundos conectado e 60 segundos desconectado; o fallback da navegação deixa de sondar a rede uma segunda vez enquanto offline, mas preserva a rota conhecida e a recuperação quando a conectividade voltar. Uso em modo avião, autonomia real, Flutter analyze/test e APK desta versão ainda precisam de validação no CI/aparelho. Os pacotes offline não fazem recálculo viário offline.

**1.0.230+230 (Bike, sensores ESP32 e rádio):** o monitor de pneus mantém o limite configurado do módulo que realmente mediu cada pneu, inclusive quando sensores de ESP32 diferentes são consolidados. O HUD diferencia métrica ausente de zero e não gera alerta para sensor de pressão inexistente. O rádio limita polls simultâneos e só marca uma URL como saudável se ela corresponder à reprodução confirmada. O padrão 30 PSI permanece como valor inicial editável, não recomendação universal. Meteorologia, catálogo de rádios, favoritos, recents, navegação e câmeras foram preservados. Flutter analyze/test/build e equipamento ESP32 real pendentes.

**1.0.229+229 (prévia de rotas e cicloviagem):** comparação de distâncias e tempos entre alternativas com fonte da estimativa explícita, sem supor relevo, segurança ou vias disponíveis. A prévia de bicicleta reutiliza o ritmo salvo e permite editá-lo sob demanda. Pontos de apoio agora são associados à projeção no segmento da rota, não apenas ao vértice mais próximo, e mostram distância em linha reta à geometria: não garante acesso por estrada ou serviço aberto. Salvamento de geometria e separação entre prévia/navegação mantidos. Flutter analyze/test/build pendentes do CI.

**1.0.228+228 (HUD contextual):** novo indicador compacto Explorar/Pedalar/Navegar/Gravar com controle de expandir/recolher instrumentos. A gravação continua independente da navegação e é identificada como REC enquanto ambas ocorrem. Atalhos de câmera, rádio e Bike aparecem somente durante uso ou aviso relevante; permanecem acessíveis nas configurações do mapa. O resumo de POIs e os controles de zoom deixam de ocupar o mapa desnecessariamente, mantendo busca, recentralização e créditos dos mapas acessíveis. Aprovação do Flutter/Android depende do GitHub Actions.

**1.0.227+227 (correção do Android APK #188):** ajuste de layout na ficha de pontos úteis, corrigindo estouros horizontais nos rótulos de origem e distância. Etiquetas quebram linhas sem perder conteúdo e botões se adaptam à largura e à escala de texto. O `flutter analyze` da 1.0.226 passou no CI #188; `flutter test` ainda precisa ser reexecutado após a correção. HUD geral permanece para versão posterior.


**1.0.226+226 (buildfix do Android APK #187):** três retornos condicionais agora utilizam blocos `if` no HUD e na classificação de destinos, eliminando os avisos `curly_braces_in_flow_control_structures` do `flutter analyze --fatal-infos` executado no CI. Esta versão preserva todas as funções da 1.0.225. A reorganização visual ampla do HUD fica para 1.0.227, para evitar misturar correção de compilação com refatoração.

A **1.0.225+225** diferencia local mapeado de serviço comprovadamente disponível, apresenta fonte e idade da consulta dos pontos próximos, melhora cache em falhas e reduz novas requisições a instâncias Overpass após HTTP 429/504. A distância é indicada em linha reta. Nesta etapa, o APK ainda depende do Flutter/CI e o primeiro teste manual cobre 1.0.223–1.0.225.

A **1.0.224+224** melhora a pesquisa de localidades: títulos OSM, relevância por nome, viés regional sem bloquear destinos remotos, deduplicação e grupos no mapa. A busca digitada consulta somente dados locais; Nominatim é acionado apenas ao confirmar. Versão preparada para validação no CI, sem APK local aprovado.

A **1.0.223+223** diferencia leituras atuais e antigas no HUD do mapa e nos painéis de GPS, altitude, rumo e meteorologia. O histórico é preservado e não deve ser confundido com o sinal em tempo real. A análise Flutter e o APK dependem de validação em CI.

A **1.0.222+222** fortalece a etapa de estabilização: valida destinos de imports locais, protege gates e metadata dos APKs do GitHub Actions com testes de mutação, executa checagens mesmo sem Secrets e adiciona regressão de leitura GPS com dois minutos. O APK, o `flutter analyze` e o `flutter test` ainda exigem execução real no CI.

A **1.0.221+221** resolve os diagnósticos do APK #185, restaurando `dart:ui.Path` nas miniaturas dos estilos de mapa, corrigindo os filtros do rádio, o histórico e os avisos de componentes não utilizados. O gerenciador offline, o plano de cicloviagem e as prévias de rota da versão 1.0.220 foram preservados. Flutter/Android ainda requerem validação em CI.

A **1.0.219+219** torna a descoberta de pontos úteis progressiva (até 5/10 km e raio configurado com alternativa Overpass), evita apagar resultados após falhas temporárias, mantém autocomplete local e histórico de destinos pesquisados. A rádio ganha aba Recentes persistente, filtros de estilo/idioma/bitrate, layout renovado, temporizador e ações distintas de minimizar e parar. Os diálogos vazios são menores. A compilação Android ainda precisa ser validada no CI.

A **1.0.218+218** corrige duas observações do `flutter analyze` do workflow Android APK #182, preservando prévia de rota, plano da cicloviagem e painel compacto. A geração do APK ainda precisa ser confirmada em CI.

A **1.0.217+217** torna a rota pré-visualizável antes de navegar, compacta o painel de instruções, permite salvar/reabrir a última geometria offline e planejar saída/pausas/chegada por dia. Roteamento de trajetos novos ainda depende da internet; não há estimativa automática confiável de vento, relevo ou serviços confirmados.

A 1.0.216+216 melhora a listagem automática de cidades e comunidades próximas no mapa, com consulta Overpass mais resiliente, atualização manual e cache recuperável. A 1.0.215+215 corrigiu incompatibilidades de análise estática do Flutter nas melhorias da 1.0.214. A versão anterior reorganizou o UaiSentinela Maps: proximidades e rota na mesma faixa, menus de modos/ferramentas dentro de Uai Sentinela, seleção de locais por toque longo, gravação junto às instruções e crédito OSM no rodapé esquerdo.


Aplicativo Flutter, inicialmente para Android, para monitoramento local por câmera do aparelho, câmera IP/RTSP ou outro celular na mesma rede. A detecção de objetos, regras, histórico, alertas e processamento de IA são executados localmente sempre que possível.

> 
A **1.0.216+216** corrige a lista vazia de cidades próximas, com atualização manual sem digitação e tratamento de indisponibilidade de servidores. A **1.0.215+215** corrigiu `invalid_constant` e `unnecessary_underscores` apontados pelo Android APK #179 no `map_monitoring_screen.dart`, preservando os controles e o comportamento das rotas. Análise/compilação completas ainda dependem do CI.

A **1.0.214+214** reorganiza a experiência no mapa sem alterar os serviços de GPS, roteamento ou captura. A tela deve ser validada em um Android real em retrato/paisagem, inclusive com rota minimizada/expandida e gravação ativa.

A **1.0.213+213** corrige o teste que interrompeu o workflow Android APK #176: o seletor de modos e um painel modal sem botao de retorno embutido. O teste agora simula o Voltar do Android, e tambem verifica o cancelamento ao tocar fora do painel. No #176, `flutter analyze` concluiu sem avisos, mas um dos 389 testes falhou; a etapa de compilacao Android nao foi executada. A interface e os modulos existentes nao foram reescritos. A nova versao requer validacao em Flutter/Android no CI.

A `1.0.211+211` abre no UaiSentinela Maps (papel normal), com botão **Modos** para Explorar, Pedalar, Navegar e Monitorar e menu de ferramentas para Histórico, Câmeras, UaiSentinela Bike e Ajustes. O modo é apenas visual, sem encerrar gravação, rota ou ativar câmeras; papéis dedicados de transmissão e monitor remoto continuam. Solicitações de câmera e rede local deixam de interromper a abertura normal do mapa. **Importante:** compilação e testes Flutter/Android devem ser confirmados em CI com SDK.

A **1.0.210+210** prioriza o **UaiSentinela Maps**: GPS sob demanda e diagnóstico de navegação sem coordenadas sensíveis. O clima deixa de iniciar telemetria ESP32 automaticamente. MBTiles raster funcionam sem internet após importação; cálculo de rotas Valhalla continua online. Câmeras, IA e Bike foram preservados.

A `1.0.208+208` resolve as duas observações `prefer_initializing_formals` que interromperam o `flutter analyze` no workflow Android APK #172. Os caches do catálogo e da saúde de rádio preservam o parâmetro `file:` e a persistência. Não é uma correção confirmada de travamento do VLC/RTSP; o diagnóstico RTSP introduzido na versão anterior permanece disponível.

Câmeras RTSP podem ativar **Compatibilidade (decodificação por software)** na edição. É uma alternativa de teste para drivers/codec; aumenta o consumo e não garante resolver crashes nativos.

A `1.0.207+207` registra antecipadamente as tentativas de abertura RTSP e informa a etapa de conexão e os encerramentos anteriores do Android no diagnóstico. O teste TCP só verifica a porta: não confirma vídeo, usuário, senha ou codec. Credenciais RTSP não são exportadas no log.

A `1.0.206+206` mostra o nome específico do que foi visto (cachorro, gato, moto, carro, ônibus...) na tela, no histórico, nas notificações e nas frases de alerta, e trata a pista de movimento com cor de pele como "Possível pessoa": confiança menor, sem status de evidência forte e confirmada em vários quadros antes de aparecer.

A `1.0.205+205` modernizou o rádio online (Media3/ExoPlayer, música tocando, playlists, cache do catálogo).

A `1.0.205+205` moderniza o rádio online: player Media3/ExoPlayer (mais formatos, HLS e playlists `.pls`/`.m3u`), música que está tocando, controles na tela de bloqueio, reconexão automática quando o sinal ou a rede mudam, servidores do catálogo descobertos por DNS, última busca salva para uso sem conexão e estações instáveis marcadas.

A `1.0.204+204` corrigiu a troca de estação no rádio online (a nova rádio não iniciava).

A `1.0.204+204` corrige a troca de estação no rádio online (a nova rádio não iniciava), reconecta automaticamente quando o stream cai e avisa quando a estação não responde.

A `1.0.203+203` impede que o aplicativo feche ao escolher o Google Maps sem chave e permite que cada pessoa informe a própria chave do Google Maps em **Configurações > Chave do Google Maps** (ou no painel de provedor do mapa). A chave fica criptografada no Android Keystore e nunca é enviada a terceiros além do próprio Google.

A `1.0.202+202` tornou o teste de persistência das configurações de mapa independente de plugins nativos, mantendo a integração opcional do Google Maps.

A `1.0.199+199` adiciona Google Maps como provedor opcional do módulo de mapas. O mapa atual continua sendo o padrão, com suporte a pontos, rotas, GPS e mapas offline. A chave Android é configurada por `MAPS_API_KEY` em `android/local.properties`.

## Estado atual

A `1.0.198+198` corrigiu a compilação Kotlin da telemetria de rede no Android, convertendo explicitamente o sentinela `TrafficStats.UNSUPPORTED` para `Long` antes de comparar com os contadores do UID. A coleta e o tratamento de métricas indisponíveis permanecem inalterados. Consulte `RELEASE-1.0.198.md`.

A `1.0.197+197` estabiliza o pipeline após a inclusão do monitor de uso de dados. O `DataUsageService` agora reutiliza defensivamente o agendador periódico, eliminando o aviso que fazia o `flutter analyze` encerrar o workflow. Consulte `RELEASE-1.0.197.md`.

A `1.0.196+196` unifica TTS e alertas personalizados em uma camada global tolerante a falhas, mantém a rádio tocando ao minimizar ou trocar de tela e adiciona medição de uso de dados pelo UID do aplicativo, detalhamento por recurso, viagem atual, economia e alertas configuráveis. Consulte `RELEASE-1.0.196.md`.

O Diagnóstico agora informa disponibilidade de TTS e player, AudioFocus, saída e volume de mídia, além de oferecer teste de áudio. O card **Uso de dados** abre a visão de sessão, dia, sete dias, mês, recebido/enviado, Wi-Fi, móvel e módulos. Os valores por módulo são contadores internos; o total usa o UID Android quando disponível.

A `1.0.194+194` corrige os cinco avisos de controle de fluxo encontrados pelo `flutter analyze` no build 155, que interrompiam a geração do APK. O mapa Bike, rádio online, ETA, seleção livre, alertas e a abertura protegida de Novidades permanecem preservados.

A `1.0.193+193` amplia o mapa Bike com modo foco, tela inteira, relógio/bateria, seleção livre, destinos salvos, ETA, velocidade ESP32/Hall com alternativa GPS, alertas por limite, notificação durante navegação, camada opcional OSM de vias/rios, vista topográfica, rádio online Android e painel central dos pneus. Preserva a abertura protegida das Novidades e o HUD compacto.

A `1.0.192+192` corrige os três problemas encontrados pelo `flutter analyze` no build 153: `compactHud` agora é calculado no mesmo escopo do `LayoutBuilder` em que o rodapé dockado é montado, e a asserção `!` redundante de `navigationTarget` foi removida. A navegação minimizada ao lado de **Gravar** permanece inalterada visualmente.

A `1.0.191+191` entrega a navegação minimizada encaixada ao lado do botão **Gravar** no rodapé do mapa, reduzindo a área ocupada sobre a rota. A implementação parte novamente da base íntegra `1.0.189`, preserva o seletor compacto de transporte, o HUD 3D, atalhos do mapa e demais widgets que o verificador preventivo exige.

A `1.0.189+189` estabiliza a abertura após atualização. `_StartupGate` decide somente onboarding e modo inicial; ESP32, sensores Bike e alertas passam a ser preparados depois do primeiro frame, sem bloquear a interface. As etapas obrigatórias e opcionais possuem limites de espera, a inicialização compartilhada de sensores evita concorrência duplicada e o TTS também tem limite próprio para não manter o carregamento preso indefinidamente.

A `1.0.188+188` aplica o visual de navegação do mockup ao mapa: cabeçalho escuro, mapa com cores mais vivas, cartões de instrumentos, próximos pontos e resumo da rota com ETA. A ficha de local aceita toque no nome, detalhes, parada e navegação. Subidas permanecem como `--` até existir um perfil real de elevação; os estilos de mapa e a origem dos pontos continuam configuráveis. A janela de novidades agora espera o fluxo inicial e só registra a versão após tocar **Entendi**.

A `1.0.187+187` estabiliza a validação de Novidades no pipeline de produção. Os testes da versão instalada agora usam `AppMetadata` como fonte de verdade, evitando expectativas antigas após cada incremento, sem alterar o comportamento de mapa, Bike/ESP32, IA ou funcionamento offline.

### Painéis de instrumentos do mapa — 1.0.185

- Os cinco cards mantêm a leitura compacta no mapa e abrem um painel inferior em retrato ou painel lateral em paisagem.
- Velocidade ganhou mostrador semicircular, média/máxima da sessão, distância, tempo, precisão e comparação do ritmo atual com a média.
- Altitude ganhou perfil gráfico das leituras reais, mínima, máxima, amplitude, tendência recente e filtro de precisão vertical muito ruim.
- GPS ganhou classificação local de qualidade baseada em precisão+idade, dados brutos, precisão de velocidade/heading/altitude e contador de leituras rejeitadas pelo filtro.
- Bússola ganhou rosa dinâmica, direção em graus, fonte ativa (sensor/GPS/rota), idade do sensor físico e troca direta entre Norte, Direção e Rota.
- Clima passou a guardar até 12 horas de previsão online com temperatura, chuva, vento, rajadas e código WMO; sensores ESP32 continuam tendo prioridade apenas nos campos fisicamente medidos.
- A leitura meteorológica para pedal usa limites locais transparentes para chuva, vento, rajadas, trovoadas e sensação térmica e deixa explícito que não substitui alertas oficiais.

### Busca do mapa + Bike/ESP32 — 1.0.184

- A pesquisa passa a sugerir cidades, comunidades e pontos conforme a digitação usando cache, histórico conhecido e dados offline; a consulta online continua somente após confirmação/envio.
- O mapa ganha botão Bike ao lado da lupa, refletindo estado normal, atenção, crítico e ESP32 sem dados.
- O painel Bike mostra os dois pneus ao mesmo tempo, limite configurado, conexão, módulo, última atualização, bateria e temperatura quando disponíveis.
- `BikePressureSafetyService` observa o mesmo `BikeSensorService` usado por ESP32/Monitoramento e confirma perda rápida por histórico temporal antes de alertar.
- Referência inicial: queda de 3 PSI ou 10% em até 10 segundos, confirmada por leituras subsequentes, com proteção contra repetição.
- O emulador ESP32 inclui pressão baixa, pressão crítica, queda rápida dianteira/traseira, desconexão e recuperação ao retornar para `Normal`.

### Navegação menos invasiva — 1.0.182
- O painel grande pode ser minimizado sem encerrar a navegação; o `X` continua exclusivo para parar a rota.
- Rotas alternativas aparecem como quinto item do painel e abrem comparação compacta de distância, tempo e diferença para a rota atual.
- Ao mover o mapa manualmente, o painel informa `Mapa livre · tocar para seguir` e oferece recentralização.
- `Locais próximos` resume até dois pontos úteis reais; durante uma navegação, o título muda para `Próximos na rota`.

### Próximos pontos e navegação contextual — 1.0.181
- Alterações de raio, categorias e busca ao redor/no caminho atualizam os pontos automaticamente; `Atualizar` permanece para forçar uma consulta.
- A engrenagem aberta por Próximos pontos retorna para a lista ao fechar, já com as novas configurações aplicadas.
- A pesquisa de destinos mostra `Navegar` em cada resultado; tocar no resultado apenas centraliza/inspeciona o local.
- Toque livre no mapa identifica POI/endereço quando possível e sempre preserva as coordenadas como fallback, com ações `Navegar`, `Adicionar parada` e `Fechar`.
- Paradas manuais entram como candidatos explícitos no planejamento da cicloviagem.
- POIs anunciados por voz permanecem lembrados durante a sessão/viagem, mesmo que saiam temporariamente da lista e reapareçam.
- Categorias usa grade compacta de 3 colunas em telas comuns e 4 em telas largas.

A `1.0.180+180` amplia o painel de navegação do mapa para leitura rápida durante a cicloviagem e corrige a validação de Novidades que interrompeu o build 139.

### Navegação visual ampliada — 1.0.180
- O banner pequeno foi substituído por um card maior, com ícone da próxima manobra e instrução principal em destaque.
- Distância restante, ETA, média usada no cálculo e progresso ficam em quatro blocos de leitura rápida.
- Uma barra de progresso maior mostra visualmente quanto da rota já foi concluído.
- Água, comida, descanso e parada aparecem em quatro indicadores inferiores usando somente POIs reais que já estejam carregados; sem dado conhecido, a distância aparece como `--`.
- O botão do plano por dias e o seletor de rotas alternativas continuam disponíveis sem poluir a instrução principal.
- O layout reserva mais espaço inferior para evitar colisão do novo card com PiPs e detalhes de pontos no mapa.

### Câmera do mapa em tela inteira — 1.0.178
- Um toque diretamente na imagem de um PiP expandido abre essa câmera sobre toda a área do mapa.
- Dois toques na visualização em tela inteira retornam imediatamente ao mapa.
- Um botão discreto de sair da tela inteira oferece a mesma ação para quem não quiser usar gesto.
- O menu do PiP continua oferecendo `Tamanho`, `Minimizar`, `Ocultar` e `Trocar fonte`; o antigo duplo toque para tamanho foi removido para evitar conflito com o novo gesto.
- A mesma fonte/controlador permanece ativa durante a troca de layout, evitando abrir uma segunda câmera física ou outro stream.

### Ritmo aprendido da Bike — 1.0.176
- Percursos Bike concluídos podem alimentar um histórico local quando passam pelos filtros de distância, duração, movimento e velocidade plausível.
- A média aprendida só fica disponível após histórico suficiente: pelo menos 3 percursos válidos, 20 km acumulados e 1h30 de movimento.
- A tela de planejamento permite escolher entre média manual e média aprendida; a opção manual permanece salva como fallback.
- O histórico pode ser apagado pelo usuário e mantém no máximo 20 amostras recentes.

### Planejamento inteligente de cicloviagem — 1.0.175
- Rotas Bike longas são divididas em dias conforme a média e o limite diário configurados.
- O planejador procura cidades, comunidades e campings reais próximos do ponto ideal de parada usando o índice salvo e, quando online, uma consulta consolidada ao OpenStreetMap.
- Quando não existe um local confiável perto do ponto ideal, a interface mostra `Parada aproximada na rota` e deixa explícito que não presume água, comida ou hospedagem.
- Um botão de calendário no banner da navegação abre o plano completo por dia.

### ETA personalizado da Bike — 1.0.174
- Ao iniciar uma rota de bicicleta, o usuário escolhe a velocidade média desejada e quantas horas pretende pedalar por dia.
- O Valhalla continua responsável pela geometria/vias, mas o tempo exibido para Bike passa a usar a média configurada.
- As preferências são lembradas e podem equilibrar o esforço entre os dias.

### Pesquisa de destinos — 1.0.173
- Nova lupa no mapa para buscar cidades, comunidades, endereços e pontos sem substituir `Locais próximos`.
- Sugestões cobrem uma área maior e usam localidades reais do OpenStreetMap com cache local.
- Offline, a busca consulta localidades cobertas pelos mapas baixados e todos os POIs dos pacotes offline existentes; downloads com limites geográficos tentam criar o índice de localidades em segundo plano.
- A pesquisa externa só é enviada quando o usuário confirma o texto; não há autocomplete remoto por tecla.

### Manutenção 1.0.172 — build 134
- Removida a variável local `recordedAt` que era criada em `MapNavigation3DView._syncCamera` e nunca utilizada.
- A alteração é estritamente de análise estática; câmera 3D, heading, zoom, pitch, rota e suavização mantêm a mesma lógica.
- O verificador passa a bloquear a reintrodução desse padrão específico.
- Como não há mudança visível nesta release técnica, a popup `Novidades da atualização` continua sem conteúdo inventado.


### Manutenção 1.0.171 — análise estática limpa
- Os parsers numéricos de `MapWeatherService` foram reescritos com variáveis finais explicitamente inicializadas, eliminando quatro `prefer_final_locals`.
- O renderer 3D deixou de importar `dart:math` sem uso e removeu o campo `_lastCameraPointAt`, que era apenas escrito e nunca lido.
- Nenhuma política de câmera, rota, clima, heading, ESP32 ou fallback foi alterada.
- Como não existe mudança visível nesta release técnica, a popup `Novidades da atualização` não é exibida nem inventa conteúdo; o registro completo permanece em `Sobre > Mudanças`.


### Reempacotamento 1.0.170 — build do clima/ESP32
- `MapWeatherService` agora importa explicitamente o modelo que declara `Esp32ConnectionState`, usado para aceitar somente telemetria `online`/`degraded` válida.
- A mudança elimina os erros `undefined_identifier` encontrados pelo `flutter analyze` do build 132 sem alterar a política de clima, sensores, mapa ou navegação.
- A popup de Novidades continua mostrando apenas as mudanças visíveis do mapa 3D, sem expor detalhes internos de build.


### Etapa final — Refinamento do mapa 3D — 1.0.169
- A câmera MapLibre usa perfis próprios para Bicicleta, Moto, Carro e A pé, combinando velocidade, próxima manobra e distância ao destino para ajustar zoom, pitch, suavização e área visível à frente.
- Centro e bearing são suavizados a partir de posições/headings reais, com dead-zone e limite de giro por atualização; sem fonte real de heading, o renderer preserva o último estado em vez de inventar direção.
- Gestos manuais continuam pausando o follow; `Centralizar` retoma explicitamente o acompanhamento.
- A rota ganhou espessura/contorno por tema, posição e destino mais legíveis e prioridade visual acima das extrusões de prédios.
- Prédios 3D agora só são instalados quando o próprio style declara `source` e `source-layer` compatíveis; não existe mais fallback fixo para `openmaptiles`.
- `maplibre 0.3.6` expõe Raster DEM/hillshade, mas não uma API Flutter pública segura para terrain 3D via `StyleController`/`MapOptions`; sem fonte DEM configurada, relevo real permanece desativado e documentado, sem simulação.
- O diagnóstico registra duração por estágio, style/provedor, fallback, PlatformView, pitch, zoom, bearing, modo/fonte de orientação, prédios, capacidade de terrain e motivo real do fallback 2D, sempre com sanitização de URLs/segredos.
- A popup `Novidades da atualização` contém somente `1.0.169+169` e aparece uma única vez por versão instalada; o histórico completo permanece em `Sobre > Mudanças`.

### Etapas 6 e 7 — HUD + Temas do mapa — 1.0.168
- O badge de locais não é mais recortado pelo botão e compacta contagens acima de 99 para `99+`.
- O dock lateral usa espaçamento uniforme, sombra reduzida e controles consistentes para câmera, 3D, áudio, zoom, centralizar e locais.
- `Locais próximos` ficou menor e separa quantidade, origem Online/Offline e carregamento.
- A navegação inferior foi condensada para duas linhas e barra fina de progresso, mantendo próxima manobra, distância, tempo restante e encerramento.
- A aparência do mapa é independente da camada base e oferece Padrão, Escuro, Alto contraste e Bike/Viagem.
- O MapLibre 3D usa style vetorial coerente com o tema; o 2D aplica tratamento de cor aos tiles sem usar uma camada preta. Satélite permanece sem filtro destrutivo.
- Rota, contorno, posição atual, destino e prédios 3D recebem paleta específica por tema para manter contraste.
- Modos Manual, Sistema e Dia/noite podem controlar a aparência; Dia/noite usa somente o horário local do aparelho.
- A popup `Novidades da atualização` contém somente `1.0.168+168`; o histórico completo permanece em `Sobre > Mudanças`.

### Etapas 4 e 5 — Transporte compacto + Configurações do mapa — 1.0.167
- Bicicleta, Moto, Carro e A pé ficam em uma única linha compacta com ícone, nome e seleção atual destacada.
- Perfis reais permanecem `bicycle`, `motorcycle`, `auto` e `pedestrian`; a última escolha continua persistida.
- Configurações do mapa foram agrupadas em Busca, Categorias, Alertas, Áudio, Mapas offline, Gravação de percurso e Navegação.
- Raio 5/10/20/50 km e Ao redor/No caminho usam controles compactos.
- As 11 categorias usam grade uniforme de 2 colunas em telas comuns e 3 colunas quando há espaço.
- Alertas preservam Ativar alertas, Falar aviso e Notificação Android, além da distância do primeiro aviso.
- A popup `Novidades da atualização` contém somente `1.0.167+167`; o histórico completo permanece em `Sobre > Mudanças`.

### Etapa 3 — Clima Inteligente — 1.0.166
- Novo mini-card de clima no topo do mapa, ao lado de Velocidade, Altitude, Bússola e GPS.
- Temperatura, umidade e pressão priorizam sensores ESP32 reais quando disponíveis; campos ausentes podem ser complementados pelo serviço online.
- Condição do céu, vento, chuva e probabilidade de precipitação nunca são inferidos apenas pela temperatura do ESP32.
- Popup central mostra somente dados disponíveis, a origem de cada grupo, atualização manual, estado de cache e horário da última leitura.
- Cache online de 15 minutos reduz consultas; dados com mais de 45 minutos são sinalizados como antigos.
- Voz do clima foi integrada ao sistema de áudio existente e ganhou controle próprio no popup rápido de áudio do mapa.
- Open-Meteo é a fonte online padrão, sem chave no modo gratuito; `OPEN_METEO_HOST` e `OPEN_METEO_API_KEY` permitem trocar para endpoint contratado sem embutir segredo no código.
- A popup `Novidades da atualização` contém somente a entrada `1.0.166+166`; o histórico completo permanece em `Sobre > Mudanças`.

### Ajuste 1.0.165 — compatibilidade do diagnóstico 3D
- O sanitizador do diagnóstico 3D usa `RegExp(..., caseSensitive: false)` em vez de modificador inline incompatível com o analisador Dart.
- URLs continuam sendo sanitizadas e parâmetros sensíveis continuam redigidos antes de telemetria/log.
- A telemetria superior compacta e todos os detalhes clicáveis da 1.0.164 permanecem preservados.
- A popup `Novidades da atualização` contém somente a entrada `1.0.165+165`; o histórico completo permanece em `Sobre > Mudanças`.

### Ajuste 1.0.164 — telemetria superior compacta e clicável
- Os quatro cards superiores viraram mini-cards de 42–48 px de altura, mantendo ícone e valor principal com menos ocupação vertical.
- Velocidade abre atual, média e máxima da sessão, fonte e precisão de velocidade quando o GPS fornece essa informação.
- Altitude abre altitude atual, precisão vertical, fonte e horário da última leitura; campos ausentes ficam como `--`/`Indisponível`.
- GPS abre status, precisão horizontal, latitude/longitude, velocidade GPS, heading GPS real quando disponível, altitude e última leitura.
- Contagem de satélites não é exibida porque a API atual usada pelo projeto não fornece esse dado de forma real.
- Bússola continua abrindo direção, graus, fonte e modo Norte/Direção/Rota, preservando integralmente a ETAPA 1.
- A popup `Novidades da atualização` contém somente a entrada `1.0.164+164`; o histórico completo permanece em `Sobre > Mudanças`.

### Ajuste 1.0.163 — estabilização 3D e orientação inteligente
- O renderer MapLibre 3D passa a ter timeout por estágio (PlatformView, style, rota, câmera e primeiro frame), em vez de um único limite global.
- Stadia pode cair para OpenFreeMap quando o style principal não concluir, mantendo o FlutterMap 2D como fallback final.
- O diagnóstico do 3D registra estágio, provider/style sanitizado, status de rede, fallback, duração e erro original sanitizado, sem gravar API keys.
- A orientação ganhou os modos Norte, Direção e Rota, com bússola Android nativa e seleção real entre sensor, GPS e geometria da rota.
- O card Bússola abre direção, graus, fonte e seletor dos três modos; gestos pausam follow e Centralizar restaura o acompanhamento.
- A popup `Novidades da atualização` contém somente a entrada `1.0.163+163`; o histórico completo permanece em `Sobre > Mudanças`.

### Ajuste 1.0.162 — áudio do mapa e câmera secundária

- O controle de `IA/Detecções` do mapa atua apenas no `MonitorController`, que é o pipeline real de IA e voz do monitoramento.
- `SecondaryCameraController` permanece dedicado à segunda visualização e não recebe métodos de voz que não fazem parte de seu contrato.
- `AlertDeliveryService` mantém o parâmetro público `respectGlobalVoice` com inicialização direta, eliminando o aviso `prefer_initializing_formals` sem alterar o comportamento do Route Explorer.
- A popup `Novidades da atualização` contém somente a entrada `1.0.162+162`; versões anteriores continuam disponíveis apenas em `Sobre > Mudanças`.
- A verificação preventiva rejeita retorno de chamadas de voz ao controlador secundário e também rejeita catálogo de Novidades com mais de uma versão.

### Ajuste 1.0.161 — Novidades da versão atual + API pública do MapLibre

- A popup automática `Novidades da atualização` deixa de acumular versões não visualizadas e passa a carregar somente a entrada correspondente à versão instalada atual.
- O catálogo embarcado da popup contém somente a release desta build; o histórico completo continua na tela `Sobre > Mudanças`.
- O diálogo não exibe mais contador de atualizações acumuladas, pois o conteúdo nunca mistura versões diferentes.
- `MapNavigation3DView` deixa de usar `StyleController.getLayerIds()`, documentado pelo MapLibre 0.3.6 como utilitário destinado a testes; a camada opcional de prédios usa estado interno e a API pública `addLayer()`.
- A navegação vetorial, câmera adaptativa, pausa por gesto, `Centralizar`, gate 2D → 3D, timeout e fallback 2D permanecem preservados.
- Testes e verificadores passam a rejeitar popup com mais de uma versão, conteúdo histórico, termos de bug/correção e retorno de `getLayerIds()` ao renderer de produção.

### Etapa 5 — evolução real do mapa 3D — 1.0.160

- Durante navegação online, o MapLibre usa estilo vetorial: Stadia Outdoors quando há chave configurada; sem chave, o renderer usa o estilo Liberty do OpenFreeMap.
- A câmera acompanha posição e direção e mantém o usuário mais abaixo na tela para ampliar a visão da via à frente; zoom e inclinação variam com velocidade e proximidade da próxima manobra.
- Ao mover o mapa 3D manualmente, o acompanhamento é pausado sem interromper GPS/rota; o botão `Centralizar` reaparece para retomar o follow.
- Prédios 3D são adicionados por extrusão quando o estilo/região expõe a camada vetorial compatível; ausência desses dados vira apenas aviso e não derruba a navegação.
- Sem rota, ao encerrar a navegação, em offline/MBTiles ou após falha/timeout do MapLibre, o mapa 2D continua sendo o renderer seguro.
- A transição 2D → 3D, timeout de 9 segundos, logs, telemetria, perfis Bicicleta/Moto/Carro/A pé, voz, POIs e gravação foram preservados.

### Etapa 4 — controle rápido de áudio — 1.0.159

- Um botão circular de áudio foi adicionado ao dock lateral do mapa e permanece acessível durante a navegação MapLibre 3D.
- O popup compacto controla separadamente Navegação, IA/Detecções e Pontos próximos; `Silenciar tudo` desativa os três canais sem abrir outra tela.
- A voz da Navegação ganhou preferência própria persistida em `map_view_settings.json`; os avisos de Pontos próximos continuam usando a preferência persistente do Route Explorer.
- Navegação e Pontos próximos não ficam mais subordinados à chave global de voz do monitoramento, permitindo combinações como Navegação ON, IA OFF e Pontos próximos ON.
- IA/Detecções preserva o controle de voz já existente do monitoramento, inclusive áudios personalizados, TTS e preferências individuais dos slots.
- O popup oferece acesso direto e discreto à tela completa `Áudios e voz`.

### Etapa 3 — cards superiores — 1.0.158

- Velocidade, altitude, bússola e precisão GPS mantêm quatro cards de mesma dimensão, sem aumentar `telemetryHeight`.
- Ícone e título formam um cabeçalho compacto; o valor principal ganhou tipografia maior e peso visual dominante.
- `km/h` e `m` usam tipografia menor que o valor para melhorar a hierarquia sem ocupar mais espaço.
- Altitude e precisão GPS indisponíveis aparecem como `--`, sem estimativas ou dados fabricados.
- O toque da bússola, orientação por rumo, rota, MapLibre 3D, fallback 2D, voz, POIs, offline e gravação foram preservados.

### Etapa 2 — seletor de veículo + Safe Area — 1.0.157

- Bicicleta, Moto, Carro e A pé são exibidos em quatro cartões praticamente quadrados, organizados em grade 2 × 2, com ícone grande, nome e check no perfil selecionado.
- O último perfil utilizado é salvo em `map_view_settings.json` e restaurado como seleção padrão na próxima navegação, inclusive após reiniciar o aplicativo.
- O bottom sheet usa `MediaQuery.viewPadding.bottom` para reservar a barra de navegação do Android, com margem adicional; o conteúdo também é rolável em telas muito baixas/paisagem para impedir corte.
- O estado visual não altera o contrato de `MapTravelMode`: `bicycle`, `motorcycle`, `auto` e `pedestrian` continuam sendo enviados ao roteamento conforme a escolha real.
- A estabilização 2D → 3D e o fallback MapLibre da etapa anterior foram preservados.

### Correção 1.0.156 — Android-APK-119

- Corrigido `undefined_getter` em `lib/widgets/map_navigation_3d_view.dart` durante `flutter analyze`.
- A causa era de escopo de extensão Dart: `MapTravelModeX` está em `map_travel_mode.dart`, e o import indireto por `map_navigation_target.dart` não disponibiliza extensões de forma transitiva.
- `map_navigation_3d_view.dart` agora importa explicitamente `map_travel_mode.dart` antes de usar `travelMode.storageValue`.
- A correção é restrita ao build/analyzer e ao diagnóstico do 3D; transição segura, timeout, fallback 2D, rota, recálculo, GPS, voz, POIs, gravação e offline foram preservados.

### Correção 1.0.155 — estabilidade do renderer 3D

- O mapa 2D não é mais removido assim que a navegação 3D é solicitada; ele funciona como camada segura durante toda a inicialização do MapLibre.
- A transição 2D → 3D usa opacidade animada e só começa depois que mapa, estilo, geometria da rota, câmera e primeiro estado ocioso do renderer estão prontos.
- O estilo MapLibre ganhou uma camada de fundo clara para evitar um quadro preto enquanto tiles raster ainda estão sendo carregados.
- Falhas de criação, estilo, desenho/atualização da rota, câmera e timeout acionam fallback automático 3D → 2D e são registradas no `ErrorLogService` e na telemetria interna.
- No Android, o renderer declara explicitamente Texture Layer Hybrid Composition com fallback de Hybrid Composition, mantendo a composição apropriada para a transição sobre o `FlutterMap`.
- Em modo offline ou sem rede, o MapLibre não é solicitado; o mapa 2D/MBTiles continua sendo o renderer automático.
- Bicicleta, Moto, Carro e A pé continuam alterando o perfil real de roteamento, sem regressão para `bicycle`.

### Correção 1.0.154 — Android-APK-117

- O workflow chegava ao build release, mas o Gradle parava ao avaliar `maplibre_android-0.3.6/android/build.gradle.kts`.
- Causa: o pacote aplica `org.jlleitschuh.gradle.ktlint` sem versão; fora do repositório original do plugin, o Gradle não tinha como resolver essa dependência de build.
- `android/settings.gradle.kts` agora define `org.jlleitschuh.gradle.ktlint` `14.2.0` em `pluginManagement`, mantendo `gradlePluginPortal()` como repositório.
- Nenhuma lógica de mapa, rota, câmera, POI, voz ou fallback offline foi modificada.

### Correção 1.0.153 — Android-APK-116

- Corrigidos os cinco avisos `unnecessary_non_null_assertion` apontados pelo `flutter analyze` em `map_monitoring_screen.dart`.
- O destino já estava promovido para não nulo pelo fluxo `navigation3dActive`; os operadores `!` redundantes foram removidos.
- Nenhuma regra de rota, MapLibre, modos de transporte, POIs, câmera ou fallback offline foi alterada.

### Evolução 1.0.152 — primeira etapa da navegação 3D

- `Navegar` agora abre um seletor de modo de transporte com Bicicleta, Moto, Carro e A pé, lembrando a escolha durante a sessão.
- `MapNavigationTarget` persiste o modo selecionado e restaura destinos antigos como bicicleta para manter compatibilidade.
- O serviço de rota passa a enviar `bicycle`, `motorcycle`, `auto` ou `pedestrian` ao Valhalla, sem perder alternativas, manobras, voz e recálculo existentes.
- Rotas online carregadas entram automaticamente no `MapNavigation3DView`, baseado em MapLibre, com perspectiva de navegação, rotação por rumo, linha de rota, posição e destino.
- Um controle permite alternar 3D/2D durante a rota. Em modo offline ou sem rede, o mapa continua no renderer 2D/MBTiles atual.
- Essa entrega iniciou a perspectiva de navegação 3D; a evolução vetorial e prédios extrudados foi concluída posteriormente na 1.0.160.

### Correção 1.0.151 — Android-APK-114

- Corrigido o único aviso encontrado pelo `flutter analyze`: `_offlineTileError` era atualizado, mas nunca consumido.
- O estado morto foi removido para não bloquear o workflow, que trata avisos do analyzer como falha.
- Exceções ao abrir pacotes MBTiles continuam registradas no log técnico com o identificador do pacote.
- Nenhuma regra de navegação, POIs, rotação, camadas ou mapas offline foi alterada.

### Evolução 1.0.150 — HUD do mapa e rotação manual

- O topo do mapa passa a usar engrenagem à esquerda, `Perto/Região/Rota` ao centro e camadas à direita, deixando as funções principais visíveis sem depender do menu de três pontos.
- `Locais próximos` ganha um card próprio e o marcador lateral abre diretamente a lista de POIs; o antigo menu geral não mistura mais pontos próximos com configurações.
- O atalho da câmera fica logo abaixo do card de locais próximos e abre o gerenciador ou restaura os PiPs quando eles estão ocultos.
- Velocidade, altitude, bússola e GPS usam quatro cards uniformes; a bússola mostra o rumo e alterna entre norte fixo e acompanhamento da direção.
- O mapa aceita novamente rotação manual por gesto; ao girar durante acompanhamento, o follow é liberado para não sobrescrever a interação do usuário.
- POIs individuais abrem um card compacto com `Detalhes` e `Navegar`; o painel completo continua disponível e ajusta sua altura inicial ao volume real de informações.
- `Gravar` fica ancorado no canto inferior direito e o crédito do mapa retorna ao canto inferior esquerdo quando não há banners sobrepostos.

### Evolução 1.0.149 — consolidação mapa + Bike

- `MapBikeConsolidationPolicy` centraliza regras de integração entre navegação, Modo Bike, TTC/IA e cobertura de POIs offline sem duplicar detecção ou roteamento.
- O mini mapa no modo automático permanece disponível durante uma navegação ativa, mesmo se a bicicleta estiver temporariamente parada.
- O overlay de aproximação só usa TTC recente e é ocultado quando a IA está desligada, aguardando/sem frames, a câmera está indisponível, a conexão caiu ou existe erro de IA.
- Ao encerrar a navegação fora da tela do mapa, rota local, alternativas, fallback, progresso e estado de recálculo são limpos juntos, evitando geometria antiga no retorno.
- O fallback de POIs offline deixa de escolher um pacote distante só por ser o mais próximo entre os salvos; a cobertura passa a respeitar o raio do pacote com margem controlada.
- Categorias de POI desativadas deixam de aparecer imediatamente nas listas e marcadores, sem precisar aguardar uma nova consulta.

### Evolução 1.0.148 — desempenho e estabilidade

A `1.0.148+148` reduz trabalho repetido no bloco mapa + Bike: GPS menos ruidoso, POIs sem rebuild por amostra, cooldown para buscas automáticas e deduplicação dos estados de câmera remota. Navegação, alertas, IA e TTC mantêm a mesma lógica funcional.

### Correção 1.0.147 — Android-APK-110

- `MapNavigationVoicePolicy` captura o marco selecionado em uma variável não nula antes do filtro, removendo o erro `int?` → `num` apontado pelo analyzer.
- O módulo `map_monitoring_offline_support.dart` passa a solicitar atualizações de UI por um método do próprio `State`, em vez de chamar o método protegido `setState` diretamente pela extension.
- Removidos a asserção `!` redundante do provider offline e o aviso de inicialização do catálogo de Novidades, sem mudança funcional.

### Evolução 1.0.146 — offline aprimorado + revisão visual do mapa

- `MapConnectivityService` acompanha a conectividade somente enquanto o mapa está em uso e diferencia online/offline sem depender de um booleano da interface.
- Ao perder a rede durante uma navegação, a geometria viária já carregada é preservada; se nunca houve rota viária, o app informa claramente que está mostrando apenas a direção ao destino.
- A recuperação é automática: ao detectar internet novamente, o Uai Sentinela atualiza POIs online e tenta obter/recalcular a rota sem exigir reiniciar a navegação.
- `RouteExplorerService` seleciona imediatamente o melhor pacote offline para a posição atual, recalcula distâncias localmente e evita insistir em consultas online quando a conexão já está marcada como indisponível.
- O seletor de camada passa a mostrar `Sem internet`, `Offline automático` ou `Reconectando rota`, sem criar uma barra adicional cobrindo o mapa.
- Controles laterais, margens, zoom, filtros rápidos, banner de navegação e barra de percurso foram compactados; PiPs recebem limite menor durante navegação, com reservas ajustadas em retrato e paisagem.

### Evolução 1.0.145 — POIs + navegação por voz

- Alertas de POIs respeitam as categorias selecionadas no momento do aviso, a distância configurada e a direção do deslocamento.
- O mesmo fluxo funciona para resultados online e pacotes offline; um intervalo global de 1 minuto impede rajadas de alertas quando vários locais estão próximos.
- Quando um POI só é descoberto já perto, marcos maiores já ultrapassados são consumidos para evitar avisos atrasados/repetidos.
- `MapNavigationVoicePolicy` anuncia a próxima manobra nos marcos de 1 km, 500 m, 200 m e 80 m, com distância arredondada para fala natural.
- Saída confirmada da rota, recálculo, rota recalculada e chegada têm anúncios próprios; chegada é falada uma única vez.
- `MapVoiceService` reutiliza `AlertVoiceService` e as preferências globais de voz/TTS, e também coordena os avisos falados de POIs para não criar outro sistema paralelo.

### Evolução 1.0.144 — estados da IA nos PiPs

- `MonitorAiStatusResolver` centraliza a prioridade dos estados e impede `Analisando` quando a IA não está habilitada.
- O PiP que reutiliza o Monitor lê detector, processamento, fonte e último frame do `MonitorController`; nenhum detector adicional é instanciado.
- `IA ativa`, `IA desligada`, `Aguardando frames`, `Sem frames`, `Analisando` e `Possível erro da IA` ficam explícitos em um chip compacto.
- Falha de câmera local aparece como `Câmera indisponível`; RTSP, celular remoto e ESP32 distinguem `Conexão perdida`.
- Câmeras secundárias e fontes abertas apenas pelo mapa permanecem somente visuais e exibem `IA desligada` quando a fonte está normal.
- O estado da IA convive com o indicador de aproximação/TTC dentro do PiP sem ocupar a área do mapa.

### Evolução 1.0.143 — aproximação de veículos + novidades da atualização

- O mapa reutiliza `MonitorController.bikeApproachStatus`; não existe um segundo estimador nem uma segunda inferência para o PiP.
- O PiP analisado distingue veículo detectado sem aproximação, aproximação em observação, risco alto e risco crítico, incluindo TTC quando disponível.
- A informação fica em uma faixa compacta dentro do PiP e não altera as reservas de HUD, rota ou cards de navegação.
- Câmeras abertas apenas pelo mapa não recebem o indicador de risco, evitando atribuir IA a uma fonte que não está sendo analisada pelo Monitor.
- `UpdateNewsService` compara a versão realmente instalada no Android, persiste `version+build` localmente e reúne versões não vistas quando o usuário pula atualizações.
- `UpdateNewsHost` libera a abertura do app mesmo se leitura/persistência das novidades falhar.

### Buildfix 1.0.142 — Android-APK-107

- `flutter analyze` voltou a passar sem avisos e o workflow chegou à suíte de testes.
- A falha permaneceu isolada em `map_poi_details_sheet_test.dart`: uma rolagem fixa podia apenas expandir o `DraggableScrollableSheet`, sem alcançar a seção de comodidades.
- O teste agora usa `scrollUntilVisible` no `Scrollable` do painel e continua até `Água potável` realmente entrar na árvore renderizada.
- Nenhuma lógica de produção do mapa, painel de POI ou PiPs foi alterada neste buildfix.

### Buildfix 1.0.141 — Android-APK-106

- `flutter analyze` do build 106 passou sem avisos; a falha ficou isolada em `map_poi_details_sheet_test.dart`.
- O teste agora rola o `ListView` antes de validar a comodidade `Água potável`, respeitando a construção lazy de conteúdo fora da dobra.
- Nenhuma lógica de produção do painel de POI ou dos PiPs foi alterada neste buildfix.

### Evolução 1.0.140 — PiP de câmera mais inteligente

- O estado global de exibição das câmeras sobre o mapa passa a ser persistido junto do layout dos PiPs.
- Quando todas as câmeras estiverem ocultas, o mapa mostra um atalho compacto **Mostrar câmera** sem exigir abrir o menu de opções.
- Durante navegação ativa, PiPs grandes recebem redução temporária de escala para preservar instruções, rota e área útil do mapa; o tamanho salvo volta automaticamente ao encerrar a navegação.
- Ao arrastar e soltar um PiP, o encaixe considera a outra câmera e evita deixar as duas no mesmo canto; em retrato separa verticalmente e em paisagem separa lateralmente.
- O gerenciador continua permitindo trocar fonte, minimizar, ocultar, alterar tamanho e restaurar o layout, agora sincronizando também a visibilidade global.

### Evolução 1.0.139 — painel completo do local

- Tocar em um marcador individual abre o painel completo; o componente foi extraído da tela principal para `MapPoiDetailsSheet`, reduzindo acoplamento no mapa.
- Cabeçalho resume nome, categoria, distância e origem online/offline.
- Endereço, horário, telefone, site e operador/marca são exibidos em uma área estruturada quando disponíveis.
- Endereço, telefone, site e coordenadas têm cópia rápida para a área de transferência.
- Comodidades aparecem em chips e as coordenadas permanecem disponíveis mesmo quando a origem não fornece outros dados.
- A ação principal é `Ir até lá`; `Mostrar no mapa` permanece como ação secundária.

### Evolução 1.0.138 — POIs enriquecidos + natureza/cicloviagem

- POIs preservam endereço, horário, telefone, site, operador/marca e comodidades quando publicados na base consultada.
- `RouteExplorerPoiCatalog` centraliza classificação e metadados sem aumentar a responsabilidade da tela do mapa.
- Novas categorias: Camping, Mirantes, Cachoeiras e Mercados/Suprimentos; Oficinas seguem incluindo suporte para bicicleta.
- Filtros rápidos `Natureza` e `Bike/viagem` ajudam a separar pontos úteis durante deslocamentos.
- Pacotes offline guardam os novos campos e continuam recalculando distância localmente.
- Migração do catálogo habilita as novas categorias para quem atualizar da versão anterior, sem limpar dados.
- Seleção equilibrada impede que categorias muito numerosas eliminem totalmente POIs de viagem/natureza da lista limitada.

### Evolução 1.0.137 — rotas alternativas

- `MapCyclingRouteService` solicita até duas alternativas além da rota principal e remove respostas duplicadas.
- Todas as opções disponíveis aparecem sobre o mapa; alternativas ficam secundárias e a rota escolhida permanece em destaque.
- O banner de navegação mostra qual rota está ativa e oferece um seletor com distância e duração de cada opção.
- Ao trocar de rota, instruções, progresso e detecção de desvio passam imediatamente a usar a nova geometria.
- Recálculo automático continua protegido por confirmação de desvio e cooldown, retornando um novo conjunto de opções quando disponível.

### Evolução 1.0.136 — navegação guiada + recálculo automático

- O roteador passa a solicitar instruções em português e importar as manobras retornadas junto da geometria da rota.
- O HUD mostra instrução atual, próxima manobra, distância até a próxima ação, distância/tempo restantes e progresso percentual.
- `MapNavigationGuidance` calcula progresso e distância até a geometria sem chamadas de rede.
- Desvio só dispara recálculo após duas leituras consecutivas fora da rota; há cooldown de 45 s para evitar chamadas repetidas.
- Rota restaurada ao reabrir a tela volta a ser consultada para recuperar geometria e instruções.
- O fallback por direção direta continua disponível quando o serviço de rota não responde.

### Refinamento 1.0.133 — mapa mais limpo em uso real

- POIs usam clustering por proximidade, limite de densidade por zoom e prioridade para combustível, saúde, comida e água; rios/pontes deixam de dominar a visão regional.
- Marcadores recebem cores e ícones por categoria; tocar em um cluster aproxima o mapa e o POI selecionado permanece sempre individual.
- HUD superior prioriza velocidade, GPS e altitude; distância/tempo saem do topo e aparecem na barra compacta de gravação quando o percurso está ativo.
- Coluna lateral fica reduzida a zoom, seguir posição e Opções; camadas, orientação e câmeras continuam acessíveis pelo menu rápido e pelo chip de camada.
- Barra de percurso passa a ocupar menos mapa: `Gravar` quando inativa e, durante a gravação, mostra pausa, tempo, distância e encerrar.
- PiPs minimizados viram bolhas, duplo toque alterna tamanho, a segunda câmera ganha posição automática e fontes abertas pelo mapa podem trocar entre câmera 1 e 2.
- Scrims transparentes mantêm status/navigation bar legíveis sobre mapas claros; o card do POI é ocultado quando o mesmo ponto já está representado pela navegação.

### Correção 1.0.132 — Android-APK-99

- Corrigidos dois erros `undefined_class` em `MapMonitoringScreen`: o modelo `OfflinePoiPackage` existia, mas seu arquivo não estava importado na tela.
- Removido `package:flutter/foundation.dart` redundante de `MapRouteService`, eliminando o `unnecessary_import` reportado pelo analyzer.
- A verificação preventiva agora cobre ambos os casos para evitar regressão do buildfix.

### Evolução 1.0.131 — UX final + revisão do mapa

- HUD do mapa fica responsivo em telas estreitas e paisagem: telemetria/atalhos compactam sem esconder velocidade, distância, rumo e acompanhamento;
- zoom +/− vira um único cluster fixo e o acesso a camadas permanece no chip superior, removendo um controle duplicado da lateral;
- PiPs passam a respeitar zonas seguras acima do HUD e acima de percurso/navegação/POI, evitando cobrir controles e cards importantes;
- corrigida a normalização da posição persistida dos PiPs, que antes ignorava as margens mínimas e podia deslocar as janelas ao reabrir;
- ações da câmera foram condensadas em um menu único para manter PiPs pequenos utilizáveis; gerenciador ganhou restauração de posição/tamanho;
- card de POI fica mais compacto em telas estreitas e continua acessível por toque no próprio texto; atribuição do mapa sobe automaticamente quando há cards inferiores;
- tela de localização indisponível abandona AppBar grande e preserva o padrão de controles flutuantes;
- atualização de pacote offline passa a consultar a internet diretamente e preserva o pacote salvo se a atualização falhar, em vez de regravar silenciosamente os dados antigos;
- revisão final inclui `MapUxPolicy` e testes de HUD, zonas seguras e normalização de posição.

A `1.0.130+130` fecha os blocos de câmeras sobre o mapa e desempenho para uso prolongado, unificando Home/Monitor na mesma experiência de mapa e reduzindo trabalho contínuo de câmera, GPS, POIs e desenho de percurso.

### Evolução 1.0.130 — câmeras no mapa + desempenho

- o mapa passa a gerenciar até dois PiPs próprios e também reutiliza as visualizações já abertas pelo Monitor, sem duplicar o pipeline de IA;
- seletor de fonte disponível dentro do mapa para traseira/local, frontal, RTSP, celular remoto, ESP32 e fontes cadastradas na Central multicâmera;
- cada PiP pode trocar fonte, minimizar, ocultar, alternar tamanho e encaixar no canto mais próximo; posição, tamanho e estado visual ficam persistidos;
- fontes abertas exclusivamente pelo mapa são suspensas quando minimizadas, ocultas ou quando o app vai para background e retomadas somente quando necessário;
- Home e Monitor continuam abrindo `MapMonitoringScreen`, mas agora a Home não depende de câmera previamente injetada para usar os PiPs;
- `MapRouteService` deixa de notificar a árvore inteira a cada segundo apenas pelo cronômetro; o tempo fica em um widget isolado;
- GPS contínuo passa a usar contagem de consumidores e pode ser liberado quando nenhuma tela precisa dele e não há gravação/navegação ativa;
- `RouteExplorerService` ignora notificações sem nova posição GPS e percursos longos são reduzidos apenas para renderização, preservando os dados completos para GPX/histórico;
- adicionados testes do layout persistente dos PiPs e verificações preventivas da integração de câmera/desempenho.

A `1.0.129+129` fecha dois blocos do redesign do mapa: camadas/tipos de mapa com controles reorganizados e Próximos pontos com pacotes offline regionais, card compacto de seleção e atualização automática durante o deslocamento.

### Evolução 1.0.129 — camadas + POIs offline por região

- modos **Padrão**, **Bike/Viagem**, **Terreno**, **Topográfico** e **Satélite**; OSM continua sendo a base gratuita, Bike usa Outdoors quando a chave Stadia já existente está disponível e Topográfico usa OpenTopoMap com atribuição;
- Terreno e Satélite usam a infraestrutura configurável da Stadia e ficam indisponíveis sem chave, sem criar dependência paga obrigatória;
- controles permanentes foram reduzidos e funções secundárias passaram ao menu **Opções**;
- Próximos pontos ganhou card compacto persistente no mapa, destaque do marcador, detalhes e **Navegar até**;
- dados offline de POI agora são pacotes independentes com nome, área coberta, data, raio e quantidade de pontos; o formato legado de lista única migra automaticamente para **Lista offline antiga**;
- atualização automática de POIs deixa de depender da gravação de percurso e considera deslocamento, tempo em movimento, mudança relevante de direção e aproximação da borda da região pesquisada;
- adicionados testes para modos de mapa e serialização/bounds dos pacotes de POI offline.

A `1.0.128+128` é um buildfix do mapa para o workflow Android: corrige o Material Icon inválido identificado pelo `flutter analyze` do Android-APK-95, sem alterar o comportamento funcional da visão à frente introduzida na 1.0.127.

### Correção 1.0.128 — Android-APK-95

- Corrigido `Icons.offline_map_rounded`, que não existe no Flutter 3.44.9 e interrompia `flutter analyze` com `undefined_getter` e `const_with_non_constant_argument`.
- O botão **Mapas offline** usa `Icons.download_for_offline_outlined`, já utilizado em outros pontos da mesma tela e reconhecido pelo SDK do workflow.
- `tool/verify_project.sh` passa a rejeitar o identificador inválido para evitar regressão antes do próximo build.
- Nenhum fluxo de GPS, percurso, orientação, POIs ou câmeras foi removido nesta correção.

### Evolução 1.0.127 — visão à frente e orientação do mapa

- Ao acompanhar o GPS, o usuário deixa de ficar cravado no centro: `MapController.move(offset:)` o posiciona mais abaixo da tela para ampliar a estrada visível à frente sem alterar a coordenada real.
- O zoom de acompanhamento padrão abre mais contexto (`14.7`) e o modo **Região** usa `12.2`; zoom manual continua possível sem desligar automaticamente o acompanhamento.
- Novo controle alterna **Norte fixo** e **Acompanhar direção**. O modo por direção gira a câmera no sentido oposto ao heading para manter o deslocamento apontando para o topo.
- A rotação por heading só é atualizada acima de 3 km/h e com mudança angular relevante, reduzindo tremedeira quando a bike está parada ou o rumo oscila poucos graus.
- Gestos de rotação manual ficam desativados; a orientação é explícita e previsível pelos dois modos do mapa.
- Atalhos flutuantes **Perto / Região / Rota** permitem trocar o enquadramento rapidamente. **Rota** ajusta a câmera para conter percurso gravado, posição atual e destino ativo quando disponíveis.
- Orientação e preset de acompanhamento ficam persistidos em `map_view_settings.json` para manter a preferência entre aberturas.
- POIs, início/fim e destino são contrarrotacionados para permanecerem legíveis; o marcador do usuário gira junto com o mapa e mantém a seta coerente com o heading.
- Corrigido trabalho desnecessário: ticks do cronômetro do percurso não recentralizam mais a câmera quando não chegou uma nova posição GPS.
- Posições iniciais dos PiPs foram deslocadas para não cobrir os novos atalhos de visão.
- Adicionado `MapViewPolicy` com testes de zoom, rotação, dead-zone angular e deslocamento visual.

### Evolução 1.0.126 — GPS confiável, percurso e destino separados

- Novo `MapGpsFilter` valida coordenadas, precisão, ordem temporal, velocidade reportada e deslocamento plausível antes de atualizar a posição usada pelo mapa.
- Leituras com precisão pior que 60 m são descartadas; a gravação do percurso exige até 35 m, evitando que GPS fraco infle a distância.
- Posição, velocidade baixa e rumo recebem suavização; rumo cruza 0/360 pelo caminho curto e, quando necessário, pode ser derivado do deslocamento aceito.
- Jitter pequeno deixa de entrar no percurso: o limiar mínimo cresce conforme a incerteza das duas leituras, além da proteção já existente para saltos >250 m.
- `MapRouteService` passa a expor **gravação** explicitamente (`startRecording`, pausar/retomar/encerrar), mantendo wrappers antigos para compatibilidade.
- A interface troca **Iniciar rota** por **Gravar percurso** e diferencia a sessão registrada da nova ação **Navegar até**.
- POIs podem virar um `MapNavigationTarget` persistente; o mapa mostra destino, distância e rumo direto sem fingir que isso é navegação curva-a-curva.
- Ao encerrar, o fim do percurso usa o último ponto realmente gravado, e não uma posição atual possivelmente inadequada para a trilha.
- Se o processo for recriado durante uma gravação, o tempo sem coleta é tratado como interrupção e o próximo ponto abre novo segmento, evitando tempo/distância artificiais.
- Persistência sobe para schema 3 mantendo leitura de `tracking` legado, e novos testes cobrem filtros, limiares, suavização de rumo e serialização do destino.

### Evolução 1.0.125 — mapa em tela cheia e percurso integrado

- O mapa completo ocupa praticamente toda a tela, sem AppBar fixa; o conteúdo continua atrás das áreas do sistema e somente os controles respeitam notch/status/navigation bar.
- Voltar, zoom +/−, seguir GPS, Próximos pontos, câmeras, mapas offline e configurações viram controles flutuantes; em paisagem a coluna se transforma em uma faixa horizontal para não perder botões.
- A visualização padrão abre um pouco mais ampla (zoom 15) e mantém zoom manual fixo, navegação livre e retorno rápido ao acompanhamento da posição.
- **Próximos pontos** é integrado ao mapa: resultados Online/Offline aparecem como marcadores clicáveis, com filtros Todos/Postos/Comida/Saúde/Água/Outros, distância e detalhes.
- Tocar em um ponto na lista do Monitor agora abre o mapa completo já centralizado naquele local.
- A busca inicial é executada ao abrir o mapa e, em rota ativa com modo **No caminho**, é renovada automaticamente após 1,5 km ou 5 minutos; se a rede falhar, a lista offline permanece como fallback.
- O limite visual da busca foi ampliado de 12 para 36 resultados para dar mais contexto em viagem sem transformar a tela em catálogo infinito.
- A barra de percurso foi compactada e mantém iniciar/encerrar, pausar/continuar e exportar GPX sem roubar a largura inteira do mapa.
- Saltos de GPS acima de 250 m passam a iniciar um novo segmento, evitando linhas artificiais atravessando o mapa e sem somar o salto na distância.
- Uma ou duas câmeras continuam móveis sobre o mapa; a posição inicial deixa livre a coluna de controles e se adapta a retrato/paisagem.
- Configurações de raio, categorias, busca no caminho, voz/notificação, distância de alerta, mapas offline e exportação GPX ficam acessíveis sem sair do mapa.
- Foram adicionadas verificações/testes de regressão para política de rota e atualização automática de pontos.

### Evolução 1.0.124 — estado individual dos sensores ESP32

- O card de cada módulo ganha a seção **Sensores e recursos**, em vez de misturar capacidades e valores em chips genéricos.
- Cada item pode aparecer como **Lendo agora**, **Detectado**, **Aguardando leitura**, **Módulo offline** ou **Detectado · não configurado**.
- Temperatura, Hall, pneus, bateria do módulo e energia exibem o último valor recebido na própria linha do recurso.
- Firmware legado continua útil: velocidade, pressão, temperatura, bateria e energia são inferidos pela telemetria mesmo quando o ESP32 não publica `capabilities`.
- Se o firmware anunciar um sensor novo que não foi marcado no wizard, ele aparece automaticamente e oferece atalho para revisar o cadastro.
- Wi‑Fi, endpoint, uptime, sequência e reconexão ficam separados em **Conexão**, reduzindo confusão entre rede e sensores físicos.
- Adicionados testes de regressão para os cinco estados e para inferência de capacidades em firmware legado.

### Evolução 1.0.123 — energia, bateria e solar no ESP32

- Nova capacidade **Energia** separa a alimentação do próprio ESP32 da bateria principal monitorada.
- O wizard permite escolher alimentação do módulo por detecção automática, power bank USB, tomada/fonte USB, bateria do sistema ou outra fonte.
- A bateria principal pode ser **Chumbo-ácido**, **LiFePO₄**, outra química ou simplesmente inexistente durante testes de bancada.
- O cadastro prepara medição por firmware, divisor de tensão, **INA219**, **INA226** ou BMS com telemetria; INA226 fica indicado como opção recomendada para instalação definitiva.
- Tensão nominal, capacidade em Ah, níveis de aviso/crítico e monitoramento da entrada solar passam a fazer parte do perfil persistente do módulo.
- O protocolo `/config` passa a enviar o bloco `energy`, enquanto a telemetria aceita bateria principal, corrente, potência, temperatura da bateria, fonte de alimentação, modelo do monitor e dados solares.
- A tela ESP32 diferencia **bateria do módulo** de **bateria principal** e mostra A/W/solar quando o firmware fornecer esses dados.
- O diagnóstico exportado inclui configuração e runtime de energia sem exigir que uma bateria física esteja conectada.
- A integração é compatível com módulos antigos: os novos campos são opcionais e não alteram câmera, Hall, pneus ou temperatura.

### Evolução 1.0.122 — wizard de configuração ESP32

- A configuração deixa o diálogo técnico único e passa para um wizard de 5 etapas em tela inteira.
- A primeira etapa testa o endereço atual e tenta `192.168.4.1`/`esp32.local`, mantendo endereço/chave manual como opção avançada.
- Nome e posição ficam separados da conexão; capacidades detectadas pelo firmware são pré-selecionadas e sensores futuros continuam disponíveis no mesmo cadastro.
- A etapa de ajustes só mostra temperatura, Hall, pneus e câmera quando essas capacidades foram escolhidas; telemetria e ativação ficam em opções avançadas.
- A revisão final permite testar novamente antes de salvar, e o cadastro continua permitido mesmo com o hardware desligado.
- A tela vazia mantém apenas um CTA; o FAB aparece somente quando já há módulos cadastrados.
- Corrigido o Android-APK-90 removendo o import desnecessário de `foundation.dart` em `esp32_telemetry_service.dart`.
- Uma lista de capacidades explicitamente vazia agora permanece vazia após reiniciar, sem reativar sensores padrão indevidamente.


### Evolução 1.0.121 — telemetria contínua e reconexão ESP32

- `Esp32TelemetryService` acompanha todos os módulos habilitados enquanto o app está em primeiro plano e pausa o polling em segundo plano para economizar energia.
- A descoberta aceita `/api/v1/telemetry`, `/telemetry`, `/api/v1/status` e `/status`, memorizando o endpoint que respondeu sem abandonar firmware legado.
- Cada módulo mantém estado de conexão, latência, última leitura, próxima tentativa, falhas consecutivas, RSSI, bateria/alimentação, firmware, protocolo e capacidades reportadas.
- A reconexão é automática e usa backoff até 30 s; leituras ainda dentro do `staleAfter` ficam como conexão instável antes de serem declaradas offline.
- `BikeSensorService` agrega vários ESP32 sem alternar aleatoriamente o HUD: velocidade, pneus, bateria e temperatura podem vir de módulos diferentes.
- Sensores ausentes são marcados como indisponíveis em vez de assumirem valor zero, evitando falsos alertas de pneu, bateria ou temperatura.
- O relatório de Diagnóstico passa a incluir o estado detalhado de cada módulo ESP32.

### Evolução 1.0.120 — fundação modular do ESP32

- `Esp32Module` passa a ser a fonte de verdade para identidade, posição, capacidades, limites e intervalo de telemetria do hardware.
- `Esp32ModuleService` persiste os módulos separadamente, protege endereço/chave, migra cadastros ESP32 antigos e só publica uma `CameraEndpoint` derivada quando o módulo realmente possui câmera.
- O catálogo de capacidades já reconhece câmera, temperatura, Hall, pneus, bateria, mmWave, térmico, ToF, ultrassom, ambiente, GPS, luz e atuadores.
- Cada módulo pode ser identificado por posição/função, como dianteiro, traseiro, guidão, caixa, capacete, reboque ou posição personalizada.
- `BikeSensorService` passa a manter telemetria por `moduleId`, preparando múltiplos ESP32, e o timeout de perda de dados acompanha o intervalo configurado (`max(6 s, 3× intervalo)`).
- Pressão mínima e temperatura máxima configuradas no módulo passam a participar de fato da classificação de saúde/alertas do snapshot.
- Firmware antigo continua compatível: os cadastros baseados em `CameraEndpoint` são migrados automaticamente na primeira abertura.

### Evolução 1.0.119 — ícones reais na Home e telas compactadas

- **Ao vivo**, **Transmissão**, **Remoto** e **ESP32** usam os quatro PNGs transparentes gerados para o redesign diretamente como assets Flutter.
- `UaiSentinelaModeCard` aceita `imageAsset` sem perder o ícone Material de fallback e sem alterar o destino de cada card.
- O Histórico usa quatro filtros compactos próprios — **Todos, Pessoas, Veículos e Animais** — evitando o check/ícone desalinhado do `ChoiceChip`.
- O card de cada câmera coloca **Monitorar** no cabeçalho, ao lado do nome, reduz altura e mantém **Abrir com segunda câmera** dentro do menu de opções.

### Evolução 1.0.118 — qualidade Bike e controle fino de voz

- Perfil **Economia** passa para 7 FPS, até 960 px e JPEG 76; **Economia extrema** usa 5 FPS, até 800 px e JPEG 72.
- A tela **Áudios e voz** permite ativar/silenciar cada aviso individualmente e ativar ou silenciar todos de uma vez.
- O TTS de fallback fica desligado por padrão para evitar mistura com a voz gravada; TTS de mensagens sem áudio integrado continua configurável separadamente.
- Os 64 avisos Bike/ESP32 deixam de aparecer como “Futuro”; continuam usando os recursos integrados já presentes no APK.
- O emulador ESP32 reproduz automaticamente o aviso integrado correspondente ao cenário selecionado, respeitando as preferências de voz.
- O alerta de aproximação usa o áudio integrado de veículo em vez de depender de TTS sempre que a voz estiver habilitada.

### Evolução 1.0.117 — Home compacta, Bike como perfil e Transmissão ajustável

- A Home usa quatro cards curtos em 2x2: **Ao vivo**, **Transmissão**, **Remoto** e **ESP32**.
- Os cinco acessos rápidos ficam na mesma linha no celular para reduzir rolagem.
- **Bike e economia** passa a ser configuração em Ajustes, e instalações antigas com Bike como modo inicial são migradas com segurança para Ao vivo sem apagar o perfil Bike salvo.
- O emulador de sensores saiu da tela Bike e foi para **ESP32 > engrenagem > Emulador de sensores**.
- A tela Transmissão ganhou engrenagem para editar Bike/economia sem trocar de modo e mostra a bateria do aparelho transmissor.
- A transmissão passou a usar uma frequência própria de frames: padrão 10 FPS; Bike Normal 10 FPS; Economia 6 FPS; Economia extrema 3 FPS. O receptor continua responsável pela IA.
- Para preservar legibilidade, os perfis usam até 960 px/78, 800 px/72 e 640 px/64 de qualidade JPEG, respectivamente.

### Correção 1.0.116 — Android-APK-84 e compactação segura

- `flutter analyze` passou sem problemas no workflow; a falha ocorreu em `flutter test` por dois `RenderFlex overflow` na nova interface compacta.
- `UaiSentinelaModeCard(compact: true)` recebeu padding, ícones, espaçamentos, tipografia e pills mais densos para caber em células estreitas sem esconder título, descrição ou tags.
- `UaiSentinelaQuickAction` foi reduzido para manter rótulos longos, como **Diagnóstico**, dentro da célula responsiva de 104x96 usada pela Home.
- Os testes de regressão que falharam no Android-APK-84 foram preservados; a correção atua nos componentes reais em vez de afrouxar as expectativas.
- IA, mapas, áudio, transmissão, multicâmera, ESP32, Bike e histórico não tiveram sua lógica alterada.

### Evolução 1.0.115 — Home compacta, mapa compacto e ESP32 dedicado

- Os quatro módulos principais ficam em grade 2x2: **Monitor ao vivo**, **Modo transmissão**, **Modo Bike** e **ESP32**.
- O card **ESP32** abre a tela já existente de configuração do módulo, sensores, calibração e câmera; o item duplicado foi removido de **Ajustes > Monitoramento**.
- Os cinco **Acessos rápidos** usam grade responsiva em telas estreitas para evitar corte de rótulos como Diagnóstico.
- **Configurações do mapa e percurso** concentra mais opções na mesma área sem misturar uso e configuração: chips menores para raio, busca, categorias, alertas e distância; ações offline em duas colunas; mini mapa compacto.
- Os controles continuam ligados aos mesmos `RouteExplorerService` e `MapRouteService`; mapas offline, alertas, busca e persistência não foram duplicados.

### Correção 1.0.114 — Android-APK-82

- Corrigidos dois parâmetros inválidos `minSize` no `ButtonStyle`; o design system agora usa `minimumSize`, compatível com Flutter 3.44.9.
- Corrigidos os delimitadores de listas/`Stack` em `monitor_screen_multicamera.dart` que interrompiam o parser do analyzer.
- O estado dos toggles da Home deixou de chamar `setState` diretamente pela extension e passa por um helper pertencente ao próprio `State`.
- Removidos componentes/método privados não utilizados que geravam warnings no analyzer.
- Mantidas a fundação do redesign, a Home, mapas, IA, áudio, transmissão, multicâmera, ESP32 e Bike sem duplicação de lógica.

### Evolução 1.0.113 — fundação do novo design e Home

- Criado `lib/core/uaisentinela_design.dart` como base compartilhada de cores, superfícies, raios, botões, chips, diálogos e navegação, mantendo o tema escuro como padrão visual principal.
- Criado `lib/widgets/uaisentinela_ui.dart` com componentes reutilizáveis de seção, superfície, status, cards de modo e acessos rápidos para as próximas etapas do redesign.
- A Home passou a destacar **Monitor ao vivo**, **Modo transmissão** e **Modo Bike**, cada um com descrição curta e acesso direto.
- Adicionados acessos rápidos para **Câmeras**, **Mapa**, **Histórico**, **Diagnóstico** e **Ajustes**.
- Fonte, objetos, regras, agenda e automações continuam disponíveis, mas ficam recolhidos em **Preparar monitoramento**, evitando poluição visual sem remover funcionalidades.
- A navegação principal agora tem cinco destinos: **Início**, **Histórico**, **Ao vivo**, **Câmeras** e **Ajustes**; em paisagem/tablet continua migrando para `NavigationRail`.
- Nenhum asset foi criado a partir do mockup; a imagem fornecida foi usada apenas como direção visual.

### Evolução 1.0.112 — Próximos pontos e mapa expandido

- O botão **Mapa** abre diretamente **Próximos pontos**, com filtros rápidos, distância, categoria, origem Online/Offline e atualização sem misturar configurações.
- A engrenagem abre **Configurações do mapa e percurso**, reaproveitando `RouteExplorerService`, mapas offline, alertas, fala/notificação e preferência do mini mapa.
- O botão **Câmera** oferece **Ligada**, **Desligada** e **Mapa**; no modo Mapa a área principal da transmissão é ocupada pelo mapa expandido.
- Retrato e paisagem mantêm as cinco ações fixas: Câmera, Mapa, Áudio, Painel e Ajustes.

### Evolução 1.0.111 — mapa e percurso com pontos úteis

- o botão **Mapa** do monitor agora abre o painel **Mapa e percurso**, em vez de apenas alternar o mini mapa diretamente;
- dentro do painel é possível ajustar o raio da busca e filtrar categorias como **postos, restaurantes, paradas, oficinas, saúde, água/banheiro e rios/pontes**;
- o app consulta pontos úteis próximos via OpenStreetMap/Overpass quando houver internet e exibe a listagem no próprio pop-up;
- a lista atual pode ser salva para **uso offline**, servindo de fallback quando a conexão falhar;
- foi adicionada uma área de **alertas no percurso** com fala e/ou notificação para avisar sobre locais importantes se aproximando;
- o painel também concentra o controle do mini mapa e o atalho para **Mapas offline** e **Abrir mapa completo**.

### Evolução 1.0.110 — quinto botão de mapa + correção Android-APK-78

- a fileira fixa do monitor passa de quatro para cinco ações: **Câmera, Mapa, Áudio, Painel e Ajustes**;
- **Mapa** alterna diretamente entre mostrar e ocultar o mini mapa, usando a mesma preferência persistida já existente;
- o botão fica destacado quando o mapa está visível e continua funcionando fora do modo Bike;
- restaurado `.gitignore` com bloqueio de `*.jks`, `*.keystore` e `android/key.properties`;
- o ZIP final passa obrigatoriamente por `tool/package_source.sh`, que inclui arquivos ocultos necessários e falha se `.gitignore` estiver ausente.

### Evolução 1.0.109 — atalho global do mapa no monitor

- o menu dos três pontinhos do monitor agora mostra **Mostrar mapa** quando o mini mapa está oculto e **Ocultar mapa** quando ele está visível;
- ao escolher **Mostrar mapa**, o app força o modo **Sempre** e exibe o mapa mesmo fora do modo Bike;
- ao escolher **Ocultar mapa**, o app força o modo **Ocultar** e libera mais espaço para a câmera;
- quando o mapa estiver forçado ou ocultado, o mesmo menu oferece **Mapa automático** para restaurar a lógica anterior baseada em Bike, rota ativa ou movimento recente;
- a preferência continua persistida em `MapRouteService`, então o estado escolhido é lembrado ao reabrir o monitor.

### Correção 1.0.108 — Android-APK-76

- restaurados `@mipmap/ic_launcher`, `@style/LaunchTheme` e `@style/NormalTheme` no projeto Android versionado;
- adicionados `launch_background`, temas claro/escuro e launcher adaptativo compatível com o `minSdk 29`;
- o workflow só considera o projeto Android íntegro quando os recursos-base também existem, evitando pular o bootstrap com uma árvore incompleta;
- `verify_project.sh` agora falha imediatamente se os recursos referenciados pelo Manifest forem removidos;
- preservados a compilação única, universal + três ABIs, Build Cache e paralelismo introduzidos na 1.0.106.

### Correção 1.0.107 — Android-APK-75

- removido `id("kotlin-android")` explícito de `android/app/build.gradle.kts`, conforme o template do Flutter 3.44.9;
- `android { kotlinOptions { ... } }` legado foi substituído por `kotlin { compilerOptions { ... } }`;
- preservados `UAISENTINELA_CI_MULTI_APK=1`, universal + três ABIs, Build Cache e paralelismo;
- o verificador preventivo agora bloqueia a reintrodução do DSL Kotlin que derrubou o Android-APK-75.

### Otimização 1.0.106 — Android-APK-74

- removida a segunda compilação release; `:app:assembleRelease` produz universal, `armeabi-v7a`, `arm64-v8a` e `x86_64` de uma só vez;
- `org.gradle.caching=true` e `org.gradle.parallel=true` ativados;
- `gradle/actions/setup-gradle@v6` substitui v4, instala Gradle 9.1.0 e evita depender de `gradlew` ausente no ZIP;
- o diretório `android/` versionado é reutilizado e o bootstrap fica apenas como recuperação;
- nomes finais são derivados do `output-metadata.json`, com falha explícita se qualquer um dos quatro APKs não for produzido;
- baseline de comparação: Android-APK-74 levou cerca de 10m16s, sendo aproximadamente 7m30s na etapa de build.

#### Estado anterior preservado — 1.0.105

A `1.0.105+105` corrige o bloqueio do `flutter analyze` encontrado no Android-APK-73 sem alterar o comportamento funcional do mapa ou das câmeras.

### Correção 1.0.105 — Android-APK-73

- removido o import redundante `dart:typed_data` de `map_monitoring_screen.dart`;
- removido o import não utilizado `package:camera/camera.dart` de `local_camera_source.dart`;
- o verificador preventivo passa a bloquear a reintrodução exata desses dois imports enquanto permanecerem desnecessários;
- versionamento, metadados, Mudanças, documentação, testes e verificadores foram sincronizados em `1.0.105+105`.

#### Estado anterior preservado — 1.0.104

A `1.0.104+104` melhora a configuração da Stadia Maps, os controles de seleção offline e a experiência do mapa completo com telemetria compacta e até duas câmeras flutuantes.

### Evolução 1.0.104 — Painel Stadia, seleção offline e câmeras no mapa

- **Configurar fonte** virou um painel completo: identifica se há chave salva, mostra versão mascarada, permite **Colar**, **Ver**, **Copiar**, **Testar**, **Trocar** e **Remover**;
- o teste da chave faz uma requisição mínima, informa sucesso/erro e latência e avisa quando aproximadamente 1 crédito foi consumido;
- a seleção visual de região offline ganhou modos **Mapa / Área** e controles inferiores explícitos **− / z / +**, evitando depender apenas de gestos;
- no mapa completo, velocidade, distância, tempo, altitude, rumo e **Seguindo / Mapa livre** foram movidos para chips compactos no topo;
- a parte inferior do mapa mantém somente a ação principal **Iniciar rota / Encerrar rota**; pausar/continuar e exportar GPX ficam no menu de ações da rota;
- a câmera principal pode ser mostrada/ocultada e o PiP muda de formato conforme a proporção da transmissão detectada;
- quando houver segunda câmera, ela também é enviada ao mapa completo, aparece inicialmente abaixo da principal e pode ser arrastada de forma independente;
- removido o rodapé textual **Local** do PiP para liberar imagem e reduzir poluição visual.


### Evolução 1.0.103 — Créditos de mapas e buildfix Android-APK-71

- corrigido `unnecessary_non_null_assertion` no planejador de mapas offline que fazia o `flutter analyze` do Android-APK-71 encerrar com código 1;
- cada planejamento direto exibe **Créditos estimados** junto de tiles, tamanho e espaço de cache;
- para tiles raster padrão da Stadia Maps, o Uai Sentinela usa a relação atual de **1 tile = 1 crédito**;
- contador mensal local persiste o consumo dos downloads diretos concluídos por este aparelho e reinicia automaticamente quando muda o mês;
- limite local mensal configurável, com padrão conservador de **150 mil créditos** e atalhos de 50 mil, 100 mil, 150 mil e 200 mil;
- downloads que ultrapassariam o saldo local são bloqueados antes de iniciar e há aviso ao passar de 80% do limite;
- o app deixa explícito que esse contador **não lê a conta Stadia** nem inclui consumo de outros aparelhos, apps ou serviços;
- o mapa online atual continua usando sua camada online existente e não consome a chave Stadia configurada para os downloads diretos.


### Evolução 1.0.102 — Ajuda para configurar a API de mapas

- o diálogo **Configurar fonte** ganhou o atalho **Como conseguir a chave?** com passo a passo dentro do próprio Uai Sentinela;
- a ajuda explica onde entrar no painel da Stadia Maps, como acessar **Manage Properties** e **Authentication Configuration**, gerar a API key e voltar ao app para colá-la;
- botão **Abrir painel** abre diretamente `https://client.stadiamaps.com/dashboard/`;
- botão **Instruções oficiais** abre a seção oficial de API keys da documentação da Stadia Maps;
- caso o Android não consiga abrir o navegador, o link é copiado automaticamente para a área de transferência;
- a credencial continua protegida pelo Android Keystore e não é gravada em texto puro pelo Uai Sentinela.


### Evolução 1.0.101 — Limite offline inteligente e mapa de navegação

- raio, margem do trajeto e zoom agora se ajustam entre si para permanecer dentro do espaço seguro restante do cache direto;
- **Ajustar ao limite disponível** encontra automaticamente a maior configuração válida, deixando explícitos o limite de 100 MB e a reserva técnica de 5 MB;
- a seleção de região ganhou um quadro arrastável e redimensionável sobre o mapa, em vez de depender de toda a viewport;
- o mapa completo passa a mostrar altitude, rumo, precisão do GPS e estado **Seguindo / Mapa livre** em um painel compacto;
- o marcador de posição usa a direção do GPS quando disponível, facilitando leitura do sentido de deslocamento.

### Evolução 1.0.100 — Correção do Android-APK-68

- corrigidas duas ocorrências de `invalid_use_of_protected_member` no módulo MBTiles do mini-mapa, reutilizando o refresh seguro do próprio `State`;
- o stream de localização passa a usar atribuição condicional (`??=`), eliminando `prefer_conditional_assignment`;
- removido o `!` redundante na comparação de expiração de pacotes offline, eliminando `unnecessary_non_null_assertion`;
- nenhuma funcionalidade de mapa offline, rota, GPX, câmera ou IA foi alterada nesta correção.

### Evolução 1.0.99 — Download offline direto, pausa de rota e GPX

- **Mapas offline** agora pode baixar diretamente uma região retangular ou um corredor ao redor do trajeto usando a fonte Stadia Maps configurada pelo usuário, sem usar prefetch do servidor público do OpenStreetMap;
- a chave da fonte é protegida pelo Android Keystore por meio da ponte nativa já existente e não é gravada em texto puro no manifesto;
- antes do download, o app calcula tiles e tamanho aproximado, compara com espaço livre e aplica margem de segurança ao limite total do cache direto no aparelho;
- o download mostra porcentagem, tiles concluídos e bytes, pode ser pausado/continuado ou cancelado e grava o resultado como MBTiles raster validado;
- pacotes baixados registram limites geográficos, zoom e validade estimada do cache, permitindo avisar quando a posição sair da área offline ou quando a atualização for recomendada;
- importação de `.mbtiles` e download de pacote pronto por link direto continuam disponíveis;
- a rota compartilhada agora pode ser **Pausada/Continuada**; ao retomar, um novo segmento evita somar um salto artificial entre o ponto de pausa e o novo ponto;
- a tela completa exporta o percurso em **GPX 1.1**, preservando segmentos, coordenadas, altitude e horário quando disponíveis.

### Evolução 1.0.98 — Mapa adaptativo, rota persistente e offline ampliado

- o mini-mapa do Monitor ganhou **Automático**, **Sempre mostrar** e **Ocultar**; no automático, monitoramento doméstico sem Bike/rota/movimento libera o espaço para a câmera;
- uma rota ativa mantém o mapa visível até ser encerrada, e Bike conectada ou deslocamento recente pelo GPS também faz o mapa aparecer automaticamente;
- `MapRouteService` passa a ser a sessão única de GPS/trajeto para o Monitor e o mapa completo, eliminando duas rotas independentes;
- trajeto, início/fim, distância, modo de exibição e estado de rastreamento são persistidos em `map_route_state.json` e restaurados após reabrir o app;
- a tela completa mostra de forma compacta **Online**, **Offline** ou **Mapa local** e mantém o PiP da câmera principal arrastável;
- **Mapas offline** passa a importar `.mbtiles` do armazenamento do Android além de aceitar link direto;
- o gerenciador ganhou planejamento de **Região atual**, **Selecionar região** e **Trajeto**, com estimativa de tiles/tamanho e espaço livre antes de escolher/importar um pacote autorizado;
- o app continua sem fazer download em massa de `tile.openstreetmap.org`; download direto por área depende de uma fonte/servidor que autorize esse uso.

### Evolução 1.0.97 — Correção do workflow e sincronização de versão

- Corrige `test/app_metadata_test.dart`, que ainda esperava `1.0.95+95` apesar de o aplicativo já estar em `1.0.96+96`.
- `tool/check_version_sync.py` passa a validar também o teste de AppMetadata, impedindo que a mesma divergência volte a chegar ao workflow.
- Mantém integralmente mapas offline, câmera flutuante, IA e demais funções da 1.0.96.

### Evolução 1.0.96 — Mapas offline e câmera flutuante

- o mapa completo ganhou **Mapas offline**, com download de pacotes raster `.mbtiles` por link direto e armazenamento interno do aparelho;
- o gerenciador lista tamanho/origem, permite ativar e excluir pacotes e mostra progresso do download; arquivos são validados como MBTiles raster PNG/JPG/WebP antes da ativação;
- os modos **Automático**, **Online** e **Offline** permitem escolher como o mapa será carregado; no automático, o pacote local funciona como base/fallback e a internet atualiza tiles quando disponível, respeitando o zoom nativo do MBTiles;
- o servidor público `tile.openstreetmap.org` continua sendo usado apenas para visualização online normal, nunca para download em massa;
- ao abrir o mapa completo a partir do Monitor, a câmera principal aparece em uma janela PiP compacta;
- a janela da câmera pode ser arrastada por toda a área útil da tela para não cobrir o trajeto;
- abrir o mapa a partir do modo Bike continua funcionando sem PiP de câmera.

### Evolução 1.0.95 — Monitor mais denso e câmeras unificadas

- os cards de velocidade, temperatura, pneus e distância reduzem largura mínima, padding e ícones para mostrar mais telemetria na mesma linha;
- o mini-mapa cresce novamente e tocar na área do mapa abre a tela completa; **Abrir mapa** sai da barra fixa e dá lugar a **Câmera**;
- **Câmera** abre um hub único com fonte principal, escolha de uma ou duas câmeras, câmera local, frontal de teste, ESP32 e demais fontes cadastradas;
- o item **Uma ou duas câmeras** e **Status da sessão** deixam o menu de três pontos, e o botão de áudio do topo é removido por duplicar o atalho inferior;
- **Áudio**, **Painel** e **Ajustes** passam a usar contraste explícito de estado ativo, evitando aparência de botões desabilitados;
- os seis atalhos do painel do Monitor usam distribuição responsiva e ficam na mesma linha quando houver largura suficiente;
- duplo toque sobre a área das câmeras ativa a mesma tela inteira do botão superior;
- o selo sobre a câmera principal fica reduzido a **Local** quando a fonte é a câmera deste aparelho;
- o PiP da segunda câmera pode ser arrastado livremente dentro da área de vídeo, permanecendo longe de mapa e controles externos;
- as caixas verdes da IA foram analisadas: elas são apenas overlay visual e não interferem na detecção; nesta versão foram preservadas para manter referência de validação.

### Evolução 1.0.94 — Ajuste fino e teste de duas câmeras

- o mini-mapa vertical ficou mais alto, empurrando o resumo **Detectados** para baixo sem remover o acesso rápido às ações;
- **Abrir mapa**, **Áudio**, **Painel** e **Ajustes** ficam fixos na mesma linha, com botões mais baixos, bordas menores e espaçamento reduzido;
- a sobreposição inferior esquerda do mapa deixa de repetir distância/**Bike** e passa a usar a altitude real do GPS em formato compacto; a distância continua disponível na telemetria superior;
- os cards ESP32/Bike de velocidade, temperatura, pneus e distância ficaram menores para exibir mais dados na faixa horizontal;
- o seletor de segunda câmera ganhou **Teste: câmera frontal**, abrindo uma prévia local de baixa resolução em uma janela PiP sobre a câmera principal;
- a câmera principal continua sendo a única fonte da IA e dos alertas; a frontal é apenas visualização de teste;
- em aparelhos que não suportem câmera frontal e traseira simultâneas, a falha da frontal fica isolada e não deve derrubar a câmera principal.

### Evolução 1.0.93 — Monitor vertical mais compacto

- o bloco fixo **Detectados agora** foi substituído por um resumo compacto com quantidade e detecção principal;
- tocar no resumo abre as detecções em um painel inferior arrastável, com altura ajustável;
- o mini-mapa usa rótulos curtos (**Mapa**, **Ao vivo**, **Rota**, **Distância/Bike**) e controles menores;
- localização e zoom do mini-mapa ficam em uma linha compacta para evitar sobreposição;
- a faixa de telemetria da bike ficou mais baixa, liberando espaço para temperatura, pressão dos pneus, câmera e mapa.

### Evolução 1.0.92 — Orientação por modo

- telas normais do Uai Sentinela ficam limitadas a `portraitUp`/`portraitDown`;
- o modo Transmissão libera as quatro orientações e acompanha a posição física do celular sem forçar paisagem;
- ao sair da Transmissão, a política de retrato é restaurada antes de voltar à seleção de modo;
- a tela inteira do Monitor não força mais `landscapeLeft`/`landscapeRight` e mantém o monitor vertical;
- a rotação dos frames continua calculada por `sensorOrientation` + `deviceOrientation`, preservando o envio correto quando o transmissor está deitado.

### Evolução 1.0.91 — Correção do analyzer

- corrigido `separatorBuilder: (_, __)` para `separatorBuilder: (_, _)` em `monitor_screen_portrait.dart`;
- eliminado o aviso `unnecessary_underscores` que fazia `flutter analyze` retornar código 1 no Android-APK-59;
- nenhuma mudança funcional de orientação, mapa, câmera, IA ou transmissão foi aplicada nesta entrega.

### Evolução 1.0.90 — Tela vertical com mapa

- a tela vertical do monitor foi reorganizada para priorizar a imagem da câmera e se adaptar melhor quando a fonte remota estiver filmando em horizontal;
- o mapa do trajeto passa a aparecer também no modo retrato, com botão para abrir a rota completa, recentralização e zoom rápido;
- os atalhos avançados deixam de ocupar uma faixa fixa entre a câmera e as detecções e passam a ficar no botão **Painel**;
- o bloco **Detectados agora** continua visível, mas com altura ajustada para coexistir com o mapa e as novas ações.

### Evolução 1.0.89 — Correção do dashboard

- corrigidos quatro avisos `invalid_use_of_protected_member` do `flutter analyze` em `monitor_screen_landscape_dashboard.dart`;
- a extensão do dashboard deixa de chamar `setState` diretamente e passa a atualizar o estado pelo método seguro da própria `State`;
- preservados o novo visual Ao vivo, o mini-mapa, a telemetria, os alertas e as ações rápidas da 1.0.88.

### Evolução 1.0.88 — Dashboard ao vivo com mapa

- tela Ao vivo em paisagem redesenhada com cabeçalho, câmera em destaque, mapa do trajeto e barra de ações inferior;
- painel lateral antigo deixa de ser o foco na câmera única e as detecções passam a abrir em painel dedicado sob demanda;
- mini-mapa integrado ao monitor acompanha posição/rota quando a localização está disponível e aponta para a tela completa do mapa quando necessário;
- cards de velocidade, temperatura, pneus e distância ficam sempre visíveis junto da faixa de status da sessão.

### Evolução 1.0.87 — Correção de build do mapa

- corrigida a ordem da diretiva `part of` em `bike_mode_screen_components.dart`;
- eliminado o erro `directive_after_declaration` reportado pelo `flutter analyze`;
- mantida intacta a implementação do mapa/GPS introduzida na 1.0.86.

### Evolução 1.0.86 — Mapa e GPS no Modo Bike

- nova tela `Mapa do monitoramento` acessível diretamente pelo Modo Bike;
- mapa online baseado em OpenStreetMap via `flutter_map`, sem chave de API;
- localização pelo GPS do Android com `geolocator`, solicitada apenas quando o mapa é aberto;
- exibição de posição atual, precisão, velocidade, horário da última atualização e centralização;
- início e encerramento de rota com linha do trajeto, marcadores de início/fim, distância e cronômetro;
- tratamento dedicado para GPS desligado, permissão negada e permissão bloqueada permanentemente;
- esta etapa mantém o trajeto apenas durante a sessão; histórico geográfico, eventos da IA e mapa offline ficam para as próximas etapas.

### Evolução 1.0.85 — Telemetria e diagnóstico mais compactos

- a faixa de telemetria do ESP32/Bike deixa de quebrar em grade e passa a priorizar uma única linha horizontal rolável;
- velocidade, temperatura, pneus, sensores/simulação e distância ficam em mini-cards horizontais, liberando mais altura para a câmera;
- em Diagnóstico, os estados Serviço, Câmera, Frames, IA, LAN, clientes, Permissões e 2º plano passam a ficar em uma faixa horizontal compacta;
- em Desempenho da sessão, os botões `Diagnóstico 30 s`, `Diagnóstico 60 s` e `Exportar` ficam juntos na mesma linha horizontal, com rolagem lateral quando necessário.

### Evolução 1.0.84 — Correção de build

- Corrigidos três `invalid_constant` nos rótulos responsivos da Central de Câmeras.
- Removido o parâmetro interno não utilizado em Configurações.

### Evolução 1.0.83 — Fontes, modos e organização

- o cadastro manual passa a diferenciar explicitamente celular transmissor e câmera RTSP antes dos campos de conexão;
- a Central de Câmeras organiza QR, celular, RTSP e ESP32 em uma grade compacta; fontes remotas mostram modelo, resolução transmitida, FPS e bateria quando informados;
- os filtros de Histórico ficam em uma única linha em telas usuais, com altura menor e rótulo curto para carros;
- Normal, Monitor, Bike e Transmissão oferecem acesso direto à seleção `Alterar modo`, sem limpar dados; o Monitor ativo também traz essa opção no menu;
- Configurações agrupa preferências, monitoramento, sistema e diagnóstico; Sobre permanece como último grupo;
- a tela Mudanças mostra somente as cinco versões mais recentes.

### Evolução 1.0.82 — APKs diretos por arquitetura

- cada execução gera `UaiSentinela-v1.0.82+82-universal.apk` e também APKs individuais para `arm64-v8a`, `armeabi-v7a` e `x86_64`;
- os APKs são anexados à GitHub Release e podem ser baixados diretamente, sem a camada ZIP dos artifacts;
- relatórios de tamanho e dependências ficam em um artifact técnico separado;
- o APK universal continua disponível para quem não quiser escolher arquitetura;
- `x86_64` é preservado para emuladores e dispositivos compatíveis.

### Evolução 1.0.81 — Monitor vertical fixo

- status do receptor e da fonte fica em uma faixa própria no topo;
- atalhos de Ao vivo, IA ativa, Painel e Ajustes ficam alinhados antes da câmera;
- a câmera passa a usar um cartão delimitado e mantém sua altura quando surgem detecções;
- ações de Áreas, Objetos, Regras, Fonte, segunda câmera e Recursos ficam logo abaixo da imagem;
- `Detectados agora` deixa de ser um painel expansível sobreposto e passa a ter área fixa com rolagem interna;
- quando a fonte é a câmera deste aparelho, somente o Receptor mostra bateria; fontes remotas continuam mostrando a bateria do transmissor;
- corrigido o lint `use_build_context_synchronously` encontrado no Android-APK-49.

### Evolução 1.0.80 — Histórico, ESP32, câmeras e APK

- filtros de Tudo, Pessoas, Automóveis e Animais ficam na mesma linha quando houver largura e usam ícones de identificação;
- cards do Histórico agrupam câmera, horário e entrada/saída de modo compacto; o detalhe permite salvar a mídia ou excluir com confirmação;
- Configurações > Monitoramento ganhou painel próprio para ESP32, com conexão, chave, teste, sensores Hall/temperatura/pneus, calibração, intervalo e envio de configuração ao módulo;
- módulos com câmera habilitada aparecem como fonte ESP32 na Home, no seletor do Monitor e na página Câmeras;
- o Monitor deixa explícita a ação `2ª câmera`; somente a fonte principal executa IA, histórico, alertas e áudio;
- a página Câmeras identifica Local, RTSP, Celular remoto e ESP32, com ações de monitorar, combinar duas fontes e gerenciar o módulo;
- o workflow nomeia o arquivo como `UaiSentinela-v1.0.80.apk`, usa cache de Gradle/modelos e evita recomprimir o APK durante o upload;
- cada build gera `apk-size-report.txt`, `flutter-dependencies.txt` e `gradle-release-dependencies.txt`, detalhando os maiores arquivos internos e as árvores de dependências para localizar o peso real sem remover recursos necessários.

### Evolução 1.0.79 — Buildfix e navegação essencial

- corrige os oito usos protegidos de `setState` nos módulos multicâmera extraídos;
- qualifica o intervalo estático da Central multicâmera, eliminando o erro restante do Android-APK-47;
- o menu inferior e a barra lateral ficam apenas com Início, Histórico, Monitor e Câmeras;
- Modo Bike continua disponível na seleção inicial e passa a ter acesso direto em Configurações > Monitoramento;
- a tela Bike deixa de exibir um quinto destino sem função e ganha atalho claro para Configurações;
- o teste da navegação protege os quatro destinos e confirma que Bike não reaparece no menu principal.

### Evolução 1.0.78 — Câmeras adaptativas e sensores Bike

- a mesma tela do Monitor usa uma câmera em toda a área de vídeo ou duas câmeras empilhadas no retrato e lado a lado na paisagem;
- a câmera principal continua responsável por IA, histórico, alertas, clipes e áudios; a segunda câmera usa uma visualização leve para preservar desempenho;
- a Central multicâmera e o menu do Monitor permitem abrir ou remover a segunda câmera sem criar uma tela paralela;
- velocidade do sensor Hall, temperatura, pressão dianteira/traseira, bateria dos sensores e distância ficam em uma faixa compacta no topo;
- o contrato de telemetria aceita dados ESP32 e envia esses sensores, junto da bateria do transmissor, pelo endpoint de status local;
- o Android deixa de pedir câmera antes da explicação: Acesso inicial → permissões → escolha de modo → modo escolhido;
- permissões obrigatórias removidas depois geram orientação curta, sem refazer o onboarding;
- o botão Voltar e o gesto Voltar do Modo Transmissão encerram a transmissão com confirmação e retornam à seleção de modo.
- o transmissor mostra se há receptor conectado e deixa explícito que envia imagem, bateria e telemetria, sem executar a IA do receptor.

### Evolução 1.0.77 — Recursos de áudio compilados

- os 78 áudios integrados usam um catálogo Android com referências diretas `R.raw`, sem reflexão nem busca dinâmica por nome;
- o erro `resource_id_zero` identificado no diagnóstico deixa de depender de resolução em tempo de execução;
- o diagnóstico informa quantos recursos integrados foram empacotados e lista qualquer ID inválido;
- o verificador compara os slots Dart, o catálogo Kotlin e os arquivos M4A antes da entrega;
- o fallback TTS permanece ativo para falhas reais de reprodução.

### Evolução 1.0.76 — Monitor explícito e fluxo entre celulares

- a seleção inicial agora mostra Modo Normal, Modo Monitor, Modo Bike e Modo Transmissão;
- Modo Normal explica que este celular usa a própria câmera e analisa localmente;
- Modo Transmissão explica que este celular envia imagem/status pela rede local;
- Modo Monitor abre um fluxo próprio para receber imagem de outro aparelho por QR, endereço/chave manual ou Central multicâmera;
- ao conectar no Modo Monitor, a fonte do Monitor vira `Celular remoto` e a IA, histórico, alertas e áudios ficam no receptor;
- Configurações > Monitoramento > Modo inicial permite trocar e salvar também o novo modo Monitor.

### Evolução 1.0.75 — Áudio diagnosticável e build corrigido

- remove o `!` desnecessário que fez o `flutter analyze` encerrar o workflow antes dos testes e do APK;
- negação de foco de áudio não é mais tratada como falha fatal: o player tenta reproduzir e registra o resultado;
- registra código nativo, etapa, fonte, arquivo, tamanho, volume, saída, foco e latências de cada tentativa;
- converte os códigos `MediaPlayer what/extra` para nomes úteis no relatório;
- falhas ficam persistidas na Central de Diagnóstico e são correlacionadas com o fallback para TTS;
- o teste manual em Configurações > Áudios e voz mostra o erro e a etapa encontrados;
- relatórios de desempenho usam o esquema 3 e incluem resumo legível mais o diagnóstico Android completo.

### Evolução 1.0.74 — Paisagem limpa e saída clara

- Monitor em paisagem não reserva AppBar fixa: os controles ficam sobre a transmissão em um HUD translúcido;
- tela cheia ganhou ação explícita para sair do monitoramento, além de sair da tela cheia;
- pressão, velocidade, status dos aparelhos, IA, detecções, voz e preenchimento ficam agrupados no topo em paisagem;
- o preview preenche automaticamente em paisagem/tela cheia para reduzir faixas pretas;
- Modo Câmera ganhou estado parado integrado ao visual do app, em vez do ícone isolado de câmera desligada;
- Modo Câmera usa barra superior translúcida com saída clara e botão Parar quando está transmitindo;
- em paisagem, o painel do Modo Câmera vira lateral para aproveitar melhor a imagem;
- permissões continuam aparecendo antes da seleção de modo, e a troca de modo segue acessível pelas configurações.

### Evolução 1.0.73 — Escolha inicial de modo

- após o acesso inicial/permissões, o app pergunta se este aparelho será usado em Modo normal, Modo Bike ou Modo transmissão;
- a escolha fica salva em `launch_mode.json` e define a primeira tela em próximas aberturas;
- Configurações > Monitoramento ganhou o item Modo inicial para trocar a decisão depois;
- Modo normal abre a Home, Modo Bike abre o painel Bike e Modo transmissão abre o Modo Câmera;
- o Modo transmissão segue leve e dedicado à câmera; mapa/GPS e futuras melhorias da Bike ficam no aparelho receptor/visualizador.

### Evolução 1.0.72 — Buildfix e direção do mini mapa

- remove o operador nulo desnecessário no status da câmera remota;
- remove import redundante no teste da câmera remota;
- mantém a mudança funcional da 1.0.71 sem alterar o protocolo de vídeo;
- define como decisão de produto que um futuro mini mapa/GPS deve ficar no aparelho receptor/visualizador; o transmissor deve continuar dedicado à câmera, enviando localização apenas como telemetria leve se esse recurso for implementado depois.

### Evolução 1.0.71 — Vídeo remoto e HUD

- consulta quadros remotos a cada 250–400 ms, independentemente do intervalo da análise;
- usa sequência, timestamp UTC e respostas sem cache para descartar quadros repetidos antes da decodificação e da IA;
- mostra uma faixa permanente e tocável para receptor e transmissor, com bateria, carregamento, conexão e latência disponível, inclusive no perfil econômico;
- adapta a mesma faixa ao retrato, paisagem e tela inteira, preservando a câmera como conteúdo principal;
- resolve o recurso de áudio pelo identificador Android compilado e amplia o diagnóstico de falha dos áudios integrados.

### Evolução 1.0.70 — Empacotamento seguro

- inclui o `.gitignore` no ZIP final;
- bloqueia `*.jks`, `*.keystore` e `android/key.properties`;
- mantém a checagem que impede qualquer keystore de ser incluída no projeto;
- não altera o comportamento funcional da IA, áudio, alertas ou tela inteira.

### Evolução 1.0.69 — Buildfix do serviço de fala

- corrige o lint `use_null_aware_elements` em `speech_service.dart`;
- usa elemento de mapa null-aware para incluir `error` somente quando houver valor;
- preserva o comportamento funcional de TTS, áudio, detecção, alertas e tela inteira;
- mantém a `1.0.68` no histórico como a correção dos erros de compilação anteriores.

### Evolução 1.0.68 — Correção de build da IA

- corrige null-safety no worker de detecção durante a troca automática de modelo;
- corrige a janela de observação das Regras Inteligentes;
- remove avisos do analisador encontrados na entrega anterior;
- preserva integralmente as melhorias funcionais da 1.0.67.

### Evolução 1.0.67 — Detecção, áudio e tela inteira

- conversão YUV/BGRA gera RGB já girado/espelhado, sem criar e girar uma imagem intermediária;
- resize, letterbox e normalização escrevem em um tensor plano reutilizável; saídas do detector também são reutilizadas;
- XNNPACK é solicitado com duas threads e há fallback CPU na inicialização; após o aquecimento, três execuções seguidas acima de 1.200 ms solicitam SSD MobileNet V1 na próxima análise;
- confirmação e permanência acompanham a cadência observada. Evidências fortes passam direto pela confirmação genérica, mantendo regras de movimento, área e permanência;
- todas as inferências auxiliares respeitam o orçamento; sem cliente LAN, o JPEG de boas-vindas é atualizado a cada dois segundos;
- áudios usam **volume de mídia**, preparação assíncrona, foco de áudio, prioridade e fila curta. Falhas assíncronas chegam ao fallback de TTS;
- o botão **Tela inteira horizontal** aparece em Ao vivo. A imagem preenche a tela inicialmente; **Ajustar** mostra a imagem completa e **Preencher** corta proporcionalmente as bordas. Toque para revelar controles; **Voltar** sai da tela inteira;
- troca de orientação não reinicia a câmera. O preview é removido antes de descartar seu controller;
- em **Mais opções → Status da sessão**, confira os tempos. Em **Configurações → Diagnóstico**, exporte os relatórios com eventos de áudio, decisão das regras e modelo usado;
- quadros acima de 1,5 s não alimentam a aproximação urgente Bike; acima de 5 s não geram novos alertas falados e a tela informa o atraso.

Detalhes da entrega atual: [RELEASE-1.0.81.md](RELEASE-1.0.81.md). ESP32 e fontes: [RELEASE-1.0.80.md](RELEASE-1.0.80.md). Layout e sensores: [RELEASE-1.0.78.md](RELEASE-1.0.78.md) e [VALIDATION.md](VALIDATION.md).

### Evolução 1.0.66 — Buildfix dos testes

- `flutter analyze` passou sem problemas no Android-APK-34; a falha ficou restrita a um único teste de `SessionStatus`;
- o teste agora espera `Inferências auxiliares` como hotspot no cenário granular, pois `primaryInferenceMs` representa round-trip agregado e não entra na comparação de etapas locais;
- nenhuma lógica do pipeline, IA, telemetria, relatórios, onboarding ou interface foi alterada;
- verificadores passam a proteger a expectativa atual do hotspot granular.



### Evolução 1.0.65 — Buildfix do analyze

- removido o import redundante `dart:typed_data` de `NativePlatformService`;
- teste de exportação de diagnóstico passa a tratar explicitamente o retorno anulável antes de abrir o arquivo;
- nenhuma mudança funcional em telemetria, relatórios, Downloads, onboarding, IA ou layouts;
- verificadores passam a impedir a regressão dos dois problemas encontrados pelo Android-APK-33.


### Evolução 1.0.64 — Telemetria e interface adaptativa

- o pipeline registra conversão/decodificação da fonte, fila/transferência do isolate, materialização, criação da imagem, resize/letterbox, montagem do tensor, LiteRT/TFLite puro, pós-processamentos, total e fim a fim;
- o Diagnóstico oferece captura profunda de 30 ou 60 segundos e exporta `resumo.txt`, `telemetria.json` e `telemetria.csv` dentro de um ZIP;
- o relatório inclui percentis P50/P90/P95/P99, aparelho/Android, FPS, descartes, CPU, RAM, temperatura, bateria, rede e ocorrências importantes;
- diagnósticos usam `Downloads/UaiSentinela` por padrão ou o seletor nativo quando `Perguntar sempre` é escolhido em Configurações;
- o acesso inicial deixa de ser a `home` permanente e passa a aparecer somente na primeira instalação, com revisão manual disponível em Configurações;
- os três chips do acesso inicial permanecem na mesma linha;
- paisagem/tablet recebe ações multicâmera em linha, Alertas e clipes em duas colunas, Histórico com filtros 2×2 e Status da sessão em painel lateral com detalhes no mesmo painel;
- o gargalo de IA deixa de tratar todo o round-trip como tempo do modelo: LiteRT e preparação são avaliados separadamente.


### Evolução 1.0.63 — Buildfix do analyze

- removidos 19 qualificadores `this.` desnecessários do `MonitorController`, reportados pelo `flutter analyze` do Android-APK-31;
- os métodos e getters continuam apontando para as mesmas implementações `*Impl` dos módulos internos;
- nenhuma regra de IA, Monitor, Bike, TTC, telemetria ou interface foi alterada;
- o verificador passa a impedir a reintrodução desses qualificadores nos wrappers internos.


### Evolução 1.0.62 — Buildfix do workflow

- `bootstrap_android.sh`, `fetch_model.sh` e `verify_project.sh` passam a ser chamados explicitamente via `bash` no GitHub Actions;
- o build deixa de depender da permissão executável preservada pelo ZIP ou pela importação no GitHub Manager;
- o erro `Permission denied` / exit code 126 do `Android-APK-30` é corrigido na origem;
- nenhuma API, tela, regra de IA, TTC, Bike, áudio ou monitoramento foi alterada.


### Evolução 1.0.61 — Buildfix pós-refatoração

- removidos `_refreshSessionTelemetry`, `_deliverAlert` e `_zonesDiagnosticContext` do arquivo principal porque nenhum chamador ainda usava essas fachadas;
- telemetria, alertas/TTC e diagnóstico de áreas continuam executados pelos métodos `*Impl` dos módulos internos;
- nenhuma API pública, fluxo do Monitor, Modo Bike, IA, áudio ou diagnóstico foi alterado;
- a correção responde diretamente aos três `unused_element` encontrados pelo Flutter 3.44.9 no workflow da 1.0.60.



### Evolução 1.0.60 — Refatoração estrutural, lote 4

- `session_status.dart`, `system_health_screen.dart` e `object_detection_service.dart` foram divididos em arquivos principais menores e módulos `part` internos.
- Status da sessão preserva modelos, enums, snapshots e getters públicos no arquivo principal; a análise de saúde fica isolada em `session_status_health_analyzer.dart`.
- Saúde do sistema preserva timer, coleta, atualização, persistência e ações na tela principal; componentes visuais ficam em `system_health_screen_components.dart`.
- Detector preserva `ObjectDetectionService`, sua API pública e o ciclo de vida do isolate; runtime do worker, transformações e inferência ficam em `object_detection_worker.dart`.
- Com este lote, os quatro grupos de três totalizam 12 arquivos refatorados preventivamente.
- Verificadores acompanham a nova estrutura e limitam o crescimento dos arquivos principais.
- Nenhuma métrica, diagnóstico, detector ou comportamento de IA foi removido.


### Evolução 1.0.59 — Refatoração estrutural, lote 3

- `session_status_panel.dart`, `error_center_screen.dart` e `events_screen.dart` foram divididos em arquivos principais menores e módulos `part` para componentes visuais.
- Status da sessão mantém os dois painéis públicos e move cards, métricas, badges e helpers visuais para `session_status_panel_components.dart`.
- Central de diagnóstico mantém carregamento, atualização, exportação, compartilhamento e filtros no arquivo principal; resumo, grid, chips e cards de erro ficam em `error_center_screen_components.dart`.
- Histórico mantém persistência, filtros, navegação e ações no arquivo principal; cards, thumbnails, estados vazios/erro e reprodução local ficam em `events_screen_components.dart`.
- Verificadores foram adaptados para procurar recursos na nova estrutura e ganharam limites preventivos para os três arquivos principais.
- Nenhuma função, filtro, reprodução, diagnóstico ou métrica de sessão foi removida.


### Evolução 1.0.58 — Refatoração estrutural, lote 2

- `multi_camera_screen.dart`, `app_info_screen.dart` e `bike_mode_screen.dart` foram divididos em arquivos principais focados em estado/navegação e módulos `part` para componentes visuais.
- A Central multicâmera preserva cadastro, edição, leitura QR, probe, atualização automática e navegação, mas seus cards/cabeçalho/métricas ficam isolados em `multi_camera_screen_components.dart`.
- A tela Informações mantém seleção de seção e ação de copiar PIX no arquivo principal; painéis Sobre/Mudanças/Doações e cards auxiliares ficam em `app_info_screen_components.dart`.
- O Modo Bike mantém carregamento, persistência, telemetria e navegação no arquivo principal; hero, telemetria e cards auxiliares ficam em `bike_mode_screen_components.dart`.
- Verificadores foram adaptados à nova estrutura e ganharam limites preventivos para evitar que os três arquivos principais voltem a crescer sem revisão.
- Nenhuma função, rota, texto, configuração do Bike ou comportamento da Central foi removido.

## Evolução 1.0.57

- primeiro lote da refatoração: `monitor_controller.dart`, `monitor_screen.dart` e `home_screen.dart`;
- telemetria/saúde, eventos/alertas/TTC e estado/diagnóstico agora vivem em módulos internos separados do `MonitorController`;
- componentes auxiliares do Monitor e da Home foram extraídos para arquivos próprios, mantendo a mesma interface e comportamento;
- os três arquivos principais caíram de 2.379/1.808/1.199 linhas para aproximadamente 1.744/1.332/800 linhas;
- o verificador preventivo reconhece a nova divisão e impede que os três arquivos voltem imediatamente aos tamanhos anteriores;
- esta é uma refatoração estrutural: detecção, TTC, Modo Bike, HUD, alertas, histórico, fontes e áudio continuam funcionando pelo mesmo contrato.

### Evolução 1.0.56

- novo `BikeApproachEstimator` acompanha automóveis pela posição e crescimento da caixa da inferência principal, sem fingir medir metros ou velocidade física;
- o caminho rápido roda imediatamente após a inferência principal e antes de detail scans, histórico, gravação e regras normais de alerta;
- o Modo Bike pode incluir automóveis apenas para essa proteção mesmo quando o filtro normal de objetos não os seleciona;
- o HUD sobre o vídeo mostra observação, aviso e aproximação crítica, com TTC aproximado e indicação explícita quando o dado é simulado;
- alertas fortes usam prioridade alta de voz/notificação e têm cooldown por veículo, permitindo escalada imediata de aviso para crítico sem repetir a cada frame;
- `BikeModeScreen` ganhou chave para ativar o alerta e ajuste de antecedência entre 2,5 e 7 segundos;
- o simulador ganhou o cenário `Veículo se aproximando`, permitindo testar HUD, TTC e áudio em casa sem ESP32;
- ESP32 e radar FMCW continuam fora desta etapa; o TTC atual é apenas estimativa visual da câmera.

### Evolução 1.0.55

- `AdaptiveMainScaffold` troca automaticamente a barra inferior por `NavigationRail` em celular paisagem e tablet, recuperando altura útil sem criar um modo manual.
- `HomeScreen` remove o botão flutuante que cobria conteúdo, integra a ação de iniciar ao fluxo da tela e usa duas colunas em largura suficiente.
- A seleção de fonte usa rótulos compactos `Local / RTSP / Remoto`, evitando quebra de `Dispositivo` em telas estreitas.
- `BikeModeScreen` organiza perfil/telemetria e celular traseiro/simulador em duas colunas quando há espaço; o HUD reduz altura automaticamente em paisagem baixa.
- `MonitorScreen` usa painel lateral recolhível em celular deitado e permanente apenas em tablets amplos.
- `Ajustar / Preencher` altera o vídeo e a geometria de `DetectionOverlay` e `MonitoringZoneOverlay` em conjunto, preservando alinhamento após crop.
- `SessionStatusPanel` usa duas colunas em telas largas e abre em diálogo amplo no Monitor quando o espaço permite.
- `EventsScreen` move filtros para uma coluna lateral em telas largas; `SettingsScreen` distribui categorias em duas colunas.
- Os dois `!` desnecessários apontados pelo Flutter 3.44.9 foram removidos do HUD do Monitor.

### Evolução 1.0.54

- HUD transparente no Monitor quando existe uma fonte de sensores disponível; o simulador pode ser testado sem ativar o perfil energético do celular traseiro;
- velocidade em destaque no topo, pressão do pneu dianteiro e traseiro nas laterais e bateria dos sensores em faixa discreta;
- avisos ganham destaque temporário para pressão baixa, bateria de sensores baixa/crítica e perda de conexão;
- novo simulador interno, ativável em `Bike → Teste do HUD sem ESP32`, sem exigir placa ou sensores físicos;
- cenários manuais: normal, pneu dianteiro baixo, pneu traseiro baixo, bateria dos sensores baixa e sensores desconectados;
- o HUD mostra `SIMULAÇÃO` enquanto estiver usando dados falsos, evitando confusão com telemetria real;
- a camada `BikeSensorService` foi separada da UI para permitir substituir o simulador por uma fonte ESP32 futura sem redesenhar o HUD;
- corrigido o lint `use_null_aware_elements` em `session_status_panel.dart` apontado pelo workflow Android-APK-25;
- a integração real com ESP32 ainda não foi implementada.


### Evolução 1.0.53

- corrigida a falha “Não foi possível reproduzir este áudio” ao ouvir áudios padrão em aparelhos onde o `MediaPlayer` não conseguia preparar o M4A por URI `android.resource://`;
- o recurso padrão é lido diretamente de `res/raw`, copiado para o cache privado do Uai Sentinela e reproduzido por caminho de arquivo local;
- a cópia usa arquivo temporário e substituição controlada para não reutilizar cache parcial/corrompido;
- a prioridade continua `áudio personalizado → áudio padrão`; se um override personalizado estiver inválido, o padrão ainda é tentado;
- os 78 M4A padrão permanecem com os mesmos IDs e conteúdo, sem nova recompressão;
- Monitor, Status da sessão, pipeline da IA, Bike imersivo e ESP32 permanecem sem alterações funcionais.


### Evolução 1.0.52

- o painel detalhado passa a medir pré-processamento, inferência principal, inferências auxiliares, pós-processamento, processamento total e latência estimada da captura até o resultado;
- o Status da sessão mostra uso do orçamento de análise, folga restante e a etapa local que mais consumiu tempo no último frame analisado;
- o Monitor registra quantas execuções do detector foram necessárias no frame e quantas foram inferências auxiliares;
- a varredura opcional de detalhe agora consulta um orçamento antes de rodar e é pulada quando a projeção indica risco de ultrapassar o intervalo configurado;
- a inferência principal continua obrigatória para todo frame elegível; a proteção de orçamento atua somente no trabalho extra de detalhe;
- o painel contabiliza quantas varreduras opcionais foram evitadas pelo orçamento durante a sessão;
- a saúde da sessão passa a sinalizar quando o processamento completo se aproxima ou ultrapassa o intervalo disponível;
- fluxo imersivo do Bike e integração ESP32 continuam sem alterações.


### Evolução 1.0.51

- o Status da sessão passa a classificar a operação como `Saudável`, `Atenção`, `Instável` ou `Desconectado`;
- a análise considera idade do último frame, atraso ponta a ponta, latência de rede, FPS recebido em relação ao intervalo configurado, tempo de inferência e perdas por IA ocupada;
- o painel sugere o gargalo provável entre rede, captura de vídeo, processamento da IA e recursos do aparelho;
- frames descartados porque a IA ainda estava ocupada foram separados dos frames pulados intencionalmente pelo filtro de movimento, evitando falso diagnóstico de desempenho;
- o painel mantém as últimas ocorrências de saúde da sessão e registra a normalização quando o problema desaparece;
- o detalhe de vídeo mostra idade atual da imagem, meta aproximada de FPS, perdas reais por processamento e otimizações intencionais separadamente;
- os limites de atraso são adaptados ao intervalo efetivo configurado para a fonte, evitando exigir FPS incompatível com o próprio perfil da sessão;
- fluxo imersivo do Bike e integração ESP32 continuam sem alterações.

### Evolução 1.0.50

- removidas chaves desnecessárias em três interpolações de `lib/models/session_status.dart`;
- a correção elimina os avisos `unnecessary_brace_in_string_interps` que bloquearam o workflow da 1.0.49;
- painel Status da sessão, telemetria local/remota, Monitor e preparação para o Modo Bike permanecem inalterados funcionalmente;
- fluxo imersivo do Bike e integração ESP32 continuam sem alterações.

### Evolução 1.0.49

- novo painel reutilizável `Status da sessão`, acessível pelo Monitor normal e estruturado para ser reaproveitado futuramente pelo Modo Bike;
- resumo compacto de vídeo mostra o essencial e abre um painel próprio com fonte da imagem, aparelho que executa a IA, FPS recebido/analisado, resolução recebida/analisada, tempo de inferência, atraso do frame, latência de rede e frames descartados;
- métricas do aparelho são separadas em `Este celular` e `Celular remoto`, incluindo bateria, carga, temperatura, brilho, CPU do Uai Sentinela, RAM, armazenamento e tipo de conexão;
- o Monitor passa a medir FPS de chegada independentemente do FPS efetivamente enviado à IA, além de contabilizar frames recebidos e descartados pelo pipeline;
- frames vindos do outro celular preservam o horário real de captura pelo cabeçalho `x-uaisentinela-frame-captured-at`, permitindo calcular atraso ponta a ponta de forma útil;
- o Modo Câmera passa a disponibilizar telemetria do aparelho remoto também no Monitor normal, mantendo a política específica do Bike quando ele estiver ativo;
- Android informa o transporte de rede ativo (Wi-Fi, Ethernet, dados móveis, VPN ou Bluetooth) via telemetria;
- o fluxo imersivo do Modo Bike e qualquer integração ESP32 permanecem inalterados nesta versão.

### Evolução 1.0.48

- os 78 áudios padrão foram convertidos de WAV PCM para AAC/M4A mono em 24 kHz, formato mais consistente entre implementações Android do `MediaPlayer`;
- a reprodução nativa usa URI `android.resource://` e `AudioAttributes` voltados a alertas falados;
- áudios personalizados continuam aceitando WAV, MP3, OGG, M4A/AAC e MP4 de áudio;
- a tela Áudios e voz mantém `Ouvir`, `Trocar` e `Gravar` sempre na mesma linha, com botões responsivos;
- a restauração do áudio padrão fica no cabeçalho do item quando existir personalização, evitando um quarto botão na linha principal.

### Evolução 1.0.47

- release Android usa uma keystore permanente reconstruída somente durante o workflow;
- os Secrets esperados são `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` e `ANDROID_KEY_PASSWORD`;
- o workflow valida a keystore/alias com `keytool` e valida a APK pronta com `apksigner`;
- o Gradle recebe a assinatura por variáveis de ambiente e não contém senha, base64 ou arquivo de chave versionado;
- `.jks`, `.keystore` e `android/key.properties` ficam explicitamente ignorados pelo Git;
- após a migração inicial de assinatura, versões futuras com a mesma chave e `versionCode` maior podem atualizar o app sem desinstalação.

> Importante: uma instalação antiga assinada com a chave debug não é compatível com a nova chave permanente. Pode ser necessária uma última desinstalação na primeira migração; depois disso, preserve os Secrets permanentemente.

### Evolução 1.0.46

- buildfix após o workflow real da 1.0.45 apontar `Icons.person_voice_outlined` como símbolo inexistente no Flutter 3.44.9;
- o chip `Seu áudio` passa a usar `Icons.mic_rounded`, disponível no Material Icons atual;
- não há mudança funcional no catálogo: permanecem 78 slots, importação de arquivo, gravação, restauração e fallback TTS;
- a verificação preventiva passa a rejeitar a reintrodução do getter incompatível antes do ZIP final.

### Evolução 1.0.45

- biblioteca central com 78 slots de áudio: 14 usados pelo monitor atual e 64 preparados para Bike/ESP32;
- os 68 novos avisos enviados pelo usuário foram recortados e incorporados em WAV mono/24 kHz;
- nova tela `Configurações → Geral → Áudios e voz` permite ouvir, substituir por arquivo, gravar pelo microfone, restaurar individualmente ou restaurar todos;
- áudios personalizados ficam no armazenamento privado do app e têm prioridade sobre os arquivos padrão, sobrevivendo a atualizações normais do APK;
- TTS permanece como fallback de segurança quando um áudio não puder ser reproduzido;
- Android ganhou importação via seletor de arquivos e gravação AAC/M4A com permissão de microfone sob demanda;
- slots futuros de pressão/temperatura dos pneus, Hall/velocidade, ESP32, celular traseiro, faróis, freios, setas, bateria auxiliar e sistema já aparecem marcados como `Futuro`;
- catálogo, documentação, testes e verificadores passam a validar unicidade e presença dos 78 arquivos.

### Evolução 1.0.44

- Modo Bike adicionado como quinto destino da barra principal, com ícone de bicicleta e rótulo `Bike`;
- a própria tela Bike mantém a barra principal visível e seleciona o novo destino;
- Início, Histórico e Câmeras passam a navegar diretamente para Bike pelo mesmo fluxo principal;
- o atalho antigo em Configurações → Monitoramento foi removido para evitar que o modo operacional fique escondido ou duplicado;
- toda a lógica de economia, telemetria, transmissão e painel remoto permanece inalterada;
- teste de widget garante que o menu principal tenha cinco destinos e que Bike use o índice 4;
- versionamento, metadados, documentação, tela de mudanças, testes e verificadores sincronizados em `1.0.44+44`.

### Evolução 1.0.43

- removidos dois casts redundantes em `RemotePhoneStatus.fromJson` e `RemotePhoneCameraSource._pollStatus`;
- correção direcionada ao `flutter analyze` do Flutter 3.44, que tratava esses avisos como falha do workflow;
- nenhuma funcionalidade do painel remoto, telemetria ou transmissão do Modo Bike foi removida ou alterada;
- versionamento, metadados, documentação, tela de mudanças, testes e verificadores sincronizados em `1.0.43+43`.

### Evolução 1.0.42

- `RemotePhoneCameraSource` consulta também `/status` do aparelho traseiro, sem criar protocolo paralelo e sem interromper o vídeo caso a telemetria falhe;
- o celular da frente recebe bateria/carga, temperatura, brilho/tela, CPU, memória e estado do Modo Bike;
- o Modo Câmera passa a informar FPS aproximado da captura e o receptor mede a latência da consulta de telemetria;
- o monitor Ao vivo ganhou um atalho de bicicleta e um resumo compacto com bateria/temperatura do aparelho traseiro;
- painel remoto detalhado mostra energia, processamento, memória, FPS, latência e perfil energético;
- avisos visuais destacam bateria baixa, temperatura elevada, CPU alta, pouca RAM e telemetria desatualizada;
- o limite de bateria baixa configurado no aparelho traseiro é enviado ao receptor para que os dois celulares usem o mesmo critério;
- a telemetria continua sendo complementar: falha do endpoint `/status` não derruba a transmissão de imagem.

### Evolução 1.0.41

- Modo Bike passa a aplicar os perfis Normal, Economia e Economia extrema ao pipeline real de monitoramento e ao Modo Câmera;
- intervalo de captura/análise é limitado conforme o perfil, sem aumentar a frequência configurada pelo usuário;
- transmissão LAN recebe teto de FPS e compressão JPEG adaptativa, com menor resolução/qualidade nos perfis econômicos;
- brilho do Uai Sentinela no celular traseiro pode ser reduzido durante a operação e é restaurado ao finalizar;
- telemetria local passa a reunir bateria, estado/origem/corrente aproximada de carga, temperatura, brilho, CPU, núcleos e memória;
- a própria tela Modo Bike mostra essas condições em tempo real;
- Saúde do sistema e relatório de diagnóstico foram ampliados com as mesmas métricas;
- status LAN e status do Modo Câmera já podem carregar a telemetria quando a opção de envio estiver ativa, preparando a Etapa 3;
- bateria baixa gera aviso local durante a operação, sem repetir continuamente.

### Evolução 1.0.40

- novo item `Modo Bike` em Configurações → Monitoramento;
- ativação persistente para identificar o aparelho que ficará na traseira da bicicleta;
- perfis Normal, Economia e Economia extrema com metas de IA/transmissão;
- preferências para reduzir atividade da tela, manter telemetria remota e avisar bateria baixa;
- arquitetura preparada para a próxima etapa aplicar os perfis ao pipeline real e transmitir as condições do aparelho traseiro.

### Evolução 1.0.39

- nova tela inicial explica câmera, notificações e rede local/dispositivos próximos, com botões para permitir ou abrir os ajustes do Android;
- Monitor ao vivo passa a usar o título curto `Ao vivo`, e o chip `Status` foi substituído por `Painel`;
- textos longos da interface foram ajustados para reduzir sobreposição e melhorar clareza em telas estreitas;
- seleção de fonte foi redesenhada em cartões explicativos para câmera local, RTSP e outro celular;
- pareamento com outro celular pode ser preenchido pelo QR do Modo Câmera, além da entrada manual de endereço/chave;
- pista complementar de presença humana usa movimento + aparência de pele para tentar reconhecer mão/braço muito próximos quando o detector principal perde o corpo completo;
- memória visual do alerta reduz novas falas para o mesmo objeto após pequenas perdas/reidentificações;
- seleção visual da fonte não usa mais `Radio.groupValue/onChanged`, removendo os avisos que bloqueavam `flutter analyze` no Flutter 3.44.

### Evolução 1.0.38

- áudio único fornecido pelo usuário foi separado em dez arquivos WAV curtos e incluído em `custom_audio/`;
- slots específicos adicionados para `person_entered`, `person_exited`, `vehicle_entered`, `vehicle_exited`, `animal_entered` e `animal_exited`;
- detecção de pessoa/veículo/animal/objeto e alertas de câmera usam as gravações incluídas quando disponíveis;
- `animal_entered` e `animal_exited` continuam em fallback TTS porque essas duas frases não estavam presentes na gravação recebida;
- a cópia Android atual também recebe os WAVs em `res/raw`, enquanto o bootstrap continua reconstruindo esses recursos a partir de `custom_audio/`.

### Evolução 1.0.37

- o detector de movimento deixa de comparar apenas luminância e passa a considerar também distância RGB, capturando mudanças de cor que poderiam ter brilho semelhante;
- cada detecção confirmada recebe uma assinatura visual leve de cor extraída do próprio `RgbFrame`;
- pessoas usam pistas aproximadas de cor no tronco e nas pernas, enquanto veículos/animais usam histograma de cor do recorte interno;
- `ObjectTracker` combina IoU, distância, tamanho, previsão de movimento, família semântica e semelhança de aparência;
- a identidade pode permanecer em memória por até 12 s após uma perda do detector, sem manter o objeto como visível, permitindo reaquisicao do mesmo ID;
- alertas normais passam a usar a família + ID estável (`person/vehicle/animal`) em vez do rótulo bruto, evitando nova fala quando `car` oscila para `truck` ou `cat` para `dog`;
- falas de entrada/saída do mesmo ID/área recebem uma janela curta antichatter de 5 s; os eventos continuam sendo registrados;
- áudios próprios podem substituir o TTS por arquivo opcional em `custom_audio/`; se o arquivo não existir, o TTS continua sendo usado automaticamente;
- testes novos cobrem movimento por diferença de cor, extração de aparência e reaquisicao visual do mesmo objeto.

### Áudios personalizados

A biblioteca padrão contém 78 avisos e pode ser gerenciada dentro do próprio app em `Configurações → Geral → Áudios e voz`. Cada slot pode ser ouvido, substituído por um arquivo do aparelho, gravado pelo microfone e restaurado ao padrão. Personalizações ficam no armazenamento privado e têm prioridade sobre `custom_audio/`; o TTS continua como fallback de segurança. O diretório `custom_audio/` permanece como fonte versionada dos áudios padrão usados pelo build. Consulte `custom_audio/README.md` para detalhes.

### Evolução 1.0.36

- classes monitoradas são filtradas dentro do detector antes do limite de resultados; objetos irrelevantes do COCO não consomem mais as vagas reservadas à saída útil;
- confiança adaptativa considera também o tamanho da caixa: objetos pequenos podem entrar com score menor, mas precisam de mais confirmação temporal;
- movimento separado gera focos separados, preservando o zoom da segunda passagem;
- uma varredura multiescala controlada alterna dois tiles sobrepostos ou tenta um recorte de reaquisicao do objeto recém-perdido;
- a passagem extra é limitada e espaçada (~1,6 s) para equilibrar alcance e consumo;
- duplicatas fortemente sobrepostas da mesma família são consolidadas, reduzindo troca `car/truck` ou `cat/dog` sobre o mesmo objeto;
- novos testes cobrem os planejadores e políticas da detecção 1.0.36.

### Evolução 1.0.35

- removido o import redundante de `dart:typed_data` em `SharedLocalCameraService`;
- mantido integralmente o pipeline de detecção aprimorado da 1.0.34;
- `tool/verify_project.sh` passa a bloquear a reintrodução desse import redundante;
- versão, metadados e tela de mudanças sincronizados em `1.0.35+35`.

### Evolução 1.0.34

- `EfficientDet-Lite0` passa a ser o detector principal; `SSD MobileNet V1` permanece como fallback automático quando o modelo principal não estiver disponível ou não for compatível com o runtime do aparelho;
- o pré-processamento passa a usar **letterbox**, preservando a proporção do frame em vez de esticar 720×480 para um tensor quadrado; as caixas são remapeadas de volta para o frame original;
- a confiança configurada pelo usuário continua sendo a referência, mas Pessoa, Automóvel e principalmente Animal recebem uma pequena margem de candidatura; detecções abaixo do limiar principal só avançam depois de confirmação temporal em frames coerentes;
- detecções fortes continuam entrando imediatamente, evitando acrescentar atraso artificial quando a IA está segura;
- o modo **Somente movimento** deixa de apagar objetos apenas porque ficaram parados: a presença é revalidada periodicamente e o movimento passa a controlar principalmente economia e elegibilidade de alerta;
- quando existe movimento localizado e a primeira inferência não encontra objeto útil, o Uai Sentinela recorta e amplia somente aquela região para uma segunda tentativa, reduzindo o custo em comparação com duas inferências permanentes;
- resultados da passagem normal e ampliada são mesclados com supressão de duplicatas;
- tempos padrão das Regras Inteligentes foram reduzidos para 600 ms em veículos, 800 ms em animais e 1,2 s em outros objetos; Pessoa continua sem espera adicional; perfis personalizados são preservados;
- novos testes cobrem letterbox/remapeamento, limiares adaptativos, confirmação temporal, mesclagem de passagens e região de foco do movimento.

### Evolução 1.0.33

- um único pipeline `SharedLocalCameraService` atende Monitor e Modo Câmera, evitando múltiplos `CameraController` e o erro CameraX de combinação de superfícies;
- visualizador web abre pelo endereço limpo e autentica com chave separada; link automático usa fragmento `#key`, cria sessão por cookie e limpa a barra do navegador;
- página web não depende mais de MJPEG: consulta estado real e carrega `/frame.jpg` somente quando a sequência muda;
- status web diferencia servidor ativo de frames ativos e mostra FPS/clientes reais;
- Diagnóstico e Saúde do sistema também separam servidor LAN ativo de frames LAN recentes, evitando indicar transmissão funcional quando a página abre sem imagem;
- reação padrão da câmera local passa a 400 ms e saída de rastreamento a 1 s, com migração apenas dos antigos valores padrão;
- TTS descarta mensagens antigas, prioriza o alerta mais recente e protege transições/alertas de câmera contra falas genéricas; alertas são emitidos antes da gravação do Histórico;
- watchdog verifica o fluxo a cada 3 s e reinicia o pipeline compartilhado se a câmera congelar;
- Foreground Service recebe heartbeat do Flutter e sinaliza quando o serviço Android ficou vivo sem o monitor Dart;
- segundo plano operacional exige serviço + heartbeat + frames reais;
- Monitor ao vivo e Modo Câmera usam tela imersiva; demais telas permanecem edge-to-edge;
- Monitor e Modo Câmera usam leases do Foreground Service; desligar um deles não derruba o serviço ainda necessário pelo outro.
- voz, som/vibração e notificação são disparados em paralelo, sem esperar a fala terminar.

### Evolução 1.0.32

- corrigida a precedência da expressão Kotlin em `localNetworkPermissionStatus()`, envolvendo o valor booleano de `canRequest` entre parênteses antes de associá-lo à chave do `mapOf`;
- `android/.../MainActivity.kt` e `tool/android/MainActivity.kt` permanecem sincronizados, evitando que o bootstrap do workflow restaure a versão incorreta;
- verificação preventiva agora exige a forma segura da expressão nativa;
- metadados sincronizados com `1.0.32+32`.

### Evolução 1.0.31

- chave da URL LAN usa percent-encoding canônico, com espaços como `%20` em vez de `+`;
- o mesmo formato é usado no endereço compartilhado e no stream MJPEG interno;
- a validação da chave no servidor permanece equivalente, pois os parâmetros são decodificados antes da comparação;
- verificações preventivas e metadados sincronizados com `1.0.31+31`.

### Evolução 1.0.30

- corrigido o import do modelo `CameraHealthState` no `MonitorController`;
- corrigida a inferência `num`/`double` no `StorageSizeFormatter`;
- metadados, testes de versão e verificações preventivas sincronizados com `1.0.30+30`.

### Evolução 1.0.29

- Diagnóstico passa a usar um snapshot único do estado e dos registros técnicos; tela, TXT exportado, cópia e compartilhamento usam a mesma captura;
- botão **Exportar** gera `uaisentinela_diagnostico_*.txt` e o compartilhamento usa a folha nativa do Android;
- Saúde do sistema separa serviço Android, câmera, frames, monitoramento IA, transmissão LAN, clientes, permissões e segundo plano;
- serviço Android ativo sem frames não é considerado monitoramento funcionando;
- frames congelados expiram por heartbeat, derrubando corretamente câmera/IA e a transmissão LAN operacional;
- memória e armazenamento usam formatação única em B/KB/MB/GB/TB;
- Armazenamento e backup também usa os valores formatados;
- telas técnicas receberam ajuda curta pelo botão **?**;
- testes novos cobrem formatação, estados da Saúde, expiração de frames, diagnóstico e exportação.

### Evolução 1.0.28

- pacote Dart renomeado para `uaisentinela`;
- namespace/applicationId Android migrados para `alsistemas.uaisentinela`;
- canais nativos e alias interno atualizados para a identidade `uaisentinela`;
- protocolo de pareamento atualizado para `uaisentinela://pair`, sem hífen;
- artifact e empacotamento de fonte usam a identidade técnica `uaisentinela`;
- corrigido o lint `use_null_aware_elements` em `BackgroundMonitorService`;
- removido import redundante de `dart:typed_data` em `MonitorLanStreamService`;
- testes e verificação preventiva atualizados para a nova identidade e versão.

### Evolução 1.0.27

- monitor ativo abre automaticamente um servidor HTTP somente na interface de rede local, na porta `8766`;
- outro celular na mesma rede pode assistir no navegador usando o endereço exibido no botão **Rede local** do monitor;
- a transmissão usa MJPEG e reaproveita os mesmos `RgbFrame` do pipeline existente, sem instanciar outra câmera;
- endereço inclui chave aleatória por sessão e endpoints de quadro/status também exigem a chave;
- contador de visualizadores aparece no monitor;
- servidor LAN acompanha o ciclo de vida da fonte: encerra quando o monitor para, sai do horário ou troca/reinicia a fonte;
- Android 16/17 recebe declaração e bridge de permissão de rede local/dispositivos próximos, com pedido em runtime quando exigido ou quando um socket é bloqueado;
- falha ou recusa da permissão LAN não impede o monitoramento local/IA de continuar.

### Evolução 1.0.26

- câmera solicitada na primeira abertura e revalidada antes de iniciar monitoramento local;
- concessão da permissão no botão Iniciar prossegue automaticamente no mesmo fluxo;
- foreground service usa tipo `camera` para câmera local e `specialUse` para fontes sem câmera;
- serviço é iniciado antes da câmera local quando Segundo plano está habilitado;
- notificação permanente acompanha o estado real do fluxo e avisa quando frames deixam de chegar;
- tela bloqueada/minimização mantêm CPU e câmera em execução dentro das permissões do Android;
- watchdog tenta recuperar a câmera se frames pararem;
- `START_NOT_STICKY` evita notificação órfã após morte do processo;
- Modo Câmera também usa foreground service durante transmissão local.

### Evolução 1.0.25

- nome público alterado para **Uai Sentinela** em metadados, interface, notificações nativas, Manifest e documentação;
- versão atualizada para `1.0.25+25`;
- tema padrão de novas instalações alterado de Sistema para **Escuro**;
- preferências já salvas continuam sendo respeitadas;
- `applicationId` e namespace Android foram mantidos nesta etapa para não transformar a atualização em um aplicativo separado nem perder os dados locais;
- verificação preventiva ampliada para validar identidade, versão e tema padrão.

### Evolução 1.0.24

- seleção de objetos reduzida a três grupos: **Pessoas**, **Automóveis** e **Animais**;
- Automóveis agrupam carro, moto, ônibus e caminhão; Animais usam apenas classes úteis do modelo;
- classes antigas continuam compatíveis internamente, mas não aparecem na interface, alertas ou Histórico;
- migração automática das seleções antigas para os novos grupos;
- navegação principal simplificada para **Início | Histórico | Monitor | Câmeras**;
- Configurações e Diagnóstico saem da barra inferior e ficam centralizados na engrenagem;
- Configurações reorganizadas em Monitoramento, Alertas, Aparência, Armazenamento, Sistema, Diagnóstico, Sobre e uma seção Avançado separada;
- Histórico responde “quem ou o que passou na frente da câmera?”, com filtros por grupo e câmera;
- eventos técnicos de obstrução, deslocamento, conexão e erros ficam fora do Histórico e permanecem no Diagnóstico;
- tema **Sistema / Claro / Escuro** e cores **Turquesa / Azul / Roxo / Laranja**, persistidos localmente;
- Central multicâmera deixa explícito que adicionar câmeras não ativa contador;
- arquitetura possui apenas uma flag futura, desativada por padrão, para eventual contagem individual por câmera;
- textos de rastreamento, áreas, entrada/saída, confiança, intervalo da IA e repetição de alertas foram simplificados;
- corrigido o lint `use_build_context_synchronously` que bloqueava o workflow Android APK 22.

### Evolução 1.0.23

- QR Code no **Modo Câmera** com endereço local e chave temporária da sessão;
- botão **Escanear QR do celular** na Central multicâmera;
- QR versionado com esquema próprio `uaisentinela://pair`, sem aceitar links genéricos;
- validação do endereço e da chave antes do pareamento;
- teste real do endpoint `/status` antes de permitir salvar a câmera;
- se o mesmo endereço já existir, a chave é atualizada sem duplicar o cadastro;
- leitura manual por endereço + chave continua disponível;
- seleção de IP local prioriza faixas IPv4 privadas para reduzir erros em aparelhos com múltiplas interfaces;
- `mobile_scanner` usa o mecanismo de leitura embarcado no APK para manter o fluxo de QR utilizável offline.

### Evolução 1.0.22

- Central multicâmera em grade responsiva para retrato e paisagem;
- atualização automática de disponibilidade a cada 15 segundos;
- probes de conexão em paralelo para não bloquear a lista câmera por câmera;
- estado online/offline/desativado, latência e último evento por câmera;
- editar, renomear, ativar/desativar e remover RTSP/celulares remotos;
- `cameraId` persistido nos eventos para manter a origem correta após renomear;
- reconexão contínua do celular remoto após perdas transitórias;
- workflow com cobertura de testes salva como artifact.

### Correção 1.0.20

- corrige a troca de IDs observada quando dois objetos iniciam um cruzamento em sentidos opostos;
- a primeira velocidade realmente observada deixa de ser amortecida contra uma velocidade zero fictícia;
- a suavização continua sendo aplicada nas atualizações seguintes, preservando estabilidade contra jitter;
- mantém intacto o teste de regressão que detectou a falha: a correção foi feita no algoritmo, não no teste;
- não remove nem simplifica nenhuma função existente.

### Correção 1.0.19

- corrige os erros de `flutter analyze` encontrados no workflow Android APK 18;
- mantém valores de integridade da câmera tipados como `double`;
- usa `VideoSourceState.streaming` para a câmera remota online;
- remove uso depreciado do `RadioListTile` na tela de presets;
- não remove nem simplifica nenhuma função existente.

### Fontes de vídeo

- câmera local do dispositivo;
- câmera IP/Wi‑Fi por RTSP;
- outro celular Android em **Modo Câmera**, pela mesma rede Wi‑Fi ou hotspot;
- troca de fonte durante a sessão de monitoramento;
- Central multicâmera com status online/offline e acesso rápido.

O modo de celular remoto usa HTTP apenas dentro da rede local configurada pelo usuário. Não existe servidor de nuvem intermediário.

## IA e monitoramento

- SSD MobileNet V1 local com LiteRT/TensorFlow Lite;
- confiança e frequência de análise configuráveis;
- filtro de movimento antes da IA;
- proteção contra movimento causado pela própria câmera;
- filtro visual por Pessoas, Automóveis e Animais;
- Regras Inteligentes por Pessoa, Automóvel e Animal;
- até 6 áreas de monitoramento editáveis sobre o vídeo;
- rastreamento individual com IDs;
- detecção de entrada e saída por área;
- caixas de detecção com nome, confiança e ID;
- anti-repetição considerando o `trackId` quando disponível;
- detecção de câmera obstruída ou deslocada;
- agenda semanal;
- Foreground Service opcional.

### Rastreamento 1.0.18

O `ObjectTracker` deixou de usar associação simples por primeira correspondência e passou a ordenar pares globalmente usando:

- classe;
- IoU;
- distância entre centros;
- tamanho da caixa;
- posição prevista;
- velocidade suavizada;
- tempo desde o último frame.

Isso reduz trocas de ID em cruzamentos, pequenas oclusões e objetos próximos. Continua sendo rastreamento heurístico: não é reconhecimento facial, biometria nem identificação permanente de pessoas.

## Alertas configuráveis

Cada perfil pode combinar independentemente:

- voz/TTS;
- som;
- vibração;
- notificação Android.

Também é possível personalizar frases para:

- pessoa;
- automóvel;
- animal;
- entrada em área;
- saída de área;
- câmera obstruída;
- câmera deslocada;
- grupo + área específica.

As regras específicas usam seletores em português e as áreas já cadastradas. Os marcadores `{objeto}` e `{area}` podem ser usados nas mensagens.

## Clipes reais

`ClipRecorderService` mantém um buffer dos frames já analisados. Quando um evento confirmado dispara a gravação:

1. reúne contexto anterior e posterior;
2. tenta gerar MP4/H.264 no Android via `MediaCodec` + `MediaMuxer`;
3. associa o arquivo ao mesmo evento do Histórico;
4. se o encoder nativo não estiver disponível ou falhar, usa GIF como fallback quando configurado.

A duração é configurável entre **3 e 20 segundos**. O Histórico continua aceitando os GIFs das versões anteriores e também reproduz MP4.

## Modo Câmera e Central multicâmera

### Modo Câmera

Um celular pode publicar sua câmera apenas na rede local. O app mostra:

- endereço local;
- chave de sessão;
- preview;
- estado da transmissão.

No aparelho Central, o fluxo recomendado é **Configurações → Monitoramento → Multicâmera → Escanear QR do celular**. O cadastro manual por endereço + chave permanece disponível como alternativa.

### Central multicâmera

Gerencia:

- câmera deste aparelho;
- câmeras RTSP;
- celulares remotos.

Cada entrada mostra estado online/offline/desativado, latência, último evento conhecido e atalho para monitorar. A Central atualiza os estados automaticamente a cada 15 segundos, permite renomear/editar e usa um `cameraId` estável para manter os eventos associados mesmo depois de uma mudança de nome. As fontes continuam usando o mesmo pipeline de IA, regras, eventos e clipes.

## Histórico e estatísticas

O Histórico persiste localmente:

- data/hora;
- categoria (Pessoa, Automóvel ou Animal) e confiança;
- fonte/câmera;
- bounding box;
- foto do frame;
- clipe GIF ou MP4;
- área;
- `trackId`;
- tipo de evento de passagem: alerta, entrada ou saída.

Obstrução, deslocamento, conexão e erros técnicos ficam no **Diagnóstico**, fora deste Histórico.

A tela Estatísticas calcula, sem nuvem:

- total por período;
- eventos do dia;
- eventos por categoria;
- eventos por área;
- eventos por câmera;
- movimento por hora;
- horário de maior movimento.

## Armazenamento, backup e exportação

A política de armazenamento permite definir:

- limpeza automática;
- retenção por dias;
- limite máximo de espaço para fotos e vídeos;
- limpeza manual.

O backup portátil salva regras, áreas, agenda, presets e preferências, mas **não exporta credenciais sensíveis**. A exportação de eventos cria um `eventos.json` acompanhado das fotos e clipes existentes.

## Segurança das credenciais RTSP

Na persistência Android, a URL RTSP com credenciais e outros segredos de câmera são protegidos com **AES-GCM usando uma chave armazenada no Android Keystore**.

O arquivo JSON de configurações não grava a URL RTSP sensível em texto puro. Se o Keystore falhar no Android, o app não degrada a credencial para Base64 como substituto de criptografia.

Backups portáteis removem credenciais. Ao restaurar um backup no mesmo aparelho, credenciais já existentes só são reaproveitadas quando o endpoint continua compatível.

## Segundo plano e recuperação

O Foreground Service continua opt-in e usa notificação persistente + `PARTIAL_WAKE_LOCK`. Ele usa o tipo `camera` quando algum recurso ativo precisa da câmera local e `specialUse` quando somente fontes sem câmera permanecem. Monitor e Modo Câmera mantêm leases independentes para que um recurso não encerre o serviço necessário pelo outro.

Na 1.0.33 o serviço usa `START_STICKY`, mas um heartbeat do Flutter impede que a simples existência do serviço seja confundida com monitoramento funcional. Se o processo Dart deixar de responder ou os frames congelarem, a notificação informa a falha e solicita reabertura quando a recuperação automática não conseguir restabelecer a câmera. Um serviço nativo órfão sem heartbeat por 1 minuto se encerra para não manter wake lock indefinidamente.

O estado do monitoramento e da agenda é registrado para recuperação. Após reinício do aparelho, atualização do pacote ou encerramento da tarefa, o app avalia se o perfil/horário permitem retomada.

**Limitação do Android:** versões modernas podem impedir que um aplicativo reabra câmera silenciosamente a partir do boot/background. Nesses casos, o `MonitorRecoveryReceiver` mostra uma notificação de retomada. Ao tocar, a Home consome o pedido e inicia o monitoramento. O aplicativo não tenta contornar restrições do sistema.

## Saúde do Sistema

O painel mostra, quando disponível:

- fonte/câmera;
- estado da IA;
- FPS de análise;
- bateria;
- temperatura da bateria;
- armazenamento livre/total;
- memória usada pelo processo;
- Foreground Service;
- erros/avisos recentes;
- estado da integridade da câmera.

Nenhum valor é inventado: métricas indisponíveis aparecem como **Indisponível**.

## Presets

- **Casa:** alertas moderados para rotina normal;
- **Ausente:** maior sensibilidade, segundo plano e integridade da câmera;
- **Noite:** menos ruído sonoro e repetição mais espaçada;
- **Personalizado:** preserva ajustes manuais.

Aplicar um preset não remove áreas, grupos selecionados nem a fonte de vídeo.

## Interface

A identidade visual continua compacta, agora com a organização da 1.0.24:

- dashboard compacto;
- navegação **Início, Histórico, Monitor e Câmeras**;
- uma única engrenagem para Configurações;
- Diagnóstico dentro de Configurações, separado do Histórico;
- vídeo dominante no monitor;
- detecções recolhíveis;
- retrato e paisagem;
- tema Sistema/Claro/Escuro e cor principal persistente;
- estados de cor semânticos e funções técnicas agrupadas em Avançado.

Sobre, Mudanças e Doações continuam disponíveis. A chave PIX exibida é `adriedson@outlook.com` e possui botão de cópia.

## Identidade do aplicativo

O nome público definitivo nesta etapa é **Uai Sentinela**. `app_identity.json` registra a identidade exibida e também documenta os identificadores técnicos Android mantidos por compatibilidade.

O `applicationId` e o namespace atuais foram preservados intencionalmente para permitir atualização sobre instalações existentes e manter os dados locais. Alterá-los exigiria uma migração separada, pois o Android passaria a tratar o pacote como outro aplicativo.

## Estrutura principal

```text
lib/
  controllers/        pipeline e estado do monitoramento
  core/               metadados, fonte e estados comuns
  models/             configurações, eventos, zonas, presets e saúde
  screens/            dashboard, monitor, eventos e módulos de ajustes
  services/           IA, regras, rastreamento, clipes, backup, saúde etc.
  sources/            câmera local, RTSP e celular remoto
  widgets/            overlays e navegação reutilizável

tool/
  android/             código nativo preservado pelo bootstrap
  bootstrap_android.sh recria a plataforma Android sem perder integrações
  fetch_model.sh       obtém o modelo quando o pacote usa placeholder
  verify_project.sh    verificações preventivas
  package_source.sh    gera o ZIP do projeto-fonte

.github/workflows/android-apk.yml
app_identity.json
```

## Requisitos

- Flutter 3.44 ou superior;
- Android 10 / API 29 ou superior;
- Java 17 no build;
- voz pt-BR instalada para TTS;
- permissão de câmera;
- permissão de notificação quando o usuário quiser notificações no Android 13+;
- acesso à rede local para RTSP/celular remoto.

## Build e validação

```bash
flutter pub get
bash ./tool/verify_project.sh
flutter analyze
flutter test
flutter build apk --release
```

O workflow `.github/workflows/android-apk.yml` mantém as mesmas validações, mas no release usa `setup-gradle@v6` + Gradle 9.1.0 para gerar universal e três ABIs em uma única `assembleRelease`; depois publica os APKs diretamente na GitHub Release e guarda apenas os relatórios técnicos como artifact separado. Para instalação em celulares atuais, o arquivo recomendado é o `arm64-v8a`; o `universal` mantém todas as arquiteturas.

O projeto-fonte pode ser empacotado com:

```bash
bash ./tool/package_source.sh
```

O empacotador preserva `.github/workflows/android-apk.yml`, `.gitignore`, scripts e demais arquivos necessários ao CI.

## Privacidade

- a IA roda localmente;
- não existe envio automático de vídeo para nuvem;
- o modo celular remoto usa a rede local definida pelo usuário;
- fotos, clipes, eventos, configurações e estatísticas ficam no aparelho;
- credenciais RTSP persistidas no Android são protegidas pelo Keystore;
- backups portáteis não incluem credenciais sensíveis.

Detalhes técnicos: `docs/TRANSMITTER_EXCLUSIVE_290.md`.

### Controle remoto e IA na 1.0.294

A câmera remota agora apresenta Zoom (+, − e restaurar) e Resolução em janelas próprias; informações detalhadas abrem pelo ícone de ajuda junto ao Wi-Fi. A imagem não repete o nome do transmissor no rodapé. EfficientDet-Lite0 passa a ser o modelo de partida, inclusive no Automático; o YOLO26s permanece selecionável manualmente. Perfis antigos com padrão YOLO migram uma vez para Lite0 (schema 9).


Planejamento 1.0.373: busca de cidades em tela cheia, data de partida obrigatória e mapa-base online inicial.
