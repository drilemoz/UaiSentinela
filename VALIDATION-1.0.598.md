# Validação 1.0.598+598

- 637 contratos estáticos do launcher aprovados (incluindo cinco novos). Três arquivos de contratos históricos atualizados para verificar a identidade/posição no resolvedor novo, sem retirar proteção de gestos ou de navegação.
- 674 verificações Kotlin/JVM aprovadas em dublês de APIs Android: grade e roteador físico reais, 32 células, extremidades, perda do hit nativo, índice transitório, substituição/rejeição de vínculo, toque curto de 46 ms, pressão de 402 ms, movimento, multitoque e cancelamento. 25 verificações adicionais de gesto e abertura aprovadas. Não são testes instrumentados.
- Versão, build, baseline, release, catálogo, contrato CI e imports locais passaram.
- `tool/verify_project.sh` iniciado; log parcial registra 975 testes em 70 grupos (974 aprovados, 1 pulado), sem falhas registradas até a interrupção do processo. Não foi obtido código final de saída. Não declarar verificador integral aprovado.
- Flutter, Dart e Android SDK não encontrados no ambiente. Analyze, testes Flutter, compilação do APK e teste físico no Moto G60 não executados.
- Fonte espelhada entre `tool/android/launcher_home` e Android ativo. ZIP validado sem remoção de arquivos da base.
- O diagnóstico 597 comprova rejeição do alvo; a causa física do desacordo de coordenadas ou vínculo ainda precisa ser confirmada. A recuperação 598 deve ser testada nas posições que falhavam. Não há confirmação de correção definitiva.
