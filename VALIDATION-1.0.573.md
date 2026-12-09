# Validação 1.0.573+573

- 594 testes estáticos do launcher aprovados (`python -m unittest discover -s tool -p 'test_launcher*.py' -q`), incluindo três novos contratos de roteamento.
- `check_version_sync.py` e `check_release_consistency.py` aprovados.
- 112 componentes Kotlin do launcher espelhados com igualdade de bytes.
- `tool/verify_project.sh` interrompido por timeout de 25 s (exit 124), sem falha relatada até a interrupção; não equivale a aprovação integral.
- Flutter analyze, Flutter test, compilação Android e validação no aparelho pendentes: SDKs indisponíveis neste ambiente.
- Sem novos recursos ou alterações remotas. Roteamento dos swipes e estado de consumo/loop extraídos; toque físico, arraste e parte da coordenação continuam na Activity. Os testes estáticos não confirmam equivalência em execução real.
