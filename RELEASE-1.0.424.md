# Uai Sentinela 1.0.424+424

- Papel de parede do Android na área de trabalho, sem copiar imagens para o aplicativo.
- Escurecimento configurável, nomes dos aplicativos legíveis e dock translúcido.
- Gaveta e painel opcional preservados com fundo opaco; seletor de papel de parede pelo sistema.

A área de trabalho usa FLAG_SHOW_WALLPAPER e uma superfície translúcida; não lê o arquivo da imagem nem solicita permissão de armazenamento. O escurecimento padrão é 55%, com opções 0, 20, 35, 55 e 70%. Os rótulos brancos usam sombra e voltam às cores do tema na gaveta. O dock, se habilitado, recebe fundo preto translúcido. A gaveta e o painel legado mantêm fundo opaco. O seletor usa ACTION_SET_WALLPAPER, sujeito à disponibilidade do fabricante. A renderização real, inclusive papéis animados e barras do Android 12/16, precisa de testes no aparelho.
