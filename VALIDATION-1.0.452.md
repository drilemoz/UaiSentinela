# Validação 1.0.452+452

Base local verificada no pubspec: 1.0.451+451. GitHub main: 1.0.450+450. Duas buscas no Drive sem resultado; nenhuma alteração remota.

- 217 testes estáticos do launcher aprovados (unittest discover).
- 421 verificações Kotlin/JVM de opções, limites, espaçamento, capacidade e allowlist de backup aprovadas.
- 17 testes complementares (atualizador, novidades e consistência) aprovados.
- Versionamento, release, baseline, contrato de CI e imports locais aprovados.
- Espelhos nativos verificados pelos testes. SDK 36, workflow e dependências preservados.

Limitações: tamanho manual de dock sujeito à largura disponível; cinco células fixas, uma de gaveta. HOME continua com 24 posições. O fade é somente do conteúdo da grade e não uma transição completa da Activity. O cálculo usa métricas de texto, mas fontes muito grandes e telas estreitas ainda podem truncar nomes. Backups antigos mantêm valores automáticos/default quando os campos novos não existem. Não é possível confirmar a renderização, gestos, uso de memória, Flutter Analyze, flutter test ou build Android sem o SDK correspondente e aparelho/CI.

Verificador integral: código de saída 124 (limite de 35 s).
