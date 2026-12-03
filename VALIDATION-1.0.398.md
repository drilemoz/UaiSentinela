# Validação Uai Sentinela 1.0.398+398

## Executado

- 641 testes Python legados: 640 aprovados, 1 ignorado pelo próprio teste, 0 falhas. Os 3 novos testes estruturais também passaram (644 testes no total, 643 aprovados, 1 ignorado).
- 37 contratos Meu celular, 3 testes de distribuição com APKs sintéticos, 4 de assinatura e 5 do atualizador: aprovados.
- Sincronização de versão, base exclusiva, destinos locais de imports/parts, contrato CI e sintaxe Bash: aprovados.
- Comparação direta com o ZIP 397: 32 classes de mapa copiadas exatamente; os dois históricos preservam ordem e conteúdo de 359 e 273 registros. Alterou-se apenas o indicador de versão atual na antiga 397.
- Android, workflow, templates nativos, módulo Meu celular e arquivos do atualizador preservados byte a byte.

- `tool/verify_project.sh`: execução por etapas; os pontos que ainda liam os arquivos anteriores foram corrigidos e os contratos afetados, reexecutados com sucesso. O conjunto Python foi executado antes das últimas adaptações de checadores independentes. Não houve nova execução integral única após a última correção.

## Pendências

- Flutter/Dart e SDK Android indisponíveis neste ambiente: não executados `flutter analyze`, `flutter test`, build real ou testes em dispositivos. Verificação de assinatura real e instalação de APKs dependem do CI e do aparelho.
- Os modelos TFLite da base são placeholders; o fluxo existente de obtenção de modelos no CI não foi alterado.
- O arquivo de estado de mapas continua grande; este é o primeiro lote, sem alterações no ciclo de vida do estado e sem novas funcionalidades.
- Notas históricas e guias permanecem nos caminhos originais, com índice novo. A comparação remota foi deliberadamente omitida por exigência de base exclusiva.
- Integração online permanece adiada até a conclusão do AL Sistemas.
