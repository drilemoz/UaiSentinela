# Validação Uai Sentinela 1.0.481+481

Base exclusiva: ZIP local 1.0.480. AGENTS, README, ARCHITECTURE, CHANGELOG e notas/validação anteriores consultados. Sem consulta remota ou alteração de servidor.

## Revisão e implementação
- A captura fornecida mostra cinco colunas, três fileiras ocupadas e dock inferior, com margens laterais visíveis. O modo desktop usa 4 dp de margem lateral, em vez de 12/16 dp; respeita insets e mantém margens anteriores na gaveta e no painel. A grade automática pode mudar o número de colunas; as posições lógicas persistidas não são regravadas por essa mudança.
- Editor de relógio apresenta uma prévia esquemática baseada no tamanho medido da área de trabalho. A região da grade é ilustrada; não é captura da HOME, nem reproduz o papel de parede ou os ícones. A hora e data são lidas na abertura do editor. Movimento de um dedo e pinça de dois dedos na prévia sincronizam os controles; estes também atualizam a prévia. O gesto não altera a HOME normal. As preferências são gravadas apenas ao salvar; cancelar preserva os valores anteriores.
- Intervalo do relógio de 32 a 112 sp (antes 88 sp); o Android pode reduzir o tamanho efetivo por falta de espaço. Em largura totalmente ocupada não há deslocamento horizontal possível. A validação de backup usa o mesmo limite; versões antigas podem rejeitar backups com tamanho acima de 88 sp.
- Preservadas as rotas existentes, lógica da grade adaptativa da gaveta, ciclo de vida da 1.0.480, integração AL Sistemas, permissões, SDK 36, dependências e workflow. Sem novas permissões.

## Testes efetivos
- 330 testes estáticos do launcher aprovados (4 novos). Um contrato anterior foi inicialmente afetado pela ordem das chamadas de renderMode; a ordem foi preservada, sem mudar o teste antigo. A última revisão dos controles deslizantes foi seguida de nova execução dos 330 testes estáticos.
- 3.383 verificações Kotlin/JVM novas: margens por modo, escala válida/inválida, posição e limites da área reservada, ausência de sobreposição geométrica. Mais 499 verificações da suíte do relógio/backup, atualizada para o novo limite (3.882 no total).
- Checagens de versão, consistência e novidades aprovadas.
- Verificador integral executado antes do último refinamento dos sliders, interrompido aos 65 segundos (código 124): 52 grupos OK, nenhuma falha registrada até a interrupção. Não equivale à aprovação integral.
- Flutter/Dart e Android SDK não disponíveis. Não houve compilação de APK, Flutter Analyze/test, teste de gesto real, medição de RAM/fluidez, captura de interface após implementação nem homologação em aparelho.

## Roteiro de homologação em aparelho
1. Compilar com workflow existente e instalar atualização sobre 1.0.480; conferir atalhos, pastas, widgets, nomes e dock.
2. Conferir HOME em orientação vertical/horizontal, margens com barras de sistema, fontes ampliadas, grade manual/automática; abrir e fechar gaveta, testar 7/8 linhas, pesquisar e alternar páginas.
3. Abrir o relógio, editar posição por sliders e arraste, usar pinça, confirmar tamanho acima de 88 quando couber, cancelar e salvar; conferir página inicial, rotação, backup e restauração.
4. Selecionar launcher padrão, alternar aplicativos, voltar à HOME, testar pressão de memória e observar travamentos/latência.
5. Verificar diálogos, tema claro/escuro, acessibilidade e integração AL Sistemas com dispositivo autorizado, sem modificar protocolo.

Conclusão: rodada de implementação visual e otimização encerrada no escopo planejado; estabilização final depende da compilação e homologação em aparelho. Nenhuma garantia de desempenho real ou de execução permanente do processo.
