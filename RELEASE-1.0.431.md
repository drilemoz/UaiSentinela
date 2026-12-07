# Uai Sentinela 1.0.431+431

- Exportação local da organização e das preferências do launcher em JSON.
- Importação com validação de formato e confirmação antes de substituir configurações.
- Preservação das credenciais, dos dados do Sentinela e dos vínculos de widgets externos.

Configurações do launcher > Backup e restauração. Exportação e importação pelo seletor de documentos Android. O arquivo contém apenas preferências permitidas: páginas, células, dock, pastas, nomes, aparência, relógio, widgets internos e gestos. Não inclui chaves, telemetria, fotos, papel de parede ou IDs de widgets externos. A restauração substitui essas preferências somente após validar e confirmar; os aplicativos não são instalados pelo backup. Atalhos indisponíveis permanecem armazenados. Se uma gravação falhar, tenta restaurar as preferências anteriores. Sem novas dependências ou permissões.
