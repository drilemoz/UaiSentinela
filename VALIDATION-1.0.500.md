# Validação 1.0.500+500

- Base exclusiva: UaiSentinela-v1.0.499-source.zip; vídeo do Drive lido e quadros examinados.
- 387 testes de contrato estático do launcher aprovados.
- 9 testes de inicialização aprovados.
- check_release_consistency, check_version_sync, check_latest_baseline e check_startup_news_420 aprovados.
- tool/verify_project.sh executado com limite de 18 s: código 124, um grupo aprovado antes do limite; inicialização do runtime Python apresentou mensagens alheias ao projeto. Não é aprovação integral.
- Teste JVM novo e dois testes JVM de memória adaptados, não executados: compilador Kotlin, Flutter e Android SDK indisponíveis neste ambiente.
- Três contratos históricos alterados para retirar exigência de barra de paginação na gaveta; um contrato adaptado para fallback de ícones com recuperação do ícone do pacote. HOME mantém indicador.
- Pendência: validar no Moto G60 abertura fria e quente, pesquisa, teclado, rolagem circular, pacotes de ícones, memória/consumo, TalkBack e compilação pelo workflow. Não há medição de latência após alterações.
- Revisão geral das configurações adiada por prioridade aos problemas relatados.
