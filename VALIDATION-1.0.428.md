# Validação 1.0.428+428

Base: ZIP local 1.0.427+427; GitHub main 1.0.426+426; Drive indisponível.

- 106 testes estáticos do launcher aprovados, incluindo quatro novos contratos de redimensionamento, confirmação e espelhamento.
- 23 testes direcionados de inicialização, atualizador, catálogo e versão aprovados.
- 19 verificações Kotlin/JVM de redimensionamento (`LauncherWidgetResize428Test.kt`) e 25 verificações da política de vínculo (`LauncherExternalWidgetPolicyTest.kt`) aprovadas. Os testes antigos de intervalo foram atualizados para 64–480 dp; os casos de vínculo e limpeza foram mantidos.
- check_release_consistency, check_version_sync, check_latest_baseline, check_ci_contract, check_import_targets, check_news_catalog_policy e sintaxe dos scripts aprovados.
- `timeout 18s bash tool/verify_project.sh`: exit 124, sem falha reportada antes da interrupção; verificação integral não concluída.
- Flutter, Dart e SDK Android indisponíveis: analyze, test e build Android pendentes. Nenhum upload/exclusão no Drive (conta vinculada não elegível) nem alteração remota no GitHub.

Teste manual: instalar sobre 427, confirmar o vínculo existente, abrir Widgets externos, selecionar Redimensionar altura, testar limites, cancelar, restaurar padrão e salvar; reiniciar, girar e verificar a nova altura e interação do widget; testar widget de altura fixa, remoção e novo vínculo. O host usa a faixa compartilhada, com largura integral e limite local de 64–480 dp; provedores que demandam dimensões fora desse intervalo podem não ter espaço ideal. Não implementa redimensionamento horizontal, arraste de bordas, prévia visual em tempo real ou múltiplos widgets.
