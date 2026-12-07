# Validação 1.0.423+423

Base local 1.0.422+422 verificada no pubspec de todos os ZIPs disponíveis. GitHub main 1.0.420+420; Drive sem resultados. Não foram realizados commits, uploads ou exclusões remotas.

- 102 testes direcionados aprovados (launcher, contrato de inicialização da build 19, atualização GitHub e versão). Dois testes estruturais antigos foram atualizados para verificar o FrameLayout que agora contém a grade, sem remover as garantias de peso e separação do dock.
- 12 verificações executáveis Kotlin de LauncherWorkspacePolicy aprovadas: capacidade, ordem, duplicatas, atalhos existentes, aplicativos indisponíveis e seleção vazia.
- check_release_consistency, check_version_sync, check_latest_baseline, check_ci_contract, check_import_targets e sintaxe bash aprovados.
- verify_project.sh executado com limite de 15 s, saída 124; nenhum erro observado até a interrupção. Validação integral não concluída.
- SDK 36, manifesto, dependências e workflow preservados; Kotlin ativo e espelho sincronizados. Sem Flutter/Dart/Android SDK local, analyze/test/build e verificação visual no dispositivo permanecem pendentes.
- Testar: página vazia, adição de vários apps, cancelar sem gravação, página cheia, alteração de página, gaveta, retorno HOME, organização por arraste, dock, widgets e modo painel; testar toque prolongado em espaço vazio e com acessibilidade. A seleção múltipla não preenche automaticamente a área de trabalho. Papel de parede do Android e grade de posicionamento livre não foram implementados nesta etapa. O gesto de abrir a gaveta segue limitado ao controle inferior e ao relógio do painel.
