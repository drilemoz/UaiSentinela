part of 'app_info_screen.dart';

class _AboutPanel extends StatelessWidget {
  const _AboutPanel({super.key});

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return _InfoCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Container(
                width: 50,
                height: 50,
                decoration: BoxDecoration(
                  color: scheme.primary.withValues(alpha: 0.12),
                  borderRadius: BorderRadius.circular(16),
                ),
                child: Icon(Icons.shield_outlined, color: scheme.primary),
              ),
              const SizedBox(width: 12),
              const Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      AppMetadata.name,
                      style: TextStyle(
                        fontSize: 20,
                        fontWeight: FontWeight.w900,
                      ),
                    ),
                    SizedBox(height: 2),
                    Text('Vigilância local com IA offline'),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 18),
          const _InfoRow(
            label: 'Versão',
            value: '${AppMetadata.version}+${AppMetadata.build}',
          ),
          const _InfoRow(label: 'Desenvolvedor', value: AppMetadata.developer),
          const Divider(height: 28),
          ListTile(
            contentPadding: EdgeInsets.zero,
            leading: Icon(Icons.system_update_outlined),
            title: const Text('Verificar atualizações'),
            subtitle: const Text('GitHub Releases · consultar, baixar e instalar com confirmação'),
            onTap: () => Navigator.of(context).push(
              sharedScreenRoute(sharedModuleScreen(SharedModule.updates)),
            ),
          ),
          const Divider(height: 28),
          ListTile(
            contentPadding: EdgeInsets.zero,
            leading: Icon(Icons.gavel_rounded),
            title: Text('Licenças e avisos legais'),
            subtitle: Text('Licenças de bibliotecas e atribuições usadas pelo aplicativo.'),
            onTap: () => showLicensePage(
              context: context,
              applicationName: AppMetadata.name,
              applicationVersion: '${AppMetadata.version}+${AppMetadata.build}',
            ),
          ),
          const Divider(height: 28),
          const Text(
            'O Uai Sentinela usa a câmera do dispositivo, RTSP, outro celular ou uma câmera ESP32 para analisar objetos localmente no aparelho receptor, registrar eventos e emitir alertas sem depender de serviços de nuvem para a IA.',
          ),
        ],
      ),
    );
  }
}

const _release600 = _ReleaseCard(
          version: '1.0.600',
          current: true,
          changes: [
            'Corrige a abertura do diálogo de código privado após selecionar a forma de conexão, preservando a Central de Energia.',
          ],
        );

const _release599 = _ReleaseCard(
          version: '1.0.599',
          current: false,
          changes: [
            'Redesenha a Central de Energia com indicador circular, grade 2 × 2, atalhos e painéis próprios.',
            'Laboratório com cartões de modalidades, Power Bank, durações ampliadas e gráficos de corrente medida.',
            'Histórico local separado, filtros, datas brasileiras e dispositivos com adição por QR ou código em diálogo.',
          ],
        );

const _release598 = _ReleaseCard(
          version: '1.0.598',
          current: false,
          changes: [
            'Corrige a perda do aplicativo selecionado durante toques curtos e prolongados na tela inicial e na gaveta.',
            'Preserva a identidade e a célula selecionadas no início do toque; não abre outro aplicativo se o vínculo mudar.',
            'Diagnóstico registra recuperação do alvo e motivos de rejeição sem nomes de aplicativos ou coordenadas.',
          ],
        );

const _release597 = _ReleaseCard(
          version: '1.0.597',
          current: false,
          changes: [
            'Diálogos de confirmação e formulários finitos com rolagem para fontes ampliadas e telas pequenas.',
            'Tema compartilhado também na entrada QR; popups, filtros e controles de câmera alinhados aos tokens visuais.',
            'Editor de altura dos widgets externos com rolagem, preservando ações, dados e serviços.',
          ],
        );

const _release596 = _ReleaseCard(
          version: '1.0.596',
          current: false,
          changes: [
            'Mapas e planejamento com cabeçalhos comuns, painéis e prévia de rota alinhados ao padrão visual.',
            'Câmeras e monitoramento com cabeçalhos comuns, cartões e diálogos padronizados e lista adaptada à fonte ampliada.',
            'Revisão de telas auxiliares, mantendo tela cheia, transmissão, rotas e correções anteriores.',
          ],
        );

const _release594 = _ReleaseCard(
          version: '1.0.594',
          current: false,
          changes: [
            'Corrige a condição de erro da tela de armazenamento e backup, mantendo a análise estática estrita.',
          ],
        );

const _release593 = _ReleaseCard(
          version: '1.0.593',
          current: false,
          changes: [
            'APIs, uso de dados, armazenamento e backups com cabeçalhos comuns, ações agrupadas e confirmação de limpeza manual.',
            'Diagnóstico, histórico, galeria e estatísticas com rolagem e filtros adaptáveis, preservando relatórios e dados.',
            'Corrige o erro de sintaxe do relógio no build 91, sem alterar a lógica de toque prolongado.',
          ],
        );

const _release591 = _ReleaseCard(
          version: '1.0.591',
          current: false,
          changes: [
            'Toque prolongado da HOME e gaveta usa a posição reconhecida pelo GridView, com validação de identidade e posição do aplicativo.',
            'Rejeita células vazias, pastas e vínculos reciclados sem escolher outro aplicativo; diagnóstico distingue menu direto, alvo perdido e vínculo inválido.',
            'Correção prioritária de interação; a fila visual permanece em 60%.',
          ],
        );

const _release590 = _ReleaseCard(
          version: '1.0.590',
          current: false,
          changes: [
            'Widgets, relógio e gestos com cabeçalhos e margens padronizados, preservando edição e preferências.',
            'Centrais nativas de relógio, energia e AL Sistemas com controles fixos e cartões alinhados ao tema.',
            'Meu celular e telas relacionadas com cabeçalho comum e métricas adaptáveis ao tamanho da fonte.',
          ],
        );

const _release588 = _ReleaseCard(
          version: '1.0.588',
          current: false,
          changes: [
            'Central de atualizações compacta com versões instalada e publicada, consulta única, preferências alinhadas e histórico sem URLs automáticas de comparação.',
            'Configurações do launcher com cabeçalhos fixos, categorias e controles padronizados, sem alterações nas rotas ou preferências.',
            'Telas Flutter de configurações e aparência adotam o cabeçalho compartilhado.',
          ],
        );

const _release586 = _ReleaseCard(
          version: '1.0.586',
          current: false,
          changes: [
            'Base visual compartilhada com espaçamento de cartões, raios, controles e cabeçalho de módulos padronizados.',
            'Pastas com cantos arredondados, tema claro e escuro, grade compacta de 64 dp, nomes curtos nos atalhos Sentinela e rolagem por fileiras inteiras.',
            'Gaveta com cabeçalho adaptável e menus de contexto alinhados ao padrão visual, preservando gestos e preferências.',
          ],
        );

const _release584 = _ReleaseCard(
          version: '1.0.584',
          current: false,
          changes: [
            'Correção da análise estática na central do relógio, mantendo os cartões e o comportamento da versão anterior.',
            'Teste de regressão para a inclusão opcional do botão no cabeçalho, sem relaxar as verificações do workflow.',
          ],
        );

const _release583 = _ReleaseCard(
          version: '1.0.583',
          current: false,
          changes: [
            'Central do relógio com atualização do clima no cabeçalho do cartão, bateria e AL Sistemas acessíveis pelo cartão inteiro e estado local de sincronização.',
            'Central de energia com barra de carga, métricas reais, autonomia, avisos, monitoramento e atalhos de histórico, testes e economia.',
          ],
        );

const _release581 = _ReleaseCard(
          version: '1.0.581',
          current: false,
          changes: [
            'Central de atualizações com versão instalada e disponível, progresso, histórico de releases reais e acesso à descrição oficial.',
            'Download automático opcional, desligado por padrão, com agendamento persistente do Android, rede e espaço verificados e instalação manual.',
          ],
        );

const _release579 = _ReleaseCard(
          version: '1.0.579',
          current: false,
          changes: [
            'Cabeçalhos do launcher com ícones vetoriais de 48 dp de área de toque, pesquisa recolhida e controles à direita.',
            'Pastas com fundo branco, grade de 64 dp, abertura em tela inteira ou popup, ordenação persistente e posição configurável na gaveta.',
          ],
        );

const _release577 = _ReleaseCard(
          version: '1.0.577',
          current: false,
          changes: [
            'Pasta automática Sentinela na HOME, compartilhando o catálogo da gaveta sem substituir atalhos e widgets.',
            'Abertura dos módulos com tarefa Flutter separada e diagnóstico correlacionado de despacho e navegação; validação física pendente.',
          ],
        );

const _release575 = _ReleaseCard(
          version: '1.0.575',
          current: false,
          changes: [
            'Reconhecimento dos toques físicos extraído para um controlador independente.',
            'Limpeza de estados e temporizadores ao finalizar gestos; cancelamento unificado de pressionamentos na HOME e na gaveta.',
          ],
        );

const _release573 = _ReleaseCard(
          version: '1.0.573',
          current: false,
          changes: [
            'Roteamento dos gestos de navegação da HOME e da gaveta extraído para um controlador independente.',
            'Estados de consumo do toque e rolagem circular centralizados; reciclagem dos eventos de cancelamento protegida.',
          ],
        );

