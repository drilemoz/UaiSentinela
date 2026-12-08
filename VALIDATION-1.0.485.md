# Validação Uai Sentinela 1.0.485+485

Base exclusiva ZIP local 1.0.484+484, confirmado em pubspec. AGENTS, README, CHANGELOG, ARCHITECTURE e release/validação anterior consultados; sem consulta ou upload remoto.

## Implementação
- Política pura de texto, visibilidade e posição do indicador HOME. Padrão preserva pontos no desktop, texto e pontos no painel; automático preserva ocultação quando há apenas uma página no desktop. Visibilidade forçada na organização. A configuração oculta a barra inteira, inclusive setas; gerenciamento de páginas acessível pelo menu e gestos configurados no desktop.
- Posição acima/abaixo da grade; a mesma barra é reposicionada, sem reescrever células ou páginas. Alinhamento início/centro/fim; tamanho do texto 12–20 sp. A gaveta horizontal mantém configuração independente, numérica e abaixo da grade.
- Editor recolhível dentro da aparência da HOME; exemplo fixo de três páginas, estilo/tamanho/alinhamento em tempo real. Posição real aplicada após Salvar. Preferências incluídas na lista de backup schema 1; ausência em backups anteriores usa padrões. Não modifica estrutura dos atalhos ou protocolo de integração.
- Uma asserção histórica atualizada para a nova política de visibilidade, mantendo isolamento da gaveta. Nenhuma permissão, dependência ou workflow alterado.

## Testes efetivos
- 342 testes estáticos do launcher (3 novos).
- 2.218 verificações Kotlin/JVM de texto, limites, visibilidade, posição, validação de backup e restauração da HOME/gaveta. Modelo compilado com interface mínima de Context/SharedPreferences para JVM; não executa armazenamento Android real, UI nem eventos de toque.
- Consistência, versionamento, novidades, baseline e 9 testes de startup aprovados. Verificador integral interrompido por limite de tempo, 10 grupos unittest aprovados, sem falha registrada nas etapas concluídas.
- Flutter e Android SDK indisponíveis; analyze, testes Flutter, APK e homologação em aparelho pendentes.

## Homologação necessária
Testar sobre 1.0.484: uma e cinco páginas, estilos, alinhamentos, acima/abaixo, tamanho grande e fonte ampliada, visibilidade oculta, organização, navegação circular, rotação, abertura da gaveta horizontal e retorno à HOME, tema escuro, backup/restauração, relógio e atalhos. Confirmar que indicadores não cortam nomes nem cobrem o relógio. A prévia não simula a altura disponível real do aparelho.
