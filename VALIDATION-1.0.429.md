# Validação 1.0.429+429

Base: ZIP local 1.0.428+428; GitHub main 1.0.427+427 (sha acc9a2940e3e8ca5e82adca3e9c71802955817f3); Drive indisponível.

- 111 testes estáticos do launcher aprovados (5 novos contratos; asserções antigas sobre botões fixos e indexação foram atualizadas para o novo comportamento).
- 23 testes direcionados de inicialização, atualização, catálogo e versão aprovados.
- 15 verificações executáveis Kotlin/JVM de nomes, inicialização do dock e células aprovadas.
- check_release_consistency, check_version_sync, check_latest_baseline, check_ci_contract, check_import_targets, check_news_catalog_policy e sintaxe dos scripts aprovados.
- `timeout 18s bash tool/verify_project.sh`: exit 124, sem falha reportada antes da interrupção; validação integral incompleta. Após ajustes finais de cancelamento do arraste e resolução do dock, testes estáticos do launcher reexecutados.
- Flutter, Dart e SDK Android indisponíveis: analyze, test e build Android pendentes. Sem upload ou exclusão no Drive; sem alterações remotas no GitHub.

Teste manual: instalar sobre 428, verificar relógio na primeira página e opção ocultar/mostrar; dock existente não alterado e instalação sem configuração do dock preenche apenas apps resolvidos; limpar dock, reiniciar e conferir que permanece vazio. Abrir gaveta, segurar e arrastar para vaga, testar destino ocupado, dock, pasta, cancelar, rotação e retorno HOME; verificar que nenhum app é substituído. Testar leitor de tela e menu alternativo; fixar, renomear, pesquisar e restaurar nome; conferir ícone Configurações do launcher e as seis categorias. O nome personalizado é por componente, compartilhado entre seus atalhos. O relógio ocupa uma faixa separada, não é arrastável. Seletor múltiplo permanece no menu contextual. A UI ainda usa componentes nativos; não é uma reprodução integral do Nova Launcher. O arraste direto inicia ao manter pressionado e muda para a HOME; seu comportamento no dispositivo ainda não foi validado.
