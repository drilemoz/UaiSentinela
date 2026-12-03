part of 'app_info_screen.dart';

const _release397 = _ReleaseCard(
          version: '1.0.397',
          current: false,
          changes: [
            'Histórico remoto opcional de até 500 leituras de bateria, apelidos locais e alertas visuais com limites configuráveis.',
            'Exportação de arquivos CSV e JSON de energia pelo seletor de compartilhamento Android; nenhum código de sessão ou GPS exportado.',
          ],
        );

const _release396 = _ReleaseCard(
          version: '1.0.396',
          current: false,
          changes: [
            'Histórico contínuo privado durante monitoramento local, com rotação de dois arquivos de 128 KiB e exclusão manual.',
            'Testes nativos de energia com a tela apagada, serviço visível, duração de 5 a 30 minutos e até 40 testes registrados.',
          ],
        );

const _release395 = _ReleaseCard(
          version: '1.0.395',
          current: false,
          changes: [
            'Envio voluntário de posição pontual pela sessão LAN criptografada, válido por cinco minutos e revogável no aparelho de origem.',
            'Mapa offline com pacote MBTiles ativo; sem consulta externa, histórico GPS ou rastreamento contínuo.',
          ],
        );

const _release394 = _ReleaseCard(
          version: '1.0.394',
          current: false,
          changes: [
            'Compartilhamento local de bateria em segundo plano com notificação visível e parada explícita.',
            'Sessão temporária de até duas horas, revogável e sem reinício automático.',
          ],
        );

const _release393 = _ReleaseCard(
          version: '1.0.393',
          current: false,
          changes: [
            'Monitoramento local de bateria em segundo plano, ativado pelo usuário, com notificação permanente e ação Parar.',
            'Alertas de bateria baixa, temperatura elevada e desconexão da fonte, com controle de repetição.',
            'Reconexão de bateria remota na tela ativa com intervalos progressivos de 5 a 40 segundos.',
          ],
        );

const _release392 = _ReleaseCard(
          version: '1.0.392',
          current: false,
          changes: [
            'Pareamento temporário por QR ou código privado entre celulares na mesma rede.',
            'Telemetria de bateria independente das câmeras, protegida por AES-256-GCM.',
            'Compartilhamento explícito, encerramento imediato e leituras a cada cinco segundos.',
          ],
        );

const _release391 = _ReleaseCard(
          version: '1.0.391',
          current: false,
          changes: [
            'Laboratório de energia: testes solares, elétricos, descarga e livre.',
            'Histórico persistente com corrente mínima, máxima, média e temperatura.',
            'Previsão conservadora e cobertura das medições; testes com tela aberta.',
          ],
        );

const _release389 = _ReleaseCard(
          version: '1.0.389',
          current: false,
          changes: [
            'APKs release separados por arquitetura, sem download agrupado.',
            'Publicação dos quatro APKs individuais no GitHub Releases, com assinatura permanente obrigatória.',
            'Verificação das bibliotecas nativas e do limite de tamanho antes de publicar.',
          ],
        );

const _release388 = _ReleaseCard(
          version: '1.0.388',
          current: false,
          changes: [
            'Corrigida a interrupção do build 2 quando o novo repositório não possui Secrets de assinatura.',
            'Sem credenciais, o CI gera APKs de teste com chave temporária, disponíveis apenas nos artefatos do Actions.',
            'Releases e atualizações oficiais continuam exigindo a mesma chave permanente de assinatura.',
          ],
        );

const _release387 = _ReleaseCard(
          version: '1.0.387',
          current: false,
          changes: [
            'Corrigidos os quatro avisos de API obsoleta nos mapas do build Android 1.',
            'Migradas as atribuições para ExpandableAttributionLayer do flutter_map 8.4.0, preservando os créditos OpenStreetMap.',
            'Mantidos o Flutter Analyze rigoroso, o identificador Android e o atualizador.',
          ],
        );

