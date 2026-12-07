# Validação 1.0.437+437 — Seletor visual de widgets externos

Base: ZIP local 1.0.436, pubspec 1.0.436+436 e GitHub drilemoz/UaiSentinela main 1.0.436+436 confirmados. Busca nas duas contas Drive por UaiSentinela não retornou resultados; nenhuma modificação remota. Leitura das regras AGENTS e notas de continuidade recentes; histórico integral de releases antigos não reauditorado.

## Executado
- 151 testes estáticos do launcher (5 novos), todos aprovados.
- 302 casos Kotlin/JVM de rótulos e limites de raster, aprovados (`LauncherWidgetPreview437Test.kt`). Não compilam a interface Android.
- 14 testes complementares do atualizador (367, 369, 404), aprovados.
- check_release_consistency, check_version_sync, check_latest_baseline, check_ci_contract: aprovados. User-Agent sincronizado nos serviços existentes sem modificar comportamento.
- verify_project.sh: interrompido pelo limite de 15 s (exit 124); não equivale a aprovação integral.
- Flutter analyze/test, compilação Android e testes instrumentados: não executados (Flutter/Android SDK indisponíveis). Workflow preservado.

## Decisões e limitações
- Lista de nomes e prévias estáticas oficiais, sem identificadores de pacote gerados pela interface. Widgets com nomes iguais continuam como itens distintos, embora possam ser visualmente indistinguíveis quando o provedor não fornece prévia distinta. Sem busca textual, sem prévia dinâmica, previewLayout ou RemoteViews; fallback explícito de ícone e indicação Sem prévia.
- Uma thread, fila de 24, raster máximo 256 px e cache de 2 MiB por diálogo. Esses limites não abrangem decodificação temporária ou bitmaps retidos por linhas visíveis. Tarefas canceladas ao reciclar linha; diálogo fechado em onStop; cache descartado no fechamento. Descoberta de provedores e rótulos ainda ocorre na thread principal, como na base.
- Não aloca IDs nem vincula widgets até a seleção; vínculo, configuração, journal, widgets existentes e redimensionamento mantidos. Continua suportando um widget externo ativo por vez. Sem mudanças de permissões ou dependências.
- Validar no Moto G60: abrir seletor, percorrer rapidamente, nomes duplicados, widgets sem prévia, remover app enquanto seletor está aberto, cancelar, sair da HOME, voltar, escolher e autorizar widget, configuração do provedor, redimensionar, remover, reiniciar. Confirmar ausência de crashes e medir RAM, inclusive com recursos grandes. Confirmar também ChatGPT nos recentes; causa não estabelecida.
- Próxima etapa: 1.0.438, otimização da memória RAM.
