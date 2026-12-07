# Preparação de sincronização — 1.0.417

O painel é local. `LauncherSyncPolicy.Descriptor` descreve apenas a instalação: esquema local 1, applicationId, UUID v4 aleatório criado a pedido e versão/build reais. Não é o contrato HTTP do AL Sistemas e não é enviado. O arquivo privado usa `noBackupFilesDir` e `AtomicFile`; apagar dados ou reinstalar pode gerar uma nova identidade. Internet validada pelo Android não equivale a servidor conectado.

## Pendências para integração efetiva

1. Conferir a versão real do servidor AL Sistemas e o contrato documentado (URL HTTPS, rotas, autenticação, autorização por dispositivo, revogação, campos e limites).
2. Negociar registro explícito e escopos de dados com o usuário; manter credenciais protegidas pelo Keystore. Não adotar identificadores de hardware.
3. Implementar cliente com TLS, timeouts, respostas tipadas, erros explícitos, idempotência e testes contra servidor de homologação. Definir fila local, sincronização opt-in e políticas de retenção antes de transmitir dados.
4. Diferenciar rede local, acesso confirmado ao servidor, autenticação, última tentativa e última sincronização bem-sucedida. Nunca exibir sincronização bem-sucedida sem confirmação real.
5. Não compartilhar coordenadas, câmeras, arquivos, logs ou telemetria por padrão. Preservar os módulos offline e exigir ação/permissão específica para cada escopo.

Nesta versão não existe cliente HTTP, registro remoto, autenticação ou transferência. Nenhuma alteração do servidor foi realizada.
