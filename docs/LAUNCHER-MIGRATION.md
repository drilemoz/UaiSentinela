# Migração incremental para Kotlin — Uai Sentinela

Base: ZIP 1.0.404+404. Primeira etapa: 1.0.405+405, mantendo o versionamento sequencial e o mesmo identificador e assinatura. A versão 2.0 será reservada para a migração nativa mais madura.

## Como experimentar
1. Instale o APK da 405 com a mesma assinatura.
2. No Sentinela, abra Ajustes → Preferências → Tela inicial do Android.
3. A prévia não modifica o launcher padrão. Use Definir início e confirme no seletor Android apenas se desejar.
4. O botão Abrir Sentinela abre o aplicativo Flutter completo, incluindo todos os módulos e o atualizador existente.
5. Para retornar ao launcher original, use Ajustes na tela nativa ou Ajustes do Android → Apps → Apps padrão → App de início. Não é necessário root.

## Arquitetura
- `LauncherActivity`: HOME opcional em tarefa própria, interface nativa Android Views em Kotlin (sem novo framework ou dependência nesta etapa).
- `LauncherDesign`: tokens claros/escuros de `lib/core/uaisentinela_design.dart`, radius 18 dp, leitura da preferência de tema existente em `filesDir/appearance_settings.json`, fallback para o tema do sistema. Os componentes Material Flutter não são reutilizáveis diretamente. Acentos personalizados, demais telas e widgets ainda não foram migrados.
- `LauncherApps`: consulta somente atividades MAIN/LAUNCHER do perfil atual, ordena e usa o componente explícito para abrir. Não pede acesso global aos pacotes. Atualiza ao retomar; não mantém serviço permanente. Perfis de trabalho e atalhos especiais não contemplados nesta etapa.
- Telemetria: usa `BatteryReader` e a formatação de `BatteryTimeEstimate` já existentes, somente a cada 15 s enquanto a Activity está ativa. Não inicia serviços ou sensores extras sem ação do usuário.
- Ponte Flutter `uaisentinela/launcher`, método `openPreview`; cópias nativas e manifesto sincronizados com bootstrap.
- Aplicativo principal continua Flutter. Não há duplicação de APKs ou pacote de dados, nem mudança no atualizador, assinatura ou SDK 36. A seleção automática de ABI da 404 continua disponível.

## 1.0.406 — Organização HOME
- Início mostra relógio, bateria e favoritos. O botão Aplicativos alterna para a gaveta; a busca fica disponível apenas na gaveta. Não há título de marca no topo.
- Pressionar um ícone abre opções para fixar/remover e abrir informações do Android. A ordem de inclusão de até 24 favoritos é persistida localmente em SharedPreferences privadas, por componente. Aplicativos ausentes não aparecem na grade.
- Home, botão de retorno e Voltar da gaveta retornam à tela inicial. Engrenagem permite trocar o launcher ou abrir configurações do Android. A tela continua independente do Flutter.
- A escolha do launcher padrão continua voluntária. Perfis de trabalho, gestos, widgets e ordenação manual ainda não implementados.

## 1.0.407 — Dock e organização manual
- `LauncherDock` mantém até quatro componentes ordenados na chave privada `dock` de `launcher_home`. Favoritos existentes permanecem independentes, e o dock começa vazio.
- Menu por toque longo permite adicionar/remover do dock e mover itens de ambas as listas uma posição por vez; configurações permitem limpar o dock após confirmação.
- Área inferior alterna início/gaveta por toque ou gesto vertical. Relógio permite abrir gaveta por toque ou gesto para cima. A grade conserva a rolagem própria. Dock fica fora da grade e é ocultado na gaveta.
- Perfis de trabalho, widgets, arrastar e soltar e gestos globais continuam fora deste lote.

## 1.0.408 — Personalização
- Engrenagem → Personalizar aparência: tema herdado, sistema, claro ou escuro; ícones de 36/44/52/56 dp (dock limitado a 48 dp); grade automática ou até 3–6 colunas separadas. A largura disponível limita o número efetivo.
- Nomes dos favoritos e do dock opcionais; nomes na gaveta permanecem visíveis para facilitar a busca. Dock, fundo e cartão de bateria podem ser ocultados. Ocultar bateria interrompe sua leitura na HOME; não afeta os demais módulos.
- Salvar confirma e recria a tela; Cancelar descarta. Restaurar altera só preferências visuais, preservando os atalhos. Sem novas dependências, permissões ou alteração da assinatura.

