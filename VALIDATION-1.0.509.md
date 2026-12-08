# Validação 1.0.509+509 — 08/12/2026

- Base confirmada pelo pubspec do ZIP local 508; GitHub main 505; pasta Drive consultada sem arquivos.
- `check_release_consistency.py`, `check_version_sync.py` e `check_latest_baseline.py`: aprovados.
- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 420 testes estáticos aprovados. O teste 415 acompanha a formatação delegada ao novo helper e continua verificando o texto de indisponibilidade.
- Kotlin/JVM: LauncherResourceReadingTest compilado e executado; 28 verificações aprovadas, incluindo valores ausentes, inválidos, extremos e arredondamento.
- `timeout 15s bash tool/verify_project.sh`: código 124; execução parcial sem falhas no trecho registrado. Não equivale à aprovação integral.
- SDK Flutter/Android indisponível: analyze, testes Flutter, compilação APK e interface no dispositivo pendentes.
- Teste manual: Widgets e atalhos > Conteúdo > Memória e armazenamento > Salvar; verificar percentuais, livre/total, atualização ao retornar à HOME e toque para Meu celular. Selecionar Tempo ligado e confirmar abertura de Saúde do sistema. Alternar modo desktop/gaveta e confirmar ausência de leituras próprias em segundo plano.
- A cadência de 30 segundos é mantida; a leitura no retorno pode utilizar a amostra compartilhada de até 2 segundos. O percentual é calculado a partir do disponível e total, não do PSS do aplicativo.
- Manifesto, permissões, serviços, workflow, package, assinatura e SDK 36 preservados. Nenhuma alteração remota.
