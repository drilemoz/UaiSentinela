# Validação 1.0.408+408

- Base: ZIP 1.0.407+407, maior versão confirmada pelo pubspec dos ZIPs locais 405–407; busca Drive sem resultados. Nenhum arquivo da base excluído.
- 26 testes estáticos direcionados (launcher 405–408, atualização 404, catálogo de novidades e guarda de versão): aprovados.
- `python3 tool/check_latest_baseline.py`: aprovado.
- `bash tool/verify_project.sh`: executado com limite de 50 s; terminou por timeout (124), sem aprovação integral. Os blocos concluídos até o limite foram aprovados.
- SDK 36, minSdk 29, workflow e manifesto preservados; espelhos Kotlin sincronizados.
- Sem Flutter/Android SDK disponível: flutter analyze, flutter test, compilação Kotlin/Android completa e instalação pendentes no CI/aparelho.
- Teste manual recomendado: alternar temas, tamanhos, colunas e rotação; verificar cancelamento/restauração, persistência após reinício e ausência de perda dos favoritos/dock; testar leitura de bateria oculta e reativada. A gaveta mantém nomes; dock limitado a ícones de 48 dp; grade reduz colunas conforme largura.
- Arquivo ZIP completo validado por CRC e comparação da lista de arquivos.
- Retenção no Drive não realizada: pasta não localizada na consulta; nenhuma exclusão remota executada.
