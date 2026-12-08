# Uai Sentinela 1.0.496+496

Base: ZIP local 1.0.495.

- Personalização individual de ícones na HOME, gaveta, dock e pastas.
- Permite importar imagem local, escolher ícone de aplicativo ou pacote instalado e restaurar o original.
- Preserva preferências, usa cache limitado e fallback seguro; SDK 36 e integração AL Sistemas mantidos.

As imagens são copiadas por seleção explícita do Android, limitadas a 192 px e 180 kB em PNG, com integridade SHA-256. O backup inclui somente referências, não os arquivos PNG; imagens ausentes ou pacotes removidos usam o ícone padrão. A seleção de pacotes utiliza o mapeamento de atividades existente (não cataloga todos os drawables). A escolha é por componente, compartilhada por todas as ocorrências.

Próximo: melhorias visuais das pastas.