const _release386 = _ReleaseCard(
          version: '1.0.386',
          current: false,
          changes: [
            'Identidade pública Uai Sentinela e pacote Android alsistemas.uaisentinela, sem migração de instalações anteriores.',
            'Atualizador, APKs e diretório UaiSentinela; repositório drilemoz/UaiSentinela.',
            'Documentação, testes, canais nativos, protocolos e metadados sincronizados com a nova identidade.',
          ],
        );

const _release385 = _ReleaseCard(
          version: '1.0.385',
          current: false,
          changes: [
            'Nova identidade Uai Sentinela, com pacote Android alsistemas.uaisentinela e instalação independente.',
            'Atualizações pelo repositório drilemoz/UaiSentinela, com APKs e armazenamento UaiSentinela.',
            'Identificadores, protocolos, arquivos, testes e documentação padronizados, sem migração da instalação anterior.',
          ],
        );

const _release384 = _ReleaseCard(
          version: '1.0.384',
          current: false,
          changes: [
            'Corrigido o teste Flutter da comparação de rotas para validar o nome do provedor.',
            'Preservados os nomes das APIs, as distâncias, os tempos estimados e a seleção de alternativas.',
            'Mantidas as verificações do YOLO26s offline e do Flutter Analyze.',
          ],
        );

const _release383 = _ReleaseCard(
          version: '1.0.383',
          current: false,
          changes: [
            'Corrigida a incompatibilidade do Python na preparação do modelo YOLO26s offline.',
            'O GitHub Actions utiliza Python 3.12 para a exportação e validação do modelo.',
            'Preservadas as validações do modelo real e as integrações de mapas e GPS.',
          ],
        );

const _release382 = _ReleaseCard(
          version: '1.0.382',
          current: false,
          changes: [
            'Corrigidos os dois avisos fatais de blocos if no Flutter Analyze do build Android 326.',
            'Preservadas as regras de pernoite e seleção de rotas em modo chuva.',
            'Adicionados testes de regressão para os blocos corrigidos.',
          ],
        );

const _release381 = _ReleaseCard(
          version: '1.0.381',
          current: false,
          changes: [
            'Corrigida a verificação preventiva da prévia de rotas que bloqueava o build Android 325.',
            'Preservados os avisos de pavimento, relevo e segurança para cicloviagens.',
            'Sincronizados os contratos e metadados da versão sem desativar testes.',
          ],
        );

const _release380 = _ReleaseCard(
          version: '1.0.380',
          current: false,
          changes: [
            'Corrigida a verificação preventiva que interrompia o build Android 324.',
            'Testes de integração Geoapify atualizados sem desativar as verificações.',
            'Metadados e testes de versão sincronizados para preservar as próximas atualizações.',
          ],
        );

const _release379 = _ReleaseCard(
          version: '1.0.379',
          current: false,
          changes: [
            'Geoapify: endereço aproximado ao selecionar ponto no mapa, com fallback Nominatim e cache temporário.',
            'Mapas: consulta manual complementa categorias ausentes via Geoapify; economia de dados preservada.',
            'Mais detalhes de água, banheiros, estacionamentos e campings; origem dos pontos preservada ao atualizar GPS.',
          ],
        );

const _release378 = _ReleaseCard(
          version: '1.0.378',
          current: false,
          changes: [
            'Geoapify: busca de pontos de apoio ao longo da rota e detalhes disponíveis de contato.',
            'Rotas com identificação do provedor; ORS para bicicleta, carro e caminhada, Geoapify também para moto.',
            'Testes individuais de busca, pontos de interesse e roteamento; fallback preservado.',
          ],
        );

const _release377 = _ReleaseCard(
          version: '1.0.377',
          current: false,
          changes: [
            'GPS: aquisição de alta precisão, limite de espera e reconexão.',
            'Preferências de pavimento compartilhadas entre Mapas e Planejamento.',
            'OpenRouteService migrado ao novo endpoint HeiGIT e alternativas com dados de superfície.',
          ],
        );

const _release376 = _ReleaseCard(
          version: '1.0.376',
          current: false,
          changes: [
            'Corrigido o aviso de análise estática que impedia gerar o APK.',
            'Operador desnecessário removido sem mudar as metas da cicloviagem.',
            'Planejamento e dados das viagens existentes preservados.',
          ],
        );

