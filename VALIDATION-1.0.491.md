# Validação Uai Sentinela 1.0.491+491

Base exclusiva ZIP local 1.0.490+490, conferido no pubspec. AGENTS, README, CHANGELOG, ARCHITECTURE, release e validação anteriores consultados. Sem consulta remota por escopo.

## Implementação
- Cinco fontes nativas (fina, normal, negrito, serifada, monoespaçada), seis opções de cor incluindo automática, formato sistema/12h/24h, segundos opcionais, data completa/abreviada/numérica/oculta. Preserva o TextClock nativo; segundos usam o mecanismo do Android, não um novo serviço.
- Editor de aparência com prévia de estilo e hora atual, alterações em rascunho, Salvar/Cancelar, restaurar aparência independentemente de posição, tamanho e visibilidade. A prévia usa o fundo do tema, não o papel de parede; atualização agendada apenas enquanto mostrada, removida ao desligar a view. As cores personalizadas aplicam sombra de contraste, sem garantia de contraste para todo papel de parede. Textos longos podem ser reduzidos pelo autosize existente.
- Ocultar data reduz a altura solicitada em 28dp, sujeita à geometria medida. O editor de posição e tamanho utiliza o estilo salvo; o modo de edição direta e suas preferências de geometria permanecem. Preferências de estilo independentes no launcher_names, valores normalizados e incluídos na lista de chaves de backup, sem alteração de esquema. Não altera o relógio do painel de monitoramento.
- Sem mudança em integração AL Sistemas, permissões, dependências, SDK 36 ou workflow.

## Testes efetivos
- 360 testes estáticos do launcher (3 novos), aprovados novamente após ajuste de atualização da prévia.
- 3.800 verificações Kotlin/JVM de estilo, padrões de hora, backup e altura; 3.383 verificações de regressão de escala e geometria (LauncherClock481Test), aprovadas. A primeira compilação isolada do teste novo falhou por omitir LauncherWallpaperPolicy e LauncherPagePolicy no comando; ambas adicionadas, recompilação e execução aprovadas.
- Consistência, versão, baseline e contrato de inicialização aprovados. Verificador integral interrompido por timeout de 25 s, dez grupos unittest aprovados, sem falhas registradas até a interrupção.
- Flutter, Dart e Android SDK indisponíveis. Analyze, Flutter test, build APK e testes de interface em aparelho pendentes. Os testes Kotlin/JVM não executam TextClock ou eventos Android. Homologar relógio com segundos, hora do sistema, AM/PM, fontes, cores, data oculta, edição direta, rotação, restauração e bateria.
