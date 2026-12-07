# Validação — Uai Sentinela 1.0.415+415

Base real: ZIP local 1.0.414+414 (pubspec conferido); consulta ao Google Drive sem resultados. Metadados remotos do GitHub não confirmados. Não houve upload, alteração remota ou exclusão de versões.

- 47 testes estáticos do launcher e 19 testes estáticos de atualização/versão/notícias aprovados (66 no total).
- 18 verificações executáveis de LauncherWidgetPolicy compiladas com kotlinc e executadas na JVM: defaults, IDs inválidos, limites, deduplicação, persistência por serialização e formatação de tempo ligado.
- `check_release_consistency.py`, `check_version_sync.py`, `check_latest_baseline.py`, `check_news_catalog_policy.py`, `check_import_targets.py`, `check_ci_contract.py` e verificações `bash -n` do bootstrap e verificador integral aprovados.
- `tool/verify_project.sh`: inclui agora testes estáticos do launcher no início; execução interrompida por limite local de 18 segundos (124), sem falhas exibidas até a interrupção. Não equivale à aprovação integral.
- SDK Android e Flutter indisponíveis localmente. Compilação Android, `flutter analyze`, `flutter test` e teste real de interface permanecem pendentes. O workflow de APK foi preservado.
- Cenários manuais: abrir configurações de widgets; salvar/cancelar/limpar; impedir mais de quatro atalhos; confirmar persistência após recriação; ocultar na gaveta; conferir valores do dispositivo; verificar que todos os Intents abrem as telas esperadas no Android 12 e 16; conferir rotação, fonte ampliada e espaço disponível para a grade. Verificar consumo real com e sem faixa.
- Decisões: apenas widgets internos nesta entrega, opt-in por padrão, um widget e até quatro atalhos em faixa horizontal. Sem AppWidgetHost, atalhos dinâmicos de terceiros, novas permissões ou dependências. A memória disponível é a estimativa do Android (não uso do processo); armazenamento disponível refere-se à partição que contém os dados do aplicativo, não ao cartão SD. Tempo ligado inclui suspensão desde a inicialização. Leituras não permanecem ativas em segundo plano. Em telas muito pequenas a faixa pode reduzir a área da grade.