const _release375 = _ReleaseCard(
          version: '1.0.375',
          current: false,
          changes: [
            'Corrigida a progressão das etapas e o limite diário das metas em quilômetros.',
            'Data de partida, pesquisa por lupa e preferência do mapa online ajustadas.',
            'Cancelar Nova rota mantém os dados anteriores sem perder a viagem.',
          ],
        );

const _release373 = _ReleaseCard(
          version: '1.0.373',
          current: false,
          changes: [
            'Corrigida a análise estática Flutter do build Android APK 317.',
            'Condicional do descarte da rota agora usa bloco com chaves, sem mudança de comportamento.',
            'Planejamento compacto, conferências e mapas offline preservados.',
          ],
        );

const _release371 = _ReleaseCard(
          version: '1.0.371',
          current: false,
          changes: [
            'Corrigido o verificador de prévia de rotas no build Android APK 316.',
            'Aviso de proximidade, passagem pela via e acesso seguro preservado no painel de apoios.',
            'Planejamento por slides, mapa e ferramentas recolhíveis mantidos.',
          ],
        );

const _release370 = _ReleaseCard(
          version: '1.0.370',
          current: false,
          changes: [
            'Planejamento da cicloviagem reorganizado em painel compacto, com um dia por vez.',
            'Navegue entre os dias pelos botões, indicadores ou deslizando o cartão lateralmente.',
            'Mapa, conferências e ferramentas mantidos e organizados em seções expansíveis.',
          ],
        );

const _release369 = _ReleaseCard(
          version: '1.0.369',
          current: false,
          changes: [
            'Correção da detecção de novas Releases do GitHub, mesmo sem APK universal elegível.',
            'Nova versão aparece em Sobre, com orientação para consultar arquivos oficiais quando necessário.',
            'Download de APK universal maior permitido, com verificação de SHA-256 e assinatura mantida.',
          ],
        );

const _release368 = _ReleaseCard(
          version: '1.0.368',
          current: false,
          changes: [
            'Painel Próximos pontos mais alto e confortável para leitura.',
            'Mais espaço para avisos e listas; consultas e funcionamento offline preservados.',
          ],
        );

const _release367 = _ReleaseCard(
          version: '1.0.367',
          current: false,
          changes: [
            'Consulta automática de atualizações ao abrir ou retomar o app, com aviso de nova versão.',
            'Novo Verificar atualizações em Sobre, com novidades, progresso e cancelamento.',
            'APK universal validado por SHA-256, versão, pacote e assinatura antes de chamar o instalador Android.',
          ],
        );

const _release366 = _ReleaseCard(
          version: '1.0.366',
          current: false,
          changes: [
            'Corrigido o import redundante no serviço de localização.',
            'Atualizações de GPS e pontos offline preservados.',
            'Regressão preventiva para o workflow Android APK 311.',
          ],
        );

const _release365 = _ReleaseCard(
          version: '1.0.365',
          current: false,
          changes: [
            'Status GPS distingue localização desligada de leitura antiga.',
            'Atualização moderada de GPS no mapa parado e painel de pontos mais robusto.',
            'Consulta manual pelo centro do mapa mesmo sem GPS.',
          ],
        );

const _release364 = _ReleaseCard(
          version: '1.0.364',
          current: false,
          changes: [
            'Corrigida a análise Flutter das notas offline de paradas.',
            'Preservados mapas, pontos e planejamento offline.',
            'Teste preventivo para o erro do workflow APK 309.',
          ],
        );

const _release363 = _ReleaseCard(
          version: '1.0.363',
          current: false,
          changes: [
            'Auditoria local de mapas, pontos e paradas antes de sair sem internet.',
            'Avisa onde os limites dos mapas não cobrem o traçado e quais arquivos faltam.',
            'Diagnóstico sob demanda, sem GPS e sem afirmar que todos os tiles existem.',
          ],
        );

const _release362 = _ReleaseCard(
          version: '1.0.362',
          current: false,
          changes: [
            'Conferência manual por parada: acesso, água, pernoite e notas offline.',
            'Registros salvos imediatamente; aviso quando a posição ou a etapa mudar.',
            'Exportação JSON mantém as notas e aceita viagens antigas.',
          ],
        );

