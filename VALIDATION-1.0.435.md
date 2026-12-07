# Validação 1.0.435+435 — Arraste direto

Base: ZIP 1.0.434, pubspec 1.0.434+434. GitHub drilemoz/UaiSentinela main: pubspec 1.0.433+433. Busca por UaiSentinela nas duas contas Drive sem resultados. Nenhuma publicação, alteração ou exclusão remota.

## Executado
- 140 testes estáticos do launcher (6 novos), 20 casos Kotlin/JVM de geometria, troca, vagas e restauração (tool/kotlin_tests/Cell435Test.kt), 17 testes complementares de atualização, startup e consistência de release: aprovados.
- check_version_sync, check_release_consistency, check_latest_baseline e check_ci_contract: aprovados.
- verify_project.sh: timeout de 18 s, código 124, sem falha reportada até interrupção. Não é aprovação integral.
- Flutter analyze/test, compilação Android e testes instrumentados não executados: Flutter e Android SDK indisponíveis.

## Decisões e testes manuais pendentes
- Grade invisível existente (24 células por página), não posicionamento por pixel. Arraste direto limitado às células visíveis da página atual; transferências entre páginas, dock e pastas mantêm os fluxos anteriores. Não há rolagem automática durante o novo arraste.
- Soltar na origem abre ações; mover para vaga ou trocar com outra célula preserva a lista. Rejeita destinos fora da grade; permanece local, sem payload de componente. O menu anterior é mantido com TalkBack. Reduzido espaçamento vertical no desktop; sem migração de posições ou backup.
- No Moto G60: segurar e arrastar, soltar no mesmo lugar, trocar ícones, soltar em espaços e bordas, cancelar, pressionar HOME/Voltar, girar, bloquear, instalar/remover apps, abrir gaveta, conferir persistência após reinício, TalkBack, diferentes tamanhos e colunas, modo Organizar, dock e pastas. Validar se todos os 24 slots ficam visíveis na configuração usada; pode haver rolagem. Repetir teste do ChatGPT em recentes; causa ainda não confirmada.
- Próxima etapa: 1.0.436, relógio móvel, removível e redimensionável.
