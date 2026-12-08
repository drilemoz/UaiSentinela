# Validação 1.0.498+498

- Base exclusiva: ZIP local 1.0.497 confirmado em pubspec; sem consulta remota.
- 381 testes estáticos de launcher aprovados, incluindo três novos contratos; quatro arquivos de testes históricos atualizados para os nomes e a política atuais (412, 426, 439 e 451).
- 1.218 verificações Kotlin/JVM da cadência de catálogo e bateria, limites de fila/ociosidade; regressões 280 memória, 300 agendamento e 859 desempenho/paginação (1.439 no total). Estes testes não executam o carregador Android real.
- 9 testes de inicialização e verificadores de release, versão, baseline e novidades aprovados.
- Verificador integral interrompido após 18 segundos (código 124), dez grupos OK, sem falha registrada antes da interrupção.
- Flutter, Dart e Android SDK indisponíveis. Analyze/test/build e perfil de CPU/RAM/bateria no aparelho permanecem pendentes; não há economia percentual medida.
- Fila de ícones continua limitada a 128; remove requisições obsoletas no rebind, cancela tokens de células vazias, evita publicação de resultados antigos e encerra thread ociosa após 15 s. Trabalho em execução pode terminar e preencher cache válido; política anterior de descarte de tarefa mais antiga sob saturação mantida. Cache raster e bitmaps exibidos não são reciclados. Pacotes individuais liberados no stop pelo worker; pacote global liberado também em aparelhos marcados low-RAM. Miniaturas das pastas recarregadas junto do dock no resume.
- Catálogo consultado no retorno conforme TTL de 5 min quando receptor de eventos registrado; 1 min sem registro. Eventos continuam invalidando imediatamente, mas notificações de pacote eventualmente perdidas podem atrasar a atualização até o TTL e próximo retorno. Não é uma consulta periódica em segundo plano. Bateria do painel do launcher usa cadência de 15 s; botão manual continua imediato. Integração AL Sistemas e monitoramento autorizado não foram alterados.
- Sem novas permissões, dependências ou mudanças de workflow. SDK 36 preservado. Integridade CRC e espelhamento verificados no empacotamento.