const _release571 = _ReleaseCard(
          version: '1.0.571',
          current: false,
          changes: [
            'Gestos dos indicadores de páginas e do acionador da gaveta extraídos da atividade principal.',
            'Ciclo de vida do menu contextual e publicação adiada do catálogo centralizados em controlador independente.',
          ],
        );

const _release569 = _ReleaseCard(
          version: '1.0.569',
          current: false,
          changes: [
            'Personalização de ícones e importação de imagens extraídas para um controlador independente.',
            'Preparação dos nomes e ordenação do catálogo de aplicativos separadas da atividade principal.',
          ],
        );

const _release567 = _ReleaseCard(
          version: '1.0.567',
          current: false,
          changes: [
            'Pastas da gaveta em tela inteira branca, com ícones maiores, título e botão de fechar.',
            'Editores do relógio e consulta do catálogo de aplicativos extraídos da atividade principal.',
          ],
        );

const _release565 = _ReleaseCard(
          version: '1.0.565',
          current: false,
          changes: [
            'Gaveta com pasta automática Sentinela e agrupamento dos atalhos em pastas existentes, sem modificar a HOME.',
            'Identificação dos alvos de toque e composição do menu contextual extraídas em componentes independentes.',
          ],
        );

const _release563 = _ReleaseCard(
          version: '1.0.563',
          current: false,
          changes: [
            'Montagem da janela, margens e barra de pesquisa da HOME extraídas em componentes independentes.',
            'Persistência transacional dos widgets externos separada do host Android, preservando formato e dados existentes.',
          ],
        );

const _release561 = _ReleaseCard(
          version: '1.0.561',
          current: false,
          changes: [
            'Grade da HOME independente da posição do relógio; validação de novos posicionamentos sobre os atalhos visíveis.',
            'Construção e aparência do relógio extraídas da atividade principal; editor de atalhos com espaçamento e rolagem.',
          ],
        );

const _release559 = _ReleaseCard(
          version: '1.0.559',
          current: false,
          changes: [
            'Gerenciamento de páginas e edição de atalhos extraídos da atividade principal, preservando os dados e ações existentes.',
            'Aplicação das animações da grade separada do controle de navegação, sem adicionar recursos.',
          ],
        );

const _release557 = _ReleaseCard(
          version: '1.0.557',
          current: false,
          changes: [
            'Dock com renderização separada e limpeza de caches centralizada, preservando os gestos existentes.',
            'Configurações com Voltar legível, lupa, ajuda e X no cabeçalho; recuperação limitada de carregamentos de ícones descartados ou malsucedidos.',
          ],
        );

const _release555 = _ReleaseCard(
          version: '1.0.555',
          current: false,
          changes: [
            'Indicador de páginas da HOME separado da atividade principal, preservando a navegação e a aparência.',
            'Catálogo, pesquisa, cache e paginação da gaveta organizados em controlador independente, sem novos recursos.',
          ],
        );

const _release553 = _ReleaseCard(
          version: '1.0.553',
          current: false,
          changes: [
            'Sessão de arraste e identificação dos destinos da HOME separadas em controlador próprio, sem alterar as regras de movimentação.',
            'Observação de toques, limpeza de eventos e reconhecimento de deslizes extraídos da atividade principal, sem novos recursos.',
          ],
        );

const _release551 = _ReleaseCard(
          version: '1.0.551',
          current: false,
          changes: [
            'Adaptador da grade da HOME e da gaveta separado da atividade principal, preservando a aparência e os gestos existentes.',
            'Atualização dos dados de células e pesquisa centralizada no adaptador, sem modificar as preferências ou adicionar recursos.',
          ],
        );

const _release549 = _ReleaseCard(
          version: '1.0.549',
          changes: [
            'Criação de pasta na grade da HOME ao arrastar um atalho sobre outro e aguardar a sobreposição; o destino mantém a célula e os demais atalhos são preservados.',
            'Adição de atalhos a pastas da grade, miniaturas com ícones, armazenamento conjunto de membros e posição e diagnóstico de agrupamento.',
          ],
        );

const _release547 = _ReleaseCard(
          version: '1.0.547',
          current: false,
          changes: [
            'Correção do listener compartilhado de rolagem e validação do alvo pelo componente vinculado ao ícone visível, preservando a identidade durante reciclagem de células.',
            'Botão Voltar no cabeçalho das configurações, junto à ajuda; gesto de abrir gaveta também iniciado sobre ícones da HOME antes do pressionamento prolongado.',
          ],
        );

const _release545 = _ReleaseCard(
          version: '1.0.545',
          current: false,
          changes: [
            'Consolidação dos gestos: coordenadas compartilhadas para toques e arrastes, cancelamento seguro de soltura deslocada e diagnóstico consistente da área.',
            'Refatoração do estado visual pressionado e conferência das posições salvas da HOME e dock em memória após arrastar.',
          ],
        );

const _release544 = _ReleaseCard(
          version: '1.0.544',
          current: false,
          changes: [
            'Pastas com controlador independente, validação dos atalhos e remoção direta pelo menu contextual.',
            'Gestos da HOME e dock toleram pequenos movimentos; diagnóstico distingue motivos de rejeição. Cache de pesquisa liberado em segundo plano e seletores com orçamento de ícones limitado.',
          ],
        );

const _release542 = _ReleaseCard(
          version: '1.0.542',
          current: false,
          changes: [
            'Arraste direto da tela inicial, gaveta e dock sem ativar o modo de organização; posições da HOME preservam células livres.',
            'Toque e pressão prolongada do dock usam o controlador compartilhado; diagnóstico distingue início, resultado e cancelamento do arraste.',
          ],
        );

const _release540 = _ReleaseCard(
          version: '1.0.540',
          current: false,
          changes: [
            'Menu contextual compacto junto ao ícone, com edição de nome e ícone e organização em opções secundárias.',
            'Controlador de toques aplicado a todos os estilos da gaveta; atualização da pesquisa adiada durante gestos e menus.',
          ],
        );

const _release538 = _ReleaseCard(
          version: '1.0.538',
          current: false,
          changes: [
            'Toques físicos nos ícones da HOME desktop e gaveta passam por um controlador único, com proteção contra clique duplicado e alvo alterado.',
            'Abertura de aplicativos com controle de solicitações e atualização do catálogo após falha; gestos e abertura modularizados.',
          ],
        );

const _release536 = _ReleaseCard(
          version: '1.0.536',
          current: false,
          changes: [
            'Diagnóstico de toques, menus, gestos e abertura de aplicativos no relatório TXT local.',
            'Registro limitado em memória, sem nomes de aplicativos ou coordenadas; início da separação da lógica de gestos.',
          ],
        );

const _release535 = _ReleaseCard(
          version: '1.0.535',
          current: false,
          changes: [
            'Toque prolongado com prévia não interativa do menu; movimento continua disponível até soltar.',
            'Arrastar da gaveta e na HOME sem precisar ativar o modo de organização; proteção contra rolagem e gestos concorrentes.',
          ],
        );

const _release534 = _ReleaseCard(
          version: '1.0.534',
          current: false,
          changes: [
            'Correção da incompatibilidade entre o nome da etapa de assinatura e o verificador preventivo do Android APK #72.',
            'Verificação antecipada do contrato de CI e testes de regressão da leitura do manifesto real dos APKs.',
          ],
        );

const _release533 = _ReleaseCard(
          version: '1.0.533',
          current: false,
          changes: [
            'Validação dos quatro APKs publicados por nome, tamanho e SHA-256 antes de liberar a release.',
            'Proteção contra sobrescrita de releases já publicadas e revisão dos contratos de regressão.',
          ],
        );

const _release532 = _ReleaseCard(
          version: '1.0.532',
          current: false,
          changes: [
            'Ícones vetoriais próprios para os módulos internos e configurações do launcher, preservando as personalizações.',
            'Cache de ícones com reaproveitamento de solicitações em andamento, ícone temporário neutro e pré-carregamento limitado ampliado.',
          ],
        );

const _release531 = _ReleaseCard(
          version: '1.0.531',
          current: false,
          changes: [
            'Origem do toque preservada, cancelamento de gestos e limpeza de estados visuais reciclados.',
            'Remoção de atalhos e dock explícita, sem religar um atalho em ações repetidas.',
          ],
        );

const _release530 = _ReleaseCard(
          version: '1.0.530',
          current: false,
          changes: [
            'Menu contextual com ações rápidas, ícones vetoriais e layout compartilhado em todos os caminhos.',
            'Versão instalada visível no launcher; validação do nome e código reais do APK no atualizador e no workflow.',
          ],
        );

const _release529 = _ReleaseCard(
          version: '1.0.529',
          current: false,
          changes: [
            'Cache meteorológico consistente na HOME e na central, com descarte de previsões expiradas.',
            'Abertura suave da central nativa e limpeza do destaque residual da grade de aplicativos.',
          ],
        );

const _release528 = _ReleaseCard(
          version: '1.0.528',
          current: false,
          changes: [
            'Menu contextual arredondado e integrado ao tema, com opções de ocultar e restaurar aplicativos da gaveta.',
            'Toque prolongado reforçado na HOME e remoção explícita de atalhos, sem desinstalar aplicativos.',
          ],
        );

