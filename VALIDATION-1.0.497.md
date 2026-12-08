# Validação 1.0.497+497

- Base exclusiva: ZIP local 1.0.496, confirmado no pubspec. Sem consulta remota.
- 378 contratos estáticos de launcher aprovados; atualizado o contrato histórico 412 de dois para três pontos de carregamento de ícones, exigindo miniatura limitada pela política de pastas.
- 17.842 verificações Kotlin/JVM da política de miniaturas, colunas, posições, proteção de snapshot e preservação de membros aprovadas; 25 verificações da política anterior também aprovadas.
- 9 testes de inicialização e verificadores de versão, release, baseline e novidades aprovados.
- Verificador integral interrompido pelo limite de 18 segundos, com 8 grupos OK e sem falha registrada antes da interrupção.
- Flutter/Android SDK indisponíveis. APK, renderização, acessibilidade, toque/arraste, contraste, desempenho e animação em aparelho não homologados.
- Pastas permanecem na faixa horizontal compartilhada da HOME. Miniaturas mostram os primeiros quatro atalhos salvos, com placeholders para indisponíveis; usam o carregador limitado existente. Grade interna de 2 a 4 colunas conforme largura estimada, busca local e opção de lista alfabética no menu Organizar. A ordenação é por escolha de posição, não arraste livre dentro da pasta. Entrada da grade com desvanecimento de 150 ms se animadores do Android habilitados; fechamento nativo, sem efeito personalizado. Limites anteriores de 12 pastas/24 membros mantidos. Não altera esquema de armazenamento, favoritos, dock ou backup.
- Sem novas dependências/permissões; workflow e integração AL Sistemas preservados. Espelhamento Kotlin e CRC do ZIP verificados no empacotamento.
