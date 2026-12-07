# Validação — 1.0.458+458

- `python3 tool/check_version_sync.py`: aprovado.
- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 237 testes aprovados.
- `timeout 25s bash tool/verify_project.sh`: código 124; etapas concluídas sem falhas, validação integral incompleta.
- Contrato `normalizeResources` de AL Sistemas 3.0.87 conferido no código: sete campos, consentimento verdadeiro, pares de bytes válidos, núcleos 1–256 e modelo opcional até 80 caracteres.
- Flutter não disponível; analyze, testes Flutter, compilação APK e homologação Android/VPS/Atlas não executados.
- Base: ZIP local 1.0.457+457; nenhum acesso ou alteração em Drive/GitHub. Sem novas permissões, dependências ou workflows. Arquivo pendente privado sem criptografia; credencial protegida por Keystore.