const _release527 = _ReleaseCard(
          version: '1.0.527',
          current: false,
          changes: [
            'Indicador de carregamento na HOME com percentual, corrente líquida e estimativa até 100%, quando disponível.',
            'Cartões nativos de bateria e AL Sistemas compactos, com barra de carga e métricas de energia.',
          ],
        );

const _release526 = _ReleaseCard(
          version: '1.0.526',
          current: false,
          changes: [
            'Central do relógio nativa integrada à HOME, sem abrir o Flutter pelo launcher.',
            'Previsão compacta com seis horários em rolagem horizontal, ícones e cache compartilhado com Mapas.',
          ],
        );

const _release525 = _ReleaseCard(
          version: '1.0.525',
          current: false,
          changes: [
            'Barra de pesquisa integrada e arredondada, com lupa vetorial e atalho da Play Store apenas por ícone.',
            'Tamanho padrão de 64 dp na HOME, no dock e na gaveta; preferências salvas continuam respeitadas.',
          ],
        );

const _release524 = _ReleaseCard(
          version: '1.0.524',
          current: false,
          changes: [
            'Preservação da posição da gaveta durante mudanças no catálogo e renomeação de aplicativos.',
            'Restauração do modo Últimos instalados após recriação da tela.',
            'Intervalo de nova tentativa meteorológica baseado em tempo monotônico e verificação da permissão antes de publicar o cache.',
            'Revisão final dos módulos, gestos, memória e contratos de integração; roteiro de homologação manual.',
          ],
        );

const _release523 = _ReleaseCard(
          version: '1.0.523',
          current: false,
          changes: [
            'Pré-carregamento especulativo de ícones limitado à gaveta aberta e sem pesquisa, com início adiado e lote reduzido.',
            'Cancelamento do pré-carregamento ao sair da gaveta, pausar ou receber alerta de memória; resultados especulativos obsoletos não entram no cache.',
            'Últimos instalados ordenados apenas na atualização do catálogo, mantendo a pesquisa e a posição da gaveta.',
            'Preservação da resolução configurada, dos pacotes de ícones, do relógio e da previsão do tempo.',
          ],
        );

const _release522 = _ReleaseCard(
          version: '1.0.522',
          current: false,
          changes: [
            'Previsão na HOME a partir do cache meteorológico existente, com renovação em primeiro plano pela última localização consultada.',
            'Pesquisa na HOME com últimos aplicativos instalados e acesso à Play Store.',
            'Opções para ocultar previsão e pesquisa; preservação da posição da gaveta e dos ícones personalizados.',
            'Cache atualizado sem novo GPS ou serviço em segundo plano; acesso à central do relógio mantido.',
          ],
        );

const _release521 = _ReleaseCard(
          version: '1.0.521',
          current: false,
          changes: [
            'Pacotes de ícones: associação exata prioritária e alternativa inequívoca por pacote, com diagnóstico e reaplicação.',
            'Memória da posição da gaveta por aplicativo de referência, preservada durante pesquisas temporárias.',
            'Restauração confirmada das configurações e widgets exclusivos do launcher.',
            'Preservação de viagens, câmeras, APIs, vínculo AL Sistemas e preferências gerais.',
          ],
        );

const _release520 = _ReleaseCard(
          version: '1.0.520',
          current: false,
          changes: [
            'Leitura de bateria compartilhada entre relógio e Meu celular, sem novo temporizador.',
            'Regra única de estado do vínculo AL Sistemas para central, relógio e widget.',
            'Formatação brasileira dos comprovantes confirmados no launcher.',
            'Preservação das permissões, consentimentos, configurações e recursos existentes.',
          ],
        );

const _release519 = _ReleaseCard(
          version: '1.0.519',
          current: false,
          changes: [
            'Acesso direto entre os ajustes nativos do launcher e as configurações gerais do Sentinela.',
            'Ações de APIs e ajuda compactas, com quebra responsiva e áreas de toque de 48 dp.',
            'Relógio com datas em português do Brasil e previsão horária sem corte lateral.',
            'Preferências e serviços existentes preservados; nenhuma nova permissão.',
          ],
        );

const _release518 = _ReleaseCard(
          version: '1.0.518',
          current: false,
          changes: [
            'Configuração de atalhos internos agrupada por categoria, com contador e ordem visível.',
            'Setas permitem alterar a sequência dos atalhos antes de salvar; novos atalhos entram ao final.',
            'IDs, preferências, limite de quatro atalhos e widget interno único preservados.',
            'Nenhum serviço, permissão ou consulta adicional na HOME.',
          ],
        );

const _release517 = _ReleaseCard(
          version: '1.0.517',
          current: false,
          changes: [
            'Widget opcional AL Sistemas mostra vínculo local, último envio confirmado e pendências.',
            'Leitura local em trabalhador existente, sem novas consultas remotas, serviços ou autorização de envio.',
            'Atualização ao voltar à HOME, ao fechar a central de sincronização e a cada minuto enquanto o widget está visível.',
            'Preservados relógio, atalhos e configurações anteriores; estado local não significa conexão autenticada ativa.',
          ],
        );

const _release516 = _ReleaseCard(
          version: '1.0.516',
          current: false,
          changes: [
            'Histórico, Galeria e Estatísticas disponíveis como widgets opcionais e atalhos, com os dados existentes do Sentinela.',
            'Galeria e Estatísticas ganham entradas próprias na gaveta e rotas compartilhadas com a navegação interna.',
            'Galeria aberta pelo launcher exige seleção de câmera antes de conectar; estatísticas permitem tentar novamente após falha de carregamento.',
            'Preservados relógio, gestos, ícones, IDs anteriores e limite de quatro atalhos.',
          ],
        );

const _release515 = _ReleaseCard(
          version: '1.0.515',
          current: false,
          changes: [
            'Corrigida a construção da condição climática opcional na central do relógio, eliminando o lint que bloqueou o build 66.',
            'Preservadas a previsão, a bateria, o AL Sistemas e as correções de gestos; análise rigorosa do Flutter mantida.',
          ],
        );

const _release514 = _ReleaseCard(
          version: '1.0.514',
          current: false,
          changes: [
            'Toque no relógio abre a central de horário, previsão, bateria e AL Sistemas; edição permanece nas configurações da HOME.',
            'Previsão reutiliza Mapas, bateria reutiliza Meu celular e AL Sistemas exibe vínculo local e último envio confirmado sem enviar dados.',
            'Pressão longa reconhecida abre o menu após breve janela de arraste, ou ao soltar; o arraste usa movimento a partir da pressão reconhecida.',
            'Toques em aplicativos diferentes não são bloqueados pelo antiduplo clique; abertura pela HOME não reconstrói a gaveta desnecessariamente.',
          ],
        );

const _release513 = _ReleaseCard(
          version: '1.0.513',
          current: false,
          changes: [
            'Widgets opcionais Câmeras e Monitoramento abrem as telas existentes pela HOME e pelo modo desktop.',
            'Atalho rápido Monitoramento reutiliza a conexão e a configuração de análise por IA; não inicia câmera ou rede na HOME.',
            'Central de câmeras evita criar temporizador após descarte da tela e cancela temporizador anterior antes de recriá-lo.',
            'Preservados os IDs anteriores, limite de quatro atalhos e demais integrações do launcher.',
          ],
        );

const _release512 = _ReleaseCard(
          version: '1.0.512',
          current: false,
          changes: [
            'Widget opcional Planejamento de viagem abre o editor e a biblioteca compartilhada pelo launcher.',
            'Acesso às rotas, etapas e viagens salvas sem iniciar GPS, rede ou carregar arquivos de viagem na HOME.',
            'Integração reutiliza o catálogo, a navegação e as preferências existentes, sem novos serviços ou permissões.',
            'Preservadas a renderização dos ícones da 511 e as configurações dos demais widgets.',
          ],
        );

const _release511 = _ReleaseCard(
          version: '1.0.511',
          current: false,
          changes: [
            'Ícones rasterizados no tamanho físico de cada superfície, com cache por componente e resolução.',
            'Pacotes de ícones usam a resolução codificada de imagens PNG, WebP e JPEG sem escala de densidade prévia.',
            'Imagens pessoais em PNG sem perdas, com limite de 512 pixels e preservação de proporções e transparência.',
            'HOME, gaveta, dock e prévias de pastas preservam tamanhos configurados sem máscaras adicionais.',
          ],
        );

const _release510 = _ReleaseCard(
          version: '1.0.510',
          current: false,
          changes: [
            'Correção do teste preventivo de navegação do build 63, preservando os dois observadores.',
            'Widget opcional Mapas e localização abre o mapa compartilhado sem iniciar GPS na HOME.',
            'Bússola indisponível: orientação de reserva e suspensão de novas tentativas na sessão; HTTP 503: intervalo automático de dez minutos.',
            'Liberação do cache de pesquisa da gaveta sob pressão de memória em segundo plano.',
          ],
        );

const _release509 = _ReleaseCard(
          version: '1.0.509',
          current: false,
          changes: [
            'Widget de memória e armazenamento mostra percentual em uso, espaço livre e capacidade total.',
            'Toque em Memória e armazenamento para abrir Meu celular; Tempo ligado abre Saúde do sistema.',
            'Leituras compartilhadas são renovadas ao retornar à HOME, sem novos serviços ou temporizadores.',
          ],
        );

