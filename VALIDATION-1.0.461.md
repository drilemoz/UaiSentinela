# Validação 1.0.461+461

- Base confirmada: ZIP 1.0.460+460 desta conversa, comparado byte a byte com o diretório antes de editar. Drive/GitHub não consultados.
- Log Android APK 37 (1.0.459+459): falha em Verificacao preventiva, após versionamento validado, mensagem `ERRO DE VERIFICACAO: Referencia antiga reapareceu: ***` (valor mascarado no CI). A busca original confirmou as três ocorrências do identificador de sincronização no código e teste; nenhum dos outros três nomes proibidos foi encontrado.
- Verificação de identidade isolada: aprovada. Testes específicos de identidade e contrato: 7/7. Suite estática do launcher: 246/246, incluindo 3 novos testes de regressão da proteção de identidade.
- Consistência e versionamento, sintaxe Bash e contrato CI: aprovados. Verificador integral `tool/verify_project.sh`: interrompido pelo timeout de 90 segundos, sem falhas nas etapas concluídas; não equivale a aprovação integral. Flutter/Dart indisponíveis: analyze, testes Flutter e geração do APK não executados; homologação em Android e VPS pendente.
- SDK 36, workflow, permissões, dependências e código nativo preservados; exceção do verificador restrita à declaração exata nos dois clientes espelhados e à asserção exata do teste de contrato.
- O inventário de aplicativos não foi implementado nesta entrega corretiva.
