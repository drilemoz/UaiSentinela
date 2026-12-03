# Validação 1.0.389+389

Base: ZIP local 1.0.388+388.

- 30 testes específicos aprovados: empacotamento sintético dos quatro APKs, falhas de ABI/versão, assinatura, atualizador e contratos de CI.
- Metadados, base, YAML, sintaxe Bash e contratos de CI verificados.
- Verificador integral executado com limite de 15 s: 38 testes contabilizados, sem falhas até a interrupção; conclusão não confirmada.
- Flutter/Dart/Android SDK indisponíveis localmente; analyze, testes Flutter, compilação, tamanho real e publicação ainda devem ser confirmados no GitHub Actions.
- Drive consultado pelo nome UaiSentinela, sem resultados; repositório remoto não verificado.
- Assinatura permanente exigida; os quatro Secrets devem ser configurados antes do build oficial. Não é possível atualizar um APK de teste com assinatura diferente.