## 1.0.409 — Energia nativa
- Painel de energia aberto pelo cartão ou menu, com dados reais de BatteryReader e previsão existente.
- Um único ciclo de 15 s, atualização manual e fechamento ao pausar. A leitura da HOME é suspensa na gaveta ou quando o cartão estiver oculto, salvo se o painel estiver aberto.
- Potência líquida da bateria não equivale à geração solar; estado Android e fluxo líquido apresentados separadamente.

## Próximos lotes (proposta)
1. Validar HOME em aparelho real; melhorar organização manual, gestos e navegação.
2. Migrar configuração e painel de energia; reaproveitar serviços Kotlin.
3. Migrar atualizador e implementar transferências persistentes (adiadas nesta versão).
4. Migrar monitoramento, mapas e viagens em lotes com testes de paridade.
5. Avaliar Compose se necessário; manter a interface nativa leve. Integração online depende do AL Sistemas.

Não remover Flutter antes de confirmar equivalência de funcionalidades, estabilidade, armazenamento e recuperação. O tamanho do APK ainda inclui os recursos Flutter e modelos de IA; a tela HOME nativa não implica redução imediata do pacote completo.

## 1.0.412 — Desempenho e memória
- Carrega nomes e componentes dos aplicativos antes dos ícones; ícones são solicitados somente pelas células exibidas.
- Cache de ícones limitado a 4 MiB, com fila limitada e proteção contra células recicladas.
- Reaproveita a lista ao retomar, invalida por mudanças de pacotes e libera cache sob pressão de memória.

O limite se refere ao cache, não à RAM total do launcher. A fila descarta solicitações antigas em caso de saturação; uma célula pode manter o ícone genérico até ser vinculada novamente. Medir em aparelho real antes de afirmar ganho quantitativo.

## 1.0.413 — Organização por arrastar e soltar

- Modo Organizar na tela inicial, com arraste dos favoritos e do dock.
- Reordenação persistente e cópia entre favoritos e dock, respeitando os limites de cada área.
- Menu de ações preservado; arrastes locais cancelados ao sair do modo ou mudar a lista de aplicativos.

Limitações: arraste somente no início, alvos visíveis, sem rolagem automática. A cópia entre listas nunca elimina a origem.

## 1.0.414 — Pastas de aplicativos

- Pastas de aplicativos na tela inicial, com criação, renomeação e exclusão confirmada.
- Atalhos adicionados por menu de aplicativos, com remoção individual e ordem persistente das pastas.
- Favoritos, dock, arraste e cache de ícones preservados; sem novas permissões ou dependências.

Pastas ficam em faixa horizontal independente da grade; criação/adição por menu, sem arraste para pastas. O dock e os favoritos continuam independentes.

## 1.0.415 — Widgets e atalhos internos

- Widgets internos opcionais de memória, armazenamento e tempo ligado na tela inicial.
- Até quatro atalhos rápidos configuráveis para energia, atualizações e ajustes do Android.
- Preferências independentes e leitura apenas quando o widget está visível, reaproveitando o ciclo existente.

LauncherWidgetPolicy concentra IDs estáveis, limites e formatação de tempo ligado. LauncherWidgetSettings mantém preferências privadas e edição com confirmação. LauncherWidgetStrip compõe uma faixa horizontal opcional, anterior às pastas, reutilizando o ciclo de 15 s da HOME. Os atalhos abrem os módulos nativos já existentes ou Intents de ajustes; não alteram configurações do sistema diretamente. Sem serviço adicional, permissões ou dependências. O Android AppWidgetHost e os atalhos dinâmicos de terceiros ficam fora deste lote.

## 1.0.416 — Integração dos módulos

- Menu nativo de módulos e sete novos atalhos configuráveis para telas existentes.
- Energia e atualizações permanecem nativos; demais módulos abrem o Flutter somente ao toque.
- Ponte interna de uso único, respeitando configuração inicial e modo de transmissão exclusiva.

