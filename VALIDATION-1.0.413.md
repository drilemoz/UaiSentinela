# Validação — Uai Sentinela 1.0.413+413

Base local: ZIP 1.0.412+412, pubspec conferido junto aos demais ZIPs locais. Busca Drive sem resultados; nenhum upload remoto efetuado.

- 37 testes estáticos do launcher e 11 testes de atualizador/versionamento: aprovados.
- 11 verificações executáveis de LauncherOrder em Kotlin/JVM: aprovadas (ordenação nos dois sentidos, mesmo alvo, destino cheio, cópia, lista vazia, alvo inválido e preservação da origem).
- Contratos de release, versão, CI, imports locais e sintaxe do bootstrap: aprovados.
- Verificação integral: consultar resultado abaixo. Não substitui compilação.
- Flutter e Android SDK não disponíveis: analyze, flutter test, build do APK e instrumentação Android pendentes.
- Teste manual: ativar Organizar, rearranjar favoritos e dock, copiar entre listas, soltar sobre área vazia, tentar copiar para lista cheia, cancelar fora de alvo e com HOME/saída da tela, testar ocultação do dock, rolagem, acessibilidade e persistência ao reiniciar.
- Arraste local somente na HOME, alvos visíveis; sem rolagem automática ou arraste direto da gaveta. A gaveta conserva o menu de ações.

Resultado de tool/verify_project.sh: código 124 (124 = limite local de 15 s).
