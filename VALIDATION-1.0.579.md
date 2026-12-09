# Validação 1.0.579+579

- Base: ZIP 1.0.577+577 verificado; GitHub main 1.0.575+575; busca no Drive nas duas contas não encontrou ZIP posterior.
- Versionamento e catálogo: verificadores `check_release_consistency.py` e `check_version_sync.py` aprovados.
- Suite estática do launcher: 606 testes aprovados, incluindo 4 novos contratos. Dez contratos históricos atualizados para refletir a mudança intencional de cabeçalho, novos controles e configurações de pastas; preservadas as demais verificações.
- Kotlin/JVM: 20 verificações comportamentais da política real de ordenação, padrões, contagem, limites de tamanho do popup e não mutação dos membros. Não são testes da UI Android.
- `tool/verify_project.sh`: executado; testes iniciais aprovados, mas execução interrompida pelo limite de execução do ambiente. Resultado integral não confirmado.
- Flutter/Android SDK e adb indisponíveis. `flutter analyze`, `flutter test`, compilação, instalação, aparência e interação física pendentes.
- Sem alteração do workflow APK, SDK 36, assinatura, roteamento 577, gestos ou catálogo de módulos. Espelhos Kotlin sincronizados. Sem publicação remota; retenção do Drive não executada, nenhum ZIP anterior apagado.

## Testes no dispositivo
1. Abrir configurações raiz e subcategoria: lupa recolhida, voltar à direita só na subcategoria, X e ajuda; verificar tamanho/contraste e ausência de sobreposição em retrato e paisagem.
2. Abrir Sentinela pela HOME/gaveta; engrenagem permite tela inteira ou popup, sem busca na pasta. Conferir grade 64 dp e rolagem. Alterar preferências em uma superfície e conferir na outra, reiniciar o processo.
3. Pasta pessoal: confirmar organização manual preexistente, modificar ordem A–Z/Z–A/mais usados/recentes/manual, voltar ao modo manual sem perder membros. Conferir renomear, mover, excluir, adicionar, remover e lista opcional.
4. Alterar posição das pastas em Configurações > Gaveta de aplicativos > Posição das pastas na gaveta; conferir rolagem, pesquisa global e ocultos.
5. Repetir os testes de abertura da 577 em todos os módulos e após cancelamento de menu. Ainda pendente a comprovação física do bug histórico.
6. Exportar/importar backup local e conferir preferências de apresentação; contagens de uso permanecem apenas locais, excluídas do backup.
