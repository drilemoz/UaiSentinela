# Uai Sentinela 1.0.456

## 1.0.456+456 — Relatório básico AL Sistemas

- Envio manual com confirmação explícita, sem telemetria ou tarefas automáticas.
- Relatório mínimo com seis campos, versão instalada e contadores zero (nenhuma transferência de conteúdo).
- Sequência persistente por vínculo e retry idêntico após falha; somente resposta autenticada aceita e correspondente confirma o envio. Conflito HTTP 409 preserva pendência.

Base local 1.0.455+455; contrato AL Sistemas 3.0.87 conferido. Nenhuma permissão, dependência ou workflow novo. Não foram consultados Drive/GitHub. Testes reais Android/VPS pendentes. O servidor remove extensões omitidas no novo relatório; nesta versão não há extensões compartilhadas. Esquecer vínculo limpa também a sequência local; revogar no painel permanece necessário.

[Notas](RELEASE-1.0.456.md) · [Validação](VALIDATION-1.0.456.md)

