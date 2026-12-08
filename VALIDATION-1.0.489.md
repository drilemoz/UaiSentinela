# Validação Uai Sentinela 1.0.489+489

Base exclusiva ZIP local 1.0.488+488, conferido no pubspec; AGENTS, README, CHANGELOG, ARCHITECTURE, release e validação anteriores consultados. Sem consulta remota por escopo.

## Implementação
- Registro local schema 4, leitura legada e schemas 2/3 mantida; campo opcional `cell` guarda posição lógica, quantidade de colunas, largura e altura em células. IDs existentes e transações são preservados; o modo anterior não muda até o usuário escolher uma posição. IDs não são exportados no backup.
- `LauncherWidgetGridPolicy`: retângulos de 1–4 células por dimensão, dentro de 24 posições lógicas; sem cruzar bordas da grade; atalhos disponíveis ou não têm prioridade. Em conflito entre widgets, o primeiro elegível vence. A escolha revalida a página, colunas, provedor e ocupação antes de salvar. Outros widgets com encaixe guardado também são considerados na escolha.
- Na HOME limpa, o gerenciador oferece tamanho em células e posição na página atual a provedores redimensionáveis nas duas direções. Opção de retorno à lista anterior. O relógio continua fora da região medida da grade, e seu editor bloqueia o acesso à camada de widgets. A camada não muda o número nem as posições dos atalhos. O widget usa o mesmo host e recebe as dimensões medidas. A rolagem recalcula a posição; só exibe o widget quando todas as células estão visíveis. A troca de página não recria host views por si só.
- Se a quantidade de colunas mudar, ocorrer colisão com atalho, o provedor ficar indisponível ou as dimensões não couberem, o widget fica na área vertical anterior e sua posição solicitada permanece guardada. Provedores sem resize nos dois eixos continuam na área vertical. A escolha de tamanho é em células e não em pixels; pode salvar uma posição que não cabe na área efetiva. Widgets em células não interceptam o relógio, dock ou gaveta. Não há arraste ou pinça físicos, redistribuição automática de atalhos nem ocupação de células por widgets internos. A rolagem e o encaixe em aparelhos pequenos exigem validação em Android.
- Dois contratos estáticos anteriores atualizados para schema 4, preservando os demais checks. Sem mudanças nas permissões, integração AL Sistemas, dependências, SDK 36 ou workflow.

## Testes efetivos
- 354 testes estáticos do launcher aprovados (3 novos), 32.983 verificações Kotlin/JVM de ocupação, retângulos e persistência lógica; regressão de 6.980 verificações (1.705 coleção, 5.231 largura/página, 25 vínculo, 19 altura).
- Nove testes de inicialização, versão, consistência, baseline e novidades aprovados. Verificador integral interrompido por timeout de 25 s: 14 grupos unittest aprovados, sem falha registrada até a interrupção. Suíte estática reexecutada após ajuste do texto de status.
- Flutter, Dart e Android SDK indisponíveis; analyze, flutter test, compilação e comportamento físico do widget pendentes. Testes JVM não executam as views Android.

## Homologação necessária
Atualizar sobre schema 3 com quatro widgets, manter vínculo em andamento e testar retorno à área vertical, colisões com aplicativos (inclusive indisponíveis), rolagem, mudança de orientação e colunas, página removida/reordenada, modo painel, limites do provedor e clock editor. Confirmar visibilidade, redimensionamento e interação do widget na tela física, além de navegação/drag dos aplicativos.
