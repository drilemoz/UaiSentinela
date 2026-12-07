# Validação 1.0.473+473

- Base exclusiva: UaiSentinela-v1.0.472-source.zip; sem consulta ao Drive, GitHub ou VPS conforme o escopo explícito do usuário. A captura enviada mostra o editor misto de aparência antigo; o título não existe nos fontes 1.0.472 e a versão instalada não foi confirmada.
- 295 testes estáticos do launcher aprovados (quatro novos); quatro contratos anteriores ajustados para 26 rotas e quatro escopos. Uma asserção antiga de nome de categoria falhou inicialmente e foi corrigida; o conjunto passou novamente.
- 20 verificações de restauração por seção aprovadas em Kotlin/JVM com modelo real e stub temporário de android.content. Não representam teste de interface ou armazenamento real.
- check_version_sync.py e check_release_consistency.py aprovados. verify_project.sh atingiu limite de 25 segundos (124), sem falha observada na saída das etapas concluídas.
- Flutter e Dart não encontrados; SDK Android não disponível. Analyze, flutter test, APK e teste em aparelho não executados. Prévia dos ícones e lista de nomes precisam de validação visual no dispositivo, inclusive telas estreitas, fontes ampliadas e modo escuro.
- Preservados o protocolo, permissões, preferências persistidas, integração AL Sistemas e workflow. Não houve alteração das grades efetivas nem do motor de ícones/nomes; somente editores, navegação e prévia. Nomes são locais e a lista usa a nomenclatura exibida, sem mostrar nomes de pacote. A prévia mostra até três apps já carregados, não todos os ícones; usa o fallback existente quando não existe correspondência no pacote.
- Próxima etapa: widgets e dock, incluindo gestão de widgets, relógio e seletores. Progresso estimado de implementação: 48%; não homologado.
