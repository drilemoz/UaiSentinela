## 1.0.469+469 — Refinamento da sincronização

- Central AL Sistemas compacta, com ajuda contextual e ações lado a lado.
- Aplicativos com ícones, busca, filtros e revisão antes do envio.
- Sincronização imediata autorizada e intervalos de 5 e 10 minutos quando aceitos pelo painel.
- Seleção individual manual de localização e apps preservada; novas categorias não são autorizadas automaticamente. Relatórios omitidos continuam limpando as categorias correspondentes no servidor. Compatibilidade de intervalos negociada (fallback 15 min ou mais).
- Base local 1.0.468; AL Sistemas 3.0.90 para intervalos menores. Revisão visual restrita à central; demais opções do launcher pendentes de auditoria.

[Notas](RELEASE-1.0.469.md) · [Validação](VALIDATION-1.0.469.md)

## 1.0.467+467 — Estabilização AL Sistemas

- Validade local do vínculo verificada antes de parear (resposta), consultar capacidades ou enviar relatório. A central distingue vínculo vencido de vínculo válido localmente; não comprova revogação remota. Relógio do dispositivo deve estar correto.
- Confirmação de relatório exige sequência inteira JSON e protocolo de capacidades exige inteiro JSON, sem coerção de strings ou frações. Pendência preservada até confirmação válida.
- Sincronização periódica pausa na sessão diante de vínculo vencido, pendência incompatível, redirecionamento ou falhas HTTP definitivas. Após corrigir, reautorizar localmente; reiniciar o processo também reinicia o estado de pausa. Falhas temporárias continuam no intervalo autorizado. Nenhuma mudança de escopo, coleta ou permissões.
- Mensagens de formato/tamanho e acesso recusado mais específicas. QR e convite manual preservados. Base AL Sistemas 3.0.88 (3.0.87 para convite manual); sem mudança no servidor.
- Encerramento da lista de implementação, não homologação em produção. Retomar desenvolvimento do launcher a partir deste ZIP. Drive/GitHub não consultados.

[Notas](RELEASE-1.0.467.md) · [Validação](VALIDATION-1.0.467.md)

## 1.0.466+466 — Pareamento por QR Code

- Leitor separado usa mobile_scanner já existente, aberto explicitamente pela central AL Sistemas. Aceita somente envelope `alsistemas-sync-v1:` seguido de convite no formato do servidor. Nenhum endereço é obtido do QR; a origem HTTPS configurada continua sujeita à confirmação.
- A leitura preenche o convite no campo protegido; o usuário ainda precisa conectar e autorizar. Sem pareamento automático por leitura, sem novas permissões ou dependências, sem alteração dos outros leitores. Entrada manual preservada. QR exibido pelo painel AL Sistemas 3.0.88, sem serviço externo. A VPS 3.0.87 continua compatível por convite manual.
- Base local 1.0.465+465. Drive/GitHub não consultados; homologação Android/VPS pendente.

[Notas](RELEASE-1.0.466.md) · [Validação](VALIDATION-1.0.466.md)

## 1.0.465+465 — Histórico técnico e diagnóstico

- Histórico opcional, desmarcado por padrão em envios manuais e nas autorizações periódicas anteriores. Requer bateria básica ou recursos; contrato `healthHistory: {consent: true}`. O servidor AL Sistemas 3.0.87 mantém até 50 amostras dos últimos sete dias, de percentual/temperatura da bateria e percentual usado de RAM/armazenamento, sem histórico de localização, rede ou inventário. Omissão em relatório novo limpa o histórico; omissão de uma fonte limpa suas métricas anteriores. Desativação local não apaga dados já enviados; enviar sem histórico ou revogar no painel.
- Reenvio exige autorização de histórico idêntica à pendência. Preferência periódica ligada ao vínculo, sem novos serviços, coleta em segundo plano ou permissões. A seleção manual sem histórico pode limpar o histórico acumulado; a sincronização periódica continua somente em primeiro plano.
- Diagnóstico local mostra validade declarada, rede, última sequência confirmada, instante local UTC da confirmação, reenvio duplicado, pendência manual/periódica e autorização de histórico. Não mostra credenciais ou conteúdo das amostras. Consulta autenticada de capacidades permanece separada, sem telemetria. Não há leitura do histórico administrativo no Android.
- Base local 1.0.464+464, contrato local VPS 3.0.87. Sem consulta remota, alteração na VPS, dependências ou workflow.

[Notas](RELEASE-1.0.465.md) · [Validação](VALIDATION-1.0.465.md)

## 1.0.464+464 — Sincronização periódica em primeiro plano

- Central AL Sistemas: autorização explícita, escolha de 15/30/60/120/240/480/1440 minutos e categorias técnicas independentes (bateria básica, avançada, recursos e rede). Desativada por padrão; autorização local vinculada ao ID e origem do vínculo, armazenada em arquivo privado sem backup. Sem localização, inventário ou histórico automático.
- Agendamento pelo ciclo de vida da LauncherActivity, somente quando retomada; pausa remove callbacks, cancela novas tentativas e invalida a geração. Um envio HTTP já iniciado pode terminar. Primeiro envio após o intervalo, nova sessão de processo reinicia a contagem. Sem serviço em segundo plano, wake lock ou permissões novas; não funciona com tela apagada ou outro aplicativo aberto.
- Relatório inclui `syncPolicy` com consent=true e intervalMinutes. Sem internet validada ou operação concorrente, aguarda próximo intervalo. O reenvio automático aceita somente pendência periódica com mesmo intervalo e escopo; a recuperação manual compatível pode repetir o intervalo original após confirmação. Não há envio automático de pendências manuais. Novo relatório remove categorias omitidas no servidor, inclusive localização/inventário anteriormente compartilhados; envio manual novo sem política remove a indicação de intervalo até o próximo periódico. Desativar não transmite relatório nem apaga dados já enviados; revogação no painel permanece disponível.
- Base local 1.0.463+463 e contrato AL Sistemas 3.0.87. Sem consulta remota, mudanças na VPS, permissões, dependências ou workflows. Homologação em Android/VPS pendente.

