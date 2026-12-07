# Uai Sentinela — relatório de refinamento visual

Data: 07/12/2026. Base analisada: 1.0.468; entrega: 1.0.469. Referência: capturas e conceito visual aprovado pelo usuário. Este é um relatório de UX, não um log de crash.

## Diagnóstico e intervenção

| Problema identificado | Alteração implementada |
|---|---|
| Botões grandes empilhados | Ações auxiliares em linha, redução de elevação e peso visual; ajuda contextual no cabeçalho das seções. |
| Dados de conexão e envio misturados | Separação de envio e sincronização periódica, último envio confirmado e próxima tentativa estimada. |
| Diálogos nativos visualmente discrepantes | Fundo arredondado com tokens LauncherDesign e ações sem caixa alta; seleção com nome e descrição breve. |
| Aplicativos sem ícones, pacote poluindo a lista | Ícone Android real e nome, busca, filtros Todos/Usuário/Sistema, contador e limpar seleção. Pacote e versões disponíveis nos detalhes da revisão. Limite de 20 preservado. |
| Confirmação excessivamente técnica | Resumo das categorias, destino, aviso de remoção de dados omitidos e detalhes opcionais. Localização pontual e nomes dos aplicativos continuam visíveis antes da confirmação. |
| Intervalos mínimos de 15 minutos | Grade compacta, 5/10 minutos negociados com o servidor 3.0.90; 15 minutos ou mais em servidor anterior. |
| Necessidade de esperar o primeiro intervalo | Agendamento imediato após autorização e botão Sincronizar agora para configuração já autorizada. |

## Escopo e pendências

Não houve mudança de permissões, pareamento, credenciais, categorias autorizadas ou escopo de coleta. Localização e aplicativos permanecem manuais; sincronização técnica somente com launcher visível. A próxima tentativa pode atrasar. O histórico mantém o limite de 50 amostras/7 dias. Intervalos mais frequentes podem reduzir a janela histórica efetivamente coberta.

A auditoria de todas as outras opções do launcher deve ocorrer em etapa própria: inventariar diálogos, reaproveitar componentes visuais, testar tema claro/escuro, acessibilidade, telas pequenas e fontes ampliadas. Não foi feita uma reforma global nesta entrega. O desenho é uma referência, não uma captura de tela da compilação atual.

## Homologação sugerida

Atualizar VPS 3.0.90, instalar APK 1.0.469 sobre instalação atual sem limpar dados, conferir vínculo, testar 5/10 min, alternar tema, pesquisar apps e conferir seleção em filtros, validar resumo e ajuda, testar desativação e retorno da conexão. Verificar que relatórios manuais e periódicos permanecem separados e que nenhum dado não autorizado é enviado. Consulte VALIDATION-1.0.469.md para os testes executados e limitações.
