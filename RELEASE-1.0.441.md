# Uai Sentinela 1.0.441+441 — Núcleo de navegação compartilhado

- Catálogo compartilhado de telas entre a HOME e o Sentinela.
- Acesso aos módulos existentes de tema, backup, diagnóstico e atualizações pela HOME.
- Auditoria de duplicidades e separação explícita dos recursos exclusivos da área de trabalho.

O registro tipado SharedModule é usado pela rota permitida do launcher, pelos ajustes Flutter e pelos acessos existentes ao atualizador. A lista da HOME passa de sete para onze destinos Flutter, sem criar telas ou serviços duplicados. Os atalhos nativos de energia, atualização, backup de layout e diagnóstico HOME continuam disponíveis; sua consolidação ocorrerá em etapas específicas. O canal, a caixa postal com TTL, o onboarding e as restrições de modo continuam inalterados. Não há migração de dados nem mudança de processo, engine, manifesto, SDK ou dependências. Consulte `docs/INTEGRACAO-MODULOS-441.md`.
