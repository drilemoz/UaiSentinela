# Validação 1.0.522+522

Base: ZIP 1.0.521+521 local, GitHub main 1.0.519+519, pasta Drive consultada sem arquivos. Nenhum remoto modificado.

- 471 testes estáticos do launcher aprovados (incluindo quatro novos contratos; seis arquivos de contratos históricos atualizados para os novos comportamentos).
- 25 verificações Kotlin/JVM da política de atualização, economia, idade do cache e ícones meteorológicos aprovadas (`kotlinc ... LauncherWeatherPolicy.kt tool/test_launcher_weather_policy_522.kt`). Não é compilação de Android.
- `check_release_consistency.py`, `check_version_sync.py`, `check_latest_baseline.py` e `check_startup_news_420.py` aprovados.
- `tool/verify_project.sh` executado com limite de 20 segundos (código 124), sem falhas registradas na parte concluída. Não equivale a aprovação integral.
- Espelhos Kotlin ativo/gerador idênticos; SDK 36 e identidade preservados.
- Flutter/Dart/SDK Android indisponíveis: analyze, testes Flutter, build e homologação Moto G60 pendentes.

Testar no aparelho: pesquisa vazia mostra até oito últimos instalados, pesquisar por apelido, voltar e reabrir gaveta, abrir Play Store, esconder/mostrar pesquisa e clima, alternar modo desktop e páginas, tocar no relógio, perder internet, verificar cache e hora, abrir relógio/Mapas uma vez após atualização para habilitar provedor público, verificar atualização após 1h/2h e falhas após 10min. Não há GPS contínuo. O relógio usa o último cache quando a posição/consulta não está disponível. O cache pode referir-se a local anterior; conferir ao viajar. A leitura/renovação nativa não mede os bytes por módulo no relatório Dart. Não foram realizados testes reais de rede, renderização ou concorrência entre processos. Configurações opcionais da HOME não são incluídas no backup geral; restaurar launcher limpa as opções locais.
