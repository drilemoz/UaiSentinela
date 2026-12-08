# Validação 1.0.519+519

- Base: ZIP 518 verificado; GitHub main 515; Drive sem arquivos na pasta consultada. Sem alterações remotas.
- 460 testes estáticos do launcher aprovados, incluindo quatro novos contratos. Testes antigos do catálogo ajustados de 26 para 27 ações.
- 35 testes estáticos de integração, centralização, backup e configuração das APIs aprovados.
- Consistência de versão, baseline, novidades e permissões aprovadas.
- `tool/verify_project.sh`: executado por 18 segundos, encerrado pelo limite de tempo (124), sem falhas registradas no trecho concluído.
- Espelhos Kotlin conferidos; preservação dos arquivos da base e CRC do pacote conferidos no empacotamento.
- SDK Flutter/Dart/Android indisponível localmente: analyze, testes Flutter, compilação e comparação visual no Moto G60 permanecem pendentes. Testes estáticos não verificam medidas reais nem resposta de APIs.
- OpenRouteService: nenhuma alteração de chave ou endpoint; as capturas não fornecem causa confirmada da falha. Teste autenticado não realizado.
- Três etapas de integração restantes: deduplicação, desempenho, estabilidade e homologação.
