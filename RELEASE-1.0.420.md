# Uai Sentinela 1.0.420+420

- Correção da verificação preventiva da build 19 para a inicialização atual.
- Preservação da ordem de novidades e lembrete de permissões e do modo exclusivo.
- Testes antecipados do contrato de inicialização, incluindo mutações de regressão.

O log da build 19 (1.0.419+419) falhou na checagem legada da raiz `home: const DiagnosticRecoveryHost(child: _StartupGate())`. Desde 416, o StartupGate recebe `onReady: _enableModuleRequests`. O novo contrato verifica a raiz, a conclusão da inicialização e o primeiro quadro, a guarda de carregamento, o modo exclusivo e o callback de novidades em finally. O código Flutter de inicialização permanece inalterado. Nenhuma dependência, SDK, manifest ou workflow alterado. Páginas do launcher adiadas para a próxima entrega.
