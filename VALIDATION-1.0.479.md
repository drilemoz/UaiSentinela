# Validação Uai Sentinela 1.0.479+479

Base exclusiva: ZIP local 1.0.478, pubspec conferido; AGENTS, README, ARCHITECTURE, CHANGELOG, release e validação anterior consultados. Sem consulta remota ou alteração de servidor.

## Grade da gaveta
- Evidência do usuário: 102 aplicativos, quatro colunas, seis linhas efetivas, cinco páginas; oito linhas selecionadas, ícones 48 dp e nomes 14 sp. A política anterior limitava a altura mínima por célula e recalculava capacidade a partir dela, sem compactar. A preferência 0 já significava automático; permanece compatível e aparece explicitamente.
- Nova política usa altura útil, espaçamento, tamanho de ícone, altura de linha de texto e toque mínimo de 48 dp. O modo manual tenta atingir o alvo, priorizando ícone configurado e duas linhas; se necessário limita o nome a uma linha e reduz o ícone até 32 dp. O modo automático calcula capacidade preservando ícone e duas linhas. Quando não couber, reduz quantidade efetiva; mantém as preferências originais. A grade mostra a capacidade efetiva ao abrir os ajustes pela gaveta.
- Simulação em dp equivalentes: 600 disponíveis, gap 4, ícone 48, linha 17, padding 2, alvo 8 -> 8 fileiras, ícone 48, 1 linha; 102 apps em 4 colunas -> 4 páginas. Não é medição do dispositivo real.
- Sete listas de ações antigas substituídas por componente compartilhado rolável, com símbolos, índices e callbacks preservados. Seletores com textos extensos ficam na vertical. PopupMenu ancorado continua nativo e tematizado, com alternativa compartilhada; diálogos externos do Android e interfaces especializadas fora do escopo não foram alterados.

## Verificações
- 322 testes estáticos do launcher aprovados (4 novos), sem mudanças em contratos antigos.
- 5.552 verificações Kotlin/JVM da geometria adaptativa (combinações de alturas, linhas, espaçamento e casos focados) aprovadas.
- Flutter/Dart e Android SDK indisponíveis; analyze, testes Flutter, compilação APK e teste em aparelho pendentes. Validar especialmente 7/8 linhas no Moto G60, fonte ampliada, rotação, teclado e nomes longos.

- Versionamento, base, catálogo de novidades e consistência aprovados. Verificador integral interrompido por limite de tempo; 25 grupos com OK registrados, sem falha registrada até a interrupção.
- 1934 arquivos da base inalterados, 29 modificados, 4 adicionados, nenhum removido. Workflow, manifesto, SDK, dependências, preferências e integração AL Sistemas preservados; User-Agent dos serviços de mapas atualizado apenas para a versão.
- Estimativa de implementação: 91%; diálogos personalizáveis do launcher migrados no escopo desta rodada, homologação visual pendente. Próxima etapa: desempenho e memória.
