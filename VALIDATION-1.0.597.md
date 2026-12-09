# Validação 1.0.597+597

- 632 contratos do launcher aprovados na bateria dirigida após ajustes nativos.
- 28 testes dirigidos aprovados, incluindo 7 novos contratos de revisão e 9 do transmissor.
- Metadados, baseline, notas, importações locais e contrato CI aprovados.
- Primeira execução integral encontrou teste legado de título do transmissor; os 3 contratos foram corrigidos. Uma execução por trecho identificou o limite de 380 linhas no diagnóstico, corrigido. Segunda execução integral atingiu limite de 110 s (124), registrou 1059 testes, 1058 aprovados e 1 pulado, sem falha até interrupção; ajustes finais de formatação ocorreram durante a execução. O trecho posterior também apontou uma referência legada a AppBar no verificador 67, atualizada para exigir UaiSentinelaModuleHeader sem retirar a regra de ocultar o cabeçalho em tela cheia. Esse contrato isolado passou. O guard antigo do botão Monitorar exigia 38 dp; agora exige o token de toque de 48 dp, rótulo preservado, e o botão usa densidade padrão. Bateria dirigida de 16 testes após esse ajuste aprovada. Não declarar verificador integral aprovado.
- Flutter/Dart e Android SDK indisponíveis; flutter analyze/test, APK 597 e teste físico pendentes. Testes de fonte não substituem a execução Android. Não foi reexecutada a bateria Kotlin/JVM completa da 591 nesta entrega.
- Próxima ação: publicar pelo fluxo do usuário, confirmar build e validar Moto G60, especialmente toque longo, fonte, tema, rotação e fluxos reais de câmera/mapa.

