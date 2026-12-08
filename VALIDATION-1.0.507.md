# Validação 1.0.507+507

- Base confirmada: ZIP 1.0.506+506, GitHub main 1.0.505+505; pasta Drive consultada sem arquivos. Sem alteração remota.
- `python3 tool/check_release_consistency.py` e `python3 tool/check_version_sync.py`: aprovados.
- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 414 testes aprovados, incluindo quatro novos contratos estáticos.
- `tool/verify_project.sh`: executado parcialmente, interrompido pelo limite de tempo (124), sem falhas registradas no trecho verificado. Não equivale à aprovação integral.
- Criados testes Flutter para identidade dos 12 módulos e ciclo de vida das rotas (push, pop, remove, replace). Não executados: SDK Flutter/Dart e Android indisponíveis. Compilação, analyze, testes de widget e homologação no dispositivo pendentes.
- Decisão de segurança de estado: se o módulo estiver abaixo de outra tela, exibir aviso para retornar manualmente, sem pop automático. A navegação explícita das abas permanece como antes. Não há garantia de eliminação de todas as duplicidades por outros fluxos internos especializados.
- SDK 36, pacote, assinatura, serviços e ponte Kotlin preservados.
- ZIP final: todos os arquivos originais preservados, sem caches de execução; integridade verificada por CRC.
