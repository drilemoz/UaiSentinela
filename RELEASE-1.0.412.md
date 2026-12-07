# Uai Sentinela 1.0.412+412

- Carrega nomes e componentes dos aplicativos antes dos ícones; ícones são solicitados somente pelas células exibidas.
- Cache de ícones limitado a 4 MiB, com fila limitada e proteção contra células recicladas.
- Reaproveita a lista ao retomar, invalida por mudanças de pacotes e libera cache sob pressão de memória.

Sem alteração de SDK, dependências, assinatura ou permissões.
