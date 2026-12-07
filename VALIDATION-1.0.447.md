# Validação 1.0.447+447 — monitoramento de bateria

Base local e GitHub main confirmados em 1.0.446+446. Drive não localizado; nenhum upload ou exclusão remota.

Executados:
- 198 testes estáticos do launcher (`python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`), aprovados.
- 39 contratos Meu celular 390–397 e bateria 401, aprovados.
- 40 casos Kotlin/JVM `BatteryWatch447Test.kt` (32 combinações de início/parada e 8 de sticky), aprovados.
- `check_version_sync.py`, `check_release_consistency.py`, `check_latest_baseline.py`, `check_ci_contract.py`, `check_import_targets.py`: aprovados.
- `timeout 15s bash tool/verify_project.sh`: interrompido com código 124, sem falhas nos testes concluídos até o limite. Não constitui aprovação integral.
- Sem SDK Flutter/Android neste ambiente; compilação, analyze, flutter test e comportamento real pendentes.

## Roteiro no Moto G60 (Android 12)

1. Instalar APK atualizado pelo workflow e abrir Meu celular. Ativar monitoramento e confirmar notificação com percentual, temperatura e corrente.
2. Voltar à HOME, abrir Energia do celular, confirmar estado ativo. Remover a tarefa Sentinela dos recentes (sem Forçar parada), abrir outro app e verificar a notificação.
3. Bloquear por alguns minutos; desbloquear e verificar notificação e histórico. O Android pode suspender a CPU e espaçar amostras; não presumir intervalos fixos de 15 s.
4. Parar pela notificação; verificar ausência de notificação e estado desativado na HOME. Repetir parada pela HOME e pela tela Meu celular.
5. Desativar notificações/canal e confirmar que monitoramento não se mantém de forma oculta. Reautorizar e ativar manualmente.
6. Com o monitor contínuo desativado, iniciar teste temporário; remover tarefa e verificar encerramento. Testes não são recuperados automaticamente.
7. Se o processo for encerrado involuntariamente, verificar se Android recria o serviço e se o diagnóstico registra `system-recreated`. Se não, reabrir o painel e usar Retomar. Não simular morte do sistema com Forçar parada: é ação explícita distinta.
8. Confirmar que compartilhamento remoto e demais módulos permanecem independentes. Comparar consumo de bateria em condições similares, sem declarar economia sem medidas.

Limitações: não há garantia de permanência absoluta, de cadência com tela apagada ou de reinício por fabricante; reinício do aparelho e parada do sistema não acionam início automático. Preferência salva pode indicar autorização anterior após encerramento abrupto; retomada da HOME sempre explícita. Alteração AL Sistemas pendente. Referências Android: https://developer.android.com/reference/android/app/Service#START_STICKY e https://developer.android.com/develop/background-work/services/fgs/handle-user-stopping.
