# Validação — Uai Sentinela 1.0.405+405

Base exclusiva: UaiSentinela-v1.0.404-source.zip (integridade aprovada). Migração incremental, sem remover o Flutter.

- 6 testes estáticos novos de launcher: aprovados.
- 4 contratos estáticos do atualizador 404: aprovados.
- Versionamento, consistência da release, catálogo de novidades, imports locais e sintaxe do bootstrap: aprovados.
- Manifesto e espelhos Kotlin para recuperação Android: conferidos pelos testes.
- Workflow Android APK, Gradle, SDK 36, assinatura e distribuição: sem alterações em relação à base.

Pendências: Flutter Analyze, Flutter Test, Gradle/Android build e instalação no Redmi A3 (SDK Flutter/Android ausente neste ambiente). Verificar visualmente tema claro/escuro, teclado, botão Home, lista real, rotação, retorno do launcher anterior e comportamento após reinício. Não foi medido consumo de memória nem tamanho do APK. Download persistente, favoritos, widgets e migração dos demais módulos ainda pendentes.

Verificador preventivo integral: não concluído nesta entrega; os resultados acima correspondem apenas às checagens efetivamente finalizadas.
