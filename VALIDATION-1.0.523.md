# Validação 1.0.523+523

Base local confirmada: 1.0.522+522; GitHub main 1.0.519+519, pasta Drive consultada sem arquivos. Sem alterações remotas.

- 475 testes estáticos do launcher aprovados (`python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`).
- Kotlin JVM: 173 casos de desempenho (matriz de elegibilidade e orçamento), 280 casos da política anterior de memória aprovados.
- Checadores de consistência do release, versionamento, baseline e inicialização aprovados.
- `tool/verify_project.sh` executado com limite de 12 segundos, saída 124 por tempo excedido; trecho concluído sem falhas reportadas. Não equivale à aprovação integral.
- SDK Flutter/Android indisponível neste ambiente: analyze, flutter test, compilação APK e teste real no Moto G60 pendentes. Nenhuma medição real de RAM, FPS ou latência foi realizada.
- Comparação do ZIP com a base: nenhum arquivo original removido; espelhos Kotlin iguais; CRC conferido após empacotar.

## Homologação manual

Abrir e fechar a gaveta repetidamente; alternar pesquisa e HOME; verificar que a posição e o pacote de ícones são preservados. Exercitar diferentes tamanhos de ícones, mudar o pacote e abrir apps enquanto os ícones carregam. Medir PSS e latência em condições equivalentes à versão 522. Verificar alertas de memória, retorno ao launcher e previsão do tempo. O trabalho especulativo pode concluir uma decodificação já iniciada, mas a publicação obsoleta é descartada. O Android ainda pode encerrar processos em segundo plano.