Acesso em Engrenagem → Módulos do Sentinela e Engrenagem → Widgets e atalhos. O limite de quatro atalhos continua válido. As sete telas Flutter só são abertas no modo normal, após a configuração inicial. A caixa de pedidos em memória expira após 120 segundos e consome um pedido por vez; não é uma rota pública ou Intent externo. Ao retornar ao launcher, os favoritos e demais preferências permanecem intactos. Não foram migradas as telas completas de mapas, viagens, câmeras, histórico, Meu celular, ajustes ou saúde do sistema. Não há nova permissão ou dependência.

## 1.0.417 — Preparação AL Sistemas

- Painel nativo AL Sistemas com diagnóstico local da rede e estado explícito da sincronização.
- Identidade aleatória da instalação, criada somente por ação do usuário e armazenada sem backup.
- Descritor local versionado e atalho configurável; nenhum envio de dados ou endpoint presumido.

Acesso em Engrenagem → AL Sistemas ou pela faixa Widgets e atalhos. A rede é avaliada pelo Android apenas ao abrir ou atualizar o painel; internet validada não significa servidor acessível. Criar ID gera um UUID v4 privado, persistente na instalação, sem identificador de hardware e sem backup. O descritor local contém esquema, ID, pacote e versão instalada. A integração online permanece desativada até validar o contrato real do AL Sistemas; não há autenticação, envio, fila de sincronização nem rastreamento implementados. Nenhuma permissão ou dependência adicional.

## 1.0.418 — Reformulação visual
- Tela inicial redesenhada com cartão de relógio, fundo em degradê e feedback de toque.
- Estilos Painel e Compacto, com adaptação automática em janelas baixas.
- Controles superiores roláveis e limitados à altura disponível, preservando espaço para a grade.

Engrenagem → Personalizar aparência → Estilo da tela inicial. Painel é o padrão; Compacto reduz espaços e tamanho do relógio sem alterar o tamanho escolhido dos ícones. Abaixo de 600 dp de altura, o layout se compacta automaticamente. Em retrato, o painel superior pode rolar e usa até 48% da altura disponível (40% no modo compacto); em paisagem permanece na coluna lateral rolável. Nenhuma mudança na organização persistida, nos módulos, no atualizador ou na integração offline. Sem permissões ou dependências novas. A aparência ainda precisa ser verificada em aparelho, inclusive com fontes grandes e IME.

## 1.0.427 — Arraste, pastas e dock

- Arraste de atalhos da área de trabalho ou dock para pastas existentes, preservando a origem.
- Alvo Nova pasta no modo Organizar, com confirmação de nome antes de gravar.
- Seletores diretos de aplicativos no dock e nas pastas, respeitando limites e duplicidades.

No modo Organizar, arraste um atalho para uma pasta existente ou para + Pasta. O novo alvo abre a edição do nome antes de criar a pasta; cancelar não grava nada. A cópia entre áreas não apaga o atalho original. Soltar sobre outro aplicativo na grade continua trocando posições. O botão de adição do dock abre o seletor sem sair da HOME, e o menu Organizar de cada pasta oferece Adicionar aplicativo. As pastas continuam compartilhadas entre páginas em uma faixa própria. Arraste direto da gaveta, criação de pasta por sobreposição de dois ícones e arraste de membros para fora da pasta permanecem pendentes. Sem alterações no HOME, permissões ou dependências.

## 1.0.428 — Widgets redimensionáveis

- Redimensionamento vertical de widgets externos com controle deslizante e confirmação de altura.
- Limites de tamanho definidos pelo provedor, com opção de restaurar a altura padrão.
- Preservação do vínculo existente e ajuste da dimensão comunicada ao Android.

Em Widgets externos, selecione Redimensionar altura, ajuste o controle e confirme Salvar. Cancelar não grava; Padrão restaura a altura inicial indicada pelo provedor. O limite local é 64 a 480 dp, respeitando os limites verticais válidos do provedor dentro dessa faixa. Widgets sem redimensionamento vertical usam altura fixa. A altura antiga é mantida no journal e limitada na renderização, sem alterar o ID ou exigir nova autorização. Dimensões reais continuam informadas por updateAppWidgetSize. Um widget por vez, largura integral da faixa compartilhada, sem arraste de bordas ou posicionamento em células. Sem novas permissões ou dependências.

## 1.0.429 — Experiência da área de trabalho

