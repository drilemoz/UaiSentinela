# Uai Sentinela 1.0.507+507

## 1.0.507+507 — Navegação compartilhada dos módulos

- Atalhos reconhecem módulos já abertos pelo launcher ou pela navegação interna.
- Telas abertas são preservadas; módulos cobertos não são duplicados nem fecham edições automaticamente.
- A pilha acompanha abertura, retorno, remoção e substituição de telas, mantendo as permissões existentes.

[Notas](RELEASE-1.0.507.md) · [Validação](VALIDATION-1.0.507.md)

## Arquitetura

LauncherModuleNavigation observa as rotas Flutter existentes por ID canônico. Atalho para rota atual é reconhecido sem novo push; rota coberta recebe aviso para usar Voltar. Não remove edições, diálogos ou fluxos com resultado tipado. As abas principais mantêm sua política anterior de substituição explícita. Não modifica o mailbox nativo, permissões, serviços, atalhos nativos ou engine.

Base ZIP 506, GitHub main 505; pasta Drive consultada sem arquivos.
