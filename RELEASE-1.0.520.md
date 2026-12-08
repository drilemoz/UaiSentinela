# Uai Sentinela 1.0.520+520

## 1.0.520+520 — Consolidação de lógica compartilhada

- Leitura de bateria compartilhada entre relógio e Meu celular, sem novo temporizador.
- Regra única de estado do vínculo AL Sistemas para central, relógio e widget.
- Formatação brasileira dos comprovantes confirmados no launcher.
- Preservação das permissões, consentimentos, configurações e recursos existentes.

[Notas](RELEASE-1.0.520.md) · [Validação](VALIDATION-1.0.520.md)

Base: ZIP 519 confirmado; GitHub main 515; Drive consultado sem arquivos. Deduplicação pontual: adaptador Dart de bateria e classificação local do vínculo; não unifica processos Android nem altera envio de dados. A tela interativa só indica Conectado após autenticação nessa sessão e vínculo válido; relógio e widget mostram exclusivamente estado local. Permanecem duas etapas: desempenho e estabilidade.
