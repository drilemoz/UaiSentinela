# Uai Sentinela 1.0.394+394

- Compartilhamento de bateria em segundo plano por serviço Android nativo, iniciado explicitamente pelo proprietário e visível em notificação permanente com ação Parar compartilhamento.
- Sessão limitada a duas horas, chave aleatória em memória, sem reinício automático; encerramento ao remover a tarefa, revogar notificações ou perder o endereço de rede.
- Protocolo LAN v1 preservado: AES-256-GCM, desafio por consulta, limites de tempo e tamanho; somente campos de bateria, sem localização ou outros dados pessoais.
- Consulta remota continua na tela ativa e retoma ao voltar ao aplicativo. O histórico de laboratório ainda depende da tela ativa. Sem novas dependências ou permissões declaradas.
- Próximas etapas: localização autorizada e integração aos mapas; sincronização online e backend autenticado. Testar o funcionamento em dois dispositivos reais antes de considerar a integração estável.
