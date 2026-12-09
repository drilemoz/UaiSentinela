# Validação 1.0.545+545 — 09/12/2026

- Base 544 confirmada pelo ZIP local e pubspec.yaml do GitHub main; pasta Uai Sentinela do Drive sem ZIP. Nenhuma alteração remota.
- 542 testes estáticos do launcher aprovados. 18.763 verificações Kotlin/JVM do teste LauncherWorkspace484Test aprovadas, incluindo soltura deslocada e slop não finito.
- LauncherActivity: 3.502 → 3.487 linhas (-15); novo componente LauncherPressedState. 82 arquivos Kotlin espelhados.
- Coordenadas de tela brutas agora passam pela mesma geometria usada no arraste, respeitando os limites visíveis locais e a posição na tela. Acessibilidade e proteção de abertura mantidas.
- HOME e dock conferem a posição lida de volta nas preferências após apply(); isso não garante gravação em disco. Testes reais após reiniciar continuam necessários. Arraste livre interno de pastas não implementado.
- Flutter/Android SDK indisponíveis; analyze, flutter test, APK e testes instrumentados ainda pendentes.

- Verificadores de versão, baseline e consistência aprovados. verify_project.sh iniciado e interrompido por limite de 15 s (124), sem falhas no trecho concluído.
