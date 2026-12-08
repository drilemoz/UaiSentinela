# Uai Sentinela 1.0.500+500

Base: ZIP local 1.0.499. Gravação screen-20261208-083400.mp4 analisada.

- Antecipação de ícones e cache adaptativo, sem ícone genérico durante a carga normal.
- Gaveta sem indicador de páginas; navegação lateral e índice alfabético preservados.
- Pesquisa vertical com ícones e rótulos em tamanho fixo; SDK 36 e integração AL Sistemas mantidos.

O cache usa orçamento de 2/8/12 MiB conforme classe de memória e 4 MiB caso desconhecida, retém até 75% ao parar, reduz sob pressão. Precarrega até 128 ícones, limitado a espaço livre, sem expulsar ícones já carregados; trabalho em segundo plano, uma tarefa de antecipação por vez. A primeira leitura ainda pode levar tempo; sem ícone genérico no carregamento normal. A pesquisa usa grade vertical de tamanho fixo, respeitando modo lista; não reduz ícones para acomodar teclado. A barra de páginas da HOME continua intacta. A revisão geral de configurações fica pendente.
