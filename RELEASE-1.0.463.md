# Uai Sentinela 1.0.463

## 1.0.463+463 — Inventário autorizado de aplicativos

- Sexta categoria opcional, desmarcada por padrão. Após seleção explícita, a lista de aplicativos iniciáveis do perfil atual é apresentada, sem selecionar tudo. Escolha de 1 a 20 pacotes distintos; revisão de nome, pacote, versão e código antes do envio. Não inclui dados de uso, conteúdo ou histórico.
- Usa LauncherApps e PackageManager, sem nova permissão. O contrato `applications` contém consent, items e truncated=false (subconjunto escolhido, não inventário completo). Campos desconhecidos são nulos; falha de leitura cancela a amostra.
- Reenvio pendente requer os mesmos pacotes e categorias; reutiliza metadados originais e criptografia existente. Limite HTTP de relatório 32 KiB; demais rotas 2 KiB; armazenamento criptografado limitado a 64 KiB. Novo relatório sem inventário remove a amostra no servidor.
- Base local 1.0.462+462 e AL Sistemas 3.0.87; sem consulta remota, novas permissões, dependências ou workflow. Sincronização periódica e QR permanecem pendentes.

[Notas](RELEASE-1.0.463.md) · [Validação](VALIDATION-1.0.463.md)

