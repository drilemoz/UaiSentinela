# Refatoração estrutural — lote 2 (1.0.399+399)

Base exclusiva: ZIP 1.0.398 entregue na conversa. O log `UaiSentinela-Android-APK-8-logs.zip` foi analisado. A etapa de análise estática retornou código 1 em sete apontamentos informativos, antes dos testes Flutter e da geração do APK.

## Correção do APK 8

- `battery_snapshot.dart`: chaves no retorno de validação das coordenadas e precisão.
- `remote_battery_screen.dart`: chaves nos quatro ramos de histerese de bateria/temperatura e na guarda de atualização do estado após falha de rede.
- `remote_energy_history.dart`: dois parâmetros descartados `_` em vez de `__` (wildcards do Dart 3.12). A fila de gravações e o tratamento de erro são mantidos.
- O gate `flutter analyze --fatal-infos --fatal-warnings` permanece intacto.

## Separação de responsabilidades

- `map_monitoring_screen.dart`: 8.683 → 7.925 linhas; 13 métodos de telemetria, clima, GPS, altitude, velocidade e bússola foram movidos para `map_monitoring_screen_telemetry_widgets.dart` (762 linhas). Uma extensão privada na mesma biblioteca mantém acesso aos campos existentes, sem introduzir estado, serviços, ou alterar o ciclo de vida.
- `monitor_screen_components.dart`: 1.490 → 689 linhas; ações e widgets de apoio (415 linhas) e dashboard (387 linhas) foram extraídos em dois parts privados. As 23 classes do conjunto mantêm as declarações e corpos, comparados com o ZIP de origem.
- Os verificadores históricos que consultam os arquivos divididos usam uma visão lógica concatenada. Não foram desativados contratos. Dois novos testes cobrem os apontamentos do APK 8 e a estrutura dos novos parts.
- A nova versão aparece no início das duas listas históricas; o registro 398 foi mantido, com a marca de versão corrente desativada. README, changelog, arquitetura, release, índice e metadados sincronizados.

## Limites

Nenhuma funcionalidade foi adicionada. Workflow Android, assinatura, SDK 36, dependências, APKs por ABI e atualizador permanecem inalterados. Integração online continua adiada. Não houve alteração de armazenamento, protocolo LAN ou de limites dos alertas. A redução de linhas nos arquivos principais não implica redução equivalente no tamanho total ou em consumo de memória. A próxima etapa poderá continuar a dividir o estado do mapa e o planejamento de viagens, após verificar a compilação desta versão.
