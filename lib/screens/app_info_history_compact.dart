part of 'app_info_screen.dart';

const _compactRelease281 = _ReleaseCard(
          version: '1.0.281',
          current: false,
          changes: [
            'Atalhos QR, Celular, RTSP e ESP32 lado a lado em Câmeras.',
            'Informações sobre contagem disponíveis no ícone de ajuda.',
            'Câmera celular com cartão menor e evento em destaque.',
          ],
        );

const _compactRelease270 = _ReleaseCard(
          version: '1.0.270',
          changes: [
            'Verificação de versionamento agora acompanha automaticamente a versão do aplicativo.',
            'Ajustes do Ao vivo, mapa compacto, áudio e painel de sessão da versão anterior foram preservados.',
          ],
        );

const _compactRelease269 = _ReleaseCard(
          version: '1.0.269',
          changes: [
            'Botão Mapa do Ao vivo agora alterna para o mapa compacto da sessão.',
            'Botão Áudio abre popup/modal com acesso aos controles de voz e sons.',
            'Painel Status da sessão foi reorganizado com visual renovado e informações mais claras.',
            'Fotos de Eventos passam a abrir com fallback mais seguro, evitando fechamento inesperado.',
          ],
        );

const _compactRelease268 = _ReleaseCard(
          version: '1.0.268',
          changes: [
            'A câmera local passa a seguir o intervalo configurado, com até 4 FPS alvo.',
            'Intervalo e FPS esperado agora aparecem juntos no diagnóstico de vídeo.',
          ],
        );

const _compactRelease267 = _ReleaseCard(
          version: '1.0.267',
          changes: [
            'Compatibilidade do diagnóstico interativo com o analisador Flutter.',
          ],
        );

const _compactRelease202 = _ReleaseCard(
          version: '1.0.202',
          changes: [
            'Corrigido o teste das configurações do provedor de mapa para inicializar o binding Flutter antes de usar o path_provider.',
            'Corrigida a falha registrada no workflow Android 164 sem remover funcionalidades do mapa atual ou do Google Maps.',
          ],
        );

const _compactRelease194 = _ReleaseCard(
          version: '1.0.194',
          changes: [
            'A geração do APK foi estabilizada para concluir a atualização.',
            'Mapa Bike, rádio online, alertas e seleção livre continuam preservados.',
            'A tela de Novidades acompanha corretamente a versão instalada.',
          ],
        );

const _compactRelease187 = _ReleaseCard(
          version: '1.0.187',
          changes: [
            'A tela de novidades acompanha corretamente a versão instalada.',
            'A validação da atualização ficou mais consistente entre desenvolvimento e entrega.',
            'Os recursos de mapa, Bike/ESP32, IA e offline permanecem inalterados.',
          ],
        );

const _compactRelease186 = _ReleaseCard(
          version: '1.0.186',
          changes: [
            'A entrega dos painéis de instrumentos foi estabilizada para o pipeline de build.',
            'Os recursos de mapa, Bike/ESP32 e telemetria continuam com o mesmo comportamento da versão anterior.',
            'A base agora está limpa para a análise estática usada pelo pipeline de produção.',
          ],
        );

const _compactRelease185 = _ReleaseCard(
          version: '1.0.185',
          changes: [
            'Clima, GPS, Velocidade, Altitude e Bússola viraram painéis de instrumentos responsivos e mais legíveis.',
            'Clima mostra previsão horária de 12 horas e avaliação local para pedal; GPS expõe qualidade, idade, precisão e leituras rejeitadas.',
            'Velocidade mostra ritmo, média, máxima e sessão; Altitude desenha o perfil real; Bússola mostra rosa dinâmica e fonte ativa.',
          ],
        );

const _compactRelease184 = _ReleaseCard(
          version: '1.0.184',
          changes: [
            'Sugestões locais aparecem durante a digitação sem consultas online excessivas.',
            'Painel Bike do mapa mostra pneus, conexão ESP32, bateria e temperatura quando disponíveis.',
            'Queda rápida de pressão dispara aviso visual, som e voz após confirmação por leituras subsequentes.',
          ],
        );

const _compactRelease182 = _ReleaseCard(
          version: '1.0.182',
          changes: [
            'Navegação ganhou modo minimizado, deixando o mapa livre sem interromper o trajeto.',
            'Rotas alternativas agora são comparadas dentro do próprio card com distância e tempo.',
            'O mapa avisa quando o acompanhamento foi pausado e Próximos pontos resume os pontos úteis da rota.',
          ],
        );

const _compactRelease181 = _ReleaseCard(
          version: '1.0.181',
          changes: [
            'Filtros de Próximos pontos agora atualizam a lista automaticamente e a tela de configurações volta diretamente para os pontos.',
            'Resultados de pesquisa têm botão Navegar e qualquer ponto tocado no mapa pode virar destino ou parada manual.',
            'Anúncios de POIs são deduplicados por sessão e a grade de categorias ficou mais compacta.',
          ],
        );