const _release361 = _ReleaseCard(
          version: '1.0.361',
          current: false,
          changes: [
            'Distribuição opcional dos dias por esforço estimado, com reserva para subidas documentadas.',
            'Paradas próximas e limite de pedal considerados para não sobrecarregar os demais dias.',
            'Funciona offline e permite retornar à divisão tradicional.',
          ],
        );

const _release360 = _ReleaseCard(
          version: '1.0.360',
          current: false,
          changes: [
            'Reserva opcional de minutos por subida com perfil de altitude real.',
            'Alertas de tempo excedido, chegada tardia e pernoite não confirmado.',
            'Preferências salvas com a viagem e clima ajustado ao horário simulado.',
          ],
        );

const _release359 = _ReleaseCard(
          version: '1.0.359',
          current: false,
          changes: [
            'Relevo offline conservado e exibido quando disponível.',
            'Previsão de chuva, temperatura e rajadas por etapa, sob demanda.',
            'Data de partida e previsão consultada ficam na viagem salva.',
          ],
        );

const _release358 = _ReleaseCard(
          version: '1.0.358',
          current: false,
          changes: [
            'Corrigido aviso fatal de chaves na busca das cidades (APK 305).',
            'Adicionado teste preventivo para a validação de coordenadas.',
            'Preservados mapas e pontos offline e itinerário de cicloviagem.',
          ],
        );

const _release357 = _ReleaseCard(
          version: '1.0.357',
          current: false,
          changes: [
            'Cidades e apoios ordenados pelo quilômetro aproximado ao longo da rota.',
            'Localidades previamente armazenadas entram automaticamente no planejamento offline.',
            'Busca por apoios ampliada para trechos longos, com consultas sob demanda e limites de uso.',
          ],
        );

const _release356 = _ReleaseCard(
          version: '1.0.356',
          current: false,
          changes: [
            'Corrigidos avisos de análise estática na prévia de mapas offline e cobertura do Planejamento (APK 303).',
            'Adicionado teste contra condições sem chaves na seleção e conferência do MBTiles.',
            'Pontos offline e funcionalidades anteriores mantidos.',
          ],
        );

const _release355 = _ReleaseCard(
          version: '1.0.355',
          current: false,
          changes: [
            'Corrigida verificação preventiva do Planejamento que interrompia o workflow APK 302.',
            'Melhorada a tolerância dos testes a mudanças internas de nomes de variáveis.',
            'Mapas MBTiles e pontos salvos offline da 1.0.354 foram preservados.',
          ],
        );

const _release354 = _ReleaseCard(
          version: '1.0.354',
          current: false,
          changes: [
            'Pacotes de pontos offline podem ser abertos sem GPS e aparecem como marcadores no mapa.',
            'Consultas de regiões com erro de rede recuperam pontos salvos quando disponíveis.',
            'Planejamento abre MBTiles locais e exibe pontos offline próximos ao trajeto.',
          ],
        );

const _release353 = _ReleaseCard(
          version: '1.0.353',
          current: false,
          changes: [
            'APK 300: corrigidos contratos preventivos de versão que impediam a compilação.',
            'Checagem dinâmica da versão atual nos validadores do projeto.',
            'Central de APIs, exportação .env, RTSP e mapas preservados.',
          ],
        );

const _release352 = _ReleaseCard(
          version: '1.0.352',
          current: false,
          changes: [
            'Central de APIs lista credenciais cadastradas com ações Mostrar/Ocultar e Copiar.',
            'Exportação e importação de chaves em .env legível, sem senha obrigatória.',
            'Google Maps organiza Colar, Copiar e Verificar na mesma linha.',
          ],
        );

const _release351 = _ReleaseCard(
          version: '1.0.351',
          current: false,
          changes: [
            'Integração correta sobre 1.0.350: todos os módulos posteriores preservados.',
            'RTSP automático TCP/UDP com fallback por primeiro quadro e preferência local por câmera.',
            'Cadastro com modo Automático/UDP/TCP; prévia Media3 mantém o contrato próprio.',
          ],
        );

