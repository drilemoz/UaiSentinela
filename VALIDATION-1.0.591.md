# Validação Uai Sentinela 1.0.591+591

- 632 contratos estáticos do launcher aprovados (628 anteriores e 4 novos).
- 19 testes direcionados de atualização aprovados.
- 590 verificações do resolvedor Kotlin/JVM aprovadas, com dublês de API Android. Não são teste instrumentado.
- Versão, base e contrato do CI aprovados.
- `tool/verify_project.sh` executado até limite de 25 segundos (código 124); sem falha registrada até interrupção. Não equivale à aprovação integral.
- Flutter analyze/test e compilação APK não executados: SDK Flutter e Android indisponíveis. Não houve publicação remota.
- Validação física necessária: instalar atualização sobre a versão vigente sem desinstalar, testar pressão prolongada nas quatro extremidades da gaveta (incluindo rolagem parcial), HOME, dock, pastas, toque curto, arrastar, gesto de rolagem e acessibilidade. Exportar diagnóstico se persistir. A previsão de menu não comprova exibição física.
