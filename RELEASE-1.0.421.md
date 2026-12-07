# Uai Sentinela 1.0.421+421

- Até cinco páginas de favoritos com navegação por setas e gesto lateral no indicador.
- Criação e remoção da última página vazia; cópia e movimentação de atalhos entre páginas.
- Preservação dos favoritos existentes na primeira página e dock, pastas e widgets compartilhados.

Engrenagem → Páginas da tela inicial, ou toque no indicador. Setas e gesto lateral no indicador alternam páginas; a grade mantém a rolagem vertical e seus gestos. Até 24 favoritos por página, limite total de 5 páginas. A primeira página usa a chave legada `favorites`; as novas usam `favorites_page_1` a `favorites_page_4`. A seleção persiste. A última página só pode ser excluída quando vazia; transferências usam uma única edição de preferências, rejeitam duplicatas e destinos cheios. Arraste continua restrito à página atual e dock. Pastas, widgets e dock continuam globais. Nenhuma alteração de permissões, dependências, workflow, integração offline ou inicialização Flutter.
