# Uai Sentinela 1.0.536+536

## 1.0.536+536 — Diagnóstico de interações do launcher

- Diagnóstico de toques, menus, gestos e abertura de aplicativos no relatório TXT local.
- Registro limitado em memória, sem nomes de aplicativos ou coordenadas; início da separação da lógica de gestos.

[Notas](RELEASE-1.0.536.md) · [Validação](VALIDATION-1.0.536.md)

Etapa 1 de 10: observar e separar diagnóstico da lógica de decisão, sem modificar a política de lançamento, o menu ou o arraste.

Para reproduzir: tente abrir um aplicativo, retorne à HOME se necessário, acesse o diagnóstico do launcher e exporte o TXT. Registre separadamente o nome do app e se foi na gaveta, HOME, dock ou pasta. O histórico fica em memória até o fim do processo; não confirma a vida da Activity externa.
