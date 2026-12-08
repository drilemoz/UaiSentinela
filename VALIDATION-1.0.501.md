# Validação 1.0.501+501

- Base local exclusiva: UaiSentinela-v1.0.500-source.zip (pubspec 1.0.500+500).
- 391 testes de contrato estático do launcher aprovados, incluindo quatro novos.
- 14 testes estáticos específicos do atualizador aprovados.
- 9 testes de inicialização aprovados.
- check_release_consistency, check_version_sync, check_latest_baseline e check_startup_news_420 concluídos com código 0.
- O verificador integral foi iniciado com limite de 18 segundos; a captura do processo atingiu o limite de 23 segundos. Não há aprovação integral. O runtime Python também emitiu avisos de inicialização alheios ao projeto.
- Dois contratos inicialmente falharam (expressão regular do novo teste e chamada antiga do verificador do APK); corrigidos. Cinco arquivos históricos de testes foram adaptados para verificar a nova implementação nativa em vez do transporte Dart.
- Sem Flutter, compilador Kotlin ou SDK Android neste ambiente: flutter analyze, flutter test, compilação Kotlin e APK não executados.
- O gerenciador de downloads pode aplicar suas próprias restrições. Limite de tamanho conferido durante a consulta e na validação final; sem fiscalização contínua pelo app fechado.
- Sem pausa manual e sem notificação própria de conclusão durante fechamento do processo. O APK pronto é reconhecido na próxima consulta. A retomada de bytes depende do Android/servidor; forçar parada pode interromper o download. O modo Wi-Fi é padrão para novas sessões sem trabalho registrado.
- Pendências de homologação no Moto G60: iniciar via Wi-Fi, deixar HOME ou abrir outro app, retomar tela, desligar Wi-Fi, alternar rede, cancelar, reiniciar aparelho, simular APK incompatível, validar SHA-256 e assinatura, abrir instalador, confirmar atualização mantendo dados, descartar arquivo. Revisar visual das categorias e busca. Nenhum resultado de tempo/consumo foi medido.
