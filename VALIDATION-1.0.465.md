# Validação 1.0.465+465

- Base ZIP local 1.0.464+464, contrato de sincronização AL Sistemas 3.0.87 conferido no código local. Drive e GitHub não consultados.
- 262 testes estáticos do launcher aprovados (`python -m unittest discover -s tool -p 'test_launcher_*.py' -q`), inclusive quatro novos contratos de histórico, consentimento, diagnóstico e espelhamento Kotlin. Não constituem testes de execução Android.
- Verificadores de versão, release, contrato CI e base local aprovados. Primeiro ensaio integral detectou referência antiga na lista da tela Sobre; corrigida, cartão 1.0.464 preservado como histórico, três testes de refatoração 398 aprovados.
- Segundo ensaio `timeout 25s bash tool/verify_project.sh` encerrou com código 124, sem falhas nas etapas concluídas. Não constitui aprovação integral.
- Flutter/SDK Android indisponíveis; analyze, testes Flutter, APK e homologação na VPS/Android pendentes.
- Homologar: enviar relatório manual com histórico e bateria básica ou recursos; repetir com autorização periódica no launcher visível; verificar gráfico do painel e limites de retenção; enviar sem histórico e conferir remoção; testar autorização anterior desmarcada por padrão, falha de rede e reenvio idêntico; abrir diagnóstico antes e após confirmação, conferir UTC local e ausência de credenciais.
- Diagnóstico local não confirma revogação remota, nem lê dados administrativos; a consulta autenticada de capacidades permanece disponível. Confirmações anteriores à atualização não têm horário retrospectivo. Histórico é armazenado no servidor; a desativação local não apaga dados já transmitidos até novo relatório sem histórico ou revogação. Sem alterações na VPS, novas permissões, dependências ou workflow.
