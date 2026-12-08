# Validação 1.0.495+495

## APK 56

Log `build/18_Build APKs release em uma unica compilacao.txt`: compilação Kotlin falhou em LauncherWidgetGridEditor.kt:52:31, 53:29 e 59:102/108. O receptor implícito da View interna resolvia `right` e `top` como propriedades Int, não as flags Boolean do editor. Renomeadas as flags e qualificado explicitamente o receptor externo. Cópias nativa e bootstrap sincronizadas. Não houve mudança de assinatura, permissões, dependências ou workflow.

## Verificações locais

- 372 testes estáticos de launcher aprovados; contrato 407 atualizado para verificar a política direcional compartilhada em vez de expressões antigas.
- 14.224 verificações Kotlin/JVM de limiar, direção e tolerância ao movimento aprovadas.
- 9 testes de inicialização aprovados; versionamento, catálogo e base conferidos.
- Verificador integral interrompido pelo limite de 18 segundos (8 grupos OK, sem falha registrada antes do limite).
- Flutter/Dart e Android SDK ausentes: análise Flutter, testes Flutter, compilação Android e homologação de gestos pendentes. A correção do erro de tipos foi inspecionada e coberta por contrato estático, não por compilação Android.
- Não consultado Drive/repositório remoto; base exclusiva local 1.0.494 confirmada pelos metadados reais dos ZIPs.
- Limiar adaptativo é uma escolha de implementação: 32 dp até 180 ms, 48 dp depois, nunca inferior a três touch-slops. Não representa medição de desempenho em aparelho.

- Regressão da política de posições, toque e desinstalação: 18.761 verificações Kotlin/JVM aprovadas.
