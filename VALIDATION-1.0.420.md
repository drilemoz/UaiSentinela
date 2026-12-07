# Validação 1.0.420+420 — build 19

Base confirmada: ZIP local 1.0.419+419, GitHub main 1.0.419+419, log Android-APK-19. Drive sem resultados; nenhum envio ou exclusão remota.

- Log da build 19: falha na verificação preventiva legada de StartupGate, após versionamento aprovado e antes da compilação Android.
- Novo contrato de inicialização: aprovado; 9 testes, incluindo mudanças de formatação e mutações negativas.
- Launcher: 66 testes estáticos aprovados.
- Suite combinada do novo contrato, guardas de versão e catálogo: 17 testes aprovados (9 já incluídos no primeiro item, 8 adicionais).
- `check_release_consistency.py`, `check_version_sync.py`, `check_latest_baseline.py`, `bash -n tool/verify_project.sh`: aprovados.
- Verificação integral com timeout de 120 s: saída 124, não concluída. Execução adicional com PATH sem kotlinc (85 s): saída 124. Verificações posteriores à linha que falhou na build 19 foram executadas separadamente, alcançando os contratos de imports/CI sem falha observada até esse ponto. Não equivalem ao verificador integral.
- Fluxo Flutter de startup, fontes Kotlin, manifest, SDK 36, dependências e workflow preservados.

Pendências: verificador integral, Flutter analyze/test, compilação APK e testes em aparelho. Não há SDK Flutter/Android disponível neste ambiente. A próxima versão poderá retomar as páginas do launcher.
