# Validação 1.0.530+530

- 502 testes estáticos do launcher aprovados (`python -m unittest discover -s tool -p 'test_launcher_*.py'`).
- 21 testes estáticos do atualizador/distribuição/assinatura aprovados.
- `python tool/check_version_sync.py`: aprovado.
- `tool/verify_project.sh`: execução parcial, interrompida pelo limite local de 18 segundos (124); etapas observadas sem falhas.
- Sem SDK Android/Flutter no ambiente: compilação, aparência e gestos no aparelho não comprovados. O workflow verifica pacote, versionName e versionCode efetivos no manifesto de cada APK antes da publicação, além da assinatura existente.
- Modelo YOLO permanece como marcador original de 24 bytes do ZIP de origem; fluxo de obtenção do modelo no CI preservado.
- O menu usa a mesma construção com ou sem âncora e no diálogo alternativo. A causa exata do menu antigo no aparelho não pode ser confirmada sem versão instalada e APK correspondente.
