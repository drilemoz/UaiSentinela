# Validação Uai Sentinela 1.0.494+494

Base exclusiva: ZIP local 1.0.493+493 (pubspec e CRC conferidos). AGENTS, README, ARCHITECTURE, CHANGELOG e release/validação anteriores consultados. Sem consulta ao Drive/repositório remoto, conforme escopo desta conversa.

## Implementação
- Preferência `drawerLoop`, padrão true, restaurada na seção DRAWER e incluída no backup. Paginação horizontal circular por gesto e setas, sem limite artificial de cinco páginas. Uma única página não alterna. Pesquisa mantém catálogo filtrado e contador real.
- Na grade vertical e lista, um novo gesto iniciado no limite (e ainda no mesmo limite no momento do reconhecimento) seleciona a extremidade oposta. Quando todos os itens cabem na tela, não há salto. Mantém o limiar e tempo de reconhecimento dos gestos existentes, cancela o toque normal antes de selecionar, evita tocar/arrastar atalhos e não interfere com exploração por toque. Não duplica itens, não é uma lista virtual interminável; não salta durante a mesma rolagem que chegou ao limite.
- `homeTransition`: independente de `drawerTransition`, padrão none. Fade 150 ms, slide horizontal direcional de 24 dp e zoom de 97% em 180 ms. O efeito de página horizontal da gaveta usa o estilo já configurado. Troca imediata da página; apenas a grade de destino anima, não a janela inteira, nem acompanha continuamente o dedo. Desativação de animações do Android respeitada. Sem animação em organização, arraste, edição de relógio ou HOME com widgets visíveis. Reset das transformações ao tocar, mudar layout ou sair. Backup e restauração por escopo preservados.
- Mantido o controle de rolagem circular preexistente da HOME, independente e desativado por padrão. Nenhuma alteração em permissões, dependências, integração AL Sistemas ou workflow.

## Testes executados
- 369 testes estáticos de launcher aprovados (3 novos); dois contratos históricos atualizados para a nova navegação e guarda de gestos.
- 54.004 verificações Kotlin/JVM de paginação (até 100 páginas), bordas verticais, movimento e backup aprovadas. O primeiro comando de compilação isolada omitiu LauncherNamePolicy e LauncherPagePolicy; incluídas as duas políticas no comando seguinte, compilação e execução concluídas com sucesso.
- 9 testes de inicialização aprovados; verificadores de versão, release, baseline e catálogo aprovados.
- Verificador integral iniciado, interrompido pelo limite de 18 segundos (124), 10 grupos unittest aprovados, sem falha observada até interrupção.
- Flutter, Dart e SDK Android indisponíveis. Não executados APK, Flutter analyze/test, gestos reais ou medição de desempenho. Homologar navegação nos três modos, busca com teclado, gesto nas extremidades, fast scroll, cancelamento de toques, transições e acessibilidade no dispositivo.
