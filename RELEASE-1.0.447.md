# Uai Sentinela 1.0.447+447 — Monitoramento local de bateria resiliente e compartilhado

- Monitoramento local de bateria pode continuar após remover a tarefa dos recentes e ser recuperado pelo Android.
- Painel de energia da HOME controla o mesmo serviço do Meu celular, com estado ativo ou interrompido.
- Parada explícita revoga a autorização; testes temporários não reiniciam automaticamente.

O serviço existente `BatteryWatchService` mantém notificação visível, histórico limitado e alertas locais. O monitor contínuo autorizado usa START_STICKY; a preferência `my_phone_watch_state` é salva antes do pedido de início e revogada ao parar ou detectar notificações bloqueadas. O laboratório não usa START_STICKY e termina ao remover tarefa. Não há receiver de boot, alarmes, wake lock, recuperação automática ao abrir HOME ou tentativa de contornar Parar/Forçar parada do sistema. Após interrupção sem recriação pelo Android, a HOME e Meu celular oferecem retomada manual mediante consentimento. O estado informa notificações e restrição em segundo plano. A HOME reutiliza a atualização já existente; nenhuma nova consulta periódica. Registros de início, parada, recriação e remoção de tarefa entram no AppDiagnostics. Intervalo nominal de 15 s permanece, sem garantia de cadência em suspensão. Compartilhamento remoto e câmera permanecem inalterados. A integração AL Sistemas foi adiada para a próxima etapa, priorizando a continuidade de bateria solicitada.

Base local e GitHub: 1.0.446+446; Drive não localizado.
