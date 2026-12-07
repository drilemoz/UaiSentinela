# Uai Sentinela 1.0.452+452

## 1.0.452+452 — Personalização fina da HOME e gaveta

- Tamanho independente dos ícones do dock, com opção automática.
- Espaçamento e tamanho dos nomes configuráveis na HOME, gaveta e dock.
- Transição suave opcional na gaveta, com preferências incluídas no backup.

Novas preferências no mesmo LauncherAppearance, com validação e inclusão no backup existente. Dock automático mantém o tamanho HOME limitado a 48 dp; manual aceita 32–64 dp, limitado visualmente pela largura das cinco células. Espaçamentos automáticos mantêm os valores anteriores; opções 2, 4, 6, 8 e 12 dp. Na HOME/gaveta, o espaçamento afeta o cálculo da grade e o hit-test usa o espaçamento real. No dock, afeta o padding horizontal de cada célula sem alterar a ordem. Nomes 10–16 sp, com altura da grade calculada a partir da métrica do texto do Android e ajuste ao esconder nomes. Transição opcional de opacidade de 150 ms ao abrir/fechar gaveta e mudar páginas por setas/gesto, cancelada ao pausar/destruir. Padrão sem animação; não acrescenta temporizadores ou serviços. Preserva limites e IDs lógicos de 24 posições por página, cinco células do dock (uma reservada à gaveta), ícones e formatos de backup antigos. Não modifica serviços integrados ou dependências.

Base: ZIP local 1.0.451+451; GitHub main 1.0.450+450; buscas Drive vazias. Nenhuma alteração remota.