const _compactRelease180 = _ReleaseCard(
          version: '1.0.180',
          changes: [
            'Painel de navegação redesenhado e ampliado, com a próxima manobra em destaque e leitura rápida para uso na bicicleta.',
            'O card reúne distância restante, ETA, média usada, progresso e pontos úteis reais já carregados no mapa.',
          ],
        );

const _compactRelease179 = _ReleaseCard(
          version: '1.0.179',
          changes: [
            'Pesquisa do mapa mais responsiva: dados locais aparecem primeiro e a busca de localidades amplia a região sem bloquear a pesquisa digitada.',
            'Entrada direta no mapa começa sem câmera; ao ocultar/minimizar uma fonte aberta pelo próprio mapa, o app pode encerrá-la para reduzir consumo.',
            'A economia de bateria das câmeras do mapa agora tem opção persistente; fontes herdadas do Monitoramento permanecem sob controle do Monitoramento.',
          ],
        );

const _compactRelease178 = _ReleaseCard(
          version: '1.0.178',
          changes: [
            'Toque na imagem de um PiP do mapa para abrir a câmera em tela inteira, mantendo a mesma fonte ativa.',
            'Dois toques na câmera cheia ou o botão de minimizar voltam ao mapa com os PiPs preservados.',
          ],
        );

const _compactRelease177 = _ReleaseCard(
          version: '1.0.177',
          changes: [
            'Manutenção da pesquisa do mapa após os builds 136 e 137, preservando busca online/offline, POIs e planejamento Bike.',
          ],
        );

const _compactRelease176 = _ReleaseCard(
          version: '1.0.176',
          changes: [
            'O Uai Sentinela passa a aprender uma média real de pedal a partir de percursos Bike válidos gravados no aparelho.',
            'O planejamento permite usar a média aprendida no ETA sem apagar a média manual, e o histórico pode ser limpo quando quiser.',
          ],
        );

const _compactRelease175 = _ReleaseCard(
          version: '1.0.175',
          changes: [
            'Rotas Bike longas podem ser divididas em dias conforme a média e o limite diário configurados.',
            'O plano prioriza cidades, comunidades e campings conhecidos próximos da rota e sinaliza quando a parada é apenas aproximada.',
          ],
        );

const _compactRelease174 = _ReleaseCard(
          version: '1.0.174',
          changes: [
            'A navegação de bicicleta usa velocidade média e horas de pedal por dia configuradas para calcular o tempo.',
            'As preferências ficam salvas e as alternativas de rota usam a mesma estimativa personalizada.',
          ],
        );

const _compactRelease173 = _ReleaseCard(
          version: '1.0.173',
          changes: [
            'A lupa do mapa pesquisa cidades, comunidades, endereços e pontos sem substituir Locais próximos.',
            'A pesquisa também funciona offline com localidades indexadas e pontos já salvos.',
          ],
        );

const _compactRelease172 = _ReleaseCard(
          version: '1.0.172',
          changes: [
            'Manutenção interna do mapa 3D removeu um aviso do analisador sem mudar o comportamento da navegação.',
          ],
        );

const _compactRelease167 = _ReleaseCard(
          version: '1.0.167',
          changes: [
            'Bicicleta, Moto, Carro e A pé agora aparecem em uma única linha compacta antes de calcular a rota.',
            'Configurações do mapa foram reorganizadas em seções expansíveis para ocupar menos espaço e exigir menos rolagem.',
            'Categorias, alertas, áudio, offline, percurso e navegação ficaram mais rápidos de localizar e ajustar.',
          ],
        );

const _compactRelease166 = _ReleaseCard(
          version: '1.0.166',
          changes: [
            'O mapa ganhou um mini-card de clima com temperatura e origem ESP32, Online ou Misto.',
            'O popup mostra somente dados meteorológicos realmente disponíveis e permite atualização manual.',
            'A voz do clima usa as preferências do mapa e pode ser ativada ou silenciada junto aos outros canais de áudio.',
          ],
        );

const _compactRelease165 = _ReleaseCard(
          version: '1.0.165',
          changes: [
            'O diagnóstico exportado do mapa 3D mantém sanitização de URLs e segredos sem expor chaves de acesso.',
            'A telemetria compacta e clicável da 1.0.164 permanece preservada sem alteração de dados ou fontes.',
          ],
        );

const _compactRelease164 = _ReleaseCard(
          version: '1.0.164',
          changes: [
            'Velocidade, Altitude, Bússola e GPS agora usam mini-cards mais baixos para liberar mais área do mapa.',
            'Os quatro mini-cards são clicáveis e abrem detalhes próprios sem retirar o usuário da navegação.',
            'Os detalhes usam somente telemetria realmente fornecida pelo aparelho; campos ausentes aparecem como indisponíveis.',
          ],
        );

