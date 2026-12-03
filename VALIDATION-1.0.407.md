# Validação — 1.0.407+407

- Base: ZIP 1.0.406+406, conferido pelo pubspec; pesquisa Drive sem resultados.
- 12 testes estáticos do launcher (405/406/407) aprovados: manifesto, cópias bootstrap, favoritos, dock, limites de reordenação, regiões de gesto e navegação.
- Verificação de base e catálogo de novidades aprovadas.
- `tool/verify_project.sh`: interrompido após 22 segundos (código 124), sem conclusão integral.
- Flutter e SDK Android ausentes no ambiente: `flutter analyze`, `flutter test`, compilação do APK e comportamento real de gestos/dock ficam pendentes.
- Testar em retrato/paisagem, teclado aberto, reinício, retorno HOME, tema claro/escuro, apps removidos e ordem persistente. Gestos estão restritos ao relógio e controle inferior; não há arrastar e soltar.
- Sem alteração do workflow, identificador, assinatura, SDK 36 ou permissões.
