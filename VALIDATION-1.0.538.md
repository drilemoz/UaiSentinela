# Validação 1.0.538+538 — 09/12/2026

- Base 1.0.536+536 confirmada pelo ZIP local e `pubspec.yaml` da branch main do GitHub; pasta Uai Sentinela no Drive consultada, sem ZIP. Nenhuma alteração remota efetuada.
- Entrega cumulativa das etapas 537 e 538, sem pacote intermediário 537.
- 526 testes estáticos do launcher aprovados; três contratos antigos foram adaptados à extração dos estados de gesto e lançamento. Cinco novos contratos verificam integração, alvo, acessibilidade/overlays, abertura e espelhos.
- 25 verificações Kotlin/JVM executadas com sucesso para toque, pressão, deslocamento, cancelamento, identidade inválida, duplicidade, reentrância e nova tentativa após falha. Testes puros não validam o roteamento real do Android.
- `check_release_consistency.py`, `check_version_sync.py` e `check_latest_baseline.py` aprovados.
- `verify_project.sh` iniciado e interrompido pelo limite local de 16 s (código 124), sem falha relatada até a interrupção; validação integral não concluída.
- Flutter e Android SDK indisponíveis: `flutter analyze`, `flutter test`, compilação APK e testes instrumentados pendentes do CI e do Moto G60.
- O controle direto cobre ícones da HOME desktop e gaveta com a aparência desktop ativa; dock, pastas e demais modos permanecem no caminho anterior. Mantido o bloqueio de 600 ms para solicitações já encaminhadas, pois nenhum bloqueio apareceu nos relatórios 536. Não é feita segunda tentativa automática após recusa do serviço Android; o catálogo é atualizado e a próxima tentativa é liberada.
- O tamanho de LauncherActivity passou de 3491 para 3563 linhas devido à integração do novo fluxo, embora as regras puras estejam em dois componentes novos. Redução física da Activity permanece como meta das próximas etapas.
- Testar: toque curto em ícones antes problemáticos; segurar e soltar; segurar e arrastar; rolagem rápida; tocar durante a rolagem; retorno HOME; exportar TXT e informar apps afetados. Menus visuais ainda não alterados.