const _release508 = _ReleaseCard(
          version: '1.0.508',
          current: false,
          changes: [
            'Widget opcional Energia e autonomia na HOME, inclusive no modo desktop.',
            'Painel rápido, widget e resumo compartilham uma leitura real e o ciclo de atualização de 15 segundos.',
            'Diagnóstico da origem da corrente e acesso ao painel sem criar outro serviço ou histórico.',
          ],
        );

const _release507 = _ReleaseCard(
          version: '1.0.507',
          current: false,
          changes: [
            'Atalhos reconhecem módulos já abertos pelo launcher ou pela navegação interna.',
            'Telas abertas são preservadas; módulos cobertos não são duplicados nem fecham edições automaticamente.',
            'A pilha acompanha abertura, retorno, remoção e substituição de telas, mantendo as permissões existentes.',
          ],
        );

const _release506 = _ReleaseCard(
          version: '1.0.506',
          current: false,
          changes: [
            'Personalize os nomes e ícones dos módulos do Sentinela, sem alterar suas funções.',
            'Use imagens pessoais, ícones de referência ou pacotes instalados; restaure o ícone original quando desejar.',
            'A pesquisa reconhece o nome original e o personalizado; a gaveta, HOME, pastas e dock compartilham a mesma aparência.',
          ],
        );

const _release505 = _ReleaseCard(
          version: '1.0.505',
          current: false,
          changes: [
            'Corrigida a altura das células ao abrir a gaveta de aplicativos, antes de exibir a primeira página.',
            'A grade normal é recalculada após o layout definitivo; a pesquisa mantém seu próprio espaçamento.',
            'Preservados os módulos, atalhos, pastas, dock e as opções de aparência.',
          ],
        );

const _release504 = _ReleaseCard(
          version: '1.0.504',
          current: false,
          changes: [
            'Os 14 módulos podem ser fixados na tela inicial, no dock e em pastas, sem criar novos aplicativos.',
            'Arraste os módulos da gaveta ou use o menu de atalhos para adicionar, mover e remover.',
            'Ícones locais em todas as superfícies e persistência compartilhada com os atalhos existentes.',
          ],
        );

const _release503 = _ReleaseCard(
          version: '1.0.503',
          current: false,
          changes: [
            'Os 14 módulos internos do Sentinela aparecem na gaveta junto aos aplicativos, em todos os modos de exibição.',
            'Pesquisa por nome, descrição e categoria; ícones nativos imediatos e navegação pelo catálogo existente.',
            'Atalhos internos não são aplicativos instalados: não há desinstalação ou fixação automática na tela inicial nesta etapa.',
          ],
        );

const _release502 = _ReleaseCard(
          version: '1.0.502',
          current: false,
          changes: [
            'Catálogo de 14 destinos do Sentinela organizado por categorias, com descrições e ícones no menu do launcher.',
            'Atalho para conectar ao monitoramento existente, sem iniciar captura ou análise automaticamente pelo catálogo.',
            'Energia rápida e AL Sistemas reutilizam as centrais nativas; os atalhos e identificadores anteriores são preservados.',
          ],
        );

const _release501 = _ReleaseCard(
          version: '1.0.501',
          current: false,
          changes: [
            'Configurações reorganizadas, categorias descritivas e central de atualização e backup.',
            'Download de atualização em segundo plano pelo Android, com progresso, cancelamento e opção Wi-Fi.',
            'Recuperação do download após reabertura, validação de tamanho, SHA-256, versão, pacote e assinatura antes da instalação.',
          ],
        );

const _release500 = _ReleaseCard(
          version: '1.0.500',
          current: false,
          changes: [
            'Antecipação de ícones e cache adaptativo, sem ícone genérico durante a carga normal.',
            'Gaveta sem indicador de páginas; navegação lateral e índice alfabético preservados.',
            'Pesquisa vertical com ícones e rótulos em tamanho fixo; SDK 36 e integração AL Sistemas mantidos.',
          ],
        );

const _release499 = _ReleaseCard(
          version: '1.0.499',
          current: false,
          changes: [
            'Sete modelos digitais de relógio, novas fontes e prévia em tempo real.',
            'Preserva views de widgets vinculados e oferece recuperação de configuração e carregamento.',
            'Ignora resultados de widgets com ID divergente; SDK 36 e integração AL Sistemas mantidos.',
          ],
        );

const _release498 = _ReleaseCard(
          version: '1.0.498',
          current: false,
          changes: [
            'Cancela carregamentos obsoletos de ícones e libera a thread ociosa.',
            'Reduz consultas repetidas do catálogo e respeita a cadência da bateria.',
            'Atualiza miniaturas ao retornar e reduz retenção de pacotes; SDK 36 e integração AL Sistemas mantidos.',
          ],
        );

const _release497 = _ReleaseCard(
          version: '1.0.497',
          current: false,
          changes: [
            'Pastas com miniaturas de até quatro aplicativos e contador de atalhos.',
            'Abertura em grade com busca, animação discreta e opção de lista.',
            'Ordenação interna por posição sem alterar favoritos ou dock; SDK 36 e integração AL Sistemas mantidos.',
          ],
        );

const _release496 = _ReleaseCard(
          version: '1.0.496',
          current: false,
          changes: [
            'Personalização individual de ícones na HOME, gaveta, dock e pastas.',
            'Permite importar imagem local, escolher ícone de aplicativo ou pacote instalado e restaurar o original.',
            'Preserva preferências, usa cache limitado e fallback seguro; SDK 36 e integração AL Sistemas mantidos.',
          ],
        );

const _release495 = _ReleaseCard(
          version: '1.0.495',
          current: false,
          changes: [
            'Corrige conflito de tipos Boolean/Int no editor de widgets identificado no APK 56.',
            'Gestos rápidos com limiar adaptativo e reconhecimento no soltar; evita cliques acidentais no dock.',
            'Protege início do arraste contra exceções e preserva rolagem circular, SDK 36 e integração AL Sistemas.',
          ],
        );

const _release494 = _ReleaseCard(
          version: '1.0.494',
          current: false,
          changes: [
            'Rolagem circular opcional na gaveta horizontal, grade vertical e lista, ativada por padrão.',
            'Transições independentes entre páginas da HOME e efeitos direcionais na gaveta horizontal.',
            'Preserva posições, pesquisa, backup, Android SDK 36 e integração AL Sistemas.',
          ],
        );

const _release493 = _ReleaseCard(
          version: '1.0.493',
          current: false,
          changes: [
            'Transições opcionais na grade da gaveta e no retorno à HOME: desvanecer, deslizar ou zoom suave.',
            'Respeita a desativação de animações do Android e cancela transformações ao tocar, mudar layout ou sair da tela.',
            'Preferências anteriores, backup, SDK 36 e integração AL Sistemas preservados.',
          ],
        );

const _release492 = _ReleaseCard(
          version: '1.0.492',
          current: false,
          changes: [
            'Espaçamentos horizontal e vertical da HOME independentes, incluindo zero real e modo automático.',
            'Distribuição padrão, compacta ou ajustada à altura disponível, sem reduzir ícones ou fontes.',
            'Migração das preferências antigas e backup dos novos ajustes, preservando os atalhos.',
          ],
        );

const _release491 = _ReleaseCard(
          version: '1.0.491',
          current: false,
          changes: [
            'Relógio da HOME com fontes, cores e formato de 12 ou 24 horas.',
            'Segundos opcionais e data completa, abreviada, numérica ou oculta.',
            'Prévia ao vivo e preferências de estilo independentes da posição e tamanho, com backup.',
          ],
        );

const _release490 = _ReleaseCard(
          version: '1.0.490',
          current: false,
          changes: [
            'Gaveta compacta com busca expansível por ícone e paginação acima da grade.',
            'Remoção da seta inferior da gaveta, preservando a navegação e liberando espaço.',
            'Edição direta dos widgets encaixados com contorno, arraste, redimensionamento e confirmação.',
          ],
        );

const _release489 = _ReleaseCard(
          version: '1.0.489',
          current: false,
          changes: [
            'Posicionamento de widgets externos em retângulos de células livres da HOME.',
            'Ocupação conjunta com atalhos: conflitos e incompatibilidades preservam o widget na área anterior.',
            'Seleção de tamanho e posição por página; migração do registro local sem perder vínculos.',
          ],
        );

const _release488 = _ReleaseCard(
          version: '1.0.488',
          current: false,
          changes: [
            'Widgets externos por página ou compartilhados entre todas as páginas da HOME.',
            'Largura horizontal de 25% a 100% e alinhamento individual, respeitando os limites do provedor.',
            'Migração do registro local sem alterar IDs, altura ou ordem dos widgets existentes.',
          ],
        );

const _release487 = _ReleaseCard(
          version: '1.0.487',
          current: false,
          changes: [
            'Até quatro widgets externos na área rolável da HOME, com o mesmo host Android.',
            'Gerenciamento individual de ordem, altura e remoção, mantendo os demais vínculos.',
            'Migração do registro local anterior e proteção contra remoção de IDs em caso de registro ilegível.',
          ],
        );

const _release486 = _ReleaseCard(
          version: '1.0.486',
          current: false,
          changes: [
            'Opacidade independente dos fundos dos atalhos da HOME, dock, gaveta e pasta aberta.',
            'Gaveta com fundo parcialmente translúcido quando o papel de parede está ativo, sem reduzir a opacidade dos ícones ou textos.',
            'Preferências no backup e restauração independente, preservando os padrões anteriores.',
          ],
        );

