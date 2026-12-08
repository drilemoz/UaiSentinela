# Validação 1.0.531+531

- 506 testes estáticos do launcher aprovados, incluindo quatro novos contratos para origem de toque, limpeza de estados, remoção idempotente e espelhamento.
- `tool/check_release_consistency.py` e `tool/check_version_sync.py`: aprovados.
- `tool/verify_project.sh`: execução parcial limitada a 22 segundos, código 124; etapas observadas sem falhas.
- Um contrato anterior foi atualizado para exigir o consumo de todos os eventos restantes de um gesto já encerrado, não somente cancelamentos.
- Flutter e Android SDK não disponíveis para validação de build neste ambiente. Testes instrumentados e confirmação dos gestos/retângulo no Moto G60 pendentes.
- Base local 530 confirmada no pubspec; GitHub retornou 529 e consulta da pasta Drive não retornou arquivos. Sem alteração no repositório ou Drive.
