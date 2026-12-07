# Integração progressiva da HOME com o Uai Sentinela — 1.0.441

## Inventário da base 440 e decisão de responsabilidade

| Área | Implementação HOME | Implementação geral existente | Decisão |
|---|---|---|---|
| Atualizações | LauncherUpdateCenter, LauncherUpdateClient, LauncherUpdatePolicy | GitHubUpdatesScreen, UaiSentinelaGitHubUpdateService, UaiSentinelaUpdateInstaller | 442: centralizar consulta, download e instalação mantendo as validações; não remover fallback antes de validar. |
| Aparência | LauncherAppearance, LauncherAppearanceDialog, LauncherDesign | AppearanceSettingsService, AppearanceSettingsScreen | 443: compartilhar tema e paleta; manter posições, dock, gestos e grade específicos. |
| Backup | LauncherBackup, LauncherBackupPolicy | StorageBackupScreen, BackupExportService e exportações existentes | 444: integrar interface e manifestos, preservar formatos antigos e autorizações. |
| Energia | LauncherEnergyReading, LauncherEnergyDialog | MeuCelularScreen, BatterySnapshot, EnergyHistory e ponte de leitura nativa | 445: compartilhar fonte de dados e histórico; manter resumo leve HOME. |
| Diagnóstico | LauncherDiagnostics, AppDiagnostics | ErrorCenterScreen, SystemHealthScreen, AutomaticDiagnosticsService e DiagnosticReportService | 446: compartilhar registros e exportação; manter diagnóstico específico HOME quando necessário. |
| Sincronização | LauncherSyncCenter, LauncherSyncPolicy | Não foi identificada tela geral equivalente ao centro AL Sistemas nesta auditoria | 447: disponibilizar a implementação existente globalmente; não duplicar identidade nem criar coleta remota implícita. |
| Mapas, viagens, câmeras, histórico e Meu celular | LauncherModuleRequest e atalhos | Telas Flutter existentes | Reusar, sem migração de tecnologia. |
| Relógio, dock, gaveta, widgets Android e gestos | LauncherActivity e auxiliares | Sem equivalente geral completo | Continuar nativos por responsabilidade de HOME. |

## Implementação 441

`SharedModule` e `sharedModuleScreen` definem sete destinos reutilizáveis. A rota Android usa a mesma fábrica para sete dos onze destinos permitidos; os quatro demais preservam as rotas existentes. Ajustes, Sobre e aviso de atualização utilizam a fábrica para suas entradas correspondentes. O menu Módulos do Sentinela acrescenta Tema e cores, Armazenamento e backup geral, Diagnóstico geral e Atualizações do Sentinela. O acesso aos recursos locais de HOME continua explícito. Nenhum recurso existente é removido ou substituído silenciosamente; esta fase centraliza destinos, não persistência, atividades, serviços ou motores Flutter. Não adiciona acesso a apps de terceiros, permissões, captura ou telemetria remota.

## Continuidade

442 atualizador; 443 tema; 444 backup; 445 energia; 446 diagnóstico; 447 AL Sistemas; 448 navegação; 449 remoção segura de redundâncias; 450 integração e validação física. Cada mudança deve partir da versão mais recente e testar os caminhos legados. Medir recarregamentos, RAM e recentes no aparelho antes de alterar afinidades ou manter um engine vivo. Não considerar a auditoria uma comprovação de estabilidade.

## Etapa 442

- Atualizador geral reutilizado pelo launcher, sem fluxo manual duplicado.
- Consulta compartilhada de releases com cache de 60 segundos e controle de concorrência.
- Verificação automática da HOME preservada, sem iniciar Flutter em segundo plano.

Os acessos da HOME, inclusive o atalho antigo `updates`, abrem a tela geral pelo catálogo permitido. A HOME consulta o GitHub sem iniciar Flutter; a consulta automática de ambos os lados reutiliza o mesmo corpo de resposta por 60 s, inclusive falhas, com serialização e atualização manual que ignora o cache (exceto solicitação concorrente). A seleção de releases permanece validada em Kotlin e Dart; download e instalação são acessíveis somente pela tela geral, mantendo confirmação e verificações de APK. A implementação de download nativa legada permanece no fonte, sem chamada na HOME, para revisão posterior. Não há migração de APKs já baixados pelo atualizador antigo; será preciso baixá-los novamente no atualizador geral. Sem mudança de SDK, dependências, permissões, engine ou afinidade.

## Etapa 443

- Tema geral e cor principal compartilhados entre a HOME e o Sentinela.
- Aparência geral acessível pelo menu da HOME, sem seletor de tema duplicado.
- Preferências gravadas em sequência com substituição atômica do arquivo.

A fonte única é o arquivo `appearance_settings.json` existente, escrito pelo serviço Flutter e lido pela HOME ao iniciar e retomar. O tema geral prevalece sobre escolhas antigas específicas do launcher; a chave legada permanece no backup, mas não afeta a renderização. O padrão sem arquivo é sistema/turquesa. O novo acesso Tema e cores gerais usa o catálogo existente. As quatro cores principais usam os mesmos tokens nativos e Flutter; os demais papéis Material, componentes Android e cores de segurança podem diferir. Dock, grade, papel de parede, relógio, gestos e widgets permanecem locais. A HOME poderá recriar sua Activity quando o tema ou a cor mudar, não a cada retorno sem mudanças. Sem novo serviço, canal, permissões, SDK ou dependências. A sincronização não exige iniciar Flutter para ler as preferências. Backup geral será tratado na etapa 444.