const _release485 = _ReleaseCard(
          version: '1.0.485',
          current: false,
          changes: [
            'Indicadores de páginas da HOME com estilos padrão, pontos, numérico ou combinado.',
            'Visibilidade automática, permanente ou oculta; tamanho, posição e alinhamento configuráveis.',
            'Seção recolhível com prévia, preferências no backup e restauração isolada da HOME.',
          ],
        );

const _release484 = _ReleaseCard(
          version: '1.0.484',
          current: false,
          changes: [
            'Menu de toque prolongado com opção Desinstalar aplicativo e confirmação do Android.',
            'Segure e solte para abrir ações ou mantenha pressionado e arraste para mover o atalho.',
            'Escolha explícita de célula livre ou troca de posição na HOME, sem alterar os demais atalhos.',
          ],
        );

const _release483 = _ReleaseCard(
          version: '1.0.483',
          current: false,
          changes: [
            'Edição direta do relógio na HOME com arraste de um dedo e gesto de pinça de dois dedos.',
            'Prévia real da posição e tamanho, com Salvar e Cancelar sem abrir o editor de ajustes.',
            'Proteção dos atalhos e cancelamento ao sair da HOME; editor com controles deslizantes preservado.',
          ],
        );

const _release482 = _ReleaseCard(
          version: '1.0.482',
          current: false,
          changes: [
            'Margens laterais e verticais da área de trabalho configuráveis de 0 a 24 dp, com opção Automático.',
            'A grade, o relógio e o dock respeitam as margens e as áreas reservadas pelo Android.',
            'Preferências preservadas no backup e na restauração exclusiva da HOME.',
          ],
        );

const _release481 = _ReleaseCard(
          version: '1.0.481',
          current: false,
          changes: [
            'Margens laterais da HOME reduzidas para 4 dp no modo desktop, respeitando as áreas do Android.',
            'Editor do relógio com prévia em tempo real, arraste de posição e gesto de pinça de dois dedos.',
            'Tamanho máximo do relógio ampliado para 112 sp; ajustes são gravados somente ao salvar.',
          ],
        );

const _release480 = _ReleaseCard(
          version: '1.0.480',
          current: false,
          changes: [
            'Pesquisa da gaveta reaproveita resultados ao trocar de página e evita cópias desnecessárias.',
            'Cache de ícones mantém uma parcela limitada ao sair da HOME, com descarte sob pressão de memória.',
            'Menos atualizações redundantes da grade e consultas ao Android para o dock já configurado.',
          ],
        );

const _release479 = _ReleaseCard(
          version: '1.0.479',
          current: false,
          changes: [
            'Grade da gaveta calcula linhas efetivas, com modo automático e compactação adaptativa.',
            'Sete menus antigos migrados para listas de ações compartilhadas; seletores longos em formato vertical.',
            'Preferências, rotas, integração AL Sistemas, SDK 36, dependências e workflow preservados.',
          ],
        );

const _release478 = _ReleaseCard(
          version: '1.0.478',
          current: false,
          changes: [
            'Componentes nativos compartilhados para campos, ajuda, estados, botões e seletores.',
            'Configurações Flutter com seções reutilizáveis, tema e seleção adaptados a fontes grandes.',
            'Preferências, rotas e integração AL Sistemas preservadas.',
          ],
        );

const _release477 = _ReleaseCard(
          version: '1.0.477',
          current: false,
          changes: [
            'Seletor compartilhado de aplicativos com ícones, nomes, pesquisa e seleção múltipla na HOME.',
            'Pastas com pesquisa e remoção por identificador interno, sem exibir nomes de pacote.',
            'Widgets externos com pesquisa e contador; prévias associadas ao provedor original.',
          ],
        );

const _release476 = _ReleaseCard(
          version: '1.0.476',
          current: false,
          changes: [
            'Diálogos da HOME, páginas, pastas e seleção de aplicativos com tema compartilhado.',
            'Menus de toque prolongado com ícones e tema claro ou escuro.',
            'Tema Flutter com diálogos e menus mais consistentes.',
          ],
        );

const _release475 = _ReleaseCard(
          version: '1.0.475',
          current: false,
          changes: [
            'Gestos com setas, ação atual e seletor de ações temático.',
            'Restauração de gestos em rascunho, aplicada somente ao salvar.',
            'Ajuda de comportamento e menu alternativo de ações dos aplicativos padronizado.',
          ],
        );

const _release474 = _ReleaseCard(
          version: '1.0.474',
          current: false,
          changes: [
            'Widgets internos com interruptores, contador e limite de quatro atalhos.',
            'Relógio com controle de visibilidade, posição e tamanho em diálogos temáticos.',
            'Dock com seleção pesquisável por ícone e nome; gestão de widgets externos com visual unificado.',
          ],
        );

const _release473 = _ReleaseCard(
          version: '1.0.473',
          current: false,
          changes: [
            'Pacote de ícones separado do dock, com prévia de até três aplicativos.',
            'Central de nomes dos aplicativos com pesquisa e ícones originais; relógio em Widgets.',
            'Seletores mais compactos e restauração independente das quatro áreas de aparência.',
          ],
        );

const _release472 = _ReleaseCard(
          version: '1.0.472',
          current: false,
          changes: [
            'Configurações exclusivas da gaveta: grade vertical, horizontal e lista.',
            'Seletores adaptados ao modo escolhido, acesso direto e ajuda de pesquisa local.',
            'Restauração isolada da gaveta, sem alterar HOME, dock ou pacote de ícones.',
          ],
        );

const _release471 = _ReleaseCard(
          version: '1.0.471',
          current: false,
          changes: [
            'Configurações da tela inicial separadas em grade, ícones e nomes, estilo e papel de parede.',
            'Seletores compactos, interruptores, ajuda contextual e gestão visual de páginas.',
            'Restauração por seção sem alterar as outras preferências; integração AL Sistemas preservada.',
          ],
        );

const _release470 = _ReleaseCard(
          version: '1.0.470',
          current: false,
          changes: [
            'Configurações do launcher com pesquisa por categoria e opção, sem depender de acentos.',
            'Menu nativo compacto com ajuda contextual, ícones e navegação por categorias.',
            'Componentes visuais reutilizáveis com tema e cores compartilhados; integração AL Sistemas preservada.',
          ],
        );

const _release469 = _ReleaseCard(
          version: '1.0.469',
          current: false,
          changes: [
            'Central AL Sistemas compacta, com ajuda contextual e ações lado a lado.',
            'Aplicativos com ícones, busca, filtros e revisão antes do envio.',
            'Sincronização imediata autorizada e intervalos de 5 e 10 minutos quando aceitos pelo painel.',
          ],
        );

const _release468 = _ReleaseCard(
          version: '1.0.468',
          current: false,
          changes: [
            'Botões explícitos para abrir painel, colar e limpar convite.',
            'Instruções separam convite temporário de credencial técnica.',
            'Abertura direta da central de sincronização no painel.',
          ],
        );

const _release467 = _ReleaseCard(
          version: '1.0.467',
          current: false,
          changes: [
            'Validade local do vínculo verificada antes das operações de sincronização.',
            'Pausa de tentativas periódicas diante de falhas que exigem revisão.',
            'Confirmação da API validada sem coerção de sequência ou protocolo.',
          ],
        );

const _release466 = _ReleaseCard(
          version: '1.0.466',
          current: false,
          changes: [
            'Leitura de QR de convite AL Sistemas sem digitação.',
            'Confirmação do vínculo preservada e alternativa manual disponível.',
            'Leitor isolado, sem transmissão antes da autorização.',
          ],
        );

const _release465 = _ReleaseCard(
          version: '1.0.465',
          current: false,
          changes: [
            'Histórico técnico opcional de bateria, temperatura, RAM e armazenamento.',
            'Diagnóstico local de vínculo, sequência, pendências e confirmação.',
            'Autorização separada para histórico manual e periódico; sem localização ou inventário no histórico.',
          ],
        );

const _release463 = _ReleaseCard(
          version: '1.0.463',
          current: false,
          changes: [
            'Inventário manual de aplicativos visíveis, com seleção individual e revisão.',
            'Nome, pacote e versões enviados somente para os aplicativos selecionados.',
            'Relatórios maiores dentro dos limites da API, com pendências criptografadas.',
          ],
        );

const _release462 = _ReleaseCard(
          version: '1.0.462',
          current: false,
          changes: [
            'Central AL Sistemas com cartões, tema do Sentinela e detalhes recolhidos.',
            'Endereço padrão e criação de ID automática no fluxo de pareamento.',
            'Verificação do vínculo e relatório inicial sem telemetria após autorização.',
          ],
        );

const _release461 = _ReleaseCard(
          version: '1.0.461',
          current: false,
          changes: [
            'Corrigida a verificação preventiva de identidade do build 37.',
            'Preservado o identificador do protocolo AL Sistemas sem alterar o pacote Android.',
            'Proteção contra nomes antigos mantida com exceções exatas e testes de regressão.',
          ],
        );

const _release460 = _ReleaseCard(
          version: '1.0.460',
          current: false,
          changes: [
            'Compartilhamento pontual de localização aproximada com prévia e confirmação.',
            'Relatórios pendentes protegidos por criptografia Android Keystore.',
            'Sem rastreamento em segundo plano ou solicitação automática de localização.',
          ],
        );

