# Validação 1.0.434+434 — Dock transparente

Base local: UaiSentinela-v1.0.433-source.zip, pubspec 1.0.433+433. Consulta por UaiSentinela nas duas contas Drive retornou zero resultados; versão remota do GitHub não confirmada. Nenhuma publicação ou exclusão remota.

## Testes executados
- 134 testes estáticos do launcher aprovados (5 novos, um contrato anterior atualizado para a variável local `stored` sem alterar a condição de capacidade).
- 22 verificações Kotlin/JVM executadas com kotlinc e java, cobrindo 0–4 atalhos, ordem reversa e entrada acima da capacidade.
- 17 testes complementares (atualizador, novidades de startup e consistência de release) aprovados.
- check_version_sync, check_release_consistency, check_latest_baseline e check_ci_contract aprovados.
- verify_project.sh executado com limite de 16 segundos; código 124 (timeout), sem falhas reportadas antes da interrupção. Não constitui aprovação integral.
- Flutter analyze/test, compilação Android e testes no aparelho não executados: SDKs indisponíveis.

## Decisões e regressão manual
- Cinco posições visuais iguais, quatro atalhos persistidos na ordem existente, gaveta fixa na posição central. Posições vazias são reservadas, não se apagam atalhos indisponíveis. O arraste no centro é rejeitado.
- Migração de aparência aplicada uma única vez, tornando transparente inclusive o dock anteriormente configurado com fundo; o usuário pode reativar a opção. Backup preserva o formato existente.
- Verificar no Moto G60: atualização sobre 1.0.433, dock com zero a quatro atalhos, clique e gesto da gaveta, rótulos e tamanhos de ícone, dock oculto, modo organizar, arraste para o dock, ordem, backup/restauração, modo painel, rotação, tela dividida e TalkBack. Medir espaçamentos e legibilidade.
- Repetir o teste do ChatGPT em recentes; nenhuma nova mudança de gerenciamento de tarefas e nenhuma confirmação de correção deste problema. Preservadas as proteções das versões 432 e 433.

Próxima etapa: 1.0.435, movimentação dos ícones na área de trabalho e espaçamentos.
