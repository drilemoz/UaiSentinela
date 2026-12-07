# Uai Sentinela 1.0.450+450 — Remoção de redundâncias da HOME

- Remove a interface antiga de backup da HOME, preservando o motor e a leitura de arquivos legados.
- Remove o download nativo desativado e a entrada de instalação antiga, mantendo o atualizador geral e suas verificações.
- Preserva navegação, telemetria, monitoramento de bateria e configurações existentes.

O fluxo nativo legado de seleção de documento e download de APK foi retirado, incluindo executor de backup e callbacks da HOME. O armazenamento compartilhado, revisão da HOME, validação e formatos antigos continuam disponíveis. O único caminho de instalação usa o arquivo privado do atualizador geral e valida hash, pacote, versão e assinatura. A consulta automática leve da HOME continua ativa; a seleção de releases Kotlin e Dart ainda é distinta. Não apaga backups ou APKs antigos do armazenamento do aparelho.

Base: ZIP local 1.0.449+449 confirmado; GitHub main 1.0.448; buscas Drive vazias. Nenhuma alteração remota.
