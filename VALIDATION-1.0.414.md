# Validação — Uai Sentinela 1.0.414+414

Base real: ZIP local 1.0.413+413, pubspec confirmado. Consulta ao Drive sem resultados; não houve upload nem exclusão de versões. Metadados remotos do repositório não confirmados.

- 42 testes estáticos do launcher e 16 testes estáticos do atualizador/versionamento aprovados (58 ao todo).
- 25 verificações executáveis da política de pastas compiladas com kotlinc e executadas na JVM: criação, nome, identidade, duplicidade, limites, renomeação, inclusão, remoção, exclusão e ordem.
- `check_release_consistency.py`, `check_version_sync.py`, `check_latest_baseline.py`, `check_news_catalog_policy.py`, `check_import_targets.py`, `check_ci_contract.py`, `bash -n tool/bootstrap_android.sh` aprovados.
- `tool/verify_project.sh`: execução interrompida pelo limite local de 12 segundos (124); sem falhas exibidas até a interrupção. Não é aprovação integral.
- Flutter e Android SDK indisponíveis: `flutter analyze`, `flutter test`, compilação e instrumentação Android pendentes.
- Cenários manuais pendentes: criação vazia ou a partir da gaveta, renomear, nome inválido, excluir com confirmação, remover atalho indisponível, persistência após reinício, modo Organizar, arraste existente, rotação e telas estreitas.
- Decisões: faixa horizontal de pastas separada da grade, atalhos independentes, até 12 pastas/24 atalhos/32 caracteres, sem arraste para pastas nesta entrega. Remoção de pasta não altera favoritos nem dock. Não adiciona serviços, permissões ou dependências.
