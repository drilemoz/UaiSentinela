# Validação 1.0.503+503

- Base: ZIP local 1.0.502, confirmado por pubspec e metadados. Pasta Uai Sentinela localizada no Drive principal, sem arquivos retornados; não houve confirmação da versão remota GitHub.
- 398 testes estáticos do launcher aprovados, incluindo quatro contratos novos para entradas virtuais, pesquisa, ícones, despacho e espelhamento.
- Kotlin/JVM: sete verificações de busca normalizada e paginação usando o catálogo e a política reais aprovadas. Não equivale à compilação Android.
- Verificadores de consistência de release, sincronização de versão, novidades e base aprovados. `tool/verify_project.sh` executado com limite de 16 segundos; interrompido antes do término, sem falha de teste registrada até esse ponto. Não há aprovação integral.
- Flutter e SDK Android indisponíveis: analyze, test Flutter, APK e homologação em aparelho pendentes.
- Validar no Moto G60: abrir os 14 destinos, conferir ícones e pesquisa nos três modos, verificar retorno à HOME, menu por toque longo e ausência de inicialização automática de câmera/captura. Verificar que os atalhos existentes e os aplicativos externos mantêm o comportamento original.
- Entradas virtuais restritas à gaveta nesta versão; sem fixação, pastas, dock, renomeação ou personalização individual de ícones de módulos. Não há registro de novas Activities, serviços ou permissões.
- SDK 36, identidade, workflow e código dos serviços existentes preservados. Sem upload ou exclusão remota.
