# Validação 1.0.508+508 — 08/12/2026

- Base confirmada pelo pubspec do ZIP local 507, mais recente que o GitHub main 505; pasta Drive consultada sem arquivos.
- Contratos de release, versão e baseline: aprovados.
- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 417 testes estáticos aprovados.
- Kotlin/JVM: LauncherEnergyReadingTest (25 verificações) e LauncherWidgetPolicyTest (21 verificações) compilados e executados; 46 verificações aprovadas. Aviso de depreciação de Locale já existente.
- `timeout 15s bash tool/verify_project.sh`: código 124, execução parcial sem falhas registradas no trecho concluído; não equivale à aprovação integral.
- SDK Flutter/Android indisponível neste ambiente: analyze, testes Flutter, APK e comportamento visual no aparelho não homologados.
- Teste manual recomendado: Widgets e atalhos > Conteúdo > Energia e autonomia > Salvar; alternar HOME/desktop, gaveta, painel rápido e Meu celular. Verificar atualização com tela ativa, retorno imediato, sinais de corrente e ausência de leitura; confirmar que não inicia monitoramento sem consentimento e que histórico/testes existentes continuam intactos.
- Não foram alterados manifesto, permissões, serviços, workflow, identidade de pacote ou assinatura. Nenhuma alteração remota.
