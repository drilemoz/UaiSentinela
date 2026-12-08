# Uai Sentinela 1.0.511+511

## 1.0.511+511 — Nitidez dos ícones do launcher

- Ícones rasterizados no tamanho físico de cada superfície, com cache por componente e resolução.
- Pacotes de ícones usam a resolução codificada de imagens PNG, WebP e JPEG sem escala de densidade prévia.
- Imagens pessoais em PNG sem perdas, com limite de 512 pixels e preservação de proporções e transparência.
- HOME, gaveta, dock e prévias de pastas preservam tamanhos configurados sem máscaras adicionais.

[Notas](RELEASE-1.0.511.md) · [Validação](VALIDATION-1.0.511.md)

Base ZIP local 510 e GitHub main 510; Drive consultado sem arquivos.

O cache antigo era único por componente e rasterizava todos os ícones no maior tamanho configurado, gerando reescala posterior. Recursos bitmap de pacote eram carregados por getDrawable com possível conversão de densidade. Agora o raster é por tamanho efetivo; imagens de pacote são decodificadas sem escala de densidade, com subsampling apenas para fontes maiores que 2048 px. Vetores, adaptativos e nine-patches mantêm o caminho Android. Filtro de bitmap explícito, proporção preservada, sem recorte de transparência ou máscara extra. O orçamento LRU em bytes não mudou. Imagens pessoais novas têm limite de 512 px e 1.200.000 bytes; imagens antigas permanecem válidas e precisam ser reimportadas para recuperar resolução perdida.

A integração do planejador de viagens fica para 1.0.512.
