# Uai Sentinela 1.0.411+411

- Corrige a divergência do versionCode Android que bloqueou a build 14.
- Verifica os metadados da versão antes dos testes demorados do workflow.
- Preserva a central nativa de atualizações e os módulos do Sentinela.

Build 14: o verificador interrompeu antes de compilar devido a versionCode 409 no github-manager.json de 1.0.410+410.
