# Uai Sentinela 1.0.501+501

Base exclusiva: ZIP local 1.0.500.

- Configurações reorganizadas, categorias descritivas e central de atualização e backup.
- Download de atualização em segundo plano pelo Android, com progresso, cancelamento e opção Wi-Fi.
- Recuperação do download após reabertura, validação de tamanho, SHA-256, versão, pacote e assinatura antes da instalação.

## Operação
- Configurações do launcher: as 26 ações permanecem disponíveis. Atualizações e backup têm categoria própria, com descrições em todas as categorias.
- Download explicitamente autorizado é delegado ao DownloadManager, em diretório externo específico do aplicativo, sem nova permissão. Wi-Fi não tarifado é o padrão; dados móveis podem ser permitidos, sem roaming.
- Registro AtomicFile em noBackupFilesDir mantém ID e metadados do APK. Recuperação ao reabrir a central ou retomar o app, mesmo offline. Android controla a fila, retomada e notificação de andamento.
- Um download por vez. Cancelar/descartar remove o trabalho e arquivo; após instalação, o registro de versão antiga é limpo na próxima consulta.
- SHA-256 e identidade do pacote são verificados em thread de trabalho após conclusão consultada; a instalação revalida tudo e depende de confirmação do Android. A notificação de andamento não oferece instalação automática.
- Limite de tamanho consultado durante acompanhamento e exigido antes da instalação; o DownloadManager controla a transferência quando o aplicativo está fechado.
- Não há pausa manual nem instalação silenciosa; não há notificação própria de conclusão enquanto o app está fechado. Retomada física depende do suporte HTTP/Android, e reinicialização deve ser homologada.
- A próxima rodada será integração dos módulos e funções existentes; nenhuma duplicação ou migração foi iniciada aqui.
