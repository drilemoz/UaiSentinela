# Validação Uai Sentinela 1.0.397+397

## Executado
- `python tool/check_version_sync.py`: aprovado.
- `python -m unittest discover -s tool -p 'test_meu_celular_39*.py'`: 37 contratos estáticos aprovados.
- `python tool/test_apk_distribution_389.py`: 3 testes aprovados, com APKs sintéticos.
- `python tool/test_signing_modes_388.py`: 4 testes aprovados.
- Compilação JVM e execução de `BatteryAlertPolicyTest.kt` com `kotlinc`: 13 verificações aprovadas.
- ZIP completo comparado com base 1.0.394, sem remoção de arquivos originais, e CRC verificado.

## Pendências e decisões
- SDK Flutter/Android indisponível: não houve `flutter analyze`, testes Dart, build APK real ou testes em dispositivos físicos. GitHub não foi alterado.
- Localização compartilhada pontual, manual e temporária; não há rastreamento contínuo nem GPS armazenado. Revogação impede consultas futuras, não apaga uma posição já recebida.
- Mapas exigem pacote MBTiles previamente baixado/selecionado; sem fallback de rede.
- Monitoramento local e testes nativos usam o mesmo serviço. Android pode suspender CPU e atrasar coleta e conclusão; não há wake lock adicional nem agendamento exato. Lacunas longas excluídas das médias ponderadas.
- Consulta remota e alertas remotos visuais continuam dependentes da tela ativa. O aparelho que compartilha pode apagar a tela. Reconexão só para sessão vigente, sem armazenamento de chave nem reinício automático.
- Histórico remoto opt-in, limitado a 500 leituras; apelidos são locais à sessão, e só persistem como rótulo de registros salvos. Sem cadastro permanente de aparelhos.
- Limites de alerta iniciais 15% e 45°C, configuráveis de 5–40% e 35–60°C. Alertas remotos visuais; não há notificação remota em segundo plano.
- Exportações CSV/JSON por seletor Android, arquivos temporários de cache (até 10); seleção explícita pelo usuário. Não há upload automático.
- Sincronização online, servidor, autenticação central e rastreamento contínuo deliberadamente adiados até a conclusão do AL Sistemas.