const _release350 = _ReleaseCard(
          version: '1.0.350',
          current: false,
          changes: [
            'APK 294: corrigido aviso fatal do Flutter Analyzer no retorno condicional de bateria do mapa.',
            'Leitura da telemetria preservada, com validação de bloco explícito no código.',
            'Mapas offline, GPS, gravação, bússola e câmeras permanecem com o mesmo comportamento.',
          ],
        );

const _release349 = _ReleaseCard(
          version: '1.0.349',
          current: false,
          changes: [
            'Mapas interrompe o temporizador do HUD e a bússola quando não está visível ou o app sai do primeiro plano.',
            'Leituras de bateria e rádio não redesenham a tela quando os valores permanecem iguais.',
            'Políticas do HUD e identificação das câmeras separadas em serviços testáveis.',
            'Navegação, gravação, mapas offline e fontes de câmera preservados.',
          ],
        );

const _release348 = _ReleaseCard(
          version: '1.0.348',
          current: false,
          changes: [
            'Conexão de internet validada por HTTPS real, sem aceitar somente DNS.',
            'GPS passivo mais econômico; gravação e navegação preservam alta precisão.',
            'Recuperação de monitoramento protegida contra broadcasts externos.',
            'HUD ocioso mais leve e GitHub Actions sem compilações automáticas redundantes.',
          ],
        );

const _release347 = _ReleaseCard(
          version: '1.0.347',
          current: false,
          changes: [
            'Seleção do visual do mapa organizada em três abas compactas: Aparência, Provedor e Base.',
            'As opções são conferidas antes de aplicar, com resumo e botão OK.',
            'A gestão de chaves e APIs permanece em Configurações, fora do seletor.',
          ],
        );

const _release346 = _ReleaseCard(
          version: '1.0.346',
          current: false,
          changes: [
            'APK 291: testes de recuperação de incidentes atualizados para identificar a versão correta.',
            'Classificação de falhas atuais e históricas preservada.',
          ],
        );

const _release345 = _ReleaseCard(
          version: '1.0.345',
          current: false,
          changes: [
            'Recuperação de diagnósticos melhorada após encerramentos inesperados e reabertura.',
            'Encerramento em cache por pressão de memória é informativo e diferente de falhas graves.',
            'Registro mantém a versão que sofreu o incidente e identifica o processo Android.',
          ],
        );

const _release344 = _ReleaseCard(
          version: '1.0.344',
          current: false,
          changes: [
            'APK 289: corrigida expectativa do teste Flutter da prévia de bicicleta após a unificação.',
            'Planejar viagem permanece disponível antes de as etapas estarem calculadas.',
            'Contratos preventivos verificam a ação de abrir o editor unificado.',
          ],
        );

const _release343 = _ReleaseCard(
          version: '1.0.343',
          current: false,
          changes: [
            'Corrigidos dois diagnósticos fatais de flutter analyze no workflow APK 288.',
            'Mapa: guarda da rota salva usa bloco if com chaves.',
            'Planejamento Bike: lista de rota usa elemento anulável do Dart.',
          ],
        );

const _release342 = _ReleaseCard(
          version: '1.0.342',
          current: false,
          changes: [
            'Corrigida a verificação de metadados que bloqueava o workflow APK 287.',
            'Teste de versão sincronizado automaticamente com pubspec.yaml.',
            'Planejamento único e biblioteca compartilhada de cicloviagem preservados.',
          ],
        );

const _release341 = _ReleaseCard(
          version: '1.0.341',
          current: false,
          changes: [
            'Planejamento de cicloviagem unificado entre Início e Mapas.',
            'Uma biblioteca de viagens e preferências de pedal, etapas, horários e pausas compartilhadas.',
            'Prévia abre direto no mapa; rotas antigas e exportação permanecem disponíveis.',
          ],
        );

const _release340 = _ReleaseCard(
          version: '1.0.340',
          current: false,
          changes: [
            'Verificação preventiva do APK corrigida para acompanhar as mensagens atuais de Novidades.',
            'Catálogo de Novidades rejeita mensagens vazias e textos provisórios.',
            'Preservadas as correções de mapas offline e MapLibre 3D da versão anterior.',
          ],
        );

