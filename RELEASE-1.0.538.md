# Uai Sentinela 1.0.538+538

## 1.0.538+538 — Abertura e controlador de gestos (etapas 537–538)

- Toques físicos nos ícones da HOME desktop e gaveta passam por um controlador único, com proteção contra clique duplicado e alvo alterado.
- Abertura de aplicativos com controle de solicitações e atualização do catálogo após falha; gestos e abertura modularizados.

[Notas](RELEASE-1.0.538.md) · [Validação](VALIDATION-1.0.538.md)

Entrega cumulativa: 537 e 538, sem APK intermediário. O menu visual, dock e pastas permanecem nas etapas seguintes. O prazo de deduplicação de 600 ms permanece, pois os logs não registraram bloqueios; a falha libera nova tentativa e atualiza o catálogo. Não há fallback que ignore negações do Android.

Teste no Moto G60: toque curto, toque prolongado, arraste, scroll, retorno ao launcher e exportação TXT. Novos eventos TAP_ROUTED, TAP_REJECTED e ICON_MOVED.
