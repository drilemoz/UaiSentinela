# Validação 1.0.424+424

Base local 1.0.423+423 confirmada no pubspec dos ZIPs disponíveis. GitHub main 1.0.420+420; Drive sem resultados. Nenhum commit, upload ou exclusão remota.

- 107 testes direcionados aprovados (launcher, inicialização/build 19, atualizador e versão).
- 17 verificações executáveis Kotlin de LauncherWallpaperPolicy aprovadas (visibilidade por modo, valores válidos e inválidos, alfa do escurecimento e dock).
- check_release_consistency, check_version_sync, check_latest_baseline, check_ci_contract, check_import_targets e sintaxe bash aprovados.
- verify_project.sh executado com limite de 15 s, saída 124; nenhuma falha observada antes da interrupção. Validação integral não concluída.
- Sem SDK Flutter/Dart/Android disponível localmente: analyze, test, build e validação real do compositor Android pendentes. SDK 36, manifesto, dependências e workflow preservados; espelhos Kotlin sincronizados.
- Testar no Moto G60 (Android 12) e Android 15/16: fundo claro/escuro, wallpaper estático e animado, alternância gaveta/HOME, barra de navegação por gestos e três botões, contraste dos ícones e widgets, seletor de wallpaper do fabricante, rotação e restauração da aparência. O papel de parede vem habilitado na área de trabalho, com escurecimento padrão de 55%; a gaveta e o painel mantêm fundo opaco. Se o seletor não existir, utilizar as configurações do Android. A grade ainda é sequencial.
