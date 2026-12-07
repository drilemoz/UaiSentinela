# Uai Sentinela 1.0.479+479

## 1.0.479+479 — Grade adaptativa e diálogos

- Grade da gaveta calcula linhas efetivas, com modo automático e compactação adaptativa.
- Sete menus antigos migrados para listas de ações compartilhadas; seletores longos em formato vertical.
- Preferências, rotas, integração AL Sistemas, SDK 36, dependências e workflow preservados.
- Base exclusiva 1.0.478.

[Notas](RELEASE-1.0.479.md) · [Validação](VALIDATION-1.0.479.md)

O limite de linhas deixa de depender da altura mínima fixa da célula. O layout tenta preservar tamanho de ícones e duas linhas de texto; se necessário usa uma linha e reduz somente o ícone até 32 dp. O modo automático preserva tamanho e duas linhas. Se não couber, a capacidade real é indicada. Não altera preferências persistidas.