const _release459 = _ReleaseCard(
          version: '1.0.459',
          current: false,
          changes: [
            'Compartilhamento manual e opcional de conectividade com AL Sistemas.',
            'Tipo de rede, validação da internet, rede tarifada e banda estimada pelo Android.',
            'Sinal Wi-Fi quando disponível; sem teste de velocidade ou identificadores.',
          ],
        );

const _release458 = _ReleaseCard(
          version: '1.0.458',
          current: false,
          changes: [
            'Compartilhamento opcional de RAM, armazenamento e processador.',
            'Reutilização do leitor de recursos do aparelho.',
            'Dados ausentes ficam indisponíveis; autorização separada a cada envio.',
          ],
        );

const _release457 = _ReleaseCard(
          version: '1.0.457',
          current: false,
          changes: [
            'Compartilhamento manual e opcional de bateria básica com AL Sistemas.',
            'Detalhes de tensão, corrente, carga restante e estado com autorização separada.',
            'Reenvio pendente exige a mesma seleção; sem coleta automática.',
          ],
        );

const _release456 = _ReleaseCard(
          version: '1.0.456',
          current: false,
          changes: [
            'Envio manual de relatório básico ao AL Sistemas com confirmação explícita.',
            'Sequência persistente por vínculo e reenvio idêntico de relatórios pendentes.',
            'Confirmação da API e tratamento de conflitos, sem telemetria automática.',
          ],
        );

const _release455 = _ReleaseCard(
          version: '1.0.455',
          current: false,
          changes: [
            'Pareamento manual com AL Sistemas 3.0.87 via convite de uso único.',
            'Credencial individual protegida pelo Android Keystore e vinculada ao endereço HTTPS.',
            'Consulta autenticada de capacidades; sem envio de telemetria ou tarefas em segundo plano.',
          ],
        );

const _release454 = _ReleaseCard(
          version: '1.0.454',
          current: false,
          changes: [
            'Gerenciamento de páginas com prévia textual, quantidade de atalhos e identificação da página atual.',
            'Reordenação de páginas secundárias e exclusão segura de qualquer página secundária vazia.',
            'Rolagem circular opcional da HOME, incluída no backup do launcher.',
          ],
        );

const _release453 = _ReleaseCard(
          version: '1.0.453',
          current: false,
          changes: [
            'Corrigida a referência ao adaptador da HOME no clique de célula vazia.',
            'Utilizada a chamada nativa setStackFromBottom para manter a grade junto ao dock.',
            'Preservadas as opções de personalização e a integração existente.',
          ],
        );

const _release452 = _ReleaseCard(
          version: '1.0.452',
          current: false,
          changes: [
            'Tamanho independente dos ícones do dock, com opção automática.',
            'Espaçamento e tamanho dos nomes configuráveis na HOME, gaveta e dock.',
            'Transição suave opcional na gaveta, com preferências incluídas no backup.',
          ],
        );

const _release451 = _ReleaseCard(
          version: '1.0.451',
          current: false,
          changes: [
            'Gaveta com grade vertical, horizontal por páginas e lista vertical.',
            'Personalização de tamanho dos ícones, linhas, colunas e pacotes de ícones instalados.',
            'Grade da HOME começa junto ao dock; posições lógicas e backups preservados.',
          ],
        );

const _release450 = _ReleaseCard(
          version: '1.0.450',
          current: false,
          changes: [
            'Remove a interface antiga de backup da HOME, preservando o motor e a leitura de arquivos legados.',
            'Remove o download nativo desativado e a entrada de instalação antiga, mantendo o atualizador geral e suas verificações.',
            'Preserva navegação, telemetria, monitoramento de bateria e configurações existentes.',
          ],
        );

const _release449 = _ReleaseCard(
          version: '1.0.449',
          current: false,
          changes: [
            'Corrige curly_braces_in_flow_control_structures do APK 32 sem alterar o workflow.',
            'Abertura dos módulos usa leitura não destrutiva e confirmação por identificador, preservando pedidos durante perda de foco.',
            'Mantém pilha de navegação, modo normal e isolamento de aplicativos externos.',
          ],
        );

const _release448 = _ReleaseCard(
          version: '1.0.448',
          current: false,
          changes: [
            'Corrige unnecessary_underscores da análise estática do APK 31 sem relaxar o workflow.',
            'AL Sistemas usa o mesmo painel nativo nas configurações gerais e na HOME, com identidade local preservada.',
            'Endereço HTTPS do servidor salvo localmente, sem transmissão ou autenticação automática.',
          ],
        );

const _release447 = _ReleaseCard(
          version: '1.0.447',
          current: false,
          changes: [
            'Monitoramento local de bateria pode continuar após remover a tarefa dos recentes e ser recuperado pelo Android.',
            'Painel de energia da HOME controla o mesmo serviço do Meu celular, com estado ativo ou interrompido.',
            'Parada explícita revoga a autorização; testes temporários não reiniciam automaticamente.',
          ],
        );

const _release446 = _ReleaseCard(
          version: '1.0.446',
          current: false,
          changes: [
            'Diagnóstico geral acessível pela HOME, com estado do launcher no relatório compartilhado.',
            'Registros de falhas e ações separados por sessão para proteger evidências durante a recuperação.',
            'Ciclo de vida registra raiz da tarefa, recriação e finalização sem identificar aplicativos externos.',
          ],
        );

const _release445 = _ReleaseCard(
          version: '1.0.445',
          current: false,
          changes: [
            'Bateria e temperatura da HOME e Saúde do sistema reutilizam amostras recentes do leitor existente.',
            'RAM e armazenamento usam um único leitor nativo compartilhado.',
            'Painel rápido de energia encaminha ao Meu celular, preservando amostras novas nos testes e alertas.',
          ],
        );

const _release444 = _ReleaseCard(
          version: '1.0.444',
          current: false,
          changes: [
            'Backup geral reúne perfil de monitoramento, aparência e organização da HOME.',
            'Importação e exportação JSON pela tela compartilhada, com suporte aos formatos legados.',
            'Validação antes de restaurar, reutilização do motor nativo e atualização da HOME ao retornar.',
          ],
        );

const _release443 = _ReleaseCard(
          version: '1.0.443',
          current: false,
          changes: [
            'Tema geral e cor principal compartilhados entre a HOME e o Sentinela.',
            'Aparência geral acessível pelo menu da HOME, sem seletor de tema duplicado.',
            'Preferências gravadas em sequência com substituição atômica do arquivo.',
          ],
        );

const _release442 = _ReleaseCard(
          version: '1.0.442',
          current: false,
          changes: [
            'Atualizador geral reutilizado pelo launcher, sem fluxo manual duplicado.',
            'Consulta compartilhada de releases com cache de 60 segundos e controle de concorrência.',
            'Verificação automática da HOME preservada, sem iniciar Flutter em segundo plano.',
          ],
        );

const _release441 = _ReleaseCard(
          version: '1.0.441',
          current: false,
          changes: [
            'Catálogo compartilhado de telas entre a HOME e o Sentinela.',
            'Acesso aos módulos existentes de tema, backup, diagnóstico e atualizações pela HOME.',
            'Auditoria de duplicidades e separação explícita dos recursos exclusivos da área de trabalho.',
          ],
        );

const _release440 = _ReleaseCard(
          version: '1.0.440',
          current: false,
          changes: [
            'Relatórios do launcher não aparecem após minimizar a HOME.',
            'Diagnóstico distingue instâncias simultâneas e registra o horário real dos eventos.',
            'Revisão de regressões e roteiro de teste de aplicativos recentes no Android 12.',
          ],
        );

const _release439 = _ReleaseCard(
          version: '1.0.439',
          current: false,
          changes: [
            'Atualizações da HOME sob demanda, sem temporizador periódico quando não há telemetria visível.',
            'Menos consultas de memória e armazenamento, textos atualizados apenas quando mudam.',
            'Agrupamento de eventos de pacote para reduzir reconstruções do catálogo.',
          ],
        );

const _release438 = _ReleaseCard(
          version: '1.0.438',
          current: false,
          changes: [
            'Cache de ícones adaptado à classe de memória e à pressão de RAM.',
            'Liberação de cache e cancelamento de carregamentos de ícones quando a HOME fica oculta.',
            'Redução de cache das prévias de widgets sob pressão e descarte de tarefas canceladas do catálogo.',
          ],
        );

const _release437 = _ReleaseCard(
          version: '1.0.437',
          current: false,
          changes: [
            'Seletor de widgets externos com nome e prévia visual, sem identificadores técnicos.',
            'Prévia estática sob demanda, cache limitado e ícone de reserva quando indisponível.',
            'Encerramento do carregamento ao fechar o seletor; vínculo e configuração Android preservados.',
          ],
        );

const _release436 = _ReleaseCard(
          version: '1.0.436',
          current: false,
          changes: [
            'Relógio interno maior, móvel por arraste e com ajuste de tamanho e posição.',
            'Remoção e restauração do relógio com preferências persistentes e backup local.',
            'Área reservada sem sobreposição de atalhos; dock e posições lógicas preservados.',
          ],
        );