const _release339 = _ReleaseCard(
          version: '1.0.339',
          current: false,
          changes: [
            'Mapas MBTiles permanecem legíveis enquanto os tiles antigos terminam de carregar.',
            'Exclusão de pacotes adiada até liberar as conexões SQLite abertas.',
            'Mapa 3D: montagem Android revisada e reinicializações desnecessárias evitadas.',
          ],
        );

const _release338 = _ReleaseCard(
          version: '1.0.338',
          current: false,
          changes: [
            'Modo Offline utiliza MBTiles, inclusive com chave do Google Maps configurada.',
            'Cobertura do pacote é indicada na área visível; modos e downloads mais claros.',
            'Downloads com cancelamento e validação; atualização sem apagar o mapa existente antes da conclusão.',
          ],
        );

const _release337 = _ReleaseCard(
          version: '1.0.337',
          current: false,
          changes: [
            'Orientações e voz em português brasileiro, inclusive quando a API retornar inglês.',
            'Painel de navegação compacto por padrão, com expansão manual e pontos úteis opcionais.',
            'Aviso para GPS antigo, rota mais fina e controles repetidos reduzidos.',
          ],
        );

const _release336 = _ReleaseCard(
          version: '1.0.336',
          current: false,
          changes: [
            'APK 281: corrigidas oito ocorrências apontadas pelo flutter analyze.',
            'Preservados Geoapify, ORS, Open-Meteo, mapas offline e backup de APIs.',
          ],
        );

const _release335 = _ReleaseCard(
          version: '1.0.335',
          current: false,
          changes: [
            'Geoapify nas pesquisas e POIs; OpenRouteService para rotas de bicicleta com alternativa Valhalla.',
            'Open-Meteo com até 48 h, radiação solar, UV e clima sob demanda na rota.',
            'Pontos próximos também na cidade selecionada e até dois atalhos configuráveis.',
          ],
        );

const _release334 = _ReleaseCard(
          version: '1.0.334',
          current: false,
          changes: [
            'Exportar e importar chaves de APIs em backup criptografado por senha.',
            'Busca e pontos próximos com limite de espera e resposta de erro visível.',
            'Mapa sem cabeçalho redundante, com Explorar na barra de controles.',
          ],
        );

const _release333 = _ReleaseCard(
          version: '1.0.333',
          current: false,
          changes: [
            'Google Maps via MAPS_API_KEY opcional no build e status de SDK separado da chave do usuário.',
          ],
        );

const _release332 = _ReleaseCard(
          version: '1.0.332',
          current: false,
          changes: [
            'APK 278: corrigido lint Dart na reconexão RTSP.',
            'Watchdog, central de APIs e mapas preservados.',
          ],
        );

const _release331 = _ReleaseCard(
          version: '1.0.331',
          current: false,
          changes: [
            'CI: corrigido o contrato MCRP legado que bloqueava indevidamente a IA em H.264.',
            'Teste preventivo confirma separação do parser MJPEG e dos quadros H.264 via LibVLC.',
            'Recepção de câmeras, central de APIs e mapas preservados.',
          ],
        );

const _release330 = _ReleaseCard(
          version: '1.0.330',
          current: false,
          changes: [
            'Minha Câmera H.264: recepção HTTP Annex-B pelo VLC no monitoramento e na IA.',
            'Troca automática entre MJPEG e H.264 conforme o status remoto, sem dois players simultâneos.',
            'RTSP: watchdog identifica ausência prolongada de snapshots mesmo com VLC em reprodução.',
          ],
        );

const _release329 = _ReleaseCard(
          version: '1.0.329',
          current: false,
          changes: [
            'RTSP: reconexões limitadas e progressivas para evitar loops de reprodução.',
            'Primeiro quadro confirmado separadamente, sem depender apenas do estado VLC.',
            'Media3 segue em teste independente; IA e mapas preservados.',
          ],
        );

