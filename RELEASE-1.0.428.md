# Uai Sentinela 1.0.428+428

- Redimensionamento vertical de widgets externos com controle deslizante e confirmação de altura.
- Limites de tamanho definidos pelo provedor, com opção de restaurar a altura padrão.
- Preservação do vínculo existente e ajuste da dimensão comunicada ao Android.

Em Widgets externos, selecione Redimensionar altura, ajuste o controle e confirme Salvar. Cancelar não grava; Padrão restaura a altura inicial indicada pelo provedor. O limite local é 64 a 480 dp, respeitando os limites verticais válidos do provedor dentro dessa faixa. Widgets sem redimensionamento vertical usam altura fixa. A altura antiga é mantida no journal e limitada na renderização, sem alterar o ID ou exigir nova autorização. Dimensões reais continuam informadas por updateAppWidgetSize. Um widget por vez, largura integral da faixa compartilhada, sem arraste de bordas ou posicionamento em células. Sem novas permissões ou dependências.