const _release435 = _ReleaseCard(
          version: '1.0.435',
          current: false,
          changes: [
            'Movimentação direta dos ícones na área de trabalho, sem ativar o modo Organizar.',
            'Posições livres na grade invisível, troca de ícones e espaçamentos verticais mais compactos.',
            'Preservação das posições salvas, ações de atalhos, acessibilidade e dock central.',
          ],
        );

const _release434 = _ReleaseCard(
          version: '1.0.434',
          current: false,
          changes: [
            'Gaveta de aplicativos fixa no centro do dock, com quatro posições para atalhos.',
            'Dock transparente por padrão, com espaçamentos uniformes e sem segunda barra na HOME.',
            'Preservação dos atalhos existentes, gestos, personalização e acesso à gaveta com dock oculto.',
          ],
        );

const _release433 = _ReleaseCard(
          version: '1.0.433',
          current: false,
          changes: [
            'Abertura de aplicativos pela API oficial do launcher Android.',
            'Proteção contra toques duplicados e reconstruções redundantes ao retornar à HOME.',
            'Diagnóstico de foco, tarefas e pressão de memória sem identificar aplicativos externos.',
          ],
        );

const _release432 = _ReleaseCard(
          version: '1.0.432',
          current: false,
          changes: [
            'Proteção da tela HOME contra encerramento indevido ao pressionar Voltar.',
            'Diagnóstico nativo com histórico de incidentes, memória, etapas e exportação TXT.',
            'Compatibilidade de navegação Android 12 e registro de falhas de widgets e atualizações.',
          ],
        );

const _release431 = _ReleaseCard(
          version: '1.0.431',
          current: false,
          changes: [
            'Exportação local da organização e das preferências do launcher em JSON.',
            'Importação com validação de formato e confirmação antes de substituir configurações.',
            'Preservação das credenciais, dos dados do Sentinela e dos vínculos de widgets externos.',
          ],
        );

const _release430 = _ReleaseCard(
          version: '1.0.430',
          current: false,
          changes: [
            'Gestos configuráveis nas quatro direções da área de trabalho.',
            'Acesso à gaveta e troca de páginas por deslizamento na grade, com proteção contra conflitos de toque.',
            'Menu de gestos com restauração dos padrões.',
          ],
        );

const _release429 = _ReleaseCard(
          version: '1.0.429',
          current: false,
          changes: [
            'Área de trabalho sem botões fixos de adição e ajustes, com relógio removível e dock inicial.',
            'Arraste local da gaveta para a área de trabalho, dock e pastas, com proteção dos atalhos existentes.',
            'Configurações em categorias e nomes personalizados por componente, com restauração do nome original.',
          ],
        );

const _release428 = _ReleaseCard(
          version: '1.0.428',
          current: false,
          changes: [
            'Redimensionamento vertical de widgets externos com controle deslizante e confirmação de altura.',
            'Limites de tamanho definidos pelo provedor, com opção de restaurar a altura padrão.',
            'Preservação do vínculo existente e ajuste da dimensão comunicada ao Android.',
          ],
        );

const _release427 = _ReleaseCard(
          version: '1.0.427',
          current: false,
          changes: [
            'Arraste de atalhos da área de trabalho ou dock para pastas existentes, preservando a origem.',
            'Alvo Nova pasta no modo Organizar, com confirmação de nome antes de gravar.',
            'Seletores diretos de aplicativos no dock e nas pastas, respeitando limites e duplicidades.',
          ],
        );

const _release426 = _ReleaseCard(
          version: '1.0.426',
          current: false,
          changes: [
            'Grade de 24 posições por página, com espaços vazios e organização persistente.',
            'Arraste para uma posição vazia ou troca entre ícones existentes no modo Organizar.',
            'Migração dos favoritos anteriores sem perda de atalhos; adição em posição escolhida.',
          ],
        );

const _release425 = _ReleaseCard(
          version: '1.0.425',
          current: false,
          changes: [
            'Gaveta com pesquisa compacta, retorno à tela inicial e limpeza da busca.',
            'Pesquisa local por nome ou pacote, sem distinção de maiúsculas e acentos, mantendo a ordem alfabética.',
            'Índice A–Z, contagem de resultados e rolagem rápida; atualização da busca sem reconstruir o dock ou as pastas.',
          ],
        );

const _release424 = _ReleaseCard(
          version: '1.0.424',
          current: false,
          changes: [
            'Papel de parede do Android na área de trabalho, sem copiar imagens para o aplicativo.',
            'Escurecimento configurável, nomes dos aplicativos legíveis e dock translúcido.',
            'Gaveta e painel opcional preservados com fundo opaco; seletor de papel de parede pelo sistema.',
          ],
        );

const _release423 = _ReleaseCard(
          version: '1.0.423',
          current: false,
          changes: [
            'Área de trabalho com controles planos, indicador de páginas discreto e pastas com apresentação simplificada.',
            'Adição múltipla de aplicativos por seleção explícita, respeitando as vagas da página.',
            'Menu de contexto da área de trabalho e estado vazio funcional, preservando a organização existente.',
          ],
        );

const _release422 = _ReleaseCard(
          version: '1.0.422',
          current: false,
          changes: [
            'Launcher Kotlin como entrada principal e diagnóstico da Activity HOME resolvida pelo Android.',
            'Área de trabalho limpa por padrão, sem cartões ou botões de monitoramento fixos.',
            'Sentinela disponível como ícone na gaveta e nos atalhos; organização e módulos preservados.',
          ],
        );

const _release421 = _ReleaseCard(
          version: '1.0.421',
          current: false,
          changes: [
            'Até cinco páginas de favoritos com navegação por setas e gesto lateral no indicador.',
            'Criação e remoção da última página vazia; cópia e movimentação de atalhos entre páginas.',
            'Preservação dos favoritos existentes na primeira página e dock, pastas e widgets compartilhados.',
          ],
        );

const _release420 = _ReleaseCard(
          version: '1.0.420',
          current: false,
          changes: [
            'Correção da verificação preventiva da build 19 para a inicialização atual.',
            'Preservação da ordem de novidades e lembrete de permissões e do modo exclusivo.',
            'Testes antecipados do contrato de inicialização, incluindo mutações de regressão.',
          ],
        );

const _release419 = _ReleaseCard(
          version: '1.0.419',
          current: false,
          changes: [
            'Suporte a um widget externo do Android na área rolável da tela inicial.',
            'Seleção de provedores, autorização e configuração pelo sistema, com remoção e três alturas.',
            'Persistência local do vínculo, limpeza de IDs órfãos e escuta limitada ao ciclo visível do launcher.',
          ],
        );

const _release418 = _ReleaseCard(
          version: '1.0.418',
          current: false,
          changes: [
            'Tela inicial redesenhada com cartão de relógio, fundo em degradê e feedback de toque.',
            'Estilos Painel e Compacto, com adaptação automática em janelas baixas.',
            'Controles superiores roláveis e limitados à altura disponível, preservando espaço para a grade.',
          ],
        );

const _release417 = _ReleaseCard(
          version: '1.0.417',
          current: false,
          changes: [
            'Painel nativo AL Sistemas com diagnóstico local da rede e estado explícito da sincronização.',
            'Identidade aleatória da instalação, criada somente por ação do usuário e armazenada sem backup.',
            'Descritor local versionado e atalho configurável; nenhum envio de dados ou endpoint presumido.',
          ],
        );

const _release416 = _ReleaseCard(
          version: '1.0.416',
          current: false,
          changes: [
            'Menu nativo de módulos e sete novos atalhos configuráveis para telas existentes.',
            'Energia e atualizações permanecem nativos; demais módulos abrem o Flutter somente ao toque.',
            'Ponte interna de uso único, respeitando configuração inicial e modo de transmissão exclusiva.',
          ],
        );

const _release415 = _ReleaseCard(
          version: '1.0.415',
          current: false,
          changes: [
            'Widgets internos opcionais de memória, armazenamento e tempo ligado na tela inicial.',
            'Até quatro atalhos rápidos configuráveis para energia, atualizações e ajustes do Android.',
            'Preferências independentes e leitura apenas quando o widget está visível, reaproveitando o ciclo existente.',
          ],
        );

const _release414 = _ReleaseCard(
          version: '1.0.414',
          current: false,
          changes: [
            'Pastas de aplicativos na tela inicial, com criação, renomeação e exclusão confirmada.',
            'Atalhos adicionados por menu de aplicativos, com remoção individual e ordem persistente das pastas.',
            'Favoritos, dock, arraste e cache de ícones preservados; sem novas permissões ou dependências.',
          ],
        );

const _release413 = _ReleaseCard(
          version: '1.0.413',
          current: false,
          changes: [
            'Modo Organizar na tela inicial, com arraste dos favoritos e do dock.',
            'Reordenação persistente e cópia entre favoritos e dock, respeitando os limites de cada área.',
            'Menu de ações preservado; arrastes locais cancelados ao sair do modo ou mudar a lista de aplicativos.',
          ],
        );

const _release412 = _ReleaseCard(
          version: '1.0.412',
          current: false,
          changes: [
            'Carrega nomes e componentes dos aplicativos antes dos ícones; ícones são solicitados somente pelas células exibidas.',
            'Cache de ícones limitado a 4 MiB, com fila limitada e proteção contra células recicladas.',
            'Reaproveita a lista ao retomar, invalida por mudanças de pacotes e libera cache sob pressão de memória.',
          ],
        );

