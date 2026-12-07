# Uai Sentinela 1.0.442+442 — Atualizador compartilhado

- Atualizador geral reutilizado pelo launcher, sem fluxo manual duplicado.
- Consulta compartilhada de releases com cache de 60 segundos e controle de concorrência.
- Verificação automática da HOME preservada, sem iniciar Flutter em segundo plano.

Os acessos da HOME, inclusive o atalho antigo `updates`, abrem a tela geral pelo catálogo permitido. A HOME consulta o GitHub sem iniciar Flutter; a consulta automática de ambos os lados reutiliza o mesmo corpo de resposta por 60 s, inclusive falhas, com serialização e atualização manual que ignora o cache (exceto solicitação concorrente). A seleção de releases permanece validada em Kotlin e Dart; download e instalação são acessíveis somente pela tela geral, mantendo confirmação e verificações de APK. A implementação de download nativa legada permanece no fonte, sem chamada na HOME, para revisão posterior. Não há migração de APKs já baixados pelo atualizador antigo; será preciso baixá-los novamente no atualizador geral. Sem mudança de SDK, dependências, permissões, engine ou afinidade.
