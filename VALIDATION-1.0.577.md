# Validação 1.0.577+577

- Base local e branch main GitHub: 1.0.575+575. Pasta Drive consultada sem ZIP mais recente.
- `python3 tool/check_version_sync.py`: aprovado; metadados e novidades sincronizados.
- `python3 -m unittest discover -s tool -p 'test_launcher*.py' -q`: **602 testes aprovados** (598 anteriores + 4 novos contratos estáticos).
- Kotlin/JVM, código real das políticas puras 577: **165 verificações aprovadas** (26 novas, 114 recibos, 25 gestos e abertura). Não são testes de Activity Android.
- Kotlin/JVM, fontes originais 575: **142 verificações aprovadas** (3 gesto isolado, 114 recibos, 25 gestos/abertura). O gesto isolado após cancelamento não reproduziu a falha histórica; a interação Android completa não foi reproduzida.
- `bash tool/verify_project.sh`: iniciado e com verificações parciais aprovadas; execução integral não confirmada até o empacotamento. Não equivale a Flutter analyze/test.
- SDK 36, workflow APK e assinatura preservados; `LauncherIconGesture.kt` não mudou. Espelhos Kotlin conferidos.
- Flutter SDK, Android SDK e adb indisponíveis neste ambiente. `flutter analyze`, `flutter test`, compilação Android, instalação e validação no Moto G60/API 31 permanecem pendentes. Nenhuma alegação de correção física confirmada.
- Nenhuma publicação ou alteração remota foi realizada. Retenção do Drive não aplicada: sem upload verificado, nenhuma versão anterior removida.

## Roteiro físico pendente (575 e 577)
1. Na 575, repetir o cancelamento do menu por toque longo, arraste e toque seguinte; exportar diagnóstico. Comparar com a 577. Verificar os identificadores e o resultado dos pedidos.
2. Atualizar preservando dados. Conferir pasta Sentinela da HOME e da gaveta, itens ocultos, atalhos fixados, pastas próprias, widgets e relógio. Conferir ausência de duplicação após reinício. Remover a pasta da HOME, reiniciar e confirmar que não volta.
3. Testar HOME, dock, gaveta, pasta e menu de módulos. Cada atalho nativo (Energia, AL Sistemas, Relógio) e Flutter (Mapas, Viagens, Câmeras, Histórico, Meu celular, Ajustes, Saúde, Tema, Backup, Diagnóstico, Atualizações, Monitoramento, Galeria, Estatísticas). Verificar estados frio/quente, toque único, retorno, menu cancelado e navegação já existente/encoberta. Testar modo transmissor e permissões.
4. Verificar retorno após pressionar HOME, alternar recentes e reabrir; confirmar preservação de edições, pilha de navegação e dados. Capturar relatório local ao ocorrer erro. O log do Sentinela não confirma permanência de apps externos.
