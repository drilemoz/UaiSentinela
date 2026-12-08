# Validação 1.0.505+505

- Base: ZIP local 1.0.504, maior versão local confirmada; Drive e GitHub não consultados nesta rodada.
- Evidência visual: capturas 11380/11381, primeira página com oito linhas compactadas no topo, página seguinte com oito linhas distribuídas pela altura. Campo de pesquisa não aparece nas duas capturas. Causa provável identificada por inspeção, não reproduzida em dispositivo.
- 407 contratos estáticos do launcher aprovados (quatro novos sobre recálculo antes do desenho, mudança de dimensões/modos, filtro e espelhamento).
- 5.552 verificações Kotlin/JVM de LauncherGridPolicy e geometria adaptativa aprovadas. Não equivalem à compilação da Activity Android.
- Verificadores de consistência da release, versão, novidades e base aprovados. `tool/verify_project.sh` executado por 30 segundos e interrompido por timeout (124), sem falha registrada no trecho executado.
- SDK Flutter/Android indisponíveis; analyze, testes Flutter, compilação APK e confirmação visual no Moto G60 pendentes.
- Teste manual: abrir a gaveta desde HOME, conferir oito linhas uniformemente distribuídas (como a página com Gmail), avançar/voltar, fechar/reabrir, abrir/fechar pesquisa com teclado, girar a tela e testar gavetas vertical/lista. Conferir última página incompleta, tamanho de ícones, nomes e atalhos dos módulos.
- Sem alterações remotas. Preservados todos os arquivos da base, identidade, assinatura/configuração de build e workflow; código Kotlin ativo sincronizado com bootstrap.
