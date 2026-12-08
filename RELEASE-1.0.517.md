# Uai Sentinela 1.0.517+517

## 1.0.517+517 — Integração AL Sistemas

- Widget opcional AL Sistemas mostra vínculo local, último envio confirmado e pendências.
- Leitura local em trabalhador existente, sem novas consultas remotas, serviços ou autorização de envio.
- Atualização ao voltar à HOME, ao fechar a central de sincronização e a cada minuto enquanto o widget está visível.
- Preservados relógio, atalhos e configurações anteriores; estado local não significa conexão autenticada ativa.

[Notas](RELEASE-1.0.517.md) · [Validação](VALIDATION-1.0.517.md)

Base: ZIP 516; GitHub main 515; Drive sem arquivos retornados. Ativação: Widgets e atalhos → Conteúdo → AL Sistemas → Salvar. O widget utiliza o mesmo resumo local do relógio, sem transmitir dados. A leitura de comprovantes ocorre no trabalhador já existente e resultados de uma configuração antiga são descartados. O envio periódico previamente autorizado não foi alterado. Próxima etapa: widgets e ajustes.
