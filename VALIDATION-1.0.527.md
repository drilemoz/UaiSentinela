# Validação 1.0.527+527

- Base confirmada: ZIP local 1.0.526 e pubspec do GitHub main 1.0.526; consulta à pasta do Drive sem arquivos retornados.
- 491 testes estáticos do launcher aprovados.
- Testes Kotlin de apresentação de energia executados com kotlinc e JVM: aprovados, incluindo carregamento, descarga enquanto conectado, carga completa, desconexão e ausência de leituras. Aviso de depreciação do construtor Locale preexistente.
- Verificadores de versão e catálogo aprovados. `tool/verify_project.sh` executado com limite de 16 segundos: timeout (124), sem falha reportada nas etapas concluídas.
- Flutter SDK indisponível no ambiente; flutter analyze/test, compilação Android e teste no Moto G60 pendentes. A leitura da HOME atualiza na cadência existente de 15 segundos; não é instantânea. Sem classificação de carregamento rápido baseada apenas em corrente líquida.
- ZIP integral com todos os arquivos da versão-base preservados e espelhos Kotlin atualizados.
