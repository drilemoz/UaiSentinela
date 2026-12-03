part of 'app_info_screen.dart';

const _release197 = _ReleaseCard(
          version: '1.0.197',
          changes: [
            'Pipeline estabilizado após a inclusão do monitor de uso de dados.',
            'Agendador periódico de telemetria agora é reaproveitado de forma segura.',
            'Áudio global, rádio persistente e uso de dados continuam preservados.',
          ],
        );

const _release196 = _ReleaseCard(
          version: '1.0.196',
          changes: [
            'Áudio global com diagnóstico de TTS, player, foco, saída e volume.',
            'Rádio minimizável e persistente, com estado no mapa e controles na notificação.',
            'Uso de dados por período, recurso e viagem, com economia e alertas configuráveis.',
          ],
        );

const _release195 = _ReleaseCard(
          version: '1.0.195',
          changes: [
            'Painéis do mapa padronizados como janelas centralizadas, incluindo instrumentos, áudio, busca, opções e pontos.',
            'O resumo principal agora usa o nome Pontos próximos.',
            'Rádio online com busca pública, favoritas, localização disponível, volume e controles de reprodução.',
          ],
        );

const _release194 = _ReleaseCard(
          version: '1.0.194',
          changes: [
            'Corrigidos os cinco avisos de controle de fluxo que bloqueavam o flutter analyze.',
            'Preservados o mapa Bike, rádio online, alertas, ETA e seleção livre.',
            'Novidades e metadados sincronizados com o build 194.',
          ],
        );

const _release193 = _ReleaseCard(
          version: '1.0.193',
          changes: [
            'Modo foco, relógio e bateria na tela inteira do mapa.',
            'Seleção livre, pontos salvos, ETA e velocidade ESP32 ou GPS.',
            'Alertas, vias destacadas, rádio online e painel central da bike.',
          ],
        );

const _release192 = _ReleaseCard(
          version: '1.0.192',
          changes: [
            'Corrigido o erro de escopo do HUD compacto que interrompia a análise estática.',
            'Removida uma asserção nula redundante apontada pelo analisador Dart.',
            'A navegação compacta ao lado de Gravar continua com o mesmo comportamento visual.',
          ],
        );

const _release191 = _ReleaseCard(
          version: '1.0.191',
          changes: [
            'A próxima instrução da rota minimizada agora fica ao lado do botão Gravar no rodapé.',
            'Novas navegações entram compactas por padrão para liberar mais área útil do mapa.',
            'Tocar no resumo inferior ou no card superior expande novamente o painel completo.',
          ],
        );

const _release189 = _ReleaseCard(
          version: '1.0.189',
          changes: [
            'A tela principal abre antes da preparação de ESP32, sensores Bike e alertas.',
            'Etapas demoradas de inicialização agora têm limite de espera e recuperação.',
            'A preparação de voz/TTS não mantém mais a abertura presa indefinidamente.',
          ],
        );

const _release188 = _ReleaseCard(
          version: '1.0.188',
          changes: [
            'Mapa com painel escuro para telemetria, locais próximos e resumo de rota com horário de chegada.',
            'Toque no nome de uma localidade para detalhes e use o cartão para adicionar parada ou navegar.',
            'Novidades são apresentadas após a abertura inicial e marcadas como vistas apenas ao tocar Entendi.',
          ],
        );

const _release187 = _ReleaseCard(
          version: '1.0.187',
          changes: [
            'A tela de novidades acompanha corretamente a versão instalada.',
            'A validação da atualização ficou mais consistente entre desenvolvimento e entrega.',
            'Mapa, Bike/ESP32, IA e recursos offline mantêm o comportamento anterior.',
          ],
        );

const _release186 = _ReleaseCard(
          version: '1.0.186',
          changes: [
            'A entrega dos painéis de instrumentos foi estabilizada para o pipeline de build.',
            'Clima, GPS, Velocidade, Altitude, Bússola e Bike mantêm o comportamento introduzido na versão anterior.',
            'A análise estática foi limpa sem desativar regras ou esconder avisos.',
          ],
        );

const _release185 = _ReleaseCard(
          version: '1.0.185',
          changes: [
            'Os cinco cards do mapa agora abrem painéis de instrumentos responsivos em vez de popups simples.',
            'Clima exibe 12 horas de previsão; GPS classifica a qualidade da localização; Altitude mostra perfil real e amplitude do percurso.',
            'Velocidade ganhou mostrador e comparação com a média; Bússola ganhou rosa dinâmica, fonte ativa e troca de orientação.',
          ],
        );

const _release184 = _ReleaseCard(
          version: '1.0.184',
          changes: [
            'A busca do mapa passou a sugerir cidades e locais conforme a digitação usando cache e dados offline.',
            'O mapa ganhou botão e painel Bike integrados ao ESP32 com os dois pneus visíveis ao mesmo tempo.',
            'Perda rápida de pressão agora é detectada por histórico temporal e confirmada antes de alertar.',
          ],
        );

const _release182 = _ReleaseCard(
          version: '1.0.182',
          changes: [
            'O painel de navegação pode ser minimizado para liberar a visão do mapa sem encerrar a rota.',
            'Rotas alternativas ficam integradas ao card e mostram distância, tempo e diferença antes da seleção.',
            'Próximos pontos mostra um resumo dos pontos úteis e muda para Próximos na rota durante a navegação.',
          ],
        );

