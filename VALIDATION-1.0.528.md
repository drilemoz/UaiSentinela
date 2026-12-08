# Validação 1.0.528+528

- Base: ZIP integral local 1.0.527+527.
- 495 testes estáticos de launcher aprovados, incluindo quatro novos contratos para menu, ocultação, remoção, reconhecimento de toque e espelhos Kotlin.
- Verificadores de versão, consistência de release e inicialização aprovados.
- Verificador integral `tool/verify_project.sh`: limite de 15 segundos (código 124), sem falha nas etapas concluídas. Não constitui aprovação integral.
- SDK Flutter e ambiente Android de compilação indisponíveis; APK, análise Flutter e teste de toque real no Moto G60 pendentes.
- Lista de ocultação local incluída na restauração dos padrões, mas não incluída no esquema antigo de backup. A ocultação não é mecanismo de segurança; os apps continuam instalados e acessíveis pelo Android.
- A barra antiga observada na captura não coincide com os dois espelhos Kotlin da versão 527. Conferir a versão do APK instalada e o resultado de compilação; não foi possível reproduzir o defeito no aparelho.