const _release328 = _ReleaseCard(
          version: '1.0.328',
          current: false,
          changes: [
            'Configurações agora mostra apenas Serviços e APIs, sem atalhos duplicados para Gemini ou Google Maps.',
            'Painel do mapa e assistente Gemini encaminham à mesma central para gerenciar credenciais.',
            'As seis integrações, chaves protegidas e navegação offline foram preservadas.',
          ],
        );

const _release327 = _ReleaseCard(
          version: '1.0.327',
          current: false,
          changes: [
            'Central unificada com seis serviços e guia de obtenção de todas as APIs.',
            'Chaves de Geoapify e OpenRouteService com gerenciamento protegido e testes de conexão.',
            'Open-Meteo preservado sem chave; Google Maps com controles de copiar, colar e verificação local.',
          ],
        );

const _release326 = _ReleaseCard(
          version: '1.0.326',
          current: false,
          changes: [
            'Após as permissões, assistente opcional para Gemini, Google Maps e Stadia Maps.',
            'Links para obter cada chave; telas atuais de gerenciar, testar e remover preservadas.',
            'Retomada após interrupções sem reapresentar o assistente nas atualizações.',
          ],
        );

const _release325 = _ReleaseCard(
          version: '1.0.325',
          current: false,
          changes: [
            'Gemini opcional em Configurações com chave protegida, salvar, copiar, colar, remover e testar.',
            'Busca por linguagem natural em Mapas, com resultados confirmados pelo índice local ou OpenStreetMap.',
            'IA não calcula rotas nem substitui GPS ou pesquisa offline.',
          ],
        );

const _release324 = _ReleaseCard(
          version: '1.0.324',
          current: false,
          changes: [
            'Busca de municípios pelo nome e limites administrativos recuperada no Planejamento.',
            'Diálogo de ritmo com controles de pausas em duas linhas e altura adaptativa.',
            'Mapa contínuo sob o cabeçalho; prévia e indicadores de GPS ajustados.',
            'Tempos Bike apresentados com arredondamento consistente.',
          ],
        );

const _release323 = _ReleaseCard(
          version: '1.0.323',
          current: false,
          changes: [
            'Ajuste de velocidade e horas por dia disponível durante a navegação Bike.',
            'ETA e plano por dias recalculados sem encerrar o trajeto.',
            'Diagnóstico identifica abertura e aplicação do ritmo em navegação.',
          ],
        );

const _release322 = _ReleaseCard(
          version: '1.0.322',
          current: false,
          changes: [
            'Ritmo, horas por dia e planejamento Bike voltaram à prévia.',
            'Navegação mostra orientações e detalhes desde o início.',
            'Diagnóstico amplia menus e amostras em segundo plano.',
          ],
        );

const _release321 = _ReleaseCard(
          version: '1.0.321',
          current: false,
          changes: [
            'Corrigido o teste de navegação que bloqueava o APK 269.',
            'Trilha de interações validada com o gravador Android simulado.',
            'Media3, VLC, IA e câmeras mantidos.',
          ],
        );

const _release320 = _ReleaseCard(
          version: '1.0.320',
          current: false,
          changes: [
            'Corrigidos dois avisos fatais do Flutter Analyze no build 268.',
            'Registro de toques e menus permanece ativo e privado.',
            'Reprodutor RTSP Media3 e monitoramento existente preservados.',
          ],
        );

const _release319 = _ReleaseCard(
          version: '1.0.319',
          current: false,
          changes: [
            'Trilha de toques por região, navegação e ações de câmera no diagnóstico.',
            'Último toque gravado imediatamente antes de possíveis encerramentos.',
            'Senhas, textos digitados e URLs não são registrados.',
          ],
        );

const _release318 = _ReleaseCard(
          version: '1.0.318',
          current: false,
          changes: [
            'Corrigida a falha do Flutter Analyze no build 266.',
            'Teste Media3 só fica disponível quando há URL RTSP cadastrada.',
            'Prévia experimental e monitoramento anterior preservados.',
          ],
        );

const _release317 = _ReleaseCard(
          version: '1.0.317',
          current: false,
          changes: [
            'Nova prévia RTSP H.264 com Media3, sem IA, nas opções das câmeras.',
            'Registro do primeiro frame renderizado e falhas sem expor credenciais.',
            'Player isolado e liberado ao fechar; modo Monitorar/VLC preservado.',
          ],
        );