const _release181 = _ReleaseCard(
          version: '1.0.181',
          changes: [
            'Próximos pontos aplica automaticamente mudanças de raio, categorias e busca ao redor/no caminho.',
            'Pesquisa de destinos mostra Navegar; toque livre no mapa abre informações, Navegar e Adicionar parada.',
            'POIs já anunciados por voz permanecem lembrados durante a sessão e Categorias ocupa menos altura.',
          ],
        );

const _release180 = _ReleaseCard(
          version: '1.0.180',
          changes: [
            'O painel de navegação ficou maior e mais visual, com próxima manobra, distância, tempo, média e progresso em destaque.',
            'Água, comida, descanso e parada aparecem no card somente quando existem pontos reais carregados; sem dado, o app mostra --.',
          ],
        );

const _release179 = _ReleaseCard(
          version: '1.0.179',
          changes: [
            'A pesquisa do mapa mostra dados salvos imediatamente e usa uma consulta curta para cidades próximas antes de ampliar a região em segundo plano.',
            'Ao entrar diretamente no mapa, nenhuma câmera inicia sozinha; câmeras abertas pelo mapa podem ser encerradas ao ocultar ou minimizar para poupar bateria.',
            'Uma opção fixa controla a economia de bateria das fontes abertas pelo mapa, enquanto câmeras herdadas do Monitoramento continuam sob controle do Monitoramento.',
          ],
        );

const _release178 = _ReleaseCard(
          version: '1.0.178',
          changes: [
            'No mapa, um toque na imagem de qualquer PiP abre a mesma câmera em tela inteira sem trocar a fonte.',
            'Dois toques na visualização cheia ou o botão de minimizar retornam ao mapa e preservam o estado dos PiPs.',
          ],
        );

const _release177 = _ReleaseCard(
          version: '1.0.177',
          changes: [
            'Manutenção dos builds 136 e 137 restaura os rótulos das categorias na pesquisa do mapa sem mudar o comportamento da busca, dos POIs ou da navegação.',
          ],
        );

const _release176 = _ReleaseCard(
          version: '1.0.176',
          changes: [
            'O planejamento Bike ganhou uma média aprendida a partir de percursos válidos gravados no próprio aparelho.',
            'O usuário escolhe se quer usar a média aprendida no ETA; a média manual continua preservada e o histórico pode ser apagado.',
          ],
        );

const _release175 = _ReleaseCard(
          version: '1.0.175',
          changes: [
            'Rotas Bike longas agora podem ser divididas em dias conforme a média e o limite diário configurados.',
            'O plano prioriza cidades, comunidades e campings conhecidos próximos da rota e sinaliza claramente quando a parada é apenas aproximada.',
          ],
        );

const _release174 = _ReleaseCard(
          version: '1.0.174',
          changes: [
            'A navegação de bicicleta passou a usar velocidade média e horas de pedal por dia configuradas para calcular o tempo.',
            'As preferências ficam salvas e as alternativas de rota usam a mesma estimativa personalizada.',
          ],
        );

const _release173 = _ReleaseCard(
          version: '1.0.173',
          changes: [
            'Nova lupa pesquisa cidades, comunidades, endereços e pontos sem substituir Locais próximos.',
            'A pesquisa também funciona offline com localidades indexadas e pontos já salvos.',
          ],
        );

const _release172 = _ReleaseCard(
          version: '1.0.172',
          changes: [
            'Manutenção do build 134 removeu o último aviso restante do analisador Dart sem alterar o comportamento da navegação 3D.',
            'Mapa, rota, clima, ESP32, fallback 2D e demais recursos permanecem funcionalmente iguais à versão anterior.',
          ],
        );

const _release171 = _ReleaseCard(
          version: '1.0.171',
          changes: [
            'Manutenção do build 133 removeu avisos do analisador Dart sem alterar o comportamento do mapa 3D, clima ou navegação.',
            'A versão mantém integralmente câmera 3D, rota, prédios opcionais, fallback 2D e integração ESP32 da entrega anterior.',
          ],
        );

const _release170 = _ReleaseCard(
          version: '1.0.170',
          changes: [
            'A entrega final do mapa 3D da 1.0.169 agora está empacotada na versão 1.0.170, mantendo câmera suave por transporte, rota destacada e prédios 3D opcionais.',
            'Clima ESP32 + online, navegação 2D/3D, fallback 2D e os demais recursos do mapa permanecem no mesmo fluxo.',
          ],
        );

const _release169 = _ReleaseCard(
          version: '1.0.169',
          changes: [
            'A câmera da navegação 3D ficou mais suave e adapta zoom, inclinação e avanço visual para bicicleta, moto, carro e caminhada.',
            'Curvas, manobras e aproximação ao destino agora usam transições mais graduais, sem fabricar direção quando sensor, GPS ou rota não fornecem rumo real.',
            'Rota, posição e destino ganharam mais contraste e permanecem acima dos prédios 3D nos temas Padrão, Escuro, Alto contraste e Bike/Viagem.',
            'Prédios 3D continuam opcionais conforme o style disponível; relevo 3D real permanece desativado até existir API e fonte de elevação compatíveis.',
          ],
        );

const _release168 = _ReleaseCard(
          version: '1.0.168',
          changes: [
            'O HUD do mapa ficou mais compacto, com badge de locais legível, dock lateral uniforme e card de locais próximos menor.',
            'A navegação inferior agora usa duas linhas e uma barra fina de progresso, preservando próxima manobra, distância, tempo restante e encerramento.',
            'Foram adicionados os temas Padrão, Escuro, Alto contraste e Bike/Viagem, com modos Manual, Sistema e Dia/noite.',
          ],
        );

