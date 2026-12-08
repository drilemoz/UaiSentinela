# Uai Sentinela 1.0.513+513

## 1.0.513+513 — Câmeras e monitoramento na HOME

- Widgets opcionais Câmeras e Monitoramento abrem as telas existentes pela HOME e pelo modo desktop.
- Atalho rápido Monitoramento reutiliza a conexão e a configuração de análise por IA; não inicia câmera ou rede na HOME.
- Central de câmeras evita criar temporizador após descarte da tela e cancela temporizador anterior antes de recriá-lo.
- Preservados os IDs anteriores, limite de quatro atalhos e demais integrações do launcher.

[Notas](RELEASE-1.0.513.md) · [Validação](VALIDATION-1.0.513.md)

Base: ZIP 512; GitHub main 511; pasta Drive sem arquivos retornados. Ative em Widgets e atalhos → Conteúdo → Câmeras ou Monitoramento → Salvar. Monitoramento também disponível em Atalhos rápidos. A Central mantém as sondagens existentes ao abrir sua tela; Monitoramento carrega configurações e exige ação de conexão. Não há prévia, sondagem, captura, análise ou serviço novo na HOME. A correção do temporizador impede sua recriação após dispose; sondagens já iniciadas não são canceladas. Próxima etapa: histórico, galeria e estatísticas.