[Notas](RELEASE-1.0.464.md) · [Validação](VALIDATION-1.0.464.md)

## 1.0.463+463 — Inventário autorizado de aplicativos

- Sexta categoria opcional, desmarcada por padrão. Após seleção explícita, a lista de aplicativos iniciáveis do perfil atual é apresentada, sem selecionar tudo. Escolha de 1 a 20 pacotes distintos; revisão de nome, pacote, versão e código antes do envio. Não inclui dados de uso, conteúdo ou histórico.
- Usa LauncherApps e PackageManager, sem nova permissão. O contrato `applications` contém consent, items e truncated=false (subconjunto escolhido, não inventário completo). Campos desconhecidos são nulos; falha de leitura cancela a amostra.
- Reenvio pendente requer os mesmos pacotes e categorias; reutiliza metadados originais e criptografia existente. Limite HTTP de relatório 32 KiB; demais rotas 2 KiB; armazenamento criptografado limitado a 64 KiB. Novo relatório sem inventário remove a amostra no servidor.
- Base local 1.0.462+462 e AL Sistemas 3.0.87; sem consulta remota, novas permissões, dependências ou workflow. Sincronização periódica e QR permanecem pendentes.

[Notas](RELEASE-1.0.463.md) · [Validação](VALIDATION-1.0.463.md)

## 1.0.462+462 — Central AL Sistemas: aparência e conexão simplificada

- Janela nativa com tema claro/escuro, tokens LauncherDesign, superfície opaca, cartões, campos e botões estilizados; opções técnicas recolhidas e ajuda separada.
- Origem padrão `https://painel.iguatama.online` pré-preenchida, editável em configurações avançadas. Nenhuma conexão antes de autorização inicial. Atalho abre o painel no navegador sem transmitir o convite. Convite individual continua obrigatório; não existe cadastro anônimo nem credencial administrativa embutida.
- Após confirmação, cria ID local se ausente, grava endereço, efetua pareamento, consulta capacidades e envia primeiro relatório sem categorias de telemetria. Falha posterior ao pareamento preserva credencial e informa que a verificação ou relatório não foi confirmado; reenvio manual sem categorias pode recuperar pendência.
- Ao abrir a central já vinculada, verifica automaticamente a conexão autenticada; não envia relatório automaticamente nessa reabertura. A seleção manual de bateria, recursos, rede e localização aproximada permanece desmarcada e exige confirmação por envio. Sem coleta periódica, execução remota ou localização em segundo plano.
- Base local 1.0.461+461; Drive/GitHub não consultados. Sem alterações na VPS, permissões, dependências ou workflow. Inventário e sincronização periódica continuam pendentes.

[Notas](RELEASE-1.0.462.md) · [Validação](VALIDATION-1.0.462.md)

## 1.0.461+461 — Correção do build 37

- O log da verificação preventiva da 1.0.459 aponta falso positivo na proteção de identidade: o identificador do protocolo AL Sistemas coincide com um nome legado bloqueado.
- O verificador agora permite exclusivamente a declaração do identificador nos dois clientes Kotlin espelhados e sua asserção de contrato. Outros nomes, caminhos e linhas continuam bloqueados; mensagens incluem arquivo e linha.
- Preserva todos os recursos da 1.0.460, inclusive criptografia e localização pontual. Nenhuma mudança de protocolo, SDK, dependência, permissão ou workflow. Inventário de aplicativos adiado; próxima etapa 1.0.462.
- Base local 1.0.460+460 conferida. Drive/GitHub não consultados.

[Notas](RELEASE-1.0.461.md) · [Validação](VALIDATION-1.0.461.md)

## 1.0.460+460 — Localização pontual aproximada

- Quinta categoria opcional, desmarcada por padrão. Ação manual usa somente a última amostra de rede já disponível (até 15 minutos), mediante permissão Android existente. Não solicita atualizações de localização. Coordenadas arredondadas a duas casas decimais, margem de precisão acrescida de 2 km, horário UTC; prévia e confirmação antes do envio.
- Relatório pendente idêntico é apresentado novamente para confirmação; amostra expirada ou incompatível exige revogação do vínculo e novo pareamento. Nenhuma coleta automática, GPS ativo, histórico de trajetos ou novas permissões.
- Relatórios pendentes e sequência agora são protegidos por AES-GCM com Android Keystore, em AtomicFile privado. Arquivos JSON antigos são lidos e migrados na próxima gravação. Não compatível com downgrade do leitor de relatórios.
- Contrato AL Sistemas 3.0.87: `location` contém consent, latitude, longitude, accuracyM, measuredAt. Painel mostra última amostra até 24 horas; novo relatório sem localização ou revogação remove o campo. Não é localização ao vivo.

Base local 1.0.459+459; Drive/GitHub não consultados. Homologação Android/VPS pendente.

[Notas](RELEASE-1.0.460.md) · [Validação](VALIDATION-1.0.460.md)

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
