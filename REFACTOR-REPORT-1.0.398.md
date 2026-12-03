# Refatoração estrutural — Uai Sentinela 1.0.398+398

Base exclusiva: `UaiSentinela-v1.0.397-source.zip`, pubspec 1.0.397+397. Nenhuma origem remota foi usada.

## Lote 1 — bibliotecas Dart privadas

- `map_monitoring_screen.dart`: 11.200 → 8.683 linhas. Cinco partes privadas extraem 32 declarações de classes auxiliares, agrupadas em visão geral, câmera/bike, controles, seleção e navegação. A concatenação na ordem dos `part` reproduz exatamente o trecho original; o estado principal ficou idêntico, exceto pelas diretivas `part`.
- `app_info_screen_components.dart`: 6.159 → 262 linhas. As duas apresentações mantêm suas listas, ordem, espaçamento e textos anteriores. São 359 registros da apresentação completa e 273 da compacta, agora acrescidos da 398 em ambas. 235 cartões antigos idênticos foram compartilhados; 38 variantes com redação diferente ficaram separadas. O cartão atual é único, referenciado pelas duas listas.
- `app_info_history_1.dart` a `app_info_history_4.dart`: histórico canônico, distribuído em grupos de até 90 entradas. `app_info_history_compact.dart`: variantes que não podem ser descartadas. `app_info_history_panels.dart`: composição e sequência das duas telas.
- `tool/refactor_source_view.py` e verificadores legados: checagens de texto consultam as partes quando a responsabilidade foi movida; as asserções de comportamento foram mantidas. Novo teste estrutural confere ligação das partes, referências, cartão atual e ausência de cópias idênticas.

## Documentação

`docs/INDEX.md` indexa os guias, releases, validações e relatórios. Os arquivos anteriores continuam nos caminhos originais, pois dezenas de contratos do CI dependem desses caminhos. README, arquitetura e changelog recebem a nova entrada; conteúdo histórico permanece. Metadados, catálogo de novidades e User-Agents existentes foram sincronizados com a versão.

## Limites do lote

Não se alteraram dependências, permissões, regras de assinatura, configuração de SDK, mecanismo de atualização, pipeline de publicação, implementação Android ou módulo Meu celular. Sem novas funcionalidades e sem integração online. A divisão por `part` preserva a mesma biblioteca e a visibilidade privada; ainda não é uma separação completa em controladores independentes.

Próximos alvos: estado do mapa (8.683 linhas no arquivo principal), planejador de viagem (2.680), gerenciador offline (1.850) e controlador de monitoramento (1.800). Extrair responsabilidades com testes reais de ciclo de vida e widgets, antes de separar estado e efeitos assíncronos.
