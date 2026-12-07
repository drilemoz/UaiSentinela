# Validação Uai Sentinela 1.0.441+441

Base: ZIP local 1.0.440, pubspec confirmado. GitHub main 1.0.440+440; busca no Drive em duas contas não retornou o projeto. Não houve upload nem alteração remota. Revisados AGENTS, release/validação anterior, rotas Kotlin/Dart, menu HOME, ajustes e entradas do atualizador, inventário dos serviços e telas correspondentes. Não foi realizada auditoria integral de todos os módulos.

## Executado
- 171 testes estáticos do launcher (quatro novos), todos aprovados.
- 27 testes complementares do atualizador, notícias de inicialização e central de APIs, todos aprovados.
- Kotlin/JVM: 69 verificações do novo teste LauncherModule441Test e 34 do teste LauncherModuleRequestTest atualizado, todas aprovadas. Apenas componentes Kotlin puros; não é compilação Android.
- check_release_consistency, check_version_sync, check_latest_baseline, check_ci_contract e check_import_targets aprovados.
- verify_project.sh executado, interrompido por limite de 15 s (124), sem falha reportada até a interrupção. Não equivale a aprovação integral.
- Flutter analyze, Flutter test (incluindo teste de rotas atualizado), build APK e testes físicos pendentes: SDK Flutter/Android indisponíveis. Workflow preservado.

## Escopo e validação manual
- Catálogo passa de 7 para 11 destinos Flutter. Sete telas possuem fábrica compartilhada; as demais rotas existentes são preservadas. Ajustes, Sobre e aviso de atualização usam as mesmas telas nas entradas correspondentes. Os novos destinos são entradas no menu de módulos, não novos IDs de atalhos persistidos.
- Os módulos nativos antigos não foram removidos; os dois atualizadores e backups ainda existem. Esta versão não unifica tema, armazenamento, serviços, atividades nem engine. A HOME não mantém o Flutter carregado por nova política. Não foi alterada a navegação de apps externos.
- No Moto G60, selecionar HOME padrão; entrar em Módulos do Sentinela e abrir Tema e cores, Armazenamento e backup geral, Diagnóstico geral e Atualizações do Sentinela. Confirmar retorno pela navegação normal, acesso às telas via ajustes, acesso a módulos antigos, ausência de abertura automática em modo monitor/transmissor e manutenção de atalhos/backup HOME. O download e instalação continuam sujeitos a autorização. Não é possível comprovar melhoria de recarregamento ou problema dos recentes sem teste físico.