const _release411 = _ReleaseCard(
          version: '1.0.411',
          current: false,
          changes: [
            'Corrige a divergência do versionCode Android que bloqueou a build 14.',
            'Verifica os metadados da versão antes dos testes demorados do workflow.',
            'Preserva a central nativa de atualizações e os módulos do Sentinela.',
          ],
        );

const _release410 = _ReleaseCard(
          version: '1.0.410',
          current: false,
          changes: [
            'Central nativa de atualizações no launcher, com consulta manual e aviso ao retomar.',
            'Seleção por ABI, download manual cancelável e verificação de tamanho e SHA-256.',
            'Instalação manual com verificação de pacote, versão e assinatura; fluxo Flutter preservado.',
          ],
        );

const _release409 = _ReleaseCard(
          version: '1.0.409',
          current: false,
          changes: [
            'Painel nativo de energia acessível pelo cartão de bateria ou pelas configurações do launcher.',
            'Corrente e potência líquidas, tensão, temperatura, fonte de alimentação e previsão de autonomia usando o leitor existente.',
            'Atualização a cada 15 segundos somente na interface ativa; sem novos serviços, permissões ou dependências.',
          ],
        );

const _release408 = _ReleaseCard(
          version: '1.0.408',
          current: false,
          changes: [
            'Tema independente do launcher, com opção de seguir o Sentinela ou o Android.',
            'Tamanho dos ícones e colunas independentes para favoritos e gaveta, ajustados à largura disponível.',
            'Opções de visibilidade dos nomes, dock e cartão de bateria; restauração sem apagar atalhos.',
          ],
        );

const _release407 = _ReleaseCard(
          version: '1.0.407',
          current: false,
          changes: [
            'Dock nativo independente com até quatro aplicativos e ordem persistente.',
            'Gestos verticais em áreas dedicadas, com acesso por toque à gaveta e ao início.',
            'Reordenação de favoritos e dock pelo menu do ícone; módulos Flutter e atualizador preservados.',
          ],
        );

const _release406 = _ReleaseCard(
          version: '1.0.406',
          current: false,
          changes: [
            'Tela inicial nativa com favoritos persistentes e gaveta separada de aplicativos, sem o nome do aplicativo no topo.',
            'Toque prolongado para fixar, remover ou abrir informações do aplicativo; botão Voltar retorna ao início.',
            'Configurações de launcher, bateria e módulos Flutter preservados; sem novas permissões ou dependências.',
          ],
        );

const _release405 = _ReleaseCard(
          version: '1.0.405',
          current: false,
          changes: [
            'Primeira tela inicial nativa em Kotlin, opcional, com seleção do launcher padrão pelo Android.',
            'Design claro e escuro herdado, lista de aplicativos com busca e leitura de bateria reaproveitada.',
            'Módulos Flutter, atualizador por arquitetura, assinatura e SDK 36 preservados durante a migração.',
          ],
        );

const _release404 = _ReleaseCard(
          version: '1.0.404',
          current: false,
          changes: [
            'Atualizador seleciona automaticamente o APK compatível com a arquitetura do Android, com universal como reserva.',
            'Central de atualizações informa a arquitetura e o tamanho do download antes da confirmação.',
            'Seleção mantém SHA-256 obrigatório e verificações de pacote, versão e assinatura; bloqueia ações com release desatualizada.',
          ],
        );

const _release403 = _ReleaseCard(
          version: '1.0.403',
          current: false,
          changes: [
            'Separados os componentes de clima, etapas e preparação offline do planejamento e os widgets de localização do mapa.',
            'Resultados assíncronos antigos não sobrescrevem edições recentes da viagem.',
            'Contratos de regressão e documentação atualizados, sem novas funcionalidades.',
          ],
        );

const _release402 = _ReleaseCard(
          version: '1.0.402',
          current: false,
          changes: [
            'Separados os componentes de pontos de interesse, aparência raster e fontes de câmera do mapa.',
            'Cálculos de planejamento offline separados da interface do gerenciador.',
            'Corrigida média de corrente obsoleta em janelas inválidas e protegida a leitura de horários inválidos da bateria.',
          ],
        );

const _release401 = _ReleaseCard(
          version: '1.0.401',
          current: false,
          changes: [
            'Percentual da bateria exibido por padrão no ícone da notificação do monitoramento local.',
            'Previsão de tempo até 100% ou 0% na notificação e na tela Meu celular, calculada com dados reais de bateria.',
            'Novo ícone adaptativo com escudo e margem interna de segurança, preservado no bootstrap Android.',
          ],
        );

const _release400 = _ReleaseCard(
          version: '1.0.400',
          current: false,
          changes: [
            'Renderização Google Maps, câmera em tela cheia e prévia de cicloviagem separadas em componentes menores.',
            'Proteção contra traçado insuficiente na prévia e na verificação de cobertura do mapa de viagem.',
            'Contratos de regressão e documentação atualizados, sem nova funcionalidade ou integração online.',
          ],
        );

const _release399 = _ReleaseCard(
          version: '1.0.399',
          current: false,
          changes: [
            'Corrigidos os sete apontamentos do Flutter Analyze do APK 8 no módulo Meu celular, mantendo o analisador rigoroso.',
            'Painéis de telemetria do mapa e componentes de monitoramento separados por responsabilidade, preservando o comportamento.',
            'Histórico e documentação atualizados; nenhuma nova funcionalidade ou integração online.',
          ],
        );

const _release398 = _ReleaseCard(
          version: '1.0.398',
          current: false,
          changes: [
            'Histórico de versões reorganizado em componentes menores, preservando a ordem e os textos existentes.',
            'Widgets auxiliares da tela de mapas separados por responsabilidade, sem mudança de comportamento.',
            'Documentação de manutenção indexada e contratos de versão sincronizados; integração online continua adiada.',
          ],
        );

class _DonationPanel extends StatelessWidget {
  const _DonationPanel({super.key, required this.onCopy});

  final VoidCallback onCopy;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return _InfoCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(
            Icons.volunteer_activism_outlined,
            size: 38,
            color: scheme.primary,
          ),
          const SizedBox(height: 12),
          const Text(
            'Apoie o desenvolvimento',
            style: TextStyle(fontSize: 20, fontWeight: FontWeight.w900),
          ),
          const SizedBox(height: 6),
          const Text(
            'Se o aplicativo for útil para você, é possível apoiar o desenvolvimento por PIX.',
          ),
          const SizedBox(height: 18),
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(14),
            decoration: BoxDecoration(
              color: scheme.primary.withValues(alpha: 0.08),
              borderRadius: BorderRadius.circular(16),
              border: Border.all(color: scheme.primary.withValues(alpha: 0.18)),
            ),
            child: const SelectableText(
              AppMetadata.pixKey,
              style: TextStyle(fontSize: 17, fontWeight: FontWeight.w800),
            ),
          ),
          const SizedBox(height: 12),
          SizedBox(
            width: double.infinity,
            child: FilledButton.icon(
              onPressed: onCopy,
              icon: const Icon(Icons.copy_rounded),
              label: const Text('COPIAR CHAVE PIX'),
            ),
          ),
        ],
      ),
    );
  }
}

class _ReleaseCard extends StatelessWidget {
  const _ReleaseCard({
    required this.version,
    required this.changes,
    this.current = false,
  });

  final String version;
  final List<String> changes;
  final bool current;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return _InfoCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Text(
                'Versão $version',
                style: const TextStyle(
                  fontSize: 17,
                  fontWeight: FontWeight.w900,
                ),
              ),
              if (current) ...[
                const SizedBox(width: 8),
                Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 8,
                    vertical: 4,
                  ),
                  decoration: BoxDecoration(
                    color: scheme.primary.withValues(alpha: 0.12),
                    borderRadius: BorderRadius.circular(20),
                  ),
                  child: Text(
                    'ATUAL',
                    style: TextStyle(
                      color: scheme.primary,
                      fontSize: 10,
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                ),
              ],
            ],
          ),
          const SizedBox(height: 10),
          ...changes.map(
            (change) => Padding(
              padding: const EdgeInsets.only(bottom: 8),
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const Padding(
                    padding: EdgeInsets.only(top: 6),
                    child: Icon(Icons.circle, size: 6),
                  ),
                  const SizedBox(width: 9),
                  Expanded(child: Text(change)),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _InfoCard extends StatelessWidget {
  const _InfoCard({required this.child});

  final Widget child;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.surface,
        borderRadius: BorderRadius.circular(22),
        border: Border.all(
          color: Theme.of(context).colorScheme.outline.withValues(alpha: 0.16),
        ),
      ),
      child: child,
    );
  }
}

class _InfoRow extends StatelessWidget {
  const _InfoRow({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 5),
      child: Row(
        children: [
          Expanded(
            child: Text(label, style: Theme.of(context).textTheme.bodySmall),
          ),
          Text(value, style: const TextStyle(fontWeight: FontWeight.w800)),
        ],
      ),
    );
  }
}

const _release464 = _ReleaseCard(
          version: '1.0.464',
          current: false,
          changes: [
            'Sincronização periódica autorizada dos indicadores técnicos enquanto o launcher está visível.',
            'Sete intervalos configuráveis, com seleção de categorias e botão para desativar.',
            'Envio suspenso sem internet validada; localização e aplicativos continuam manuais.',
          ],
        );
