# Validação Uai Sentinela 1.0.486+486

Base exclusiva ZIP local 1.0.485+485, confirmada no pubspec. AGENTS, README, CHANGELOG, ARCHITECTURE, release e validação anterior consultados; sem consulta ou upload remoto conforme escopo da rodada.

## Implementação
- Política pura de opacidade ARGB somente de fundos. HOME: 0–100% nos cartões de atalhos ocupados, sem alterar ícones, rótulos, células vazias nem gaveta. Fundo do papel de parede mantém o controle de escurecimento preexistente. Cache local da cor por célula evita recriar drawables sem mudança.
- Dock: Automático preserva comportamento anterior (40% de preto no wallpaper ou fundo temático no painel); 0–100% manual; o interruptor Fundo do dock prevalece. Com 0%, fundo removido. Sem alterações nos atalhos.
- Gaveta: 70/80/90/100% de opacidade; fundo preto translúcido com rótulos e controles planos brancos com sombra quando HOME limpa e papel de parede estão ativos. Pesquisa opaca; 100% ou modo sem wallpaper mantém tema anterior. Não carrega cópias de wallpaper, usa compositor do Android.
- Pasta aberta: 85/90/95/100% de opacidade apenas no fundo da janela, preservando linhas, pesquisa, confirmação e botões; diálogos de administração e demais listas conservam o padrão opaco. Não se altera a aparência do ícone de pasta.
- Preferências em launcher_appearance, backup schema 1 com allowlist validada, restauração por escopo; backups antigos sem campos usam defaults. Salvar aplica o ajuste; cancelar preserva o anterior. Nenhuma alteração nas permissões, protocolo, dependências ou workflow.
- Mantidas assinaturas de uma variável nos métodos usados em referências Kotlin; corrigido o tipo do botão da gaveta para TextView compatível. Dois contratos estáticos antigos inicialmente detectaram alteração no ramo de dock oculto; ramo anterior preservado sem modificar contratos.

## Testes efetivos
- 345 testes estáticos do launcher, 3 novos; nenhuma alteração em testes anteriores.
- 4.966 verificações Kotlin/JVM de cores, normalização, isolamento, condições de wallpaper, backup e restauração; Context/SharedPreferences representados por interfaces mínimas para JVM. Não exercitam interface Android ou compositor.
- Flutter e Android SDK indisponíveis; analyze, testes Flutter, APK e homologação em aparelho pendentes.

## Homologação necessária
Instalar sobre 1.0.485 e verificar defaults, fundos 0/40/100%, dock desabilitado, gaveta 70/100% nos três layouts, nomes e controles em tema claro e escuro, wallpaper claro e escuro, campos de pesquisa e teclado, pasta vazia e preenchida, restauração por seção, backup antigo e novo, mudanças de orientação e retorno à HOME. Confirmar contraste real e transparência de janela no aparelho. A opacidade é aplicada ao salvar, não em tempo real na HOME.

## Conferência final
- Consistência, versionamento, baseline, novidades e 9 testes de inicialização aprovados. Verificador integral interrompido por timeout de 16 s: oito grupos unittest aprovados, sem falha registrada até a interrupção.
