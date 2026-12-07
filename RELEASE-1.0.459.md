# Uai Sentinela 1.0.459+459

## 1.0.459+459 — Rede autorizada no AL Sistemas

- Quarta categoria independente, desmarcada inicialmente, com confirmação a cada envio. Reenvio pendente exige seleção idêntica, inclusive rede.
- `networkDetails` utiliza `ConnectivityManager` e `NetworkCapabilities`: transporte ativo, internet validada pelo Android, indicação de rede tarifada, estimativas de banda em kbit/s. Sinal Wi-Fi em 0–4 quando RSSI válido é fornecido no Android 10 ou posterior; sinal móvel não é consultado. VPN aparece como `other`. Ausência de rede ativa é `offline`; demais valores indisponíveis são null.
- Não executa teste de velocidade, não transmite SSID, IP, operadora ou identificadores de célula, não adiciona permissões nem coleta em segundo plano. A bateria básica continua com rede `unknown`; os detalhes ficam na categoria Conexão do painel. Sem histórico de rede.
- Mantém o contrato da versão 3.0.87. Um novo relatório que omite a categoria remove a última amostra no servidor; a revogação é necessária para abandonar definitivamente uma pendência sem reenvio.

Base local 1.0.458+458; Drive/GitHub não consultados. Relatório pendente em armazenamento privado sem backup, sem criptografia; credenciais protegidas pelo Keystore. Homologação Android/VPS pendente.

[Notas](RELEASE-1.0.459.md) · [Validação](VALIDATION-1.0.459.md)