const _release167 = _ReleaseCard(
          version: '1.0.167',
          changes: [
            'Bicicleta, Moto, Carro e A pé agora aparecem em uma única linha compacta antes de calcular a rota.',
            'Configurações do mapa foram reorganizadas em blocos expansíveis de Busca, Categorias, Alertas, Áudio, Mapas offline, Gravação de percurso e Navegação.',
            'Categorias usam uma grade uniforme e os controles de raio, busca no caminho e distância de alerta ficaram mais compactos.',
          ],
        );

const _release166 = _ReleaseCard(
          version: '1.0.166',
          changes: [
            'O mapa ganhou um mini-card de clima com temperatura e origem ESP32, Online ou Misto.',
            'O popup de clima combina sensores reais do ESP32 com previsão online apenas para os dados que o hardware não fornece.',
            'Atualização manual, cache local e fala do clima foram integrados aos controles existentes do mapa.',
          ],
        );

const _release165 = _ReleaseCard(
          version: '1.0.165',
          changes: [
            'O diagnóstico exportado do mapa 3D mantém sanitização de URLs e segredos usando sintaxe compatível com o analisador Dart.',
            'A telemetria compacta e clicável da 1.0.164 permanece preservada sem alteração de dados ou fontes.',
          ],
        );

const _release164 = _ReleaseCard(
          version: '1.0.164',
          changes: [
            'Velocidade, Altitude, Bússola e GPS agora usam mini-cards mais baixos para liberar mais área do mapa.',
            'Os quatro mini-cards são clicáveis e abrem detalhes próprios sem retirar o usuário da navegação.',
            'Velocidade mostra atual, média, máxima, fonte e precisão quando disponíveis; Altitude mostra valor, precisão vertical, fonte e atualização.',
            'GPS mostra status, precisão, coordenadas, velocidade, heading, altitude e horário somente quando esses dados existem de verdade.',
          ],
        );

const _release163 = _ReleaseCard(
          version: '1.0.163',
          changes: [
            'O mapa oferece orientação Norte, Direção e Rota com seleção inteligente entre bússola física, GPS e direção real do percurso.',
            'A navegação MapLibre 3D inicia por estágios e pode usar OpenFreeMap como alternativa ao style Stadia quando necessário.',
            'A Bússola abre detalhes de direção, graus, fonte real usada e permite trocar o modo de orientação.',
          ],
        );

const _release162 = _ReleaseCard(
          version: '1.0.162',
          changes: [
            'O controle rápido de áudio mantém Navegação, IA/Detecções e Pontos próximos independentes e persistentes no mapa.',
            'A segunda câmera permanece como visualização auxiliar; os alertas de IA continuam centralizados no pipeline principal de monitoramento.',
            'A popup Novidades da atualização continua exclusiva da versão instalada atual, sem acumular histórico.',
          ],
        );

const _release161 = _ReleaseCard(
          version: '1.0.161',
          changes: [
            'A popup Novidades da atualização agora mostra somente o conteúdo da versão instalada atual, sem acumular versões anteriores.',
            'O histórico completo continua disponível em Sobre > Mudanças, separado da popup automática de atualização.',
            'A camada opcional de prédios 3D passa a usar somente APIs públicas de estilo do MapLibre.',
          ],
        );

const _release160 = _ReleaseCard(
          version: '1.0.160',
          changes: [
            'O renderer 3D passa a usar mapa vetorial MapLibre, preferindo Stadia Outdoors quando configurado e usando OpenFreeMap Liberty sem chave.',
            'A câmera ajusta zoom e inclinação conforme velocidade e próxima manobra e mantém o usuário mais baixo na tela para mostrar mais rota à frente.',
            'Mover o mapa manualmente pausa o acompanhamento 3D e exibe Centralizar para retomá-lo.',
            'Prédios 3D são tentados sobre dados OpenMapTiles compatíveis sem comprometer a navegação se a camada não estiver disponível.',
          ],
        );

const _release159 = _ReleaseCard(
          version: '1.0.159',
          changes: [
            'O mapa ganhou um botão de áudio rápido junto aos controles laterais, inclusive durante o 3D.',
            'Navegação, IA/Detecções e Pontos próximos possuem controles separados e persistentes.',
            'Navegação e avisos de POIs não dependem mais da chave global usada pelo monitoramento da IA.',
            'O popup oferece Silenciar tudo e atalho para as configurações completas de Áudios e voz.',
          ],
        );

const _release158 = _ReleaseCard(
          version: '1.0.158',
          changes: [
            'Velocidade, altitude, bússola e GPS ganharam hierarquia visual mais clara, com o valor principal maior.',
            'Ícone e título usam um cabeçalho compacto e as unidades ficam menores para liberar espaço interno.',
            'Os quatro cards continuam quadrados e com a mesma altura do HUD anterior.',
            'Sem altitude ou precisão GPS válidas, o app mostra -- em vez de preencher informação inexistente.',
          ],
        );

const _release157 = _ReleaseCard(
          version: '1.0.157',
          changes: [
            'Bicicleta, Moto, Carro e A pé agora aparecem em uma grade 2 × 2 mais compacta e visual.',
            'O último perfil utilizado fica salvo e volta selecionado por padrão na próxima navegação.',
            'O seletor respeita a área segura inferior do Android em navegação por gestos e por três botões.',
            'Os quatro modos continuam usando perfis reais e distintos no cálculo da rota.',
          ],
        );

