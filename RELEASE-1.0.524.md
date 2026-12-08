# Uai Sentinela 1.0.524+524

## 1.0.524+524 — Revisão final e estabilidade

- Preservação da posição da gaveta durante mudanças no catálogo e renomeação de aplicativos.
- Restauração do modo Últimos instalados após recriação da tela.
- Intervalo de nova tentativa meteorológica baseado em tempo monotônico e verificação da permissão antes de publicar o cache.
- Revisão final dos módulos, gestos, memória e contratos de integração; roteiro de homologação manual.

[Notas](RELEASE-1.0.524.md) · [Validação](VALIDATION-1.0.524.md)

Encerramento da série de integração de código, sem declarar homologação Android. A revisão mantém a arquitetura nativa e Flutter, sem novo serviço ou permissão. O intervalo de retry do clima permanece 10 minutos dentro da instância; mudanças no relógio não afetam esse intervalo. A checagem antes de publicar evita gravar uma resposta meteorológica se a permissão foi revogada durante a consulta. A recuperação de posição usa o aplicativo de referência. O usuário pode iniciar uma nova série após homologação.
