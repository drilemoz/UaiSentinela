# Validação 1.0.583+583 — 09/12/2026

- Base 1.0.581+581 confirmada no ZIP local e GitHub main; busca Drive nas duas contas não encontrou ZIP mais novo.
- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 612 testes aprovados, incluindo 6 novos; dois contratos anteriores foram atualizados para as substituições solicitadas dos botões antigos.
- `python3 -m unittest -q tool.test_update_automation_581 tool.test_github_updates_367 tool.test_github_updates_369 tool.test_github_updates_404`: 19 testes aprovados.
- `kotlinc` + `java -jar`: LauncherEnergyReadingTest (34 asserções) e LauncherWeatherPolicy (32 verificações) aprovados. Aviso de depreciação Java de Locale já existente. Não são testes de renderização Android.
- `tool/check_import_targets.py`, `tool/check_version_sync.py`, `tool/check_release_consistency.py`: aprovados.
- `timeout 18 bash tool/verify_project.sh`: saída 124 por limite local, sem falha de contrato exibida antes da interrupção. Verificador integral ainda pendente.
- Flutter/Dart, Android SDK e dispositivo indisponíveis: analyze, test, compilação APK e testes físicos pendentes.
- Espelhos Kotlin ativos e de bootstrap conferidos pelos testes. SDK 36, configuração de assinatura e workflow preservados.

## Roteiro de validação física

1. Abrir o relógio na HOME e na rota Flutter. Verificar atualização manual no ícone, estado ocupado, cache com data, ausência de cache, localização desativada, offline e retorno. O botão de Mapas foi retirado do cartão; o módulo próprio continua disponível e pode ser necessário para estabelecer o primeiro cache nativo.
2. Tocar em diferentes regiões dos cartões de bateria e AL Sistemas, retornar, repetir após reiniciar. Testar vínculo ausente, salvo, expirado e envio pendente. Confirmar que nenhuma ação de envio/monitoramento é disparada só por abrir os cartões.
3. Energia: comparar dados com Meu celular no mesmo intervalo. Testar leitura indisponível, carga completa, carga/descarga líquida, corrente zero, ausência de tensão e temperatura, atualização e economia de energia. Validar início/parada/retomada do monitoramento com autorização, bloqueio de notificação e teste ativo.
4. Verificar tema claro/escuro, fontes ampliadas, paisagem e telas estreitas, rolagem, foco de acessibilidade e retorno no Moto G60/API 31.
5. Revalidar abertura de atalhos (577), pastas (579) e download automático sob Doze (581). A correção física das falhas históricas não foi comprovada neste ambiente.
