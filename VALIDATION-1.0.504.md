# Validação 1.0.504+504

- Base: ZIP local 1.0.503; sem consulta ou publicação remota.
- 403 testes estáticos do launcher aprovados, incluindo cinco novos contratos. Os contratos históricos 503 e 423 foram atualizados para refletir o compartilhamento intencional do índice da HOME com a gaveta.
- 39 verificações Kotlin/JVM aprovadas, cobrindo identificadores únicos, resolução por pacote e catálogo permitido, rejeição de identificadores desconhecidos, colocação e recuperação de células, movimentação, limite do dock e organização de pastas. Não equivale à compilação Android.
- Verificadores de release, sincronização de versão, base e novidades aprovados. O verificador geral foi interrompido pelo limite de 20 segundos (status 124); não foram registradas falhas até a interrupção.
- SDK Flutter e Android indisponíveis; compilação APK, analyze e testes Flutter, teste de persistência real e teste de gestos em aparelho pendentes.
- Validar no Moto G60: fixar módulo pelo menu e por arraste da gaveta, mover entre células, arrastar para dock e pasta, abrir pelo ícone em todas as superfícies, reiniciar launcher e restaurar backup local. Testar pastas e dock cheios, cancelamento do arraste, pesquisa e modo de acessibilidade. Não iniciar captura apenas ao abrir o atalho. Nenhum módulo fixado automaticamente, nenhum serviço novo, sem renomeação/ícone personalizado de módulos nesta etapa.
- Identidade Android, SDK 36, workflow e serviços preservados. Catálogo de apps instalados permanece independente do índice visual para inventário e pré-aquecimento. Código Kotlin ativo e bootstrap sincronizados.
