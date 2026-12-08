# Validação 1.0.521+521

- Fonte: ZIP local 1.0.520+520, GitHub main 1.0.519+519, consulta Drive sem resultados. Sem alterações remotas.
- 467 testes estáticos de launcher aprovados (`python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`), incluindo quatro novos contratos. Contratos antigos ajustados para as três novas opções de menu e invalidação centralizada.
- 15.657 verificações Kotlin da política pura de fallback por pacote e resolução do índice de referência, compiladas com `kotlinc` e executadas com `java -jar`. Não equivalem à compilação de Android.
- Verificadores de consistência, sincronização, baseline e novidades aprovados.
- `tool/verify_project.sh` executado com limite de 12 s, saída 124 por timeout, sem falhas nos testes concluídos; verificação integral pendente.
- SDK Flutter/Dart e Android não disponíveis no ambiente: analyze, flutter test, build release e teste no Moto G60 pendentes. O APK Uai Glass não foi disponibilizado para inspeção direta. Confirmar troca entre pacotes e Android original, ícones individuais, páginas horizontal/vertical/lista, busca temporária, restauração de organização e proteção de dados dos módulos. O retorno vertical recupera a linha de referência, não deslocamento em pixels.
- ZIP completo comparado com base; nenhum arquivo original removido; CRC verificado; arquivos Kotlin ativos e espelho sincronizados.
