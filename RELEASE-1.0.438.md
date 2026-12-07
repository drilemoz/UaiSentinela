# Uai Sentinela 1.0.438+438 — Memória do launcher

- Cache de ícones adaptado à classe de memória e à pressão de RAM.
- Liberação de cache e cancelamento de carregamentos de ícones quando a HOME fica oculta.
- Redução de cache das prévias de widgets sob pressão e descarte de tarefas canceladas do catálogo.

O orçamento do cache de ícones varia entre 1, 2 e 4 MiB conforme memoryClass/isLowRamDevice. Em pressão baixa (10), crítica (15) ou UI oculta (20+), o teto diminui para até 1 MiB, 512 KiB ou 256 KiB, sem voltar a crescer até a retomada após onStop. Em onStop, a fila e callbacks de ícones são invalidados, o cache é esvaziado e novas cargas suspensas; onResume reativa e atualiza a grade/dock uma vez. O cache de prévias segue o teto de pressão. Tarefas canceladas do catálogo são retiradas da fila. Bitmaps visíveis não são reciclados à força; não há limite global de RAM nem encerramento de apps de terceiros. Sem mudanças de permissões, SDK ou dependências.
