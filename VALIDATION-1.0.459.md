# Validação — Uai Sentinela 1.0.459+459

- Base: ZIP UaiSentinela-v1.0.458-source.zip, pubspec 1.0.458+458; contrato local AL Sistemas 3.0.87. Não houve consulta remota de Drive/GitHub.
- `python -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 240 testes estáticos aprovados (inclui 3 novos testes de rede e ajuste de asserções de consentimento anteriores para quatro opções).
- `check_release_consistency.py`, `check_version_sync.py`, `check_latest_baseline.py`, `check_ci_contract.py`: aprovados.
- `timeout 25 bash tool/verify_project.sh`: código 124, limite de tempo; sem falhas reportadas nas etapas concluídas. Não equivale a aprovação integral.
- Flutter analyze/test, compilação APK e teste em aparelho/VPS/Atlas não executados; Flutter indisponível no ambiente.
- Sem alterações em manifestos, dependências e workflows. Cópias nativas de bootstrap e Android idênticas.
- Sinal Wi-Fi opcional; não lê sinal móvel. Banda informada pelo Android não é velocidade medida. Categoria básica continua com network unknown. Envio manual, sem histórico de rede. Relatório pendente permanece privado sem criptografia.
