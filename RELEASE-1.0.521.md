# Uai Sentinela 1.0.521+521

## 1.0.521+521 — Pacotes, posição da gaveta e restauração

- Pacotes de ícones: associação exata prioritária e alternativa inequívoca por pacote, com diagnóstico e reaplicação.
- Memória da posição da gaveta por aplicativo de referência, preservada durante pesquisas temporárias.
- Restauração confirmada das configurações e widgets exclusivos do launcher.
- Preservação de viagens, câmeras, APIs, vínculo AL Sistemas e preferências gerais.

[Notas](RELEASE-1.0.521.md) · [Validação](VALIDATION-1.0.521.md)

Base ZIP local 520 confirmada; GitHub main 519; pasta Drive consultada sem arquivos.

O diagnóstico conta recursos encontrados no appfilter, não mede a renderização final nem substitui personalizações individuais. Mapeamentos ambíguos não recebem fallback. A memória da gaveta salva a referência ao primeiro aplicativo da página/linha, com índice limitado como reserva; a rolagem vertical retorna à linha aproximada, não ao pixel exato. É um estado local independente de backups. O reset exige confirmação, limpa os cinco arquivos de preferências exclusivos do launcher e a memória da gaveta, e salva o journal vazio antes de liberar IDs de widgets externos. Não altera papel de parede do Android, chaves, viagens, câmeras, tema global nem vínculo. Imagens pessoais importadas ficam em disco sem associação. Falha de persistência é indicada como restauração parcial.

Restam três versões planejadas: 522 (relógio/clima/cache/pesquisa/últimos instalados), 523 (desempenho), 524 (estabilidade).