const _release156 = _ReleaseCard(
          version: '1.0.156',
          changes: [
            'Corrigido o Android-APK-119 no flutter analyze.',
            'O renderer MapLibre 3D agora importa diretamente a extensão usada para serializar o modo de transporte no diagnóstico.',
            'A correção preserva integralmente a estabilização e o fallback 2D → 3D da etapa anterior.',
          ],
        );

const _release155 = _ReleaseCard(
          version: '1.0.155',
          changes: [
            'Corrigida a tela preta ao entrar na navegação MapLibre 3D.',
            'O FlutterMap 2D permanece visível até mapa, estilo, rota, câmera e primeiro render do 3D estarem prontos.',
            'Falhas e timeout do MapLibre acionam fallback automático para 2D e ficam registradas no diagnóstico e na telemetria.',
            'Offline continua usando automaticamente o mapa 2D/MBTiles.',
          ],
        );

const _release154 = _ReleaseCard(
          version: '1.0.154',
          changes: [
            'Corrigido o Android-APK-117 no build release do MapLibre Android.',
            'O plugin Gradle ktlint exigido pelo maplibre_android 0.3.6 agora recebe uma versão explícita pelo pluginManagement.',
            'A correção é de infraestrutura de build e preserva a navegação 3D e o fallback 2D/offline.',
          ],
        );

const _release153 = _ReleaseCard(
          version: '1.0.153',
          changes: [
            'Corrigido o bloqueio do Android-APK-116 no flutter analyze.',
            'Removidas assertions ! redundantes no destino da navegação 3D.',
            'A correção não altera o comportamento do mapa 3D, roteamento, modos de transporte ou fallback 2D.',
          ],
        );

const _release152 = _ReleaseCard(
          version: '1.0.152',
          changes: [
            'Primeira etapa da navegação 3D: rotas online passam a usar um renderer MapLibre inclinado durante o acompanhamento.',
            'Antes de navegar, é possível escolher Bicicleta, Moto, Carro ou A pé.',
            'O perfil escolhido é enviado ao roteamento e persistido com o destino, preservando alternativas, voz e recálculo.',
            'O usuário pode voltar ao mapa 2D a qualquer momento; offline continua usando o renderer 2D existente.',
          ],
        );

const _release151 = _ReleaseCard(
          version: '1.0.151',
          changes: [
            'Corrigido o aviso de análise estática que bloqueava o Android-APK-114.',
            'Removido o estado interno de erro offline que era gravado, mas nunca lido pela interface.',
            'Falhas de abertura de MBTiles continuam registradas no log técnico sem mudar o comportamento do mapa offline.',
          ],
        );

const _release150 = _ReleaseCard(
          version: '1.0.150',
          changes: [
            'HUD do mapa reorganizado com engrenagem à esquerda, Perto/Região/Rota no topo e camadas em botão próprio.',
            'Velocidade, altitude, bússola e GPS agora usam cards quadrados mais legíveis.',
            'O botão de pontos próximos virou um marcador dedicado, a câmera ganhou atalho abaixo do card de locais e Gravar foi fixado no canto inferior direito.',
            'POIs abrem um card compacto com Detalhes/Navegar e o mapa volta a aceitar rotação manual por gesto.',
          ],
        );

const _release149 = _ReleaseCard(
          version: '1.0.149',
          changes: [
            'Mapa e Bike passam a limpar juntos a rota local quando a navegação é encerrada fora da tela do mapa.',
            'TTC antigo deixa de aparecer quando perde validade ou quando câmera/IA deixa de estar pronta.',
            'POIs offline rejeitam pacotes distantes e categorias desativadas somem imediatamente da interface.',
            'O mini mapa automático permanece disponível durante uma navegação ativa, mesmo com a bicicleta parada.',
          ],
        );

const _release148 = _ReleaseCard(
          version: '1.0.148',
          changes: [
            'GPS do mapa reduz amostras redundantes sem perder a precisão necessária para navegação Bike.',
            'POIs continuam precisos para alertas, mas a interface deixa de reconstruir a cada ponto do GPS.',
            'Buscas automáticas de POIs ganham cooldown e câmeras remotas deduplicam estados repetidos.',
          ],
        );

const _release147 = _ReleaseCard(
          version: '1.0.147',
          changes: [
            'Buildfix do Android-APK-110: corrigida a nulabilidade na política de voz que bloqueava o flutter analyze.',
            'Suporte offline deixa de chamar setState diretamente pela extension, eliminando avisos de membro protegido.',
            'Removidos avisos estáticos redundantes sem alterar navegação, POIs, offline ou layout do mapa.',
          ],
        );

const _release146 = _ReleaseCard(
          version: '1.0.146',
          changes: [
            'Navegação preserva a última rota viária conhecida quando a internet cai e deixa claro quando só há direção ao destino.',
            'POIs offline entram imediatamente durante perda de conexão e a busca online volta automaticamente após recuperação.',
            'O seletor de camada mostra Sem internet/Offline automático sem adicionar outra barra sobre o mapa.',
            'Controles, filtros, banner de navegação e PiPs foram compactados em retrato e paisagem para ampliar a área útil.',
          ],
        );

