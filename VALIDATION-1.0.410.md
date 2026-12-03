# Validação 1.0.410+410

Base: ZIP local 1.0.409, pubspec conferido. Busca Google Drive sem resultados; não houve upload nem exclusão no Drive.

- `python -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 27 testes OK.
- `python -m unittest tool.test_github_updates_367 tool.test_version_guard_353 -q`: 7 testes OK.
- `kotlinc .../LauncherUpdatePolicy.kt tool/kotlin_tests/LauncherUpdatePolicyTest.kt -include-runtime -d /tmp/launcher410.jar` e `java -jar`: 21 verificações OK (política pura, não UI Android).
- `bash tool/verify_project.sh`: primeira tentativa detectou github-manager.json antigo, corrigido. Segunda tentativa interrompida por timeout de 15 s, sem falha observada até então. Validação integral pendente.
- Flutter analyze/test e build Android não executados por ausência dos SDKs; consulta real ao GitHub, transferência, instalação, permissões e UI ainda precisam de teste em dispositivo.
- Download manual cancelável; não há retomada parcial nem recuperação de estado após destruição da HOME. Cache nativo identificado por build e digest, distinto do cache Flutter. Consulta automática não baixa nem instala.
- SDK 36, workflow, manifesto e módulos preservados. Sem dependências ou permissões novas.
