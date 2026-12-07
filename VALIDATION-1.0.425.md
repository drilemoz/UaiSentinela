# Validação 1.0.425+425

Base local 1.0.424+424 confirmada no pubspec do ZIP e no GitHub main. Drive indisponível: conta vinculada não elegível; nenhum commit, upload ou exclusão remota.

- 112 testes direcionados aprovados: contratos do launcher, inicialização/build 19, atualização GitHub e sincronização de versão. O teste de layout 422 foi atualizado para exigir que o cabeçalho antigo fique oculto também na gaveta.
- 15 verificações executáveis Kotlin de LauncherDrawerPolicy aprovadas: normalização, pesquisa vazia, acentos, palavras múltiplas, nomes de pacote, Unicode, ordem e índice.
- check_release_consistency, check_version_sync, check_latest_baseline, check_ci_contract, check_import_targets e sintaxe bash aprovados.
- verify_project.sh executado com limite de 15 s: saída 124, sem falhas observadas antes da interrupção. Validação integral não concluída.
- Flutter/Dart/Android SDK indisponíveis localmente: analyze, test, build e validação visual no dispositivo pendentes. SDK 36, dependências, manifesto e workflow preservados. Espelhos Kotlin sincronizados.
- Testar no Android 12 e 15/16: gaveta em retrato/paisagem e janela pequena, teclado e botão de retorno, pesquisa com acentos, múltiplas palavras e nome de pacote, limpar busca, índice A–Z em lista filtrada, rolagem rápida, instalação/desinstalação durante consulta, retorno HOME, ícones e atalhos existentes. O índice é um diálogo, não uma barra lateral. Não se implementaram ocultação de apps, perfis de trabalho ou arraste da gaveta nesta entrega.
