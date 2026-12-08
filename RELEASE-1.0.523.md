# Uai Sentinela 1.0.523+523

## 1.0.523+523 — Desempenho e memória do launcher

- Pré-carregamento especulativo de ícones limitado à gaveta aberta e sem pesquisa, com início adiado e lote reduzido.
- Cancelamento do pré-carregamento ao sair da gaveta, pausar ou receber alerta de memória; resultados especulativos obsoletos não entram no cache.
- Últimos instalados ordenados apenas na atualização do catálogo, mantendo a pesquisa e a posição da gaveta.
- Preservação da resolução configurada, dos pacotes de ícones, do relógio e da previsão do tempo.

[Notas](RELEASE-1.0.523.md) · [Validação](VALIDATION-1.0.523.md)

Aquecimento opcional do cache após 400 ms, máximo 24 candidatos por lote e limitado ao orçamento disponível; os ícones visíveis continuam solicitados normalmente e mantêm a resolução física. A geração especulativa é cancelada no fechamento, pesquisa, pausa e pressão de memória. Uma decodificação já em execução pode terminar, mas não publicar no cache após cancelamento. O alerta de memória impede novos aquecimentos até o próximo resume. A lista recente é recalculada quando o catálogo ou nomes mudam. Não se presume redução quantitativa de RAM ou latência sem medição real. Não há novos serviços, permissões ou alterações de dados. Resta a revisão 524.
