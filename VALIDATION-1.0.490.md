# Validação Uai Sentinela 1.0.490+490

Base exclusiva ZIP local 1.0.489+489, conferido no pubspec; AGENTS, README, CHANGELOG, ARCHITECTURE, release e validação anteriores consultados. Sem consulta remota por escopo. Captura do usuário analisada: 102 aplicativos, quatro colunas, sete fileiras, página 1/4, busca fixa e seta inferior.

## Implementação
- Cabeçalho compacto da gaveta: voltar, contador, lupa, A–Z e configurações. Campo de pesquisa recolhido ao abrir; expansão explícita com foco/IME, fechar limpa filtro; restauração do estado de busca em recriação da Activity. Voltar fecha primeiro a pesquisa, e o botão de retorno no cabeçalho continua retornando à HOME. Pesquisa e paginação reutilizam o catálogo anterior. A barra horizontal de paginação fica acima da grade, abaixo da busca quando aberta; HOME mantém sua política independente. A seta inferior e sua linha são ocultadas na gaveta; a HOME sem dock mantém seu atalho de acesso. Alvos de toque de 48dp preservados. Economia nominal de duas linhas de 48dp com a busca fechada, dependente do layout e insets. Não altera o limite de fileiras nem promete nova quantidade em aparelho.
- Editor direto de widgets já encaixados e totalmente visíveis, acessível pelo gerenciador: contorno sobre a grade real, arraste pelo centro, resize pelas bordas superior/direita, encaixe em retângulos válidos. O widget real permanece na posição original até Salvar. O candidato utiliza as dimensões medidas e limites do provedor; atalhos e demais widgets têm prioridade. Revalida página, colunas, registro, provedor e ocupação antes de gravar. Cancelar, voltar, mudar página, geometria, abrir gaveta ou sair da Activity cancela a edição; sem mutação do journal até confirmação. Mantém seleção anterior por menus, inclusive para acessibilidade. Não altera IDs do host nem esquema de armazenamento.
- A barra de edição pode cobrir parte da grade temporariamente. Não há resize por pinça do widget, manipulação em células não visíveis ou arraste entre páginas. O editor usa a prévia de contorno e não a renderização real do provedor em cada movimento.
- Dois contratos estáticos antigos e um teste JVM histórico atualizados para refletir o novo cabeçalho e posição da barra. O teste JVM histórico do indicador não foi executado isoladamente nesta rodada. Sem alteração de integração AL Sistemas, permissões, dependências, SDK 36 ou workflow.

## Testes efetivos
- 357 testes estáticos do launcher (3 novos) aprovados.
- 7.908 verificações Kotlin/JVM de capacidade e encaixe durante edição aprovadas; 32.983 verificações de regressão da ocupação e persistência lógica dos widgets aprovadas.
- Consistência, versão, baseline e script de contrato de inicialização aprovados. Verificador integral interrompido por timeout de 15 s: oito grupos unittest aprovados, sem falha registrada até a interrupção.
- Flutter, Dart e Android SDK indisponíveis: analyze, flutter test, compilação APK e interface Android pendentes. Testes JVM não executam as views Android nem eventos físicos.

## Homologação necessária
Testar no Moto G60: gaveta horizontal, vertical e lista, pesquisa com IME, rotação, voltar, contraste em tema claro/escuro e papel de parede, oito fileiras, paginação e índice. Confirmar área recuperada e interação do widget real, cancelamento, toque e bordas, conflitos, mudança de orientação, fonte ampliada e navegação assistiva.
