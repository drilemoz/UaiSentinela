# Uai Sentinela 1.0.515+515

## 1.0.515+515 — Correção do build 66

- Corrigida a construção da condição climática opcional na central do relógio, eliminando o lint que bloqueou o build 66.
- Preservadas a previsão, a bateria, o AL Sistemas e as correções de gestos; análise rigorosa do Flutter mantida.

[Notas](RELEASE-1.0.515.md) · [Validação](VALIDATION-1.0.515.md)

Base: ZIP local 514 confirmado; GitHub main 514; Drive sem arquivos retornados. O build 66 parou em flutter analyze --fatal-infos --fatal-warnings: use_null_aware_elements em clock_dashboard_screen.dart:163. Substituído if (condition != null) condition pelo elemento ?condition (SDK Dart >=3.12). A lista continua omitindo a condição quando nula. Nenhuma alteração funcional adicional. Próxima etapa: integração de histórico, galeria e estatísticas.
