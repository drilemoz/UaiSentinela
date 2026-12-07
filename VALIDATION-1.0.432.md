# Validação 1.0.432+432 — estabilização 1/6

## Base e escopo
Base explícita: ZIP UaiSentinela-v1.0.431-source.zip, pubspec 1.0.431+431. Único ZIP local de entrada. Busca no Drive principal sem resultados; GitHub não verificado. Não houve publicação, upload nem exclusão remota. Arquivos históricos preservados; SDK 36, minSdk 29, assinatura, dependências e workflow inalterados. Os espelhos Kotlin do bootstrap foram sincronizados.

## Achados da revisão estática

| Componente | Evidência / decisão |
|---|---|
| Manifesto e tarefas | HOME e LAUNCHER pertencem à Activity nativa singleTask, com afinidade própria; MainActivity Flutter singleTop tem afinidade distinta. Mantido; não é evidência de crash. |
| Voltar / RoleManager | 431 terminava quando a resolução não correspondia ao próprio componente, inclusive consulta nula e papel HOME concedido. 432 termina apenas prévia com papel explicitamente negado e outro componente HOME confirmado; uma instância que serviu como HOME não termina por Voltar. |
| API 31/32 | Referências de navegação preditiva API 33 estavam na classe principal. Isoladas em classe de uso condicionado ao SDK; risco de compatibilidade reduzido, sem prova de erro de verificação no Moto G60. |
| Ciclo de vida | Geração e cancelamento de carregamento existentes; flag ativa desabilitada mais cedo em pausa/destruição. Etapas e callbacks de ambas Activities registrados. Não força restart nem ignora exceção fatal. |
| Kotlin/Flutter | Ponte explícita de módulos e solicitação em memória com expiração mantidas. HOME não cria FlutterEngine; Flutter continua sendo aberto voluntariamente. Módulos/serviços compartilham o processo, logo crash de outro componente pode derrubar HOME. Isolamento em processos separado não implementado. |
| Memória e threads | Cache de ícones já limitado a 4 MiB, fila de 128 e referências fracas; catálogo em executor com geração. Amostras existentes de heap Java/nativo, PSS e RAM total/disponível, sem prometer redução medida. Pendentes medições e revisão de saturação/tempo de callbacks. |
| Widgets | AppWidgetHost com start/stop, journal local e um widget externo. Falhas tratadas em start/create/resize deixam evidência diagnóstica; ciclo de telemetria captura Exception e continua. Não elimina widgets nem reseta preferências. |
| Persistência | getInt de páginas e getBoolean do relógio podiam lançar ClassCastException em preferências de tipo inesperado. Fallback de leitura e diagnóstico sem limpar as preferências. Backup/restauração existente mantidos; atomicidade entre arquivos permanece pendente. |
| Gestos e pacotes | Fluxos existentes de CANCEL, drag local, seleção, geração da lista e invalidação preservados; operação de gesto e mudança de pacote registrada sem nomes dos apps. |
| Serviços | Serviço de monitoramento possui recuperação e receiver de boot; serviços de câmera, rádio e bateria mantidos. Não iniciamos novo serviço no launcher. Efeito do onTaskRemoved e pressão de memória precisa de teste em aparelho. |
| Atualizador | Consulta nativa assíncrona, intervalo de 60 s e download/instalação manuais mantidos. Falha de consulta agora registra classe/frames, sem mensagem ou URL. |
| Diagnóstico | Identidade da sessão estabelecida antes da inicialização de Activities; fatal inclui etapa e estado das Activities; gravador existente preserva handler do Android. Central lê histórico local, saída Android, amostra mais recente e até 40 eventos por sessão; exporta TXT com SAF e gravação em executor. Sem upload automático. |

O gravador mantém até três incidentes não reconhecidos, 60 amostras e 120 eventos por sessão. O TXT usa lista de campos permitidos, não inclui relatórios de transmissão, entrada do usuário, endereço, nomes de apps, credenciais ou mensagens de exceções. Trace contém classes e frames. A memória é do processo compartilhado e a última operação de uma morte abrupta sem exceção pode ser a última persistida, não necessariamente a última executada. O histórico de saídas depende dos registros disponibilizados pelo Android e das sessões recuperáveis. Eventos antigos não têm retroativamente os novos campos. Não é um logcat completo. 

## Testes executados
- 124 contratos estáticos do launcher: aprovados.
- 26 testes estáticos direcionados de diagnóstico/recuperação, espelhos e atualizador: aprovados.
- 24 combinações Kotlin/JVM para regra HOME: aprovadas, compilando LauncherHomePolicy.kt e LauncherHomePolicyTest.kt com kotlinc.
- Checagens de versão, baseline, catálogo de novidades, contrato CI e destinos de imports: aprovadas.
- tool/verify_project.sh: iniciado, interrompido pelo limite de 40 segundos (124), sem falhas no trecho executado; não equivale à aprovação integral.
- Sem Flutter/Dart/Android SDK ou dispositivo: flutter analyze, flutter test, Gradle/APK e testes instrumentados não executados.

## Regressão manual prioritária (Moto G60 / Android 12)
1. Instalar APK assinado sem desinstalar. Abrir ajustes do launcher > Sistema e diagnóstico > Diagnóstico do launcher padrão; verificar versão, papel, HOME resolvido.
2. Selecionar HOME padrão, pressionar Início e Voltar repetidamente; alternar gaveta e organização; abrir/fechar apps e módulo Flutter.
3. Bloquear/desbloquear, alternar orientação, reiniciar, repetir com widget externo e sem widget; instalar/desinstalar outro app; testar busca, pastas, dock, páginas, gestos e restauração.
4. Após qualquer fechamento, voltar ao launcher e exportar TXT. Anotar horário e ação observada. Se disponível, coletar adb logcat/exit-info em teste técnico. Distinguir saída normal, processo morto pelo SO, crash Java/nativo e ANR.
5. Medir PSS/heap/tempo de abertura e bateria com e sem Flutter/monitoramento. Testar recuperação de morte do processo pelo SO (não confundir com force-stop, que tem semântica diferente). Validar em Android 12, 13 e 16/API 36.

A causa real dos fechamentos relatados ainda não está demonstrada: não foram fornecidos logcat, stack trace ou relatório do aparelho. Não declarar estabilidade diária antes dos testes. Próxima etapa 433: ciclo de vida e recuperação; depois memória, fluidez, energia e regressão geral. A arquitetura nativa existente segue o princípio de separar HOME do app pesado; não foi feita comparação de desempenho com Nova Launcher ou auditoria externa do Launcher3 neste lote. A revisão cobriu componentes críticos e documentação de continuidade relevante, não todos os documentos históricos nem todos os serviços internos linha a linha.