- Área de trabalho sem botões fixos de adição e ajustes, com relógio removível e dock inicial.
- Arraste local da gaveta para a área de trabalho, dock e pastas, com proteção dos atalhos existentes.
- Configurações em categorias e nomes personalizados por componente, com restauração do nome original.

O relógio digital com data aparece na primeira página e pode ser ocultado pelo menu da área de trabalho ou pela categoria Área de trabalho. O dock é inicializado apenas se nunca foi configurado, usando aplicativos instalados que o Android consegue resolver para telefone, mensagens, navegador e câmera; pode ter menos de quatro atalhos. Na gaveta, mantenha um ícone pressionado e arraste para a HOME; soltar em célula vazia fixa o atalho; destinos ocupados não substituem outros apps. O arraste é local e preserva origem. Leitores de tela mantêm o menu de ações. O ícone Configurações do launcher na gaveta é interno, não um APK separado. Toque prolongado em um ícone fixado ou no dock abre menu contextual compacto; Renomear atalho altera o nome exibido em todas as ocorrências do mesmo componente, sem alterar o aplicativo instalado; Restaurar remove o nome personalizado. O seletor múltiplo continua como alternativa pelo menu contextual da área de trabalho. Os controles inferiores de adicionar e ajustes foram removidos; permanece o acesso à gaveta. O relógio usa TextClock nativo, em faixa compartilhada somente na primeira página, não é widget externo arrastável. As categorias preservam todos os comandos anteriores. Sem novas permissões ou dependências.

## 1.0.430 — Gestos personalizáveis

- Gestos configuráveis nas quatro direções da área de trabalho.
- Acesso à gaveta e troca de páginas por deslizamento na grade, com proteção contra conflitos de toque.
- Menu de gestos com restauração dos padrões.

Configurações do launcher > Gestos. Padrões: cima abre gaveta, esquerda avança página, direita volta página, baixo desativado. Cada direção aceita nenhuma ação, gaveta, próxima/anterior página, ajustes, módulos ou energia. A detecção atua na grade da área de trabalho, não intercepta widgets, dock, gaveta, modo Organizar, arraste ou exploração por toque. Se houver rolagem vertical disponível, ela tem prioridade. Os controles anteriores permanecem como alternativa acessível.

## 1.0.431 — Backup e restauração do launcher

- Exportação local da organização e das preferências do launcher em JSON.
- Importação com validação de formato e confirmação antes de substituir configurações.
- Preservação das credenciais, dos dados do Sentinela e dos vínculos de widgets externos.

Configurações do launcher > Backup e restauração. Exportação e importação pelo seletor de documentos Android. O arquivo contém apenas preferências permitidas: páginas, células, dock, pastas, nomes, aparência, relógio, widgets internos e gestos. Não inclui chaves, telemetria, fotos, papel de parede ou IDs de widgets externos. A restauração substitui essas preferências somente após validar e confirmar; os aplicativos não são instalados pelo backup. Atalhos indisponíveis permanecem armazenados. Se uma gravação falhar, tenta restaurar as preferências anteriores. Sem novas dependências ou permissões.

## 1.0.432 — Estabilização e diagnóstico

- Proteção da tela HOME contra encerramento indevido ao pressionar Voltar.
- Diagnóstico nativo com histórico de incidentes, memória, etapas e exportação TXT.
- Compatibilidade de navegação Android 12 e registro de falhas de widgets e atualizações.

A causa do fechamento no Moto G60 ainda não foi confirmada. O diagnóstico diferencia encerramento do Android, ANR e exceções registradas. O caminho é Configurações do launcher > Diagnóstico do launcher padrão > Exportar TXT. Sem novas dependências, permissões ou alterações no workflow.

A lógica de Voltar exige confirmação positiva de outro HOME e papel não concedido, sem terminar uma Activity que já serviu como HOME. Callback preditivo isolado em classe API 33. Diagnóstico compartilhado com o gravador existente, seleção restrita de campos e gravação do TXT fora da thread de interface.

## 1.0.433+433 — Ciclo de vida e abertura de aplicativos

- Abertura de aplicativos pela API oficial do launcher Android.
- Proteção contra toques duplicados e reconstruções redundantes ao retornar à HOME.
- Diagnóstico de foco, tarefas e pressão de memória sem identificar aplicativos externos.

