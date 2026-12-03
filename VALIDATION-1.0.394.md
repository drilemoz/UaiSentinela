# Validação 1.0.394+394

Base: UaiSentinela-v1.0.393-source.zip (local). Nenhuma alteração publicada no GitHub.

- 27 testes Python de contratos estáticos (módulo Meu celular 390–394 e distribuição 389): aprovados.
- check_version_sync.py e check_release_consistency.py: aprovados.
- Manifest e templates nativos sincronizados; sem alteração nas permissões declaradas, assinatura ou workflow de distribuição.
- Testes antigos de ciclo de vida atualizados para representar o novo serviço nativo, mantendo verificações de consentimento, pausa e revogação.
- Sem SDK Flutter/Android neste ambiente: compilação Android, Flutter Analyze, verificador integral, teste HTTP real entre aparelhos, teste de tela apagada, consumo, revogação por notificação e perda de rede permanecem pendentes. Os testes estáticos não comprovam funcionamento em aparelho.
- Decisões: limite de duas horas por sessão (nova autorização para renovar); consulta remota somente na tela ativa, retomada ao voltar ao aplicativo; nenhum GPS e nenhum backend nesta entrega. O Android pode encerrar o serviço por restrições do sistema. A sessão não é restaurada após reinício ou encerramento do processo.
