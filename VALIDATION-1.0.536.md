# Validação 1.0.536+536 — 09/12/2026

- Base: ZIP 1.0.535+535 e pubspec da branch main do GitHub na mesma versão. Pasta Uai Sentinela encontrada no Drive sem ZIP de fonte.
- 521 testes estáticos do launcher aprovados (incluindo quatro novos contratos).
- 12 verificações Kotlin/JVM do histórico aprovadas: capacidade, sequência, esvaziamento, concorrência e representação.
- check_release_consistency.py e check_version_sync.py aprovados.
- verify_project.sh iniciado; excedeu o limite de execução local. Não há confirmação integral.
- Flutter SDK e Android SDK não disponíveis neste ambiente: flutter analyze, flutter test e compilação APK pendentes de CI. Não houve teste instrumentado no Moto G60.
- Política de abertura, gestos, menu e arraste mantida; a fase investiga, não confirma nem corrige a causa em execução. O histórico é volátil e não registra o nome do app. Informe separadamente o aplicativo e a superfície testada.
