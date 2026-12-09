# Validação 1.0.544+544 — 09/12/2026

- Base 542: ZIP local e GitHub main confirmados; pasta consultada no Drive sem ZIP. Nenhuma alteração remota.
- 537 testes estáticos do launcher aprovados. 17 verificações Kotlin/JVM de tolerância de gestos, rejeições e política de memória aprovadas. Os contratos afetados pela extração de LauncherFolderDialogs foram atualizados, preservando as verificações de comportamento.
- LauncherActivity: 3.599 → 3.502 linhas (-97); novo controlador de diálogos de pastas com 151 linhas. 81 arquivos Kotlin espelhados.
- check_release_consistency.py, check_version_sync.py e check_latest_baseline.py aprovados. verify_project.sh interrompido após 18 segundos (124), sem falha relatada no trecho executado.
- SDK Flutter e Android indisponíveis; analyze, flutter test, build e testes reais pendentes.
- Tolerância antes do pressionamento: 1,5 × slop nativo na HOME e dock, gaveta inalterada. Não converte movimento acima do limite em abertura; revalida identidade. Os três gestos de 538 rejeitados duraram mais de um segundo, então sua intenção não é comprovada.
- Remover da pasta não remove da HOME nem do dock. Pastas mantêm picker nativo e menu de organização; arraste livre dentro de pastas não foi implementado. O menu de membro usa o posicionamento de fallback após fechar a pasta.
- Seletores limitam apenas o cache de bitmaps a 2 MiB; não é limite do processo. Limpa resultados de pesquisa descartáveis quando a Activity para e em níveis pertinentes de pressão. Redução real de PSS ainda não medida.