const _release145 = _ReleaseCard(
          version: '1.0.145',
          changes: [
            'Avisos de POIs respeitam categorias escolhidas, distância configurada, direção do deslocamento e pacotes offline.',
            'Cooldown global e consumo de marcos já ultrapassados evitam sequências repetitivas de avisos próximos.',
            'Navegação por voz anuncia próxima manobra e distância em marcos progressivos, com prioridade perto da conversão.',
            'Saída da rota, recálculo, rota recalculada e chegada recebem avisos falados usando as preferências globais de áudio/TTS.',
          ],
        );

const _release144 = _ReleaseCard(
          version: '1.0.144',
          changes: [
            'PiPs mostram IA ativa, IA desligada, aguardando frames, sem frames, analisando e possível erro da IA.',
            'Falhas da câmera local aparecem como Câmera indisponível; fontes de rede distinguem Conexão perdida.',
            'O estado Analisando só é permitido quando a IA está realmente habilitada e o detector está pronto.',
            'Câmeras abertas apenas para visualização deixam IA desligada explícita sem criar outro pipeline de análise.',
          ],
        );

const _release143 = _ReleaseCard(
          version: '1.0.143',
          changes: [
            'PiP da câmera analisada no mapa passa a mostrar aproximação de veículos usando o mesmo estimador TTC do Modo Bike.',
            'O indicador diferencia veículo sem aproximação, atenção, risco alto e risco crítico sem bloquear informações da navegação.',
            'Novo sistema global de Novidades da atualização aparece uma única vez por versão instalada e funciona offline.',
            'A versão instalada é lida do Android e o histórico exibido é persistido localmente por versão + build.',
          ],
        );

const _release142 = _ReleaseCard(
          version: '1.0.142',
          changes: [
            'Corrigido o Android-APK-107: o teste do painel de POI agora rola até a comodidade realmente ficar visível.',
            'A rolagem usa scrollUntilVisible e não depende mais de um deslocamento fixo que podia apenas expandir o painel.',
            'Nenhum comportamento de produção do mapa, painel de POI ou PiPs foi alterado neste buildfix.',
          ],
        );

const _release141 = _ReleaseCard(
          version: '1.0.141',
          changes: [
            'Corrigido o Android-APK-106: o teste do painel de POI agora rola a lista antes de validar comodidades fora da área inicial.',
            'A correção não altera o painel nem o PiP em produção; apenas torna o teste compatível com a construção lazy do ListView.',
            'flutter analyze já havia passado sem avisos no build 106; a falha estava isolada em um único teste de widget.',
          ],
        );

const _release140 = _ReleaseCard(
          version: '1.0.140',
          changes: [
            'PiPs lembram a visibilidade global e ganham atalho Mostrar câmera quando todas as janelas estiverem ocultas.',
            'Durante a navegação, câmeras grandes reduzem temporariamente para preservar rota e instruções sem perder o tamanho salvo.',
            'Encaixe automático evita duas câmeras no mesmo canto e mantém organização adequada em retrato e paisagem.',
          ],
        );

const _release139 = _ReleaseCard(
          version: '1.0.139',
          changes: [
            'POI selecionado ganha painel completo com categoria, distância, origem, endereço, horário, telefone, site, operador e comodidades.',
            'Endereço, telefone, site e coordenadas podem ser copiados rapidamente sem sair do mapa.',
            'Ação principal passa a ser Ir até lá, mantendo Mostrar no mapa como ação secundária.',
          ],
        );

const _release138 = _ReleaseCard(
          version: '1.0.138',
          changes: [
            'POIs preservam endereço, horário, telefone, site e comodidades quando essas informações estão disponíveis.',
            'Mapa ganha categorias próprias para camping, mirantes, cachoeiras e mercados, além de filtros Natureza e Bike/viagem.',
            'Pacotes offline preservam os dados enriquecidos e instalações antigas recebem as novas categorias sem reinstalação.',
          ],
        );

const _release137 = _ReleaseCard(
          version: '1.0.137',
          changes: [
            'Roteamento ciclável passa a solicitar até duas alternativas adicionais quando o servidor consegue fornecê-las.',
            'Mapa desenha as alternativas de forma secundária e mantém a rota ativa em destaque.',
            'Banner permite comparar distância e duração e trocar a rota ativa sem encerrar a navegação.',
          ],
        );

const _release136 = _ReleaseCard(
          version: '1.0.136',
          changes: [
            'Navegação guiada mostra instrução atual, próxima manobra, distância até a ação e progresso da rota.',
            'Saída confirmada da rota dispara recálculo automático a partir da posição atual, com proteção contra chamadas repetidas.',
            'Navegação restaurada recupera novamente a rota viária e mantém direção direta como fallback se o serviço falhar.',
          ],
        );

const _release135 = _ReleaseCard(
          version: '1.0.135',
          changes: [
            'Corrige o Android-APK-102, que parava no flutter analyze antes dos testes e do build Android.',
            'Remove cinco assertions nulas redundantes no card do POI selecionado, eliminando os avisos unnecessary_non_null_assertion.',
            'Mantém inalterados a rota ciclável, o HUD de navegação e o fallback por direção direta da 1.0.134.',
          ],
        );

const _release134 = _ReleaseCard(
          version: '1.0.134',
          changes: [
            'Mapa calcula rota viária real para bicicleta ao escolher um destino, desenhando o trajeto sobre as vias.',
            'HUD da navegação mostra distância e duração estimadas da rota ciclável.',
            'Se o roteamento online falhar, a navegação continua disponível por direção direta.',
          ],
        );

