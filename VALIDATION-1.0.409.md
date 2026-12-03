# Validação 1.0.409+409

- Base: ZIP local 1.0.408+408 confirmado pelo pubspec; busca Drive sem resultados. Nenhum arquivo anterior removido.
- 30 testes estáticos direcionados aprovados (launcher 405–409, atualizador 404, guarda de versão, catálogo de novidades).
- 16 verificações da lógica de apresentação Kotlin executadas com kotlinc/JVM e aprovadas; não incluem Android Views.
- `tool/check_latest_baseline.py` e `tool/check_version_sync.py`: aprovados.
- `timeout 65 bash tool/verify_project.sh`: não concluído (status pendente).
- SDK 36 e minSdk 29, workflow e manifesto preservados; espelhos Kotlin sincronizados.
- Flutter/Android SDK indisponíveis: flutter analyze, flutter test, compilação Android e validação visual pendentes.
- Testar em aparelho: abrir pelo cartão e pelo menu com cartão oculto, atualizar manualmente, verificar dados ausentes e corrente negativa com USB conectado, fechar ao pausar, rotação e retomada. Sem leitura de geração solar nem capacidade presumida.
- Drive: busca sem resultados; retenção remota não realizada, nenhuma exclusão.
- ZIP verificado por CRC e comparação dos nomes com a base.
