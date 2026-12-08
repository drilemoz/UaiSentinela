# Validação 1.0.532+532

- Base confirmada: ZIP local 531; GitHub 529; pasta consultada no Drive sem resultados. Nenhuma publicação remota executada.
- 509 testes estáticos do launcher aprovados. Três novos contratos: recursos vetoriais e espelhamento, solicitações pendentes e fila limitada, pré-carregamento e preservação de personalizações. Dois contratos antigos foram atualizados para os novos recursos e a substituição de imagens vazias.
- `tool/check_release_consistency.py` e `tool/check_version_sync.py` aprovados.
- `tool/verify_project.sh`: execução parcial (24 segundos, código 124); etapas observadas sem falha.
- Flutter e Android SDK não disponíveis para compilação neste ambiente. Flutter analyze/test, empacotamento APK, desempenho e aparência no Moto G60 pendentes.
- Pré-carregamento ampliado de 24 para até 48 itens, mantendo limite de memória existente e prioridade de ícones visíveis. Ícone temporário neutro enquanto a imagem real é carregada; nenhuma promessa de eliminar toda latência. Pacotes e personalizações mantidos.
