# Uai Sentinela 1.0.482+482

## 1.0.482+482 — Margens personalizáveis da HOME

- Margens laterais e verticais da área de trabalho configuráveis de 0 a 24 dp, com opção Automático.
- A grade, o relógio e o dock respeitam as margens e as áreas reservadas pelo Android.
- Preferências preservadas no backup e na restauração exclusiva da HOME.
- Base exclusiva 1.0.481; gaveta, integração, SDK 36, dependências e workflow preservados.

[Notas](RELEASE-1.0.482.md) · [Validação](VALIDATION-1.0.482.md)

Automático mantém 4 dp laterais e 6/10 dp verticais conforme estilo. Margens simétricas, aplicadas somente no modo desktop, incluindo dock e relógio. 0 dp não remove insets do Android. Backups antigos sem as chaves usam Automático; versões anteriores podem rejeitar backups novos com essas chaves.
