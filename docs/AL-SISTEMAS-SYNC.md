# Integração AL Sistemas — 1.0.458

## 1.0.458+458 — Recursos autorizados no AL Sistemas

- Nova seleção independente, desmarcada por padrão: RAM, armazenamento interno e processador, com confirmação manual.
- Reutiliza SharedDeviceResources. Totais e disponibilidade em bytes; núcleos lógicos disponíveis ao processo; modelo SoC somente no Android 12 ou superior quando informado pelo sistema. Dados indisponíveis são null.
- Reenvio idêntico exige a mesma seleção das três categorias. Sem histórico de recursos, coleta automática, novos identificadores, permissões, dependências ou workflows.

Base local 1.0.457+457; contrato AL Sistemas 3.0.87. Drive/GitHub não consultados. Pendência em armazenamento privado sem backup, sem criptografia; credenciais protegidas pelo Keystore. Homologação Android/VPS pendente.

[Notas](RELEASE-1.0.458.md) · [Validação](VALIDATION-1.0.458.md)

## 1.0.457+457 — Bateria autorizada no AL Sistemas

- Compartilhamento manual de bateria básica e avançada, com seleção independente desmarcada por padrão e confirmação antes do envio.
- Reutiliza BatteryReader; valores ausentes são null. Corrente instantânea em µA, contador em µAh, sem estimativas nem identificação de rede (unknown).
- Reenvio de payload pendente somente quando a seleção coincide; sem novas permissões ou coleta em segundo plano. Novo relatório sem categoria remove a última amostra no servidor; revogação do vínculo é necessária para cancelamento definitivo de uma pendência sem reenvio.

Base local 1.0.456+456 e contrato AL Sistemas 3.0.87. Drive/GitHub não consultados. O arquivo de relatório pendente fica privado no armazenamento sem backup, não criptografado; credenciais continuam protegidas pelo Keystore. Sem novos workflows ou dependências.

[Notas](RELEASE-1.0.457.md) · [Validação](VALIDATION-1.0.457.md)

## 1.0.456+456 — Relatório básico AL Sistemas

- Envio manual com confirmação explícita, sem telemetria ou tarefas automáticas.
- Relatório mínimo com seis campos, versão instalada e contadores zero (nenhuma transferência de conteúdo).
- Sequência persistente por vínculo e retry idêntico após falha; somente resposta autenticada aceita e correspondente confirma o envio. Conflito HTTP 409 preserva pendência.

Base local 1.0.455+455; contrato AL Sistemas 3.0.87 conferido. Nenhuma permissão, dependência ou workflow novo. Não foram consultados Drive/GitHub. Testes reais Android/VPS pendentes. O servidor remove extensões omitidas no novo relatório; nesta versão não há extensões compartilhadas. Esquecer vínculo limpa também a sequência local; revogar no painel permanece necessário.

[Notas](RELEASE-1.0.456.md) · [Validação](VALIDATION-1.0.456.md)

Na central AL Sistemas, após parear, toque em Enviar relatório básico e confirme. O servidor recebe POST /api/sync/v1/report com bearer individual e somente sequence, appVersion, state:idle, sent:0, received:0, pending:0. Antes do envio, a amostra fica no AtomicFile privado; depois da confirmação aceita, a sequência é persistida. Se a resposta se perder, novo envio manual repete o payload. Resposta duplicate não atualiza lastSeen. HTTP 409 requer revisão do vínculo, sem avançar automaticamente a sequência.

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
