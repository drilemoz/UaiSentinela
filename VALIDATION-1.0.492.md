# Validação Uai Sentinela 1.0.492+492

Base exclusiva: ZIP local 1.0.491+491, conferido em pubspec.yaml. AGENTS, README, CHANGELOG, ARCHITECTURE, notas e validação anteriores consultados. Sem consulta ao Drive/repositório remoto por escopo desta rodada.

## Implementação
- Espaçamento horizontal e vertical independentes: automático (-1), 0, 2, 4, 6, 8, 12, 16, 20 ou 24 dp. Preferências antigas `homeGap` positivas são herdadas em ambos os eixos na ausência das novas chaves; zero antigo significa automático. Zero novo é intervalo explícito de 0 dp, não elimina padding interno nem margens do Android.
- Distribuição padrão (geometria anterior), compacta (altura mínima calculada com ícone, nomes e padding) ou ajustada à altura (usa a área medida e o número de linhas possível sem diminuir ícones/fontes). Os dois modos novos se aplicam apenas à área de trabalho limpa; Compacta ignora temporariamente o número de linhas solicitado. Se não couber, a grade mantém sua rolagem. Nenhum slot é regravado nem atalhos compactados logicamente.
- Configurações independentes da gaveta e dock, seleção de células usa o mesmo espaçamento horizontal efetivo da HOME. Novas chaves incluídas no backup e na restauração por seção, sem alterar o esquema. Mantém a política de ocupação dos widgets e os limites existentes de 24 slots por página.
- Sem mudanças no SDK 36, permissões, assinatura, dependências, integração AL Sistemas ou workflow.

## Testes efetivamente realizados
- 363 testes estáticos de launcher (3 novos) aprovados; os contratos anteriores não foram modificados.
- 48.970 verificações Kotlin/JVM da política de espaçamento, migração, validação de backup, geometria e identidade dos slots aprovadas.
- 9 testes de inicialização aprovados; consistência, versionamento, baseline e contrato de inicialização aprovados.
- Verificador integral interrompido pelo timeout de 20 segundos (código 124), 10 grupos unittest aprovados e nenhuma falha registrada até a interrupção.
- Flutter, Dart e Android SDK indisponíveis no ambiente. Flutter analyze/test, compilação APK e homologação visual e de gestos no aparelho pendentes. As verificações de geometria não medem a interface Android real. Validar diferentes densidades, fontes de acessibilidade, rotação, widgets encaixados e mudança de grade com atalhos existentes.

## Encerramento da rodada
As oito frentes de implementação foram abordadas entre 1.0.482 e 1.0.492. Permanecem limites documentados dos widgets (até quatro, edição direta restrita a encaixes elegíveis e visíveis, sem arraste entre páginas ou pinça) e a necessidade de homologação em dispositivo. Não confundir fim da rodada com certificação de estabilidade.
