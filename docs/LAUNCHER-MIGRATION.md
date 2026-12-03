# Migração incremental para Kotlin — Uai Sentinela

Base: ZIP 1.0.404+404. Primeira etapa: 1.0.405+405, mantendo o versionamento sequencial e o mesmo identificador e assinatura. A versão 2.0 será reservada para a migração nativa mais madura.

## Como experimentar
1. Instale o APK da 405 com a mesma assinatura.
2. No Sentinela, abra Ajustes → Preferências → Tela inicial do Android.
3. A prévia não modifica o launcher padrão. Use Definir início e confirme no seletor Android apenas se desejar.
4. O botão Abrir Sentinela abre o aplicativo Flutter completo, incluindo todos os módulos e o atualizador existente.
5. Para retornar ao launcher original, use Ajustes na tela nativa ou Ajustes do Android → Apps → Apps padrão → App de início. Não é necessário root.

## Arquitetura
- `LauncherActivity`: HOME opcional em tarefa própria, interface nativa Android Views em Kotlin (sem novo framework ou dependência nesta etapa).
- `LauncherDesign`: tokens claros/escuros de `lib/core/uaisentinela_design.dart`, radius 18 dp, leitura da preferência de tema existente em `filesDir/appearance_settings.json`, fallback para o tema do sistema. Os componentes Material Flutter não são reutilizáveis diretamente. Acentos personalizados, demais telas e widgets ainda não foram migrados.
- `LauncherApps`: consulta somente atividades MAIN/LAUNCHER do perfil atual, ordena e usa o componente explícito para abrir. Não pede acesso global aos pacotes. Atualiza ao retomar; não mantém serviço permanente. Perfis de trabalho e atalhos especiais não contemplados nesta etapa.
- Telemetria: usa `BatteryReader` e a formatação de `BatteryTimeEstimate` já existentes, somente a cada 15 s enquanto a Activity está ativa. Não inicia serviços ou sensores extras sem ação do usuário.
- Ponte Flutter `uaisentinela/launcher`, método `openPreview`; cópias nativas e manifesto sincronizados com bootstrap.
- Aplicativo principal continua Flutter. Não há duplicação de APKs ou pacote de dados, nem mudança no atualizador, assinatura ou SDK 36. A seleção automática de ABI da 404 continua disponível.

## 1.0.406 — Organização HOME
- Início mostra relógio, bateria e favoritos. O botão Aplicativos alterna para a gaveta; a busca fica disponível apenas na gaveta. Não há título de marca no topo.
- Pressionar um ícone abre opções para fixar/remover e abrir informações do Android. A ordem de inclusão de até 24 favoritos é persistida localmente em SharedPreferences privadas, por componente. Aplicativos ausentes não aparecem na grade.
- Home, botão de retorno e Voltar da gaveta retornam à tela inicial. Engrenagem permite trocar o launcher ou abrir configurações do Android. A tela continua independente do Flutter.
- A escolha do launcher padrão continua voluntária. Perfis de trabalho, gestos, widgets e ordenação manual ainda não implementados.

## Próximos lotes (proposta)
1. Validar HOME em aparelho real; melhorar organização manual, gestos e navegação.
2. Migrar configuração e painel de energia; reaproveitar serviços Kotlin.
3. Migrar atualizador e implementar transferências persistentes (adiadas nesta versão).
4. Migrar monitoramento, mapas e viagens em lotes com testes de paridade.
5. Avaliar Compose se necessário; manter a interface nativa leve. Integração online depende do AL Sistemas.

Não remover Flutter antes de confirmar equivalência de funcionalidades, estabilidade, armazenamento e recuperação. O tamanho do APK ainda inclui os recursos Flutter e modelos de IA; a tela HOME nativa não implica redução imediata do pacote completo.
