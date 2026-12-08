# Validação 1.0.518+518

- Base: ZIP 517, repositório 515, pasta Drive sem arquivos.
- Suíte estática launcher: 456 testes aprovados.
- Teste Kotlin isolado LauncherWidgetOrder518Test: 2.451 casos aprovados, incluindo grupos completos, seleção, movimentos válidos e inválidos e ida/volta da persistência.
- Contratos de versão, baseline e novidades aprovados.
- Verificador geral executado por 15 s (timeout 124), sem falhas registradas no trecho concluído.
- Flutter e Android SDK indisponíveis localmente; analyze, test, build e homologação no aparelho pendentes.
- Testar ordem com quatro atalhos, cancelamento, limpar/salvar, alternância de widget, HOME normal e desktop. Confirmar persistência após reiniciar, restauração de backup e ausência de alterações nos widgets externos.
- Contrato estático 474 adaptado para verificar a nova política de ordenação, mantendo a proteção do limite e salvamento único.
