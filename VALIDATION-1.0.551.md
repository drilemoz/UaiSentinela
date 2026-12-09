# Validação 1.0.551+551

- Base local confirmada pelo pubspec: 1.0.549+549. GitHub main consultado: 1.0.545+545; pasta do Drive consultada sem ZIP mais recente.
- Etapas 550–551: extração de LauncherAppsAdapter e centralização de submissão de dados da HOME/gaveta. Sem novos recursos e sem mudança intencional nas regras de gestos, posições, preferências ou aparência.
- LauncherActivity: 3567 → 3459 linhas (108 linhas a menos); LauncherAppsAdapter: 175 linhas. O adaptador recebe explicitamente os dados de renderização e não controla a navegação. Cinco listas passam a ter setters privados; a Activity chama submitWorkspace ou submitDrawer, cada qual notificando apenas após preencher os dados.
- 555 testes estáticos de launcher aprovados (551 existentes, com referências ajustadas às fontes movidas, e quatro novos contratos de refatoração).
- Verificadores de metadados e catálogo de novidades aprovados. 87 fontes Kotlin espelhadas byte a byte; bootstrap já copia todos os .kt.
- Verificador integral executado com limite de 18 s: código 124, sem falha reportada antes da interrupção. Flutter e Android SDK não disponíveis. Não foram realizados build Android, flutter analyze/test ou testes instrumentados; validar no workflow e Moto G60.
- Testes físicos necessários: abrir apps na HOME/gaveta, alternar os modos de gaveta, pesquisar, rolar, criar e abrir pastas, arrastar, reiniciar e verificar posições. A área morta relatada em 544 ainda precisa de confirmação em versão posterior.
- Arraste da própria pasta e retirada por arraste permanecem adiados a pedido de foco na refatoração. Nenhuma alteração remota realizada.