const _release133 = _ReleaseCard(
          version: '1.0.133',
          changes: [
            'Refinamento visual do mapa após revisão em vídeo: POIs agora usam clustering, densidade por zoom e cores/ícones por categoria.',
            'HUD fica mais leve: telemetria prioriza velocidade/altitude, lateral mantém zoom/seguir/opções e tempo/distância migram para a barra compacta de percurso.',
            'PiPs ganham bolha minimizada, duplo toque para tamanho, arranjo automático da segunda câmera e troca direta entre câmera 1 e 2 para fontes abertas pelo mapa.',
            'Barras do Android recebem contraste próprio sobre mapas claros e o card do POI não fica duplicado quando ele já virou destino de navegação.',
          ],
        );

const _release132 = _ReleaseCard(
          version: '1.0.132',
          changes: [
            'Correção do Android-APK-99: MapMonitoringScreen volta a importar explicitamente OfflinePoiPackage, eliminando dois erros undefined_class no flutter analyze.',
            'MapRouteService remove import redundante de flutter/foundation.dart, eliminando o issue unnecessary_import do analyzer.',
            'Verificador preventivo passa a exigir o import do modelo de pacote offline e a bloquear a reintrodução do import redundante.',
          ],
        );

const _release131 = _ReleaseCard(
          version: '1.0.131',
          changes: [
            'UX final do mapa: HUD responsivo em telas estreitas/paisagem, zoom consolidado e camadas acessíveis pelo chip superior sem duplicar controles.',
            'PiPs passam a respeitar zonas seguras do HUD e dos cards inferiores; persistência de posição foi corrigida e há ação para restaurar o layout.',
            'Ações do PiP foram condensadas em um menu para não cobrir a imagem em tamanhos pequenos; tela de GPS indisponível também segue o visual sem AppBar grande.',
            'Revisão final corrige atualização de pacotes offline para buscar dados novos pela internet sem apagar o cache salvo quando a atualização falha.',
          ],
        );

const _release130 = _ReleaseCard(
          version: '1.0.130',
          changes: [
            'Mapa passa a gerenciar duas câmeras diretamente: fonte local/traseira, frontal, RTSP, celular remoto, ESP32 e câmeras já abertas pelo Monitor.',
            'PiPs podem trocar fonte, minimizar, ocultar, alternar tamanho e encaixar nos cantos; posição, tamanho e estado visual ficam persistidos.',
            'Fontes abertas só pelo mapa são suspensas ao minimizar, ocultar ou mandar o app ao fundo, sem interromper a câmera de IA já usada pelo Monitor.',
            'Desempenho do mapa melhora com cronômetro isolado, GPS por consumidores, recálculo de POIs apenas em GPS novo e redução visual de percursos muito longos.',
          ],
        );

const _release129 = _ReleaseCard(
          version: '1.0.129',
          changes: [
            'Mapa ganha camadas Padrão, Bike/Viagem, Terreno, Topográfico e Satélite, preservando OSM como opção gratuita e usando a chave Stadia existente apenas quando necessária.',
            'Controles são reorganizados: funções secundárias passam para Opções, reduzindo a coluna permanente sem esconder Próximos pontos, offline e configurações.',
            'Próximos pontos passa a usar pacotes offline regionais com nome, área, data e quantidade de locais, incluindo migração da antiga lista única.',
            'POI selecionado permanece destacado com card compacto e ações; atualização automática passa a considerar movimento, tempo, direção e borda da área mesmo sem gravar percurso.',
          ],
        );

const _release128 = _ReleaseCard(
          version: '1.0.128',
          changes: [
            'Corrigido o Android-APK-95 que parava no flutter analyze por usar Icons.offline_map_rounded, inexistente no Flutter 3.44.9.',
            'O botão Mapas offline passa a usar download_for_offline_outlined, já compatível com a versão estável usada no workflow.',
            'Verificação preventiva passa a rejeitar o identificador de ícone inválido antes de uma nova tentativa de build.',
          ],
        );

const _release127 = _ReleaseCard(
          version: '1.0.127',
          changes: [
            'Mapa ganha visão à frente: ao seguir o GPS, o usuário fica abaixo do centro para mostrar mais estrada no sentido do deslocamento.',
            'Novo controle alterna Norte fixo e acompanhamento por direção, com rotação suavizada por dead-zone e sem tremedeira quando parado.',
            'Atalhos Perto, Região e Rota mudam rapidamente o enquadramento; Rota ajusta a câmera ao percurso gravado e/ou destino ativo.',
            'Preferência de orientação e visão de acompanhamento é persistida, e o mapa deixa de recentralizar a câmera a cada tick do cronômetro.',
          ],
        );

const _release126 = _ReleaseCard(
          version: '1.0.126',
          changes: [
            'GPS passa por filtro de precisão, ordem temporal, velocidade e deslocamento plausível antes de mover a posição do mapa.',
            'Gravação de percurso usa precisão mais rigorosa, suavização de posição/rumo e limiar contra jitter para evitar distância artificial.',
            'Gravar percurso fica separado de Navegar até: POIs podem virar destino persistente com distância e rumo direto.',
            'Persistência sobe para schema 3, preserva migração do estado anterior e corrige retomada após recriação do processo.',
          ],
        );

const _release125 = _ReleaseCard(
          version: '1.0.125',
          changes: [
            'Mapa completo passa a usar praticamente toda a tela, sem AppBar fixa, com controles flutuantes que respeitam notch e navegação.',
            'Próximos pontos agora aparece também no mapa como marcadores filtráveis, com lista, foco do ponto tocado, atualização e cache offline.',
            'Zoom, seguir GPS, câmeras, mapas offline, configurações e gravação de rota ficam acessíveis sobre o mapa em retrato e paisagem.',
            'Percursos quebram o segmento após saltos grandes de GPS e a busca no caminho se renova automaticamente durante rotas ativas.',
          ],
        );

