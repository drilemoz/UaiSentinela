# Uai Sentinela 1.0.437+437 — Seletor visual de widgets externos

- Seletor de widgets externos com nome e prévia visual, sem identificadores técnicos.
- Prévia estática sob demanda, cache limitado e ícone de reserva quando indisponível.
- Encerramento do carregamento ao fechar o seletor; vínculo e configuração Android preservados.

O seletor mantém todos os widgets HOME do perfil disponível, ordenados por nome, inclusive nomes iguais. A prévia estática vem de AppWidgetProviderInfo.loadPreviewImage; quando ausente, exibe o ícone do provedor ou uma indicação Sem prévia. Não renderiza previewLayout, prévias dinâmicas ou RemoteViews de terceiros no seletor. Os recursos são carregados sob demanda em uma thread, fila de 24, raster até 256 px e cache de 2 MiB; esses limites não incluem a decodificação temporária dos recursos nem imagens já visíveis. O diálogo é fechado ao sair da HOME. Mantém um widget externo ativo, fluxo de autorização e configuração, journal e redimensionamento existentes. Sem novas dependências, permissões ou alterações no workflow.
