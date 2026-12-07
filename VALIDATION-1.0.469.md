# Validação 1.0.469+469

Base local UaiSentinela-v1.0.468-source.zip. Sem consulta ao Drive/GitHub ou alterações na VPS real.

- 277 testes estáticos do launcher aprovados (5 novos). Asserções de texto adaptadas à nova interface, mantendo as verificações de consentimento, prévia, limites, reenvio e criptografia.
- Versionamento, identidade e contrato CI aprovados.
- Verificador integral `tool/verify_project.sh`: limite de 25 s (124); sem falhas observadas nas etapas concluídas. Flutter/SDK Android não disponível; análise Dart, build e testes em aparelho permanecem pendentes.
- AL Sistemas 3.0.90: 434 testes JavaScript aprovados; 344 testes Python aprovados, 1 ignorado. Testes de contrato validam intervalos 5/10, compatibilidade anterior, anúncios e rejeição de valores fora da lista.
- Sem permissões, dependências, serviços em segundo plano ou migração de dados novos. Pareamento existente preservado.
- A primeira tentativa periódica passa a ser agendada imediatamente após autorização, quando o launcher está visível. O atalho usa a autorização já existente; não inclui localização nem inventário. Pendências incompatíveis continuam a exigir revisão.
- 5/10 min somente quando a API anuncia suporte; versões anteriores utilizam 15 min ou mais. Atualize a VPS primeiro. A próxima tentativa é estimativa, condicionada ao launcher visível, internet validada e ausência de falha definitiva.
- Inspeção visual e homologação real pendentes. Redesign limitado à central AL Sistemas; demais opções do launcher não foram modificadas.
