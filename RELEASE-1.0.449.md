# Uai Sentinela 1.0.449+449 — Correção APK 32 e navegação compartilhada

- Corrige curly_braces_in_flow_control_structures do APK 32 sem alterar o workflow.
- Abertura dos módulos usa leitura não destrutiva e confirmação por identificador, preservando pedidos durante perda de foco.
- Mantém pilha de navegação, modo normal e isolamento de aplicativos externos.

APK 32: `lib/modules/meu_celular/battery_watch_tile.dart:49:30`, info `curly_braces_in_flow_control_structures`, exit 1. Adicionadas chaves ao if que envolve setState. Sem mudança no comportamento nem nos flags fatal-infos/fatal-warnings.

A caixa de pedidos nativa mantém o prazo original de 120 segundos e a lista de destinos permitidos. Flutter verifica onboarding e foco antes de consultar `peek`, verifica foco novamente após a resposta, e confirma `acknowledge` somente depois de encaminhar ou rejeitar deliberadamente o pedido. O token monotônico impede a confirmação antiga de remover um pedido mais novo. A rota atual igual não é empilhada novamente; rotas anteriores e edições são preservadas. O mailbox é volátil e mantém somente o pedido mais recente. Se um novo pedido chegar durante a entrega do anterior, ambos podem ser abertos sequencialmente. Não muda affinities, processo, atividades de terceiros ou serviço de bateria. Não mantém Flutter residente à força. Não garante eliminação de recargas causadas pelo Android.

Base: ZIP 1.0.448+448 e GitHub main 1.0.448 confirmados; buscas Drive vazias. Nenhuma alteração remota.
