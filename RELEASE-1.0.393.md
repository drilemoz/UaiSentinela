# Uai Sentinela 1.0.393+393

- Monitoramento local de bateria em segundo plano, ativado pelo usuário, com notificação permanente e ação Parar.
- Alertas de bateria baixa, temperatura elevada e desconexão da fonte, com controle de repetição.
- Reconexão de bateria remota na tela ativa com intervalos progressivos de 5 a 40 segundos.
- Limites iniciais: 15% (rearme a 20%) e 45 °C (rearme a 42 °C); amostragem local solicitada a cada 15 s, sujeita ao Android.
- Serviço Android specialUse, não exportado, iniciado somente por ação explícita, sem reinício automático, encerrado ao remover a tarefa. Usa permissões já existentes.
- Monitoramento remoto em segundo plano ainda não implementado; a sessão LAN termina ao fechar a tela ou colocar o app em segundo plano. O laboratório continua dependente da tela ativa.
- Próximo: serviço de compartilhamento remoto autorizado, com revogação e notificação visível; depois localização remota e sincronização online.
