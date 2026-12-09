# Validação 1.0.561+561

- Base ZIP 559 confirmada; GitHub main 557; pasta Drive sem ZIP mais recente. Nenhuma alteração remota.
- Etapa 560: geometria independente do relógio e da grade, guardas de posicionamento sobre células ocupadas e widgets visíveis na HOME, exclusão de toques em overlays no roteamento da grade.
- Etapa 561: construção/renderização do relógio extraídas; editor de atalhos com margens de 8 dp e rolagem. Sem novos recursos.
- 574 testes estáticos do launcher aprovados; 9.072 verificações Kotlin puras de limites e invariância da grade aprovadas (tool/test_launcher_clock_layout_561.kt).
- Versionamento e consistência de release aprovados; verificação integral interrompida por timeout (25 s, código 124), sem falhas até a interrupção.
- Flutter e SDK Android indisponíveis: analyze, flutter test, compilação e validação física pendentes.
- A geometria inicial da HOME pode mudar ao atualizar porque a grade passa a ocupar toda a superfície. Nenhuma posição lógica foi apagada ou migrada. A proteção de sobreposição verifica as células e widgets atualmente visíveis; posições antigas restauradas, outros caminhos de edição e rolagem ainda precisam de validação. O relato foi demonstrado com o relógio; outros widgets precisam de teste separado.
- A redução da Activity não comprova redução de memória/desempenho.

## Medidas (linhas e bytes, antes → depois)
- LauncherActivity.kt: 3188 → 3155 linhas; 178572 → 176467 bytes.
- LauncherClockRenderer.kt: 0 → 97 linhas; 0 → 5296 bytes.
- LauncherClockPlacement.kt: 0 → 22 linhas; 0 → 937 bytes.
- LauncherClockPolicy.kt: 103 → 102 linhas; 6583 → 6496 bytes.
- LauncherClockSurface.kt: 124 → 124 linhas; 7242 → 7295 bytes.
- LauncherShortcutEditor.kt: 43 → 43 linhas; 2208 → 2313 bytes.
- LauncherSettingsUi.kt: 199 → 199 linhas; 12136 → 12156 bytes.

- 98 componentes Kotlin espelhados; 2342 arquivos no ZIP (incluindo esta validação), nenhum arquivo da base removido.
