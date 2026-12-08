# Validação Uai Sentinela 1.0.487+487

Base exclusiva ZIP local 1.0.486+486, conferido no pubspec; AGENTS, README, CHANGELOG, ARCHITECTURE, release e validação anteriores consultados. Sem consulta remota por escopo.

## Implementação
- Coleção limitada a quatro registros ativos, IDs únicos, um único fluxo de adição pendente. Migração do estado anterior ativo ou pendente no mesmo arquivo AtomicFile, com schema 2 após a primeira alteração. Registro inválido/ilegível bloqueia alterações e limpeza de IDs órfãos para evitar exclusão indevida.
- Lista vertical rolável compartilhada pelas páginas da HOME, largura integral; cada widget tem gerenciador próprio, ordem acima/abaixo, altura conforme provedor, remoção confirmada. Cancelar vínculo/configuração afeta somente o pendente. Os widgets anteriores, relógio e atalhos internos são preservados.
- Um host Android existente, views identificadas por ID, callbacks de tamanho independentes, reaproveitamento em refresh sem alteração. A gaveta oculta o conjunto. IDs são locais do Android e não exportados para outros aparelhos, como antes. Não implementado posicionamento livre em células/páginas ou redimensionamento horizontal.
- Três contratos estáticos antigos adaptados à coleção (419, 428, 474), mantendo verificações de persistência, altura, seleção e ciclo de vida.

## Testes efetivos
- 348 testes estáticos do launcher (3 novos), 1.705 verificações Kotlin/JVM da política de coleção (migração, capacidade, duplicidade, cancelamento, remoção, ordem, altura e órfãos), 9 testes de inicialização; consistência, versão, baseline e novidades aprovados.
- Verificador integral: timeout 18 s, 10 grupos unittest aprovados, sem falha registrada até interrupção.
- Flutter/Dart e Android SDK não disponíveis; analyze, flutter test, compilação e homologação em aparelho pendentes.

## Homologação necessária
Atualizar sobre 1.0.486 com widget ativo e pendente; adicionar até quatro (inclusive instâncias do mesmo provedor), cancelar vinculação/configuração, mover, ajustar altura, remover somente um, alternar HOME/gaveta, trocar página, reiniciar processo, testar widget de altura fixa e provedor removido, confirmar comportamento da rolagem e legibilidade, verificar registro inválido sem apagar vínculos. Verificar consumo de memória em dispositivo real.
