# Validação 1.0.506+506

- Base local confirmada pelo pubspec do ZIP 1.0.505. GitHub main também informa 1.0.505+505; pasta Uai Sentinela do Drive consultada, sem arquivos retornados. Não houve escrita remota.
- `python3 tool/check_release_consistency.py` e `python3 tool/check_version_sync.py`: aprovados.
- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 410 testes aprovados. Contratos históricos de ícone e catálogo ajustados para a resolução compartilhada; três novos testes estáticos.
- `LauncherModuleCustomization506Test.kt`: 132 verificações JVM aprovadas (chaves de 14 módulos, backup, pesquisa, política de ícone). A primeira tentativa de compilação isolada omitiu duas dependências de políticas; comando corrigido e teste concluído.
- `tool/verify_project.sh`: executado parcialmente (limite de 35 s); nenhum erro de teste registrado na saída disponível, execução não concluída.
- SDK Flutter/Dart/Android indisponível para compilação, analyze e testes Flutter. A aparência em aparelho, pacotes reais de ícones e persistência em execução precisam ser homologados pelo workflow e no aparelho.
- Preservado SDK 36, workflow e assinatura. Não alteradas permissões, serviços ou geometria da gaveta.
- Imagens pessoais mantêm as regras existentes: arquivos privados locais, não incluídos como bytes no backup JSON. Pacotes sem mapeamento próprio podem usar ícone de um aplicativo de referência.
