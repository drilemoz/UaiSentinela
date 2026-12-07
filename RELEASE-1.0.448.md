# Uai Sentinela 1.0.448+448 — Correção APK 31 e AL Sistemas compartilhado

- Corrige unnecessary_underscores da análise estática do APK 31 sem relaxar o workflow.
- AL Sistemas usa o mesmo painel nativo nas configurações gerais e na HOME, com identidade local preservada.
- Endereço HTTPS do servidor salvo localmente, sem transmissão ou autenticação automática.

O log do APK 31 registra `unnecessary_underscores` em `lib/services/appearance_settings_service.dart:130:77`. Substituído o parâmetro ignorado `StackTrace __` por `StackTrace _`, conforme a regra de wildcards do SDK Dart. A serialização e o tratamento de erro continuam inalterados. Não foi alterado o comando `flutter analyze --fatal-infos --fatal-warnings`.

O painel `LauncherSyncCenter` existente é aberto também por Configurações → AL Sistemas através do canal nativo `uaisentinela/launcher`, com fechamento ao pausar/destruir a Activity. O ID de instalação existente não é recriado. Endereço HTTPS opcional, salvo explicitamente no diretório privado excluído de backup, com escrita AtomicFile; aceita somente origem HTTPS sem usuário, senha, caminho, query ou fragmento. Remoção explícita disponível. A interface exibe endereço não verificado e sincronização desativada. Não há chamadas de rede ao servidor, credenciais, coleta adicional, envio automático, nova permissão ou serviço. O contrato da API remota, autenticação e consentimentos de compartilhamento permanecem pendentes. A telemetria de bateria da 447 foi preservada.

Base: ZIP local 1.0.447+447, GitHub retornou 1.0.446+446; pasta Drive não localizada. Nenhuma alteração remota.
