# Uai Sentinela 1.0.444+444 — Backup e restauração compartilhados

- Backup geral reúne perfil de monitoramento, aparência e organização da HOME.
- Importação e exportação JSON pela tela compartilhada, com suporte aos formatos legados.
- Validação antes de restaurar, reutilização do motor nativo e atualização da HOME ao retornar.

O formato geral `uaisentinela-settings`, esquema 2, contém `profile`, `appearance` e `launcher` (Android). Aceita o esquema 1 geral sem campo format e o esquema 1 `uaisentinela-launcher`. O menu HOME abre Armazenamento e backup do Sentinela. A interface antiga foi mantida no código para limpeza futura; o motor de validação e gravação é reaproveitado. A importação de arquivo usa SAF Android (2 MiB de limite geral e 256 KiB para HOME), confirmação explícita e validação de todos os blocos antes de escrever. O backup geral não inclui arquivos de mídia, papel de parede, IDs de widgets externos, chaves de APIs, userinfo RTSP ou chave de acesso remoto; os nomes dos apps, URLs e parâmetros de conexão (inclusive consultas potencialmente sensíveis) podem estar presentes. Não é um backup completo de todos os dados do aplicativo. A exportação externa cria também uma cópia local. A restauração de perfil propaga falhas de escrita; HOME tenta rollback das próprias seções. As três persistências não formam uma transação única: uma falha de E/S após a validação pode deixar restauração parcial e é sinalizada. A HOME é recriada uma vez ao retomar após a restauração. Sem dependências, permissões ou alterações de workflow.

Base: 1.0.443. Próxima etapa: 1.0.445 (energia e telemetria).
