# Integração AL Sistemas — 1.0.455

Contrato conferido: AL Sistemas 3.0.87, API nativa v1. No painel privado, cadastrar `uai-sentinela` e gerar convite de uso único. No celular, abrir AL Sistemas, salvar a origem HTTPS do painel (ex. https://painel.iguatama.online), inserir convite e confirmar autorização. A operação POST `/api/sync/v1/pair` recebe somente appId, code, consent:true; armazena a credencial individual em arquivo privado criptografado AES-GCM com chave Android Keystore, ligado à origem. Consultar capacidades manualmente via POST `/api/sync/v1/capabilities` com bearer individual e consent:true. Nenhum relatório é enviado nesta etapa. Não usar URI Atlas nem credenciais administrativas. TLS padrão e redirecionamentos desativados. Convite de 10 min, credencial de 90 dias; revogação no painel. Perda de resposta ou falha de armazenamento pode consumir convite: revogar e gerar outro. Esquecer localmente não revoga no servidor. Não há renovação automática.

## Pendências
- Homologar pareamento e capacidades em VPS e aparelho autorizado.
- Implementar relatório mínimo com sequência persistente e retry idempotente, depois extensões opcionais independentes e revogáveis.
- Sem envio de localização, aplicativos, bateria ou outros dados do aparelho nesta versão.

## Histórico

# Preparação de sincronização — 1.0.417

O painel é local. `LauncherSyncPolicy.Descriptor` descreve apenas a instalação: esquema local 1, applicationId, UUID v4 aleatório criado a pedido e versão/build reais. Não é o contrato HTTP do AL Sistemas e não é enviado. O arquivo privado usa `noBackupFilesDir` e `AtomicFile`; apagar dados ou reinstalar pode gerar uma nova identidade. Internet validada pelo Android não equivale a servidor conectado.

## Pendências para integração efetiva

1. Conferir a versão real do servidor AL Sistemas e o contrato documentado (URL HTTPS, rotas, autenticação, autorização por dispositivo, revogação, campos e limites).
2. Negociar registro explícito e escopos de dados com o usuário; manter credenciais protegidas pelo Keystore. Não adotar identificadores de hardware.
3. Implementar cliente com TLS, timeouts, respostas tipadas, erros explícitos, idempotência e testes contra servidor de homologação. Definir fila local, sincronização opt-in e políticas de retenção antes de transmitir dados.
4. Diferenciar rede local, acesso confirmado ao servidor, autenticação, última tentativa e última sincronização bem-sucedida. Nunca exibir sincronização bem-sucedida sem confirmação real.
5. Não compartilhar coordenadas, câmeras, arquivos, logs ou telemetria por padrão. Preservar os módulos offline e exigir ação/permissão específica para cada escopo.

Nesta versão não existe cliente HTTP, registro remoto, autenticação ou transferência. Nenhuma alteração do servidor foi realizada.
