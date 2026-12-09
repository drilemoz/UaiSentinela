# Regressão de hit-test 591

Dublês mínimos de API Android, apenas para Kotlin/JVM. Não são compilados no APK e não substituem teste instrumentado.

Na raiz do projeto:

```bash
kotlinc tool/kotlin_tests/grid_hit_591/*.kt tool/android/launcher_home/{LauncherGridHit,LauncherDropGeometry,LauncherDropPolicy,LauncherCellPolicy}.kt -include-runtime -d /tmp/gridhit591.jar
java -jar /tmp/gridhit591.jar
```

Usa o resolvedor e a geometria reais. Cobre 32 células, incluindo fileiras extremas com retângulos de visibilidade simulados como vazios, 9 pontos por célula, coordenadas externas, pasta, vazio, vínculo reciclado, aplicativo removido e fallback estrito. Não reproduz o ciclo de eventos nativo ou clipping real do Moto G60.
