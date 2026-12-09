# Validação 1.0.542+542 — 09/12/2026

- Base ZIP 540 verificada; GitHub main 538; Drive consultado sem ZIP. Nenhuma alteração remota.
- 533 testes estáticos do launcher aprovados e 22 verificações Kotlin/JVM de política de destino e ordenação aprovadas. Contratos antigos atualizados para os fluxos diretos e testes novos para root, dock, diagnóstico e espelhos.
- Componentes LauncherDropPolicy e LauncherDropGeometry isolam regras e conversão de coordenadas; Activity 3524 → 3599 linhas.
- Sem Flutter/Android SDK: analyze, flutter test, build e testes físicos pendentes.
- Arraste entre superfícies preserva origem; HOME desktop limitada a células visíveis e válidas; dock continua lista compacta; pastas mantêm modo de organização anterior.
- check_release_consistency.py, check_version_sync.py e check_latest_baseline.py aprovados. verify_project.sh interrompido após 15 s (124), sem falha relatada até a interrupção.
- Confirmar no aparelho: toque e pressão do dock, arraste da gaveta para HOME/dock, troca de duas células, rejeição de novo atalho em célula ocupada, cancelamento e persistência após reiniciar. Não são resultados de instrumentação Android.
