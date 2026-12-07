# Validação 1.0.450+450

Base confirmada no pubspec do ZIP 1.0.449+449. GitHub main retornou 1.0.448+448; buscas Drive vazias. Nenhum envio remoto.

- 209 testes estáticos do launcher: aprovados (inclui 4 novos contratos de remoção). Contratos históricos 410, 431 e 444 ajustados para verificar o caminho ativo em vez de exigir código legado removido.
- 14 testes de atualização GitHub 367/369/404: aprovados.
- 21 verificações da política Kotlin/JVM de seleção e URL dos APKs: aprovadas. Substituídas três verificações do método de redirecionamento nativo removido por testes de URL de release.
- check_version_sync, check_release_consistency, check_latest_baseline, check_ci_contract e check_import_targets: aprovados.
- tool/verify_project.sh: executado com limite de 15 s, saída 124; nenhum erro registrado até interrupção. Não equivale a validação integral.
- SDK 36 e workflow preservados. Flutter e Android SDK indisponíveis neste ambiente; analyze, testes Flutter, compilação Android e testes no dispositivo pendentes.
- Não há remoção de arquivos de backup ou APKs existentes no dispositivo. Formatos legados continuam aceitos pelo backup geral. A seleção de releases ainda tem políticas Kotlin e Dart distintas; não se promete economia mensurável de RAM sem medição.

Testes físicos recomendados: exportar/importar backup geral e antigo; retornar à HOME após restauração; consultar release pela HOME e tela geral; iniciar download manual, cancelar e verificar APK válido; alternar módulos mantendo a navegação e o serviço de bateria.
