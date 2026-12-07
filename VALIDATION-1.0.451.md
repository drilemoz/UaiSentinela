# Validação 1.0.451+451

- Base confirmada: ZIP local e GitHub main 1.0.450+450. Drive não localizado. Nenhuma publicação remota.
- 213 testes estáticos do launcher aprovados (incluindo quatro novos e atualização dos contratos substituídos pela nova grade).
- 1647 verificações Kotlin/JVM da política de grade aprovadas: mapeamento bijetivo de slots, primeira linha junto ao dock, limites de paginação, capacidade e validação de identificadores de pacote.
- 20 verificações Kotlin/JVM do contrato de backup legado aprovadas.
- 25 testes complementares (atualizador, estimativa de bateria, notícias) aprovados.
- Sincronização de versão, consistência de release, base, contrato CI e imports locais aprovados.
- Verificador integral: timeout de 20 s, saída 124; sem falha registrada até interrupção. Não equivale a validação integral concluída.
- Flutter e Android SDK indisponíveis: analyze, flutter test, compilação APK, uso físico, teste de memória e interface real pendentes.

## Roteiro físico

1. HOME padrão: fixar primeiro aplicativo e verificar a posição acima do dock; adicionar outros, testar remoção, troca de grade e arraste entre vagas. Confirmar que posições e favoritos preexistentes não somem.
2. Alterar grade, tamanho dos ícones, linhas e modo da gaveta; validar rolagem vertical, páginas horizontais (incluindo setas e pesquisa), lista e acessibilidade; testar orientação e teclado aberto.
3. Selecionar pacote compatível com appfilter.xml; testar ícones faltantes, atualização/remoção do pacote e retorno ao padrão. Restaurar backup antigo e novo.
4. Testar alternância entre aplicativos, pausa/retorno à HOME, módulos compartilhados, notificação de bateria e instalador. Medir memória/consumo em aparelho real.

## Limites

HOME: até 24 células lógicas por página; mais células do que o espaço físico exigem rolagem. Linhas/colunas respeitam tamanho mínimo; relógio e widgets reservam espaço. A grade de lista tem uma coluna; limite do dock permanece 48 dp. Pacotes proprietários ou sem mapeamento appfilter não são garantidos; não há download automático. Páginas horizontais são discretas, não carrossel contínuo. Reorganização visual das linhas de baixo para cima preserva dados, mas pode mover atalhos anteriormente posicionados em relação ao topo. Não há garantia de estabilidade física antes do APK compilado.