const _release316 = _ReleaseCard(
          version: '1.0.316',
          current: false,
          changes: [
            'Corrigidos três testes Flutter de recuperação de diagnósticos.',
            'Espera limitada enquanto o diálogo aparece sobre o carregamento.',
            'Exportação e histórico local de incidentes preservados.',
          ],
        );

const _release315 = _ReleaseCard(
          version: '1.0.315',
          current: false,
          changes: [
            'Corrigida a análise estática que impedia a geração do APK 263.',
            'Corrigidos imports e saída do teste de redação de diagnósticos.',
            'Gravação, câmeras, mapas e diagnóstico automático preservados.',
          ],
        );

const _release314 = _ReleaseCard(
          version: '1.0.314',
          current: false,
          changes: [
            'Diagnóstico automático em todos os modos, sem precisar iniciar a coleta.',
            'Ao reabrir após uma falha detectada, o app oferece exportar o relatório salvo.',
            'Histórico de desempenho, erros gerais e transmissão, com proteção de credenciais.',
          ],
        );

const _release313 = _ReleaseCard(
          version: '1.0.313',
          current: false,
          changes: [
            'Gravação independente da compressão de rede, com menos cópias de imagem no A3.',
            'Transmissão durante REC respeita o FPS escolhido, mantendo a proteção térmica.',
            'H.264 recupera a sequência após atrasos; disponíveis opções de 15, 24 e 30 FPS.',
          ],
        );

const _release312 = _ReleaseCard(
          version: '1.0.312',
          current: false,
          changes: [
            'Card de CPU do Uai Sentinela, memória do app e RAM livre na tela de Transmissão.',
            'REC priorizado no A3: menos codificação de rede enquanto grava e FPS Eco corrigido.',
            'Fotos por movimento mantidas separadas de gravação automática na bicicleta.',
          ],
        );

const _release309 = _ReleaseCard(
          version: '1.0.309',
          current: false,
          changes: [
            'Corrigidos os 2 avisos remanescentes do Flutter Analyze no APK 259.',
            'Galeria Remota: atualização de progresso com bloco condicional explícito.',
            'Captura de veículos: intervalo mínimo preservado, com sintaxe corrigida.',
          ],
        );

const _release308 = _ReleaseCard(
          version: '1.0.308',
          current: false,
          changes: [
            'Correções dos 8 avisos do Flutter Analyze identificados no APK 258.',
            'O Histórico, a Galeria e o OCR mantêm funcionamento local.',
          ],
        );

const _release307 = _ReleaseCard(
          version: '1.0.307',
          current: false,
          changes: [
            'Gravação do A3 com quadros encaminhados ao MP4 antes da compressão da rede.',
            'Fotos por mudança de cena opcionais, salvas no A3 mesmo sem receptor aberto.',
            'Histórico acessível pela Galeria Remota, com limites de fotos e proteção térmica.',
          ],
        );

const _release306 = _ReleaseCard(
          version: '1.0.306',
          current: false,
          changes: [
            'Galeria remota no menu inferior, para recuperar imagens e vídeos do A3.',
            'Seleção múltipla, filtros, prévias e downloads com progresso.',
            'Aba Recebidos com cópias locais; arquivos originais preservados no transmissor.',
          ],
        );

const _release305 = _ReleaseCard(
          version: '1.0.305',
          changes: [
            'Fotos automáticas de veículos no Histórico e OCR local manual de placas.',
          ],
        );

const _release304 = _ReleaseCard(
          version: '1.0.304',
          changes: [
            'Zoom MCRP identificado com chave estável para testes da interface.',
            'Preservado o cadastro RTSP e a transmissão ao vivo.',
          ],
        );

const _release295 = _ReleaseCard(
          version: '1.0.295',
          changes: [
            'Interface e testes alinhados à navegação principal com cinco destinos.',
            'Painel Vídeo e Lanterna verificados com as opções de resolução e FPS.',
            'Transmissão, IA e scanner LAN preservados da versão anterior.',
          ],
        );

