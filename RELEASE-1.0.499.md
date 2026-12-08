# Uai Sentinela 1.0.499+499

Base: ZIP local 1.0.498.

- Sete modelos digitais de relógio, novas fontes e prévia em tempo real.
- Preserva views de widgets vinculados e oferece recuperação de configuração e carregamento.
- Ignora resultados de widgets com ID divergente; SDK 36 e integração AL Sistemas mantidos.

Relógio: modelos Clássico (padrão legado), Vidro, Contorno, Cápsula, Retrô, Cartão e Minimalista (separadores por ponto). Adicionadas fontes Condensada, Média e Casual, sujeitas à disponibilidade do Android. Mantém a posição, o tamanho, a cor, o formato de horário, os segundos e a data. Modelo persistido em launcher_names, permitido no backup schema 1. A prévia usa fundo de tema, não o papel de parede real. Não inclui relógio analógico ou desfoque real.

Widgets: ignora callback com etapa/ID divergente, preserva views já carregadas do mesmo ID/provedor, evita reaplicar visibilidade da gaveta sem mudança, permite retomar configuração pendente já vinculada e tentar carregar novamente um widget indisponível. Mantém journal schema 4 e IDs locais. Callbacks sem ID continuam aceitos para compatibilidade com provedores; uma adição não vinculada ainda exige cancelamento e nova tentativa. Não altera o monitoramento autorizado.

Próximo: revisão geral das configurações.