const _release124 = _ReleaseCard(
          version: '1.0.124',
          changes: [
            'Sensores e recursos passam a mostrar separadamente leitura ativa, detecção do firmware, espera por leitura e estado offline.',
            'Sensor novo informado pelo ESP32 aparece como detectado e não configurado, com atalho para revisar o wizard.',
            'Firmware legado pode ter Hall, pneus, temperatura, bateria e energia inferidos pelos valores reais recebidos, mesmo sem capabilities.',
            'Wi-Fi, endpoint, uptime, sequência e reconexão ficam em Conexão, sem misturar rede com valores dos sensores.',
          ],
        );

const _release123 = _ReleaseCard(
          version: '1.0.123',
          changes: [
            'ESP32 ganha capacidade Energia separada da bateria do próprio módulo, permitindo monitorar a bateria principal sem acoplar as duas alimentações.',
            'Wizard aceita testes por power bank/tomada sem bateria e perfis de chumbo-ácido ou LiFePO₄ para a instalação definitiva.',
            'Preparados divisor de tensão, INA219, INA226, BMS e entrada solar; /config e telemetria ganham bloco de energia opcional.',
            'Card e diagnóstico passam a mostrar bateria principal, corrente, potência e solar sem confundir esses dados com a bateria do ESP32.',
          ],
        );

const _release122 = _ReleaseCard(
          version: '1.0.122',
          changes: [
            'A configuração do ESP32 passa para um assistente em 5 etapas: conexão, identificação, capacidades, ajustes e revisão.',
            'A busca inicial tenta o endereço informado e os candidatos 192.168.4.1/esp32.local, mantendo endereço e chave manual como opção.',
            'Sensores mostram apenas os ajustes relevantes; capacidades futuras continuam no mesmo cadastro e as detectadas pelo firmware são aproveitadas.',
            'Corrigido o Android-APK-90 removendo o import redundante apontado pelo flutter analyze e eliminado o botão duplicado de conexão.',
          ],
        );

const _release121 = _ReleaseCard(
          version: '1.0.121',
          changes: [
            'Telemetria ESP32 passa a ser lida continuamente pelo app, com descoberta automática de endpoints novos e compatibilidade com /status legado.',
            'Cada módulo mantém estado próprio de conexão, latência, RSSI, firmware, protocolo, bateria, falhas e próxima tentativa de reconexão.',
            'Vários ESP32 podem contribuir para o HUD ao mesmo tempo sem alternar a fonte; sensores ausentes deixam de gerar alertas falsos.',
            'Reconexão automática usa backoff e o diagnóstico/exportação passa a incluir o estado detalhado dos módulos ESP32.',
          ],
        );

const _release120 = _ReleaseCard(
          version: '1.0.120',
          changes: [
            'ESP32 passa a ser cadastrado como módulo independente; câmera vira uma capacidade opcional e continua aparecendo normalmente como fonte quando instalada.',
            'Cadastros antigos são migrados automaticamente e cada módulo pode guardar posição, capacidades, calibração, limites e intervalo de telemetria.',
            'A base já reconhece múltiplos moduleId e capacidades futuras como mmWave, térmico, ToF, ultrassom, GPS e atuadores.',
            'Timeout da telemetria acompanha o intervalo configurado e os limites de pressão/temperatura passam a controlar os alertas do HUD.',
          ],
        );

const _release119 = _ReleaseCard(
          version: '1.0.119',
          changes: [
            'A Home passa a usar os novos ícones transparentes de Ao vivo, Transmissão, Remoto e ESP32 diretamente nos cards.',
            'Os filtros do Histórico foram refeitos para manter ícones e rótulos Todos, Pessoas, Veículos e Animais alinhados sem check duplicado.',
            'Em Câmeras, Monitorar fica compacto ao lado do nome da câmera; abrir com segunda câmera continua disponível no menu.',
          ],
        );

const _release118 = _ReleaseCard(
          version: '1.0.118',
          changes: [
            'Perfis Bike passam a preservar mais informação visual: Economia usa 7 FPS/960 px/JPEG 76 e Economia extrema 5 FPS/800 px/JPEG 72.',
            'Áudios e voz ganhou controle por fala: cada aviso pode ser ativado ou silenciado individualmente, com ações para ativar ou silenciar todos.',
            'TTS de fallback fica desligado por padrão para evitar mistura de vozes; mensagens sem áudio integrado continuam configuráveis separadamente.',
            'As falas Bike/ESP32 deixam de ser marcadas como futuras e o emulador dispara áudios integrados para os cenários simulados.',
          ],
        );

const _release117 = _ReleaseCard(
          version: '1.0.117',
          changes: [
            'Home reorganizada em quatro cards compactos: Ao vivo, Transmissão, Remoto e ESP32; os cinco acessos rápidos ficam na mesma linha no celular.',
            'Bike deixa de ser um modo inicial e passa a ser um perfil em Ajustes > Bike e economia, sem apagar as preferências existentes.',
            'O emulador de sensores foi movido para a engrenagem da tela ESP32 e continua reutilizando o mesmo contrato de telemetria.',
            'Transmissão ganhou engrenagem para alterar Bike/economia sem trocar de modo, bateria do aparelho atual e política de frames separada da frequência da IA.',
          ],
        );