const _compactRelease123 = _ReleaseCard(
          version: '1.0.123',
          changes: [
            'Nova capacidade Energia separa alimentação do módulo e bateria principal monitorada.',
            'Power bank/tomada funcionam sem bateria física; chumbo-ácido e LiFePO₄ ganham perfil próprio.',
            'INA219/INA226/divisor/BMS e entrada solar ficam preparados no wizard e no contrato de telemetria.',
            'Tela ESP32 diferencia bateria do módulo, bateria principal, corrente, potência e solar.',
          ],
        );

const _compactRelease122 = _ReleaseCard(
          version: '1.0.122',
          changes: [
            'Novo assistente ESP32 em 5 etapas separa conexão, identificação, capacidades, ajustes e revisão.',
            'Busca guiada tenta 192.168.4.1/esp32.local e mantém endereço/chave manual somente quando necessário.',
            'Ajustes aparecem de acordo com os sensores escolhidos, e a tela vazia deixa de mostrar dois botões de conexão.',
            'Android-APK-90 corrigido com a remoção do import redundante apontado pelo flutter analyze.',
          ],
        );

const _compactRelease107 = _ReleaseCard(
          version: '1.0.107',
          changes: [
            'Android-APK-75 corrigido com o Gradle Android alinhado ao template do Flutter 3.44.9.',
            'Mantida a geração universal + três ABIs em uma única compilação, com cache e paralelismo.',
          ],
        );

const _compactRelease106 = _ReleaseCard(
          version: '1.0.106',
          changes: [
            'Build Android passa a gerar universal + três ABIs em uma única chamada Gradle, removendo a segunda compilação release.',
            'Gradle usa cache/paralelismo e o workflow reutiliza o diretório Android existente para melhorar builds seguintes.',
          ],
        );

const _compactRelease105 = _ReleaseCard(
          version: '1.0.105',
          changes: [
            'Corrigido o Android-APK-73: removidos dois imports que bloqueavam o flutter analyze antes da compilação.',
            'Funcionalidades de mapa, Stadia e multicâmera da 1.0.104 foram preservadas.',
          ],
        );

const _compactRelease104 = _ReleaseCard(
          version: '1.0.104',
          changes: [
            'Painel Stadia completo com Colar, Ver, Copiar, Testar, Trocar e Remover a API key.',
            'Seleção offline ganhou modos Mapa/Área e zoom − / z / +; mapa completo ganhou telemetria no topo e até duas câmeras flutuantes.',
          ],
        );

const _compactRelease103 = _ReleaseCard(
          version: '1.0.103',
          changes: [
            'Mapas offline mostram créditos estimados e usam limite mensal local configurável para evitar consumo excessivo.',
            'Corrigido o Android-APK-71 sem alterar as demais funções do mapa.',
          ],
        );

const _compactRelease102 = _ReleaseCard(
          version: '1.0.102',
          changes: [
            'Mapas offline explica como obter a API key da Stadia Maps e oferece link direto para o painel oficial.',
            'Também há acesso às instruções oficiais e fallback que copia o link quando o navegador não abre.',
          ],
        );

const _compactRelease101 = _ReleaseCard(
          version: '1.0.101',
          changes: [
            'Planejamento offline limita raio, margem e zoom ao espaço seguro restante e oferece ajuste automático ao limite.',
            'Selecionar região ganhou quadro visual arrastável e redimensionável sobre o mapa.',
            'O mapa completo ganhou altitude, rumo, precisão GPS e estado Seguindo/Mapa livre.',
          ],
        );

const _compactRelease100 = _ReleaseCard(
          version: '1.0.100',
          changes: [
            'Corrigidos quatro apontamentos do flutter analyze encontrados no Android-APK-68 sem alterar as funcionalidades da 1.0.99.',
          ],
        );

const _compactRelease99 = _ReleaseCard(
          version: '1.0.99',
          changes: [
            'Mapas offline agora podem ser baixados diretamente por região ou corredor do trajeto usando uma fonte autorizada configurada pelo usuário.',
            'O download mostra progresso, tiles e bytes, respeita limite de cache, pode ser pausado/retomado ou cancelado e mantém importação/link MBTiles.',
            'A rota compartilhada ganhou Pausar/Continuar sem criar saltos de distância e pode ser exportada em GPX pelo seletor do Android.',
          ],
        );

const _compactRelease81 = _ReleaseCard(
          version: '1.0.81',
          changes: [
            'Monitor vertical reorganizado com status, modos, câmera, atalhos e detecções em áreas fixas.',
            'Detectados agora usa rolagem interna e não sobe mais sobre a câmera.',
          ],
        );

