# Validação 1.0.596+596

- Cinco novos contratos estáticos de mapas/câmeras aprovados. Bateria dirigida pós-alterações: 32 testes aprovados (inclui os cinco e regressões anteriores).
- `tool/verify_project.sh`: execução limitada a 70 s, código 124. Foram registrados 910 testes em 56 baterias, 909 aprovados e 1 pulado; nenhuma falha até a interrupção. Essa execução começou antes dos últimos ajustes de tokens visuais; não equivale à aprovação integral do ZIP final.
- Versionamento, consistência de release, baseline e contrato CI conferidos. Regras de Flutter analyze estrito preservadas.
- Flutter/Dart e Android SDK indisponíveis. Flutter analyze, Flutter test, compilação APK e teste físico não executados. Kotlin/JVM completo não reexecutado nesta entrega; código nativo intacto.
- Não foi confirmado o resultado do build remoto da 594; main foi conferido na versão 594.
- Inventário textual disponível em `docs/INVENTARIO-VISUAL-1.0.596.md`. Ainda falta revisão manual detalhada dos demais cartões/diálogos e validação física. Fila conservadora: 90% (9/10 etapas); etapa final iniciada, não certificada como concluída.
