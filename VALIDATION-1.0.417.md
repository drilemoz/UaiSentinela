# Validação — Uai Sentinela 1.0.417+417

Base: ZIP local 1.0.416+416; pubspec dos ZIPs 405–416 conferidos. GitHub main retornou 1.0.413+413, blob d594ebf3b01b0bcee631ace7a9eb6a636f769aa0. Busca Drive sem resultados; nenhuma alteração remota.

- 56 testes estáticos do launcher e 14 testes de atualização, versão e notícias passaram (70 no total).
- 20 verificações Kotlin/JVM executadas com sucesso (`LauncherSyncPolicyTest.kt`): rede desconhecida/offline/não validada/validada, UUID, descritor, limites e compatibilidade de atalhos.
- Verificadores de consistência de release, versão, baseline, notícias, imports e contrato CI aprovados; sintaxe shell verificada.
- `tool/verify_project.sh` executado com limite de 45 segundos, código 124; sem falha exibida até a interrupção. Não equivale à execução integral.
- Flutter e Android SDK indisponíveis: análise Dart, testes Flutter, compilação e testes Android pendentes.

## Teste em aparelho

Abrir Engrenagem → AL Sistemas; verificar que nenhum ID é criado até tocar Criar ID. Reabrir após reiniciar o app; ID deve persistir. Verificar modo avião, Wi-Fi sem internet e internet validada. Atualizar manualmente após trocar de rede. Confirmar que servidor permanece não configurado e sincronização desativada em todos os casos. Adicionar o atalho à faixa, respeitando limite de quatro. Sair da Activity e reabrir. Apagar dados somente em instalação de teste para confirmar nova identidade; não apagar dados reais.

A preparação é offline; não foi validado contrato do servidor nem implementada comunicação remota. Não há novas permissões ou dependências. A identidade aleatória não representa um aparelho físico e não é restaurada por backup.
