# Validação 1.0.524+524 — encerramento da série

Base local: ZIP 1.0.523+523 confirmado; GitHub main 1.0.519+519, pasta Drive consultada sem arquivos. Nenhuma alteração remota. SDK alvo/compile 36, minSdk 29, applicationId e assinatura/workflow preservados.

## Testes executados

- 480 testes estáticos do launcher aprovados, incluindo cinco novos contratos de regressão para catálogo, recriação, clima, espelhos e histórico de versões.
- 10 suites Kotlin/JVM aprovadas: 59.387 verificações numeradas (10.132 de estabilidade, 18.761 de organização e toque, 93 de módulos, 42 de solicitações, 14.224 de gestos, 173 de desempenho, 280 de memória, 15.657 de associação/recuperação e 25 de clima), além da suite de catálogo sem contador.
- Checadores de consistência do release, versão, baseline e inicialização aprovados.
- `tool/verify_project.sh`: executado com limite de 14 segundos, saída 124 por tempo excedido. Nenhuma falha reportada no trecho concluído; não é aprovação integral.
- Flutter, Dart e SDK Android não disponíveis no ambiente: analyze, flutter test, compilação APK e homologação real pendentes. Não foram realizadas medições reais de FPS, RAM, bateria ou rede.
- ZIP integral comparado à base; nenhum arquivo removido, CRC conferido e fontes Kotlin espelhadas idênticas.

## Roteiro de homologação no Moto G60 (Android 12)

1. Compilar pelo workflow Gerar APK, verificar assinatura, versão 524 e instalação sobre a 523 sem desinstalar.
2. Definir como HOME padrão, abrir e alternar apps e voltar à HOME repetidamente; confirmar que apps recentes continuam disponíveis e verificar diagnóstico de encerramentos.
3. Alternar pacotes de ícones, reaplicar e conferir diagnóstico, nitidez, personalizações e ícones de módulos na HOME, dock, pastas e gaveta.
4. Abrir gaveta horizontal, vertical e lista, ir a posição distante, instalar ou renomear um aplicativo; conferir recuperação pelo aplicativo de referência. Abrir pesquisa, girar a tela, fechar pesquisa e conferir posição anterior.
5. Testar clique, pressão longa, menu, arraste, cancelamento, páginas, dock, pastas, widgets internos e externos. Testar restauração apenas após backup e confirmar preservação dos dados do Sentinela.
6. Abrir pesquisa da HOME, conferir lista de recém-instalados, busca e Play Store; verificar relógio, cache do clima, nova tentativa, funcionamento offline e retorno da internet. Conferir permissão revogada e ausência de nova atualização nativa sem autorização. A previsão é da última localização consultada; não é rastreamento contínuo.
7. Abrir cada módulo integrado, confirmar navegação, retorno e deduplicação. Galeria/câmeras devem exigir seleção/conexão explícita quando abertas pelo launcher. Verificar Meu celular, viagens, mapas, histórico, estatísticas, configurações e AL Sistemas (vínculo local diferente de conexão autenticada).
8. Medir consumo de memória, latência e fluidez em condições iguais à versão 523 e registrar falhas/reprodução. Conferir intervalos de atualização e ausência de novas tarefas em segundo plano.

## Limitações

A série de implementação foi encerrada, não a homologação. A recuperação vertical usa linha/aplicativo de referência, não o deslocamento exato em pixels; se o app for removido, usa índice válido mais próximo. O retry meteorológico monotônico é local à instância, não persiste entre recriações ou reinícios. O sistema operacional pode encerrar processos quando necessário. Não houve alteração em servidores, permissões, chaves, endpoint ou protocolo do AL Sistemas.
