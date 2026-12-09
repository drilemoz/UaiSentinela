# Validação Uai Sentinela 1.0.593+593

- 632 contratos estáticos do launcher: aprovados.
- 590 verificações Kotlin/JVM com dublês: aprovadas; não equivalem a teste físico.
- 19 testes de atualização e 5 regressões novas: aprovados.
- 13 testes de APIs: aprovados após preservar o rótulo Verificar configuração.
- 93 testes relacionados aos módulos modificados: aprovados com PYTHONPATH=tool (grupos podem se sobrepor).
- Checagens de versão, release, baseline, CI e imports: aprovadas.
- verify_project.sh: Não concluído no momento do empacotamento; aprovação integral não demonstrada.
- Flutter analyze, Flutter test e APK: não executados, SDKs indisponíveis no ambiente.
- Moto G60: testes físicos de toque, aparência, acessibilidade e fluxos de dados pendentes.

Últimas linhas da verificação geral na hora do fechamento:
```
OK
----------------------------------------------------------------------
Ran 5 tests in 0.001s

OK
IA 258: controles, automação, relatório, fallback, transmissor OK
----------------------------------------------------------------------
Ran 5 tests in 0.004s

OK
----------------------------------------------------------------------
Ran 3 tests in 0.002s

OK
----------------------------------------------------------------------
Ran 5 tests in 0.004s

OK
```
