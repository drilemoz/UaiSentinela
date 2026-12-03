# Refatoração estrutural — lote 3 (1.0.400+400)

Base exclusiva: ZIP 1.0.399 entregue nesta conversa, identificado por pubspec. Não foi consultada nem alterada fonte remota. Nenhum log novo foi anexado; as correções do APK 8 da versão 399 foram preservadas.

## Estrutura

- `map_monitoring_screen.dart`: 7.925 → 7.646 linhas. Extraídos os três métodos de marcadores/polilinhas Google Maps (146 linhas) e a composição da câmera em tela cheia (145 linhas).
- `trip_planning_screen.dart`: 2.680 → 2.451 linhas. Extraídos três métodos de cobertura e cache de pontos próximos (118 linhas) e a construção do mapa de prévia (132 linhas).
- Os quatro parts usam extensões privadas na biblioteca original. O estado, os ciclos de vida, os callbacks de alteração de estado e o armazenamento continuam nas classes originais. Os oito métodos foram comparados com a base: os corpos mantêm-se, exceto pelas duas guardas documentadas abaixo.
- O leitor lógico de fontes para contratos históricos reintegra os blocos no ponto de origem, preservando testes que verificam ordem de métodos. Os testes que consultavam diretamente a tela dividida foram ajustados para ler essa visão, sem remover asserções.

## Correções preventivas

- `_routeMap`: verifica se há pelo menos dois pontos antes de calcular CameraFit e acessar primeiro/último ponto. Em caso contrário, exibe aviso de traçado insuficiente.
- `_previewCoverageMessage`: não afirma cobertura quando há menos de dois pontos. Não se trata de uma falha reproduzida no aparelho; são casos defensivos para entradas incompletas.

## Escopo e continuidade

Sem novas funcionalidades. Preservados workflow, assinatura, atualizador, SDK 36 e distribuição por arquitetura. Nenhum arquivo da base foi removido. Integração online continua adiada. A diminuição de linhas dos arquivos principais não equivale a ganho medido de desempenho. A próxima fase pode continuar separando painéis de navegação e planejador, após confirmar o build Flutter.