const _release116 = _ReleaseCard(
          version: '1.0.116',
          changes: [
            'Corrigido o Android-APK-84: os dois testes de layout compacto agora cabem sem RenderFlex overflow.',
            'Cards compactos da Home ganharam espaçamentos, ícones e tags mais densos sem remover título, descrição ou indicadores.',
            'Acessos rápidos foram reduzidos para manter Diagnóstico legível em células estreitas da grade responsiva.',
          ],
        );

const _release115 = _ReleaseCard(
          version: '1.0.115',
          changes: [
            'Home compactada em grade 2x2 com Monitor ao vivo, Modo transmissão, Modo Bike e acesso dedicado ao ESP32.',
            'ESP32 saiu da lista geral de Monitoramento em Ajustes e abre diretamente sua tela existente de módulo, sensores e câmera.',
            'Configurações do mapa e percurso ficaram mais compactas, com categorias, alertas, distâncias e ações offline reduzidas sem duplicar serviços.',
            'Acessos rápidos passam a usar grade responsiva para evitar rótulos cortados em celulares estreitos.',
          ],
        );

const _release114 = _ReleaseCard(
          version: '1.0.114',
          changes: [
            'Corrigido o Android-APK-82: ButtonStyle usa minimumSize compatível com Flutter 3.44.9.',
            'Corrigidos delimitadores no monitor multicâmera que geravam a cascata de erros de parser no analyzer.',
            'Toggles da Home atualizam o estado por helper do próprio State e warnings privados sem uso foram removidos.',
          ],
        );

const _release113 = _ReleaseCard(
          version: '1.0.113',
          changes: [
            'Iniciado o redesign amplo com um design system compartilhado para tema, cards, botões, chips, painéis e navegação.',
            'A Home agora destaca Monitor ao vivo, Modo transmissão e Modo Bike, com acessos rápidos para Câmeras, Mapa, Histórico, Diagnóstico e Ajustes.',
            'Configurações técnicas do monitor foram preservadas e recolhidas em Preparar monitoramento para reduzir poluição visual sem remover funções.',
            'A navegação principal passa a incluir Ajustes como quinto destino e adota a mesma linguagem visual em retrato e paisagem.',
          ],
        );

const _release112 = _ReleaseCard(
          version: '1.0.112',
          changes: [
            'Mapa abre diretamente Próximos pontos, com filtros rápidos, distância, categoria e origem Online/Offline.',
            'Configurações do mapa e percurso ficam separadas na engrenagem, incluindo raio, categorias, alertas, dados e mapas offline.',
            'Câmera permite Ligada, Desligada ou Mapa, que expande para ocupar a área principal da transmissão.',
          ],
        );

const _release111 = _ReleaseCard(
          version: '1.0.111',
          changes: [
            'O botão Mapa passou a abrir o painel Mapa e percurso com busca por raio, lista de resultados e atalhos do mapa.',
            'A exploração consulta postos, restaurantes, paradas, oficinas, saúde, água/banheiro e rios/pontes.',
            'A lista pode ser salva para uso offline e alimentar alertas por fala e notificação.',
          ],
        );

const _release110 = _ReleaseCard(
          version: '1.0.110',
          changes: [
            'A fileira fixa do monitor agora tem cinco ações: Câmera, Mapa, Áudio, Painel e Ajustes.',
            'O botão Mapa mostra ou oculta o mini mapa diretamente e destaca o estado quando ele está visível.',
            'Corrigido o Android-APK-78: o ZIP-fonte volta a preservar o .gitignore exigido pela verificação de segurança da assinatura.',
          ],
        );

const _release109 = _ReleaseCard(
          version: '1.0.109',
          changes: [
            'O menu dos três pontinhos do monitor Ao vivo agora traz um atalho Mostrar mapa / Ocultar mapa, funcionando mesmo fora do modo bicicleta.',
            'Quando o mapa foi forçado ou ocultado, o mesmo menu oferece Mapa automático para voltar ao comportamento inteligente anterior.',
            'A preferência continua persistida no serviço de rota, então o estado escolhido é lembrado na próxima abertura do monitor.',
          ],
        );

const _release108 = _ReleaseCard(
          version: '1.0.108',
          changes: [
            'Corrigido o Android-APK-76 restaurando ic_launcher, LaunchTheme e NormalTheme que faltavam no projeto Android versionado.',
            'Recursos nativos agora ficam preservados no ZIP-fonte e são verificados antes do build.',
            'A compilação única de universal + três ABIs, o cache e o paralelismo continuam ativos.',
          ],
        );

const _release107 = _ReleaseCard(
          version: '1.0.107',
          changes: [
            'Corrigido o Android-APK-75, que falhava ao compilar o script Gradle Android antes de gerar os APKs.',
            'build.gradle.kts foi alinhado ao template oficial do Flutter 3.44.9: Kotlin explícito legado removido e compilerOptions moderno aplicado.',
            'A compilação única de universal + três ABIs, o cache e o paralelismo da 1.0.106 foram preservados.',
          ],
        );

const _release106 = _ReleaseCard(
          version: '1.0.106',
          changes: [
            'Workflow Android otimizado para gerar APK universal e APKs por ABI em uma única compilação Gradle.',
            'Cache e paralelismo do Gradle foram ativados; o projeto Android versionado deixa de ser recriado em todo build.',
            'setup-gradle foi atualizado para v6 e a coleta dos APKs agora usa o output-metadata do Android.',
          ],
        );

