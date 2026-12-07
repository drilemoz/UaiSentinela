# Validação Uai Sentinela 1.0.442+442

Base: ZIP local 1.0.441+441, pubspec confirmado. GitHub main retornou 1.0.440+440. Busca no Drive em duas contas não retornou resultados. Sem alterações remotas. Revisados AGENTS, README, release/validação 441, inventário de integração, fluxos de atualização Kotlin/Dart e testes de regressão.

## Executado

- 175 testes estáticos do launcher (4 novos): aprovados. Contratos antigos de navegação/atualização foram adaptados para a rota compartilhada, mantendo as verificações de segurança do cliente legado e do instalador.
- 15 verificações Kotlin/JVM em SharedReleaseQuery442Test: aprovadas. Cobrem TTL, atualização manual, falhas, recuperação e consultas concorrentes. Não compilam classes Android.
- 17 testes complementares (atualizador GitHub, novidades, consistência de versão): aprovados.
- check_version_sync, check_release_consistency, check_latest_baseline, check_ci_contract e check_import_targets: aprovados.
- verify_project.sh: executado, interrompido após 15 s (124), sem falhas reportadas até a interrupção. Não equivale à aprovação integral.
- Flutter analyze/test, compilação APK e testes no Android pendentes (SDKs ausentes). Workflow e dependências preservados.

## Escopo e pendências

- Um único caminho manual de consulta, download, cancelamento e instalação (GitHubUpdatesScreen / serviço Flutter). A HOME permanece com uma verificação automática nativa e aviso leve. O corpo bruto da consulta GitHub é compartilhado via canal existente, cacheado por 60 s para consultas automáticas; manual pode ignorar TTL, exceto quando outra consulta terminou depois de seu pedido. Falhas também são cacheadas nesse intervalo para evitar repetição em retomadas. O cache guarda até uma resposta limitada pelo teto existente de 4 MiB (bytes da resposta HTTP, não limite total de heap); é renovado sob demanda, não por temporizador. O cache é process-local, não persistente.
- As políticas de seleção Kotlin e Dart e os avisos automáticos específicos de cada interface permanecem distintos. O cliente de download e método de verificação de arquivo legado não são chamados pela HOME; foram preservados para revisão/remoção posterior, não constituem fallback ativo. APK anteriormente baixado pela HOME não é migrado para o cache do atualizador geral. Nenhuma exclusão de arquivos do usuário foi introduzida.
- A rota manual respeita onboarding e modo normal já aplicados a outros módulos. Não inicializa Flutter para verificação automática da HOME. Não altera afinidade ou ciclo de vida de outras aplicações. Não comprova correção do desaparecimento do ChatGPT nos recentes.

## Testes manuais pendentes

1. Com a HOME padrão, abrir Atualizações pelo menu, widget/atalho antigo e Módulos do Sentinela; confirmar a mesma tela que Sobre > Verificar atualizações e retorno à HOME.
2. Em modo normal, alternar rapidamente HOME/Sentinela e verificar se a consulta automática é reaproveitada; conferir nova tentativa manual em conexão restaurada. Verificar comportamento das restrições de modo/onboarding.
3. Com release compatível e assinada, confirmar que download e instalação exigem ação do usuário; cancelar/retomar por nova tentativa, abrir a tela novamente durante download e validar progresso. Conferir bloqueio de APK inválido/assinatura incompatível e preservação da instalação existente.
4. Verificar que não há inicialização Flutter apenas pela consulta automática HOME; medir RAM, bateria e recentes no Moto G60. Não foi possível executar estes testes neste ambiente.
