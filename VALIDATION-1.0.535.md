# Validação 1.0.535+535

- Base: ZIP 534, pubspec confirmado localmente e no GitHub. Pasta conectada do Drive consultada sem arquivos retornados.
- 517 testes estáticos de launcher aprovados (incluindo 5 novos contratos sobre o fluxo de toque, prévia, foco, ancoragem e espelhamento).
- 18.761 verificações Kotlin puras da política de posições, toque e desinstalação aprovadas. Não são testes instrumentados de Android.
- Contrato de CI e verificadores de versão/base aprovados. Verificador integral interrompido após 25 segundos; aprovação integral não confirmada. A primeira execução identificou divergências de documentação e User-Agent, corrigidas antes da segunda execução.
- Flutter/SDK Android indisponíveis nesta sessão; analyze, testes Flutter, APK e toque real no Moto G60 pendentes.
- Menu de aplicativo da grade centralizado para não provocar rolagem do GridView. Prévia sem foco e sem toque; soltar torna o menu interativo; mover fecha a prévia e inicia arraste. Deslize global na HOME iniciado sobre aplicativo não abre painel de energia; iniciar em área livre. As posições seguem as células da página, não coordenadas livres em pixels.
- Nenhum envio ou alteração remota realizada.
