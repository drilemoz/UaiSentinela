# Uai Sentinela 1.0.460

## 1.0.460+460 — Localização pontual aproximada

- Quinta categoria opcional, desmarcada por padrão. Ação manual usa somente a última amostra de rede já disponível (até 15 minutos), mediante permissão Android existente. Não solicita atualizações de localização. Coordenadas arredondadas a duas casas decimais, margem de precisão acrescida de 2 km, horário UTC; prévia e confirmação antes do envio.
- Relatório pendente idêntico é apresentado novamente para confirmação; amostra expirada ou incompatível exige revogação do vínculo e novo pareamento. Nenhuma coleta automática, GPS ativo, histórico de trajetos ou novas permissões.
- Relatórios pendentes e sequência agora são protegidos por AES-GCM com Android Keystore, em AtomicFile privado. Arquivos JSON antigos são lidos e migrados na próxima gravação. Não compatível com downgrade do leitor de relatórios.
- Contrato AL Sistemas 3.0.87: `location` contém consent, latitude, longitude, accuracyM, measuredAt. Painel mostra última amostra até 24 horas; novo relatório sem localização ou revogação remove o campo. Não é localização ao vivo.

Base local 1.0.459+459; Drive/GitHub não consultados. Homologação Android/VPS pendente.

[Notas](RELEASE-1.0.460.md) · [Validação](VALIDATION-1.0.460.md)

