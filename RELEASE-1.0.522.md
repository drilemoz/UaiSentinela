# Uai Sentinela 1.0.522+522

## 1.0.522+522 — Previsão e pesquisa na HOME

- Previsão na HOME a partir do cache meteorológico existente, com renovação em primeiro plano pela última localização consultada.
- Pesquisa na HOME com últimos aplicativos instalados e acesso à Play Store.
- Opções para ocultar previsão e pesquisa; preservação da posição da gaveta e dos ícones personalizados.
- Cache atualizado sem novo GPS ou serviço em segundo plano; acesso à central do relógio mantido.

[Notas](RELEASE-1.0.522.md) · [Validação](VALIDATION-1.0.522.md)

A HOME lê o cache versão 2 no diretório de suporte Android. Após abertura de Mapas/Relógio na nova versão com provedor público padrão sem chave, o serviço Dart habilita a renovação nativa da última coordenada consultada. Sem GPS novo; localização pode estar antiga, toque para atualizar. Renovação após uma hora (duas em economia), tentativa após dez minutos em erro; apenas HOME visível. A previsão mostra horário e indica cache após 45 min. Nenhuma consulta com provedor personalizado; cache ainda é lido. O cliente nativo replica o contrato de campos do provedor para não iniciar Flutter e ainda não contabiliza os bytes no relatório de uso por módulo. A gravação é atômica e evita substituir cache que mudou durante o pedido; não há lock compartilhado entre os dois clientes. Pesquisa usa a gaveta e mostra até oito pacotes pelo firstInstallTime, não histórico de uso. Play Store abre loja instalada. Extras locais não são incluídos no backup geral; reset os limpa. Restam 523 e 524.
