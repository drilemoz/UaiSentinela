# Uai Sentinela 1.0.457+457

## 1.0.457+457 — Bateria autorizada no AL Sistemas

- Compartilhamento manual de bateria básica e avançada, com seleção independente desmarcada por padrão e confirmação antes do envio.
- Reutiliza BatteryReader; valores ausentes são null. Corrente instantânea em µA, contador em µAh, sem estimativas nem identificação de rede (unknown).
- Reenvio de payload pendente somente quando a seleção coincide; sem novas permissões ou coleta em segundo plano. Novo relatório sem categoria remove a última amostra no servidor; revogação do vínculo é necessária para cancelamento definitivo de uma pendência sem reenvio.

Base local 1.0.456+456 e contrato AL Sistemas 3.0.87. Drive/GitHub não consultados. O arquivo de relatório pendente fica privado no armazenamento sem backup, não criptografado; credenciais continuam protegidas pelo Keystore. Sem novos workflows ou dependências.

[Notas](RELEASE-1.0.457.md) · [Validação](VALIDATION-1.0.457.md)