A causa dos fechamentos do ChatGPT e da ausência nos recentes permanece não confirmada. A API LauncherApps pode aplicar a mesma política de tarefas que o Intent anterior; o envio bem-sucedido não prova que o aplicativo permaneceu ativo. Mantidos manifesto, afinidades HOME/Flutter, exclusão apenas do launcher nos recentes, SDK 36 e workflow. Sem novas permissões ou dependências.

## 1.0.434+434 — Dock transparente e gaveta central

- Gaveta de aplicativos fixa no centro do dock, com quatro posições para atalhos.
- Dock transparente por padrão, com espaçamentos uniformes e sem segunda barra na HOME.
- Preservação dos atalhos existentes, gestos, personalização e acesso à gaveta com dock oculto.

A atualização aplica uma migração única do fundo do dock para transparente, inclusive em instalações existentes; a opção de fundo pode ser reativada depois nas configurações. A ordem persistida dos quatro atalhos não muda. A gaveta não ocupa uma posição de aplicativo nem recebe atalhos por arraste; posições vazias permanecem na barra. O controle inferior antigo fica visível apenas na gaveta ou se o dock estiver oculto. Sem mudanças nas regras de abertura dos apps, diagnóstico, widgets, relógio, permissões, SDK 36 ou workflow.

[Notas](RELEASE-1.0.434.md) · [Validação](VALIDATION-1.0.434.md)


## 1.0.440+440 — Revisão de estabilidade

- Relatórios do launcher não aparecem após minimizar a HOME.
- Diagnóstico distingue instâncias simultâneas e registra o horário real dos eventos.
- Revisão de regressões e roteiro de teste de aplicativos recentes no Android 12.

A revisão mantém a API LauncherApps, a afinidade da HOME, os limites de cache e a temporização sob demanda. O diálogo de diagnóstico invalida pedidos visuais ao pausar, sem cancelar exportação explícita de TXT; os registros de ciclo de vida distinguem instâncias por identidade e removem instâncias destruídas. Os eventos guardam o horário de entrada na fila, não o de processamento. A causa do desaparecimento do ChatGPT não foi comprovada; o aplicativo só tem acesso a seus próprios dados de diagnóstico. Sem mudanças de SDK, permissões ou dependências.

[Notas](RELEASE-1.0.440.md) · [Validação](VALIDATION-1.0.440.md)


## 1.0.441 — Integração do catálogo de módulos

A HOME continua nativa e abre os módulos Flutter existentes sob demanda. A fábrica `SharedModule` centraliza destinos, não processos, serviços ou persistência. Quatro rotas gerais são acrescentadas ao menu sem alterar os IDs antigos dos atalhos. Auditoria e sequência de consolidação em `INTEGRACAO-MODULOS-441.md`.

## 1.0.444 — Backup geral

- Backup geral reúne perfil de monitoramento, aparência e organização da HOME.
- Importação e exportação JSON pela tela compartilhada, com suporte aos formatos legados.
- Validação antes de restaurar, reutilização do motor nativo e atualização da HOME ao retornar.

O formato geral `uaisentinela-settings`, esquema 2, contém `profile`, `appearance` e `launcher` (Android). Aceita o esquema 1 geral sem campo format e o esquema 1 `uaisentinela-launcher`. O menu HOME abre Armazenamento e backup do Sentinela. A interface antiga foi mantida no código para limpeza futura; o motor de validação e gravação é reaproveitado. A importação de arquivo usa SAF Android (2 MiB de limite geral e 256 KiB para HOME), confirmação explícita e validação de todos os blocos antes de escrever. O backup geral não inclui arquivos de mídia, papel de parede, IDs de widgets externos, chaves de APIs, userinfo RTSP ou chave de acesso remoto; os nomes dos apps, URLs e parâmetros de conexão (inclusive consultas potencialmente sensíveis) podem estar presentes. Não é um backup completo de todos os dados do aplicativo. A exportação externa cria também uma cópia local. A restauração de perfil propaga falhas de escrita; HOME tenta rollback das próprias seções. As três persistências não formam uma transação única: uma falha de E/S após a validação pode deixar restauração parcial e é sinalizada. A HOME é recriada uma vez ao retomar após a restauração. Sem dependências, permissões ou alterações de workflow.
